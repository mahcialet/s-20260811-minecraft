#!/usr/bin/env python3
"""Inventory packaged recipe JSON; does not claim runtime RS compatibility."""
import argparse
import collections
import hashlib
import json
import re
from pathlib import Path
import zipfile


INPUT_KEYS = ("key", "ingredient", "ingredients", "item_inputs")
OUTPUT_KEYS = ("result", "item_results")
GENERATED_START = "<!-- BEGIN GENERATED RECIPE INVENTORY -->"
GENERATED_END = "<!-- END GENERATED RECIPE INVENTORY -->"
RUNTIME_START = "<!-- BEGIN RUNTIME RECIPE CLASSIFICATION -->"
RUNTIME_END = "<!-- END RUNTIME RECIPE CLASSIFICATION -->"
SOURCE_INSPECTED_MACHINE_TYPES = {
    "ltxi:" + name for name in (
        "grinding", "material_fusing", "electro_centrifuging", "mixing",
        "energizing", "chemical_reacting", "assembling", "geo_synthesis", "garden_simulating")
}
INSPECTED_LTXI_SHA256 = "43c9b75d50211c959a91cb978e09cddd812ca55338f1aeb78a059631ba16dfd9"
INSPECTED_LIMA_SHA256 = "c1ff33ea414d0602a5ea5029aebd09cecbf4b8d5a8f87ee371cde37efc864ffd"


def walk(value):
    yield value
    if isinstance(value, dict):
        for child in value.values():
            yield from walk(child)
    elif isinstance(value, list):
        for child in value:
            yield from walk(child)


def item_ids(value):
    """Read only ingredient/item fields, never component payload resource IDs."""
    if isinstance(value, str):
        return {value} if ":" in value and not value.startswith("#") else set()
    if isinstance(value, list):
        return set().union(*(item_ids(v) for v in value))
    if isinstance(value, dict):
        keys = ("ingredient", "ingredients", "items", "item", "id", "children", "base")
        return set().union(*(item_ids(value[k]) for k in keys if k in value))
    return set()


def upgrade_states(value):
    return [node["ltxi:upgrade"] for node in walk(value)
            if isinstance(node, dict) and isinstance(node.get("ltxi:upgrade"), dict)]


def upgrade_references(value):
    """Registry IDs present in single-module and installed-upgrade components."""
    refs = set()
    for node in walk(value):
        if not isinstance(node, dict):
            continue
        single = node.get("ltxi:upgrade")
        if isinstance(single, dict) and isinstance(single.get("upgrade"), str):
            refs.add(single["upgrade"])
        installed = node.get("ltxi:upgrades")
        if isinstance(installed, dict):
            refs.update(installed)
    return refs


def upgrade_graph(jar):
    """Resolve packaged registry tags and find exclusive-set cycles.

    Datapack replacement, runtime defaults, and other registries are not inferred.
    Missing entries or recursive tags are reported, never silently resolved.
    """
    upgrades, tags, unresolved = {}, {}, set()
    with zipfile.ZipFile(jar) as archive:
        for name in sorted(archive.namelist()):
            parts = name.split("/")
            if len(parts) < 5 or parts[0] != "data" or not name.endswith(".json"):
                continue
            if parts[2:4] == ["ltxi", "upgrade"]:
                upgrades[parts[1] + ":" + "/".join(parts[4:])[:-5]] = json.loads(archive.read(name))
            elif parts[2:5] == ["tags", "ltxi", "upgrade"]:
                tags[parts[1] + ":" + "/".join(parts[5:])[:-5]] = json.loads(archive.read(name))

    def location(value):
        return value if ":" in value else "minecraft:" + value

    def resolve(value, visiting=()):
        if isinstance(value, list):
            return set().union(*(resolve(v, visiting) for v in value))
        if isinstance(value, dict) and "id" in value:
            # optional absent entries still cannot be proven absent at runtime
            return resolve(value["id"], visiting)
        if not isinstance(value, str):
            unresolved.add("unsupported exclusive/tag entry: " + json.dumps(value, sort_keys=True))
            return set()
        if value.startswith("#"):
            tag = location(value[1:])
            if tag in visiting:
                unresolved.add("recursive tag: " + " -> ".join((*visiting, tag)))
                return set()
            if tag not in tags:
                unresolved.add("missing tag: " + tag)
                return set()
            return resolve(tags[tag].get("values", []), (*visiting, tag))
        entry = location(value)
        if entry not in upgrades:
            unresolved.add("missing upgrade: " + entry)
        return {entry}

    edges = {key: resolve(value.get("exclusive_set", [])) for key, value in upgrades.items()}

    def reachable(start):
        found, pending = set(), list(edges.get(start, ()))
        while pending:
            target = pending.pop()
            if target not in found:
                found.add(target)
                pending.extend(edges.get(target, ()))
        return found

    reach = {key: reachable(key) for key in edges}
    cyclic = {key for key, targets in reach.items() if key in targets}
    affected = {key for key, targets in reach.items() if key in cyclic or targets & cyclic}
    return {"edges": {key: sorted(value) for key, value in edges.items()},
            "cyclic": sorted(cyclic), "reaches_cycle": sorted(affected),
            "unresolved": sorted(unresolved)}


def scan(jar):
    rows = []
    jar = Path(jar)
    lima = jar.parent / "limacore-26.1.2-2.4.0.jar"
    source_inspected = (hashlib.sha256(jar.read_bytes()).hexdigest() == INSPECTED_LTXI_SHA256
                        and lima.is_file() and hashlib.sha256(lima.read_bytes()).hexdigest() == INSPECTED_LIMA_SHA256)
    graph = upgrade_graph(jar)
    cycle_references = set(graph["reaches_cycle"])
    with zipfile.ZipFile(jar) as archive:
        for name in sorted(archive.namelist()):
            parts = name.split("/")
            if len(parts) < 4 or parts[0] != "data" or parts[2] != "recipe" or not name.endswith(".json"):
                continue
            recipe = json.loads(archive.read(name))
            inputs = list(recipe.get("key", {}).values())
            inputs += [recipe[k] for k in INPUT_KEYS[1:] if k in recipe]
            outputs = [recipe[k] for k in OUTPUT_KEYS if k in recipe]
            inp_nodes, out_nodes = list(walk(inputs)), list(walk(outputs))
            component_input = any(isinstance(n, dict) and n.get("neoforge:ingredient_type") == "neoforge:components" for n in inp_nodes)
            component_output = any(isinstance(n, dict) and "components" in n for n in out_nodes)
            shared = sorted(item_ids(inputs) & item_ids(outputs))
            custom = not recipe["type"].startswith("minecraft:")
            vanilla_crafting = recipe["type"] in ("minecraft:crafting_shaped", "minecraft:crafting_shapeless")
            tags = sorted({n for n in inp_nodes if isinstance(n, str) and n.startswith("#")})
            rank_in, rank_out = upgrade_states(inputs), upgrade_states(outputs)
            recursion_in = sorted(upgrade_references(inputs) & cycle_references)
            recursion_out = sorted(upgrade_references(outputs) & cycle_references)
            risk = []
            if component_output:
                risk.append("output-identity")
            if component_input:
                risk.append("ingredient-components")
            if shared:
                risk.append("shared-item-id")
            if custom:
                risk.append("machine-recipe")
            if recursion_in or recursion_out:
                risk.append("upgrade-toString-recursion-static")
            rows.append({
                "recipe_id": parts[1] + ":" + "/".join(parts[3:])[:-5],
                # Preserve shape, conditions, and exact ingredient codecs for
                # independent registry-backed whole-inventory classification.
                "source_path": name,
                "recipe_json": recipe,
                "recipe_type": recipe["type"], "vanilla_crafting": vanilla_crafting,
                "component_output": component_output, "component_input": component_input,
                "same_item_ids": shared, "same_item_id_upgrade": bool(shared and rank_in and rank_out),
                "custom_recipe_type": custom,
                "dynamic_result": ("source-inspected LimaCustomRecipe: fixed item/component definitions; result count may be random"
                                   if source_inspected and recipe["type"] in SOURCE_INSPECTED_MACHINE_TYPES else
                                   "unknown: serializer/runtime inspection required" if custom else "fixed JSON result"),
                "upgrade_inputs": rank_in, "upgrade_outputs": rank_out,
                "upgrade_rank_progression": [
                    {"upgrade": before["upgrade"], "input_rank": before.get("rank", "omitted"),
                     "output_rank": after.get("rank", "omitted")}
                    for before in rank_in for after in rank_out
                    if before.get("upgrade") == after.get("upgrade") and "upgrade" in before],
                "component_intermediate_input": component_input,
                "input_tags": tags,
                "remainder": "unknown: item registry and recipe runtime required",
                "remainder_candidates": sorted(i for i in item_ids(inputs) if i.endswith("_bucket") or i == "minecraft:potion"),
                "conditional": "neoforge:conditions" in recipe,
                "expected_rs_risk": risk or ["baseline-unverified"],
                "runtime_rs_result": "not evaluated by static scanner; consult runtime report",
                "static_recursion_inputs": recursion_in,
                "static_recursion_outputs": recursion_out,
                "static_recursion_graph_unresolved": graph["unresolved"],
                "inputs": inputs, "outputs": outputs,
            })
    return rows


def states(values):
    return ", ".join(v.get("upgrade", "?") + ":" + str(v.get("rank", "omitted")) for v in values) or "—"


def markdown(jar, rows):
    counts = collections.Counter(r["recipe_type"] for r in rows)
    graph = upgrade_graph(jar)
    yes = lambda value: "yes" if value else "—"
    lines = ["# LTXI recipe compatibility matrix", "",
             "この表は同梱 recipe JSON の静的分類であり、RS の正常動作・不具合の実測結果を含みません。代表レシピの planning / execution の実測結果は [調査報告](investigation-rs-ltxi-autocrafting.md) を参照してください。実測済みのレシピも、このスキャナーは成否を判定しません。", "",
             "この文書の GENERATED RECIPE INVENTORY マーカー内は自動生成です。実測表などの手動追記は終了マーカーの外へ置くと再生成時にも維持されます。", "",
             f"対象: `{jar.name}`  / SHA-256: `{hashlib.sha256(jar.read_bytes()).hexdigest()}`", "",
             f"全 namespace の `data/*/recipe/**/*.json`: **{len(rows)} 件**。条件付きレシピを含む同梱数であり、ロード済み RecipeManager の件数とは区別します。", "",
             "再生成: `python3 scripts/scan_recipes.py ../mods/ltxi-26.1.2-1.1.3.jar --markdown docs/recipe-compat-matrix.md`。機械可読の全入力・出力は `--json` で標準出力へ出力します。", "",
             "## 分類と限界", "",
             "| 分類 | 件数 |", "|---|---:|"]
    for key, label in (("vanilla_crafting", "通常 shaped / shapeless"), ("component_output", "components 付き出力"), ("component_input", "neoforge:components 入力 / component 中間素材"), ("same_item_ids", "明示 item ID の入出力重複"), ("same_item_id_upgrade", "同一 ID の upgrade 入出力"), ("upgrade_outputs", "ltxi:upgrade 出力"), ("custom_recipe_type", "custom recipe type"), ("conditional", "ロード条件付き")):
        lines.append(f"| {label} | {sum(bool(r[key]) for r in rows)} |")
    lines += ["", "分類は重複します。same ID は明示 ID の共通部分のみで、tag の registry 展開による一致は未判定です。component 入力以外でもタグや custom serializer が状態条件を実装する可能性は残ります。", "",
              "この静的表の remainder / dynamic は実行時判定を含みません。bucket / potion の候補列は調査手掛かりであり、使用・不使用の断定ではありません。全通常craftingとFabricatorの分類結果は、本書の実行時分類セクション（生成後）および調査報告を参照してください。機械recipeを通常craftingと同一視しません。", "",
              "rank の `omitted` は JSON にフィールドが無いことだけを示します。default=1、codec 往復、ResourceKey 等価性はこのスキャンでは証明しません。", "", "## Recipe types", "", "| Type | Count |", "|---|---:|"]
    lines += [f"| `{kind}` | {count} |" for kind, count in sorted(counts.items())]
    inspected = [r for r in rows if r["dynamic_result"].startswith("source-inspected")]
    if inspected:
        lines += ["", f"非Fabricator機械の {len(inspected)} 件・{len({r['recipe_type'] for r in inspected})} 型は、対象jarのserializer登録→各Recipe→LTXIRecipe→LimaCustomRecipe継承を確認済みです。generateItemResults / assemble のoverrideはなく、定義済みitem/componentから結果を生成し、個数には乱数を使う場合があります。Fabricatorの装備状態再計算とは区別します。この静的分類は確認したLTXI/LimaCoreのSHA-256が両方一致した場合のみ適用します。", ""]
    lines += ["", "## 再現マトリクス", "", "vanilla controls は sticks / chest / furnace（Minecraft 側のレシピなので本 jar の全件表の外）。実行前に投入材料、pattern mode、Crafter 接続を同条件に揃えます。", "",
              "| 代表群 | Recipe ID / 選定方法 | 実機結果 |", "|---|---|---|"]
    groups = [("LTXI plain crafting", lambda r: r["vanilla_crafting"] and not r["component_output"] and not r["component_input"])]
    for family in ("gpm_parallel", "standard", "ultimate", "ammo_scavenger", "fortune", "looting", "eca", "fabricator", "target"):
        groups.append((family, lambda r, family=family: family in r["recipe_id"] and bool(r["upgrade_outputs"])))
    for label, predicate in groups:
        matches = [r for r in rows if predicate(r)]
        selected = matches[:1] if label == "LTXI plain crafting" else matches
        ids = "<br>".join("`" + r["recipe_id"] + "`" for r in selected) or "名称から未特定: 全件表と翻訳 / upgrade registry を照合"
        lines.append(f"| {label} | {ids} | 実測報告参照 |")
    lines += ["", "GPM rank 1/2 は shaped、rank 3/4 は Fabricator。全 family の rank 列は以下に含みます。代表群の名前は recipe ID による抽出であり、表示名との最終照合は別途必要です。", "",
              "追加対照: `ltxi:fabricating/upgrades/no_anger_attacks_1` は `minecraft:potion_contents` を指定する不可視ポーション入力です。upgrade component に限定せず ingredient を評価します。remainder 候補は同 recipe のポーション瓶と `ltxi:shaped_recipes/geo_synthesizer_parallel_1` の水 / 溶岩バケツです。Fabricator の返却処理は通常 crafting と別途調べます。機械入力の `consume_chance` は消費率であり、crafting remainder の証明には使いません。", "",
              "## exclusive_set の静的再帰リスク", "",
              "Upgrade は exclusiveSet を持つ record で、生成された toString が HolderSet / Holder.Reference を経由して Upgrade に戻る参照グラフを持ちます。以下は jar 内の upgrade registry とタグを解決した静的到達解析です。実際に文字列化される経路・ログレベル・ジョブ失敗の有無はこの表から断定しません。入力 component も root ingredient の文字列化で参照され得るため、出力とは独立に数えます。", "",
              f"循環内 upgrade: {len(graph['cyclic'])}、循環へ到達する upgrade（循環内含む）: {len(graph['reaches_cycle'])}。出力該当: {sum(bool(r['static_recursion_outputs']) for r in rows)} recipe、入力該当: {sum(bool(r['static_recursion_inputs']) for r in rows)} recipe、入出力いずれか: {sum(bool(r['static_recursion_inputs'] or r['static_recursion_outputs']) for r in rows)} recipe。", "",
              "namespace を維持し nested tags と tag entry の id を解決します。namespace 省略時は Minecraft の resource location 規則どおり minecraft を使用します。外部 datapack / 他 mod の tag 追加・置換、item の既定 component、別 component 型内の holder は対象外です。未解決参照がある場合、非該当は安全性の証明になりません。", "",
              "未解決参照: " + ("; ".join(graph["unresolved"]) or "なし（同梱データの範囲）"), "",
              "| Upgrade | exclusive_set 解決先 | 循環内 |", "|---|---|---|"]
    lines += [f"| `{key}` | {', '.join(graph['edges'][key])} | {yes(key in graph['cyclic'])} |" for key in graph["reaches_cycle"]]
    lines += ["", "| Recipe ID | 入力から到達 | 出力から到達 | 実機結果 |", "|---|---|---|---|"]
    lines += [f"| `{r['recipe_id']}` | {', '.join(r['static_recursion_inputs']) or '—'} | {', '.join(r['static_recursion_outputs']) or '—'} | 実測報告参照 |" for r in rows if r["static_recursion_inputs"] or r["static_recursion_outputs"]]
    lines += ["", "## 全レシピ", "",
              "`out` = component 出力、`in` = components ingredient 入力、`same` = 共通の明示 item ID、rank は upgrade ID:serialized rank。risk は検証観点であり失敗判定ではありません。remainder列のunknownは静的scannerの未判定を意味し、実行時分類済みの行でも保持します。", "",
              "| Recipe ID | Type | out | in | same | Upgrade input → output | Remainder candidate | Output generation | 静的再帰リスク | Expected RS risk |", "|---|---|---|---|---|---|---|---|---|---|"]
    for r in rows:
        recursion = ", ".join(part for part, present in (("input", r["static_recursion_inputs"]), ("output", r["static_recursion_outputs"])) if present) or "未検出"
        generation = ("固定item/component、個数可変可" if r["dynamic_result"].startswith("source-inspected") else
                      "実行時分類参照" if r["recipe_type"] == "ltxi:fabricating" else r["dynamic_result"])
        lines.append("| " + " | ".join((f"`{r['recipe_id']}`", r["recipe_type"], yes(r["component_output"]), yes(r["component_input"]), ", ".join(r["same_item_ids"]) or "—", states(r["upgrade_inputs"]) + " → " + states(r["upgrade_outputs"]), ", ".join(r["remainder_candidates"]) or "unknown", generation, recursion, ", ".join(r["expected_rs_risk"]))) + " |")
    return "\n".join(lines) + "\n"


def update_markdown(path, generated):
    """Replace only the explicit generated region; preserve all manual content."""
    if path.exists():
        existing = path.read_text(encoding="utf-8")
        if existing.count(GENERATED_START) != 1 or existing.count(GENERATED_END) != 1:
            raise ValueError(f"{path}: expected exactly one generated marker pair; refusing to overwrite")
        start = existing.index(GENERATED_START) + len(GENERATED_START)
        end = existing.index(GENERATED_END)
        if end < start:
            raise ValueError(f"{path}: reversed generated markers; refusing to overwrite")
        content = existing[:start] + "\n" + generated.rstrip() + "\n" + existing[end:]
    else:
        content = GENERATED_START + "\n" + generated.rstrip() + "\n" + GENERATED_END + "\n"
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(content, encoding="utf-8")


def runtime_markdown(source, rows):
    """Render measured results without interpreting observations as universal proof."""
    digest = hashlib.sha256(source.read_bytes()).hexdigest()
    result = (source.parent / "diagnostic-result.txt").read_text(encoding="utf-8").strip()
    report = (source.parent / "diagnostic-report.txt").read_text(encoding="utf-8").splitlines()
    passed = re.fullmatch(r"PASS assertions=(\d+)", result)
    if passed is None or int(passed.group(1)) != sum(line.startswith("CHECK ") for line in report):
        raise ValueError("runtime classification requires matching completed harness PASS/report")
    if report.count("CLASSIFICATION_ARTIFACT_SHA256 " + digest) != 1:
        raise ValueError("runtime classification digest is not verified by the completed report")
    data = json.loads(source.read_text(encoding="utf-8"))
    coverage_records = [json.loads(line.removeprefix("CLASSIFICATION_COVERAGE "))
                        for line in report if line.startswith("CLASSIFICATION_COVERAGE ")]
    if coverage_records != [data["coverage"]]:
        raise ValueError("runtime classification coverage differs from completed report")
    results = data["recipes"]
    expected = {r["recipe_id"]: r["recipe_type"] for r in rows
                if r["vanilla_crafting"] or r["recipe_type"] == "ltxi:fabricating"}
    ids = [r["recipe_id"] for r in results]
    if len(ids) != len(set(ids)) or set(ids) != set(expected):
        raise ValueError("runtime classification must contain each crafting/Fabricator recipe exactly once")
    for row in results:
        if row["recipe_type"] != expected[row["recipe_id"]] or not isinstance(row["loaded"], bool):
            raise ValueError("runtime recipe type/load status mismatch: " + row["recipe_id"])
        section = "dynamic_output" if row["recipe_type"] == "ltxi:fabricating" else "remainder"
        if not isinstance(row.get(section), dict) or not isinstance(row[section].get("status"), str):
            raise ValueError("missing runtime classification: " + row["recipe_id"])

    def cell(value):
        if not isinstance(value, str):
            value = json.dumps(value, ensure_ascii=False, sort_keys=True)
        return value.replace("&", "&amp;").replace("<", "&lt;").replace("|", "&#124;").replace("\n", "<br>")

    lines = ["## 実行時 remainder / Fabricator 出力分類", "",
             f"入力証拠: `{source.name}` / SHA-256: `{hashlib.sha256(source.read_bytes()).hexdigest()}`。通常craftingとFabricatorの全 {len(results)} recipe IDを同梱inventoryと照合しています。", "",
             "再生成時は `--runtime-classification run-diagnostics/recipe-classification.json` を通常の `--markdown` コマンドに追加します。このオプションを省略した静的再生成は実行時セクションを保持します。", "",
             "以下は実行時JSONの観測値です。no_remainder_observedは検査した入力で返却が観測されないという意味で、全component状態・全タグ組合せの不存在証明ではありません。upgrade_refreshは出力Itemが再計算分岐に入ること、components_changedは検査したbefore/afterの差です。機械の実運転完了とは区別します。", "",
             "測定範囲: " + cell(data.get("scope", "not supplied")), "",
             "集計（実行時JSON記載）: `" + cell(data.get("coverage", {})) + "`", "",
             "### 通常crafting remainder", "",
             "| Recipe ID | Loaded | Status | Candidate stacks | Checked grids | Returned stacks | Limitations |", "|---|---|---|---|---|---|---|"]
    for row in sorted(results, key=lambda r: r["recipe_id"]):
        if row["recipe_type"] == "ltxi:fabricating":
            continue
        remainder = row["remainder"]
        values = (row["recipe_id"], row["loaded"], remainder["status"], remainder.get("candidate_stack_count", "—"),
                  remainder.get("checked_grids", "—"), remainder.get("results", []), remainder.get("limitations", "not supplied"))
        lines.append("| " + " | ".join(cell(v) for v in values) + " |")
    lines += ["", "### Fabricator 動的出力", "",
              "| Recipe ID | Loaded | Status | Output item | Upgrade refresh branch | Components changed |", "|---|---|---|---|---|---|"]
    for row in sorted(results, key=lambda r: r["recipe_id"]):
        if row["recipe_type"] != "ltxi:fabricating":
            continue
        dynamic = row["dynamic_output"]
        values = (row["recipe_id"], row["loaded"], dynamic["status"], dynamic.get("item_id", "—"),
                  dynamic.get("upgrade_refresh", "—"), dynamic.get("components_changed", "—"))
        lines.append("| " + " | ".join(cell(v) for v in values) + " |")
    return "\n".join(lines) + "\n"


def update_runtime_markdown(path, generated):
    """Keep static region and manual tables byte-for-byte; replace runtime region only."""
    existing = path.read_text(encoding="utf-8")
    if RUNTIME_START not in existing and RUNTIME_END not in existing:
        content = existing + "\n" + RUNTIME_START + "\n" + generated.rstrip() + "\n" + RUNTIME_END + "\n"
    else:
        if existing.count(RUNTIME_START) != 1 or existing.count(RUNTIME_END) != 1:
            raise ValueError("expected exactly one runtime marker pair; refusing to overwrite")
        start = existing.index(RUNTIME_START) + len(RUNTIME_START)
        end = existing.index(RUNTIME_END)
        if end < start:
            raise ValueError("reversed runtime markers; refusing to overwrite")
        static_start = existing.index(GENERATED_START)
        static_end = existing.index(GENERATED_END) + len(GENERATED_END)
        if existing.index(RUNTIME_START) < static_end and end + len(RUNTIME_END) > static_start:
            raise ValueError("runtime region overlaps static region; refusing to overwrite")
        content = existing[:start] + "\n" + generated.rstrip() + "\n" + existing[end:]
    path.write_text(content, encoding="utf-8")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("jar", type=Path)
    parser.add_argument("--markdown", type=Path)
    parser.add_argument("--json", action="store_true", help="print full inventory to stdout")
    parser.add_argument("--runtime-classification", type=Path, help="merge measured whole-inventory JSON into separate Markdown region")
    args = parser.parse_args()
    if args.runtime_classification and not args.markdown:
        parser.error("--runtime-classification requires --markdown")
    rows = scan(args.jar)
    measured = runtime_markdown(args.runtime_classification, rows) if args.runtime_classification else None
    if args.markdown:
        update_markdown(args.markdown, markdown(args.jar, rows))
        if measured is not None:
            update_runtime_markdown(args.markdown, measured)
    if args.json:
        print(json.dumps(rows, ensure_ascii=False, indent=2))
    else:
        print(f"Scanned {len(rows)} recipes; static inventory only; consult runtime report for RS results")


if __name__ == "__main__":
    main()
