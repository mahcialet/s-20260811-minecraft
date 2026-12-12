<!-- BEGIN GENERATED RECIPE INVENTORY -->
# LTXI recipe compatibility matrix

この表は同梱 recipe JSON の静的分類であり、RS の正常動作・不具合の実測結果を含みません。代表レシピの planning / execution の実測結果は [調査報告](investigation-rs-ltxi-autocrafting.md) を参照してください。実測済みのレシピも、このスキャナーは成否を判定しません。

この文書の GENERATED RECIPE INVENTORY マーカー内は自動生成です。実測表などの手動追記は終了マーカーの外へ置くと再生成時にも維持されます。

対象: `ltxi-26.1.2-1.1.3.jar`  / SHA-256: `43c9b75d50211c959a91cb978e09cddd812ca55338f1aeb78a059631ba16dfd9`

全 namespace の `data/*/recipe/**/*.json`: **414 件**。条件付きレシピを含む同梱数であり、ロード済み RecipeManager の件数とは区別します。

再生成: `python3 scripts/scan_recipes.py ../mods/ltxi-26.1.2-1.1.3.jar --markdown docs/recipe-compat-matrix.md`。機械可読の全入力・出力は `--json` で標準出力へ出力します。

## 分類と限界

| 分類 | 件数 |
|---|---:|
| 通常 shaped / shapeless | 82 |
| components 付き出力 | 119 |
| neoforge:components 入力 / component 中間素材 | 55 |
| 明示 item ID の入出力重複 | 110 |
| 同一 ID の upgrade 入出力 | 54 |
| ltxi:upgrade 出力 | 105 |
| custom recipe type | 298 |
| ロード条件付き | 13 |

分類は重複します。same ID は明示 ID の共通部分のみで、tag の registry 展開による一致は未判定です。component 入力以外でもタグや custom serializer が状態条件を実装する可能性は残ります。

この静的表の remainder / dynamic は実行時判定を含みません。bucket / potion の候補列は調査手掛かりであり、使用・不使用の断定ではありません。全通常craftingとFabricatorの分類結果は、本書の実行時分類セクション（生成後）および調査報告を参照してください。機械recipeを通常craftingと同一視しません。

rank の `omitted` は JSON にフィールドが無いことだけを示します。default=1、codec 往復、ResourceKey 等価性はこのスキャンでは証明しません。

## Recipe types

| Type | Count |
|---|---:|
| `ltxi:assembling` | 5 |
| `ltxi:chemical_reacting` | 3 |
| `ltxi:electro_centrifuging` | 8 |
| `ltxi:energizing` | 3 |
| `ltxi:fabricating` | 120 |
| `ltxi:garden_simulating` | 75 |
| `ltxi:geo_synthesis` | 11 |
| `ltxi:grinding` | 43 |
| `ltxi:material_fusing` | 27 |
| `ltxi:mixing` | 3 |
| `minecraft:blasting` | 17 |
| `minecraft:crafting_shaped` | 73 |
| `minecraft:crafting_shapeless` | 9 |
| `minecraft:smelting` | 17 |

非Fabricator機械の 178 件・9 型は、対象jarのserializer登録→各Recipe→LTXIRecipe→LimaCustomRecipe継承を確認済みです。generateItemResults / assemble のoverrideはなく、定義済みitem/componentから結果を生成し、個数には乱数を使う場合があります。Fabricatorの装備状態再計算とは区別します。この静的分類は確認したLTXI/LimaCoreのSHA-256が両方一致した場合のみ適用します。


## 再現マトリクス

vanilla controls は sticks / chest / furnace（Minecraft 側のレシピなので本 jar の全件表の外）。実行前に投入材料、pattern mode、Crafter 接続を同条件に揃えます。

| 代表群 | Recipe ID / 選定方法 | 実機結果 |
|---|---|---|
| LTXI plain crafting | `ltxi:shaped_recipes/assembler` | 実測報告参照 |
| gpm_parallel | `ltxi:fabricating/upgrades/gpm_parallel_3`<br>`ltxi:fabricating/upgrades/gpm_parallel_4`<br>`ltxi:shaped_recipes/gpm_parallel_1`<br>`ltxi:shaped_recipes/gpm_parallel_2` | 実測報告参照 |
| standard | `ltxi:shaped_recipes/standard_machine_systems_1`<br>`ltxi:shaped_recipes/standard_machine_systems_2`<br>`ltxi:shaped_recipes/standard_machine_systems_3`<br>`ltxi:shaped_recipes/standard_machine_systems_4`<br>`ltxi:shaped_recipes/standard_machine_systems_5`<br>`ltxi:shaped_recipes/standard_machine_systems_6` | 実測報告参照 |
| ultimate | `ltxi:fabricating/upgrades/ultimate_machine_systems_1` | 実測報告参照 |
| ammo_scavenger | `ltxi:fabricating/upgrades/enchantment/ammo_scavenger_1`<br>`ltxi:fabricating/upgrades/enchantment/ammo_scavenger_2`<br>`ltxi:fabricating/upgrades/enchantment/ammo_scavenger_3`<br>`ltxi:fabricating/upgrades/enchantment/ammo_scavenger_4`<br>`ltxi:fabricating/upgrades/enchantment/ammo_scavenger_5` | 実測報告参照 |
| fortune | `ltxi:fabricating/upgrades/enchantment/fortune_1`<br>`ltxi:fabricating/upgrades/enchantment/fortune_2`<br>`ltxi:fabricating/upgrades/enchantment/fortune_3`<br>`ltxi:fabricating/upgrades/enchantment/fortune_4`<br>`ltxi:fabricating/upgrades/enchantment/fortune_5` | 実測報告参照 |
| looting | `ltxi:fabricating/upgrades/enchantment/looting_1`<br>`ltxi:fabricating/upgrades/enchantment/looting_2`<br>`ltxi:fabricating/upgrades/enchantment/looting_3`<br>`ltxi:fabricating/upgrades/enchantment/looting_4`<br>`ltxi:fabricating/upgrades/enchantment/looting_5`<br>`ltxi:fabricating/upgrades/turret_enchantment/looting_1`<br>`ltxi:fabricating/upgrades/turret_enchantment/looting_2`<br>`ltxi:fabricating/upgrades/turret_enchantment/looting_3` | 実測報告参照 |
| eca | `ltxi:fabricating/upgrades/eca_capacity_1`<br>`ltxi:fabricating/upgrades/eca_capacity_2`<br>`ltxi:fabricating/upgrades/eca_capacity_3`<br>`ltxi:fabricating/upgrades/eca_capacity_4`<br>`ltxi:fabricating/upgrades/eca_capacity_5` | 実測報告参照 |
| fabricator | `ltxi:fabricating/upgrades/fabricator_upgrade_1`<br>`ltxi:fabricating/upgrades/fabricator_upgrade_2`<br>`ltxi:fabricating/upgrades/fabricator_upgrade_3`<br>`ltxi:fabricating/upgrades/fabricator_upgrade_4` | 実測報告参照 |
| target | `ltxi:fabricating/upgrades/targeting/all_1`<br>`ltxi:fabricating/upgrades/targeting/hostile_only_1`<br>`ltxi:fabricating/upgrades/targeting/neutral_enemy_1` | 実測報告参照 |

GPM rank 1/2 は shaped、rank 3/4 は Fabricator。全 family の rank 列は以下に含みます。代表群の名前は recipe ID による抽出であり、表示名との最終照合は別途必要です。

追加対照: `ltxi:fabricating/upgrades/no_anger_attacks_1` は `minecraft:potion_contents` を指定する不可視ポーション入力です。upgrade component に限定せず ingredient を評価します。remainder 候補は同 recipe のポーション瓶と `ltxi:shaped_recipes/geo_synthesizer_parallel_1` の水 / 溶岩バケツです。Fabricator の返却処理は通常 crafting と別途調べます。機械入力の `consume_chance` は消費率であり、crafting remainder の証明には使いません。

## exclusive_set の静的再帰リスク

Upgrade は exclusiveSet を持つ record で、生成された toString が HolderSet / Holder.Reference を経由して Upgrade に戻る参照グラフを持ちます。以下は jar 内の upgrade registry とタグを解決した静的到達解析です。実際に文字列化される経路・ログレベル・ジョブ失敗の有無はこの表から断定しません。入力 component も root ingredient の文字列化で参照され得るため、出力とは独立に数えます。

循環内 upgrade: 15、循環へ到達する upgrade（循環内含む）: 16。出力該当: 26 recipe、入力該当: 15 recipe、入出力いずれか: 26 recipe。

namespace を維持し nested tags と tag entry の id を解決します。namespace 省略時は Minecraft の resource location 規則どおり minecraft を使用します。外部 datapack / 他 mod の tag 追加・置換、item の既定 component、別 component 型内の holder は対象外です。未解決参照がある場合、非該当は安全性の証明になりません。

未解決参照: なし（同梱データの範囲）

| Upgrade | exclusive_set 解決先 | 循環内 |
|---|---|---|
| `ltxi:default/wayfinder` | ltxi:explosives_energy_adapter, ltxi:heavy_energy_adapter, ltxi:infinite_ammo, ltxi:lightweight_energy_adapter, ltxi:specialist_energy_adapter | — |
| `ltxi:enchantment/fortune` | ltxi:enchantment/fortune, ltxi:enchantment/silk_touch | yes |
| `ltxi:enchantment/silk_touch` | ltxi:enchantment/fortune, ltxi:enchantment/silk_touch | yes |
| `ltxi:explosives_energy_adapter` | ltxi:explosives_energy_adapter, ltxi:heavy_energy_adapter, ltxi:infinite_ammo, ltxi:lightweight_energy_adapter, ltxi:specialist_energy_adapter | yes |
| `ltxi:geo_synthesizer_parallel` | ltxi:geo_synthesizer_parallel, ltxi:gpm_parallel | yes |
| `ltxi:gpm_parallel` | ltxi:geo_synthesizer_parallel, ltxi:gpm_parallel | yes |
| `ltxi:heavy_energy_adapter` | ltxi:explosives_energy_adapter, ltxi:heavy_energy_adapter, ltxi:infinite_ammo, ltxi:lightweight_energy_adapter, ltxi:specialist_energy_adapter | yes |
| `ltxi:infinite_ammo` | ltxi:explosives_energy_adapter, ltxi:heavy_energy_adapter, ltxi:infinite_ammo, ltxi:lightweight_energy_adapter, ltxi:specialist_energy_adapter | yes |
| `ltxi:lightweight_energy_adapter` | ltxi:explosives_energy_adapter, ltxi:heavy_energy_adapter, ltxi:infinite_ammo, ltxi:lightweight_energy_adapter, ltxi:specialist_energy_adapter | yes |
| `ltxi:specialist_energy_adapter` | ltxi:explosives_energy_adapter, ltxi:heavy_energy_adapter, ltxi:infinite_ammo, ltxi:lightweight_energy_adapter, ltxi:specialist_energy_adapter | yes |
| `ltxi:standard_machine_systems` | ltxi:standard_machine_systems, ltxi:ultimate_machine_systems | yes |
| `ltxi:targeting/all` | ltxi:targeting/all, ltxi:targeting/hostile_only, ltxi:targeting/neutral_enemy | yes |
| `ltxi:targeting/hostile_only` | ltxi:targeting/all, ltxi:targeting/hostile_only, ltxi:targeting/neutral_enemy | yes |
| `ltxi:targeting/neutral_enemy` | ltxi:targeting/all, ltxi:targeting/hostile_only, ltxi:targeting/neutral_enemy | yes |
| `ltxi:tool_netherite_level` | ltxi:tool_netherite_level | yes |
| `ltxi:ultimate_machine_systems` | ltxi:standard_machine_systems, ltxi:ultimate_machine_systems | yes |

| Recipe ID | 入力から到達 | 出力から到達 | 実機結果 |
|---|---|---|---|
| `ltxi:fabricating/upgrades/default/wayfinder_1` | — | ltxi:default/wayfinder | 実測報告参照 |
| `ltxi:fabricating/upgrades/enchantment/fortune_1` | — | ltxi:enchantment/fortune | 実測報告参照 |
| `ltxi:fabricating/upgrades/enchantment/fortune_2` | ltxi:enchantment/fortune | ltxi:enchantment/fortune | 実測報告参照 |
| `ltxi:fabricating/upgrades/enchantment/fortune_3` | ltxi:enchantment/fortune | ltxi:enchantment/fortune | 実測報告参照 |
| `ltxi:fabricating/upgrades/enchantment/fortune_4` | ltxi:enchantment/fortune | ltxi:enchantment/fortune | 実測報告参照 |
| `ltxi:fabricating/upgrades/enchantment/fortune_5` | ltxi:enchantment/fortune | ltxi:enchantment/fortune | 実測報告参照 |
| `ltxi:fabricating/upgrades/enchantment/silk_touch_1` | — | ltxi:enchantment/silk_touch | 実測報告参照 |
| `ltxi:fabricating/upgrades/gpm_parallel_3` | ltxi:gpm_parallel | ltxi:gpm_parallel | 実測報告参照 |
| `ltxi:fabricating/upgrades/gpm_parallel_4` | ltxi:gpm_parallel | ltxi:gpm_parallel | 実測報告参照 |
| `ltxi:fabricating/upgrades/targeting/all_1` | — | ltxi:targeting/all | 実測報告参照 |
| `ltxi:fabricating/upgrades/targeting/hostile_only_1` | — | ltxi:targeting/hostile_only | 実測報告参照 |
| `ltxi:fabricating/upgrades/targeting/neutral_enemy_1` | — | ltxi:targeting/neutral_enemy | 実測報告参照 |
| `ltxi:fabricating/upgrades/tool_netherite_level_1` | — | ltxi:tool_netherite_level | 実測報告参照 |
| `ltxi:fabricating/upgrades/ultimate_machine_systems_1` | ltxi:standard_machine_systems | ltxi:ultimate_machine_systems | 実測報告参照 |
| `ltxi:shaped_recipes/geo_synthesizer_parallel_1` | — | ltxi:geo_synthesizer_parallel | 実測報告参照 |
| `ltxi:shaped_recipes/geo_synthesizer_parallel_2` | ltxi:geo_synthesizer_parallel | ltxi:geo_synthesizer_parallel | 実測報告参照 |
| `ltxi:shaped_recipes/geo_synthesizer_parallel_3` | ltxi:geo_synthesizer_parallel | ltxi:geo_synthesizer_parallel | 実測報告参照 |
| `ltxi:shaped_recipes/gpm_parallel_1` | — | ltxi:gpm_parallel | 実測報告参照 |
| `ltxi:shaped_recipes/gpm_parallel_2` | ltxi:gpm_parallel | ltxi:gpm_parallel | 実測報告参照 |
| `ltxi:shaped_recipes/standard_machine_systems_1` | — | ltxi:standard_machine_systems | 実測報告参照 |
| `ltxi:shaped_recipes/standard_machine_systems_2` | ltxi:standard_machine_systems | ltxi:standard_machine_systems | 実測報告参照 |
| `ltxi:shaped_recipes/standard_machine_systems_3` | ltxi:standard_machine_systems | ltxi:standard_machine_systems | 実測報告参照 |
| `ltxi:shaped_recipes/standard_machine_systems_4` | ltxi:standard_machine_systems | ltxi:standard_machine_systems | 実測報告参照 |
| `ltxi:shaped_recipes/standard_machine_systems_5` | ltxi:standard_machine_systems | ltxi:standard_machine_systems | 実測報告参照 |
| `ltxi:shaped_recipes/standard_machine_systems_6` | ltxi:standard_machine_systems | ltxi:standard_machine_systems | 実測報告参照 |
| `ltxi:shaped_recipes/wayfinder` | — | ltxi:default/wayfinder | 実測報告参照 |

## 全レシピ

`out` = component 出力、`in` = components ingredient 入力、`same` = 共通の明示 item ID、rank は upgrade ID:serialized rank。risk は検証観点であり失敗判定ではありません。remainder列のunknownは静的scannerの未判定を意味し、実行時分類済みの行でも保持します。

| Recipe ID | Type | out | in | same | Upgrade input → output | Remainder candidate | Output generation | 静的再帰リスク | Expected RS risk |
|---|---|---|---|---|---|---|---|---|---|
| `ltxi:assembling/impulse_tech_part` | ltxi:assembling | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:assembling/optical_tech_part` | ltxi:assembling | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:assembling/t1_circuit` | ltxi:assembling | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:assembling/t2_circuit` | ltxi:assembling | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:assembling/t3_circuit` | ltxi:assembling | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:blasting/blast_coal_ore_pebbles` | minecraft:blasting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:blasting/blast_copper_ore_pebbles` | minecraft:blasting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:blasting/blast_diamond_ore_pebbles` | minecraft:blasting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:blasting/blast_emerald_ore_pebbles` | minecraft:blasting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:blasting/blast_gold_ore_pebbles` | minecraft:blasting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:blasting/blast_iron_ore_pebbles` | minecraft:blasting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:blasting/blast_lapis_ore_pebbles` | minecraft:blasting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:blasting/blast_netherite_ore_pebbles` | minecraft:blasting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:blasting/blast_niobium_ore_pebbles` | minecraft:blasting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:blasting/blast_quartz_ore_pebbles` | minecraft:blasting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:blasting/blast_redstone_ore_pebbles` | minecraft:blasting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:blasting/blast_titanium_ore_pebbles` | minecraft:blasting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:blasting/smelt_deepslate_titanium` | minecraft:blasting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:blasting/smelt_niobium_ore` | minecraft:blasting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:blasting/smelt_raw_niobium` | minecraft:blasting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:blasting/smelt_raw_titanium` | minecraft:blasting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:blasting/smelt_stone_titanium` | minecraft:blasting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:chemical_reacting/circuit_board` | ltxi:chemical_reacting | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:chemical_reacting/polymer_ingot` | ltxi:chemical_reacting | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:chemical_reacting/viridic_weapon_chemical` | ltxi:chemical_reacting | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:electro_centrifuging/chorus_fruit_extraction` | ltxi:electro_centrifuging | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:electro_centrifuging/electric_chartreuse_pigment` | ltxi:electro_centrifuging | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:electro_centrifuging/gloom_blue_pigment` | ltxi:electro_centrifuging | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:electro_centrifuging/gloom_shroom_extraction` | ltxi:electro_centrifuging | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:electro_centrifuging/ltx_lime_pigment` | ltxi:electro_centrifuging | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:electro_centrifuging/split_mud` | ltxi:electro_centrifuging | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:electro_centrifuging/viridic_green_pigment` | ltxi:electro_centrifuging | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:electro_centrifuging/water_electrolyzing` | ltxi:electro_centrifuging | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:energizing/energize_blue_dyes` | ltxi:energizing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:energizing/energize_light_blue_dyes` | ltxi:energizing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:energizing/glacia_glass` | ltxi:energizing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:fabricating/arc_turret` | ltxi:fabricating | — | — | — | — → — | unknown | 実行時分類参照 | 未検出 | machine-recipe |
| `ltxi:fabricating/aurora` | ltxi:fabricating | yes | — | — | — → — | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/daybreak` | ltxi:fabricating | — | — | — | — → — | unknown | 実行時分類参照 | 未検出 | machine-recipe |
| `ltxi:fabricating/digital_garden` | ltxi:fabricating | — | — | — | — → — | unknown | 実行時分類参照 | 未検出 | machine-recipe |
| `ltxi:fabricating/epsilon_axe` | ltxi:fabricating | yes | — | — | — → — | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/epsilon_brush` | ltxi:fabricating | — | — | — | — → — | unknown | 実行時分類参照 | 未検出 | machine-recipe |
| `ltxi:fabricating/epsilon_drill` | ltxi:fabricating | — | — | — | — → — | unknown | 実行時分類参照 | 未検出 | machine-recipe |
| `ltxi:fabricating/epsilon_fishing_rod` | ltxi:fabricating | — | — | — | — → — | unknown | 実行時分類参照 | 未検出 | machine-recipe |
| `ltxi:fabricating/epsilon_hoe` | ltxi:fabricating | — | — | — | — → — | unknown | 実行時分類参照 | 未検出 | machine-recipe |
| `ltxi:fabricating/epsilon_lighter` | ltxi:fabricating | — | — | — | — → — | unknown | 実行時分類参照 | 未検出 | machine-recipe |
| `ltxi:fabricating/epsilon_shears` | ltxi:fabricating | — | — | — | — → — | unknown | 実行時分類参照 | 未検出 | machine-recipe |
| `ltxi:fabricating/epsilon_shovel` | ltxi:fabricating | yes | — | — | — → — | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/epsilon_sword` | ltxi:fabricating | yes | — | — | — → — | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/hanabi` | ltxi:fabricating | — | — | — | — → — | unknown | 実行時分類参照 | 未検出 | machine-recipe |
| `ltxi:fabricating/mirage` | ltxi:fabricating | yes | — | — | — → — | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/nova` | ltxi:fabricating | yes | — | — | — → — | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/railgun_turret` | ltxi:fabricating | — | — | — | — → — | unknown | 実行時分類参照 | 未検出 | machine-recipe |
| `ltxi:fabricating/rocket_turret` | ltxi:fabricating | — | — | — | — → — | unknown | 実行時分類参照 | 未検出 | machine-recipe |
| `ltxi:fabricating/serenity` | ltxi:fabricating | yes | — | — | — → — | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/stargazer` | ltxi:fabricating | yes | — | — | — → — | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/t4_circuit` | ltxi:fabricating | — | — | — | — → — | unknown | 実行時分類参照 | 未検出 | machine-recipe |
| `ltxi:fabricating/t5_circuit` | ltxi:fabricating | — | — | — | — → — | unknown | 実行時分類参照 | 未検出 | machine-recipe |
| `ltxi:fabricating/upgrades/acid_grenade_core_1` | ltxi:fabricating | yes | — | — | — → ltxi:acid_grenade_core:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/armor_defense_1` | ltxi:fabricating | yes | — | — | — → ltxi:armor_defense:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/armor_defense_2` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:armor_defense:omitted → ltxi:armor_defense:2 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/armor_defense_3` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:armor_defense:2 → ltxi:armor_defense:3 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/armor_defense_4` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:armor_defense:3 → ltxi:armor_defense:4 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/armor_passive_shield_1` | ltxi:fabricating | yes | — | — | — → ltxi:armor_passive_shield:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/armor_passive_shield_2` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:armor_passive_shield:omitted → ltxi:armor_passive_shield:2 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/armor_passive_shield_3` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:armor_passive_shield:2 → ltxi:armor_passive_shield:3 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/armor_passive_shield_4` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:armor_passive_shield:3 → ltxi:armor_passive_shield:4 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/breathing_unit_1` | ltxi:fabricating | yes | — | — | — → ltxi:breathing_unit:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/creative_flight_1` | ltxi:fabricating | yes | — | — | — → ltxi:creative_flight:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/cryo_grenade_core_1` | ltxi:fabricating | yes | — | — | — → ltxi:cryo_grenade_core:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/default/aurora_1` | ltxi:fabricating | yes | — | — | — → ltxi:default/aurora:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/default/epsilon_melee_1` | ltxi:fabricating | yes | — | — | — → ltxi:default/epsilon_melee:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/default/epsilon_shovel_1` | ltxi:fabricating | yes | — | — | — → ltxi:default/epsilon_shovel:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/default/epsilon_wrench_1` | ltxi:fabricating | yes | — | — | — → ltxi:default/epsilon_wrench:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/default/mirage_1` | ltxi:fabricating | yes | — | — | — → ltxi:default/mirage:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/default/nova_1` | ltxi:fabricating | yes | — | — | — → ltxi:default/nova:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/default/serenity_1` | ltxi:fabricating | yes | — | — | — → ltxi:default/serenity:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/default/stargazer_1` | ltxi:fabricating | yes | — | — | — → ltxi:default/stargazer:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/default/wayfinder_1` | ltxi:fabricating | yes | — | — | — → ltxi:default/wayfinder:omitted | unknown | 実行時分類参照 | output | output-identity, machine-recipe, upgrade-toString-recursion-static |
| `ltxi:fabricating/upgrades/default/wonderland_body_1` | ltxi:fabricating | yes | — | — | — → ltxi:default/wonderland_body:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/default/wonderland_feet_1` | ltxi:fabricating | yes | — | — | — → ltxi:default/wonderland_feet:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/default/wonderland_head_1` | ltxi:fabricating | yes | — | — | — → ltxi:default/wonderland_head:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/default/wonderland_legs_1` | ltxi:fabricating | yes | — | — | — → ltxi:default/wonderland_legs:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/eca_capacity_1` | ltxi:fabricating | yes | — | — | — → ltxi:eca_capacity:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/eca_capacity_2` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:eca_capacity:omitted → ltxi:eca_capacity:2 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/eca_capacity_3` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:eca_capacity:2 → ltxi:eca_capacity:3 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/eca_capacity_4` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:eca_capacity:3 → ltxi:eca_capacity:4 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/eca_capacity_5` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:eca_capacity:4 → ltxi:eca_capacity:5 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/electric_grenade_core_1` | ltxi:fabricating | yes | — | — | — → ltxi:electric_grenade_core:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/enchantment/ammo_scavenger_1` | ltxi:fabricating | yes | — | — | — → ltxi:enchantment/ammo_scavenger:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/enchantment/ammo_scavenger_2` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:enchantment/ammo_scavenger:omitted → ltxi:enchantment/ammo_scavenger:2 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/enchantment/ammo_scavenger_3` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:enchantment/ammo_scavenger:2 → ltxi:enchantment/ammo_scavenger:3 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/enchantment/ammo_scavenger_4` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:enchantment/ammo_scavenger:3 → ltxi:enchantment/ammo_scavenger:4 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/enchantment/ammo_scavenger_5` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:enchantment/ammo_scavenger:4 → ltxi:enchantment/ammo_scavenger:5 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/enchantment/efficiency_1` | ltxi:fabricating | yes | — | — | — → ltxi:enchantment/efficiency:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/enchantment/efficiency_2` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:enchantment/efficiency:omitted → ltxi:enchantment/efficiency:2 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/enchantment/efficiency_3` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:enchantment/efficiency:2 → ltxi:enchantment/efficiency:3 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/enchantment/efficiency_4` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:enchantment/efficiency:3 → ltxi:enchantment/efficiency:4 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/enchantment/efficiency_5` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:enchantment/efficiency:4 → ltxi:enchantment/efficiency:5 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/enchantment/fortune_1` | ltxi:fabricating | yes | — | — | — → ltxi:enchantment/fortune:omitted | unknown | 実行時分類参照 | output | output-identity, machine-recipe, upgrade-toString-recursion-static |
| `ltxi:fabricating/upgrades/enchantment/fortune_2` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:enchantment/fortune:omitted → ltxi:enchantment/fortune:2 | unknown | 実行時分類参照 | input, output | output-identity, ingredient-components, shared-item-id, machine-recipe, upgrade-toString-recursion-static |
| `ltxi:fabricating/upgrades/enchantment/fortune_3` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:enchantment/fortune:2 → ltxi:enchantment/fortune:3 | unknown | 実行時分類参照 | input, output | output-identity, ingredient-components, shared-item-id, machine-recipe, upgrade-toString-recursion-static |
| `ltxi:fabricating/upgrades/enchantment/fortune_4` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:enchantment/fortune:3 → ltxi:enchantment/fortune:4 | unknown | 実行時分類参照 | input, output | output-identity, ingredient-components, shared-item-id, machine-recipe, upgrade-toString-recursion-static |
| `ltxi:fabricating/upgrades/enchantment/fortune_5` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:enchantment/fortune:4 → ltxi:enchantment/fortune:5 | unknown | 実行時分類参照 | input, output | output-identity, ingredient-components, shared-item-id, machine-recipe, upgrade-toString-recursion-static |
| `ltxi:fabricating/upgrades/enchantment/looting_1` | ltxi:fabricating | yes | — | — | — → ltxi:enchantment/looting:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/enchantment/looting_2` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:enchantment/looting:omitted → ltxi:enchantment/looting:2 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/enchantment/looting_3` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:enchantment/looting:2 → ltxi:enchantment/looting:3 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/enchantment/looting_4` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:enchantment/looting:3 → ltxi:enchantment/looting:4 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/enchantment/looting_5` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:enchantment/looting:4 → ltxi:enchantment/looting:5 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/enchantment/razor_1` | ltxi:fabricating | yes | — | — | — → ltxi:enchantment/razor:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/enchantment/razor_2` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:enchantment/razor:omitted → ltxi:enchantment/razor:2 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/enchantment/razor_3` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:enchantment/razor:2 → ltxi:enchantment/razor:3 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/enchantment/razor_4` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:enchantment/razor:3 → ltxi:enchantment/razor:4 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/enchantment/razor_5` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:enchantment/razor:4 → ltxi:enchantment/razor:5 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/enchantment/silk_touch_1` | ltxi:fabricating | yes | — | — | — → ltxi:enchantment/silk_touch:omitted | unknown | 実行時分類参照 | output | output-identity, machine-recipe, upgrade-toString-recursion-static |
| `ltxi:fabricating/upgrades/epsilon_fishing_lure_1` | ltxi:fabricating | yes | — | — | — → ltxi:epsilon_fishing_lure:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/epsilon_fishing_lure_2` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:epsilon_fishing_lure:omitted → ltxi:epsilon_fishing_lure:2 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/epsilon_fishing_lure_3` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:epsilon_fishing_lure:2 → ltxi:epsilon_fishing_lure:3 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/epsilon_fishing_lure_4` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:epsilon_fishing_lure:3 → ltxi:epsilon_fishing_lure:4 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/epsilon_fishing_lure_5` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:epsilon_fishing_lure:4 → ltxi:epsilon_fishing_lure:5 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/epsilon_omni_drill_1` | ltxi:fabricating | yes | — | — | — → ltxi:epsilon_omni_drill:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/equipment_block_drops_capture_1` | ltxi:fabricating | yes | — | — | — → ltxi:equipment_block_drops_capture:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/equipment_energy_upgrade_1` | ltxi:fabricating | yes | — | — | — → ltxi:equipment_energy_upgrade:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/equipment_energy_upgrade_2` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:equipment_energy_upgrade:omitted → ltxi:equipment_energy_upgrade:2 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/equipment_energy_upgrade_3` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:equipment_energy_upgrade:2 → ltxi:equipment_energy_upgrade:3 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/equipment_energy_upgrade_4` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:equipment_energy_upgrade:3 → ltxi:equipment_energy_upgrade:4 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/fabricator_upgrade_1` | ltxi:fabricating | yes | — | — | — → ltxi:fabricator_upgrade:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/fabricator_upgrade_2` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:fabricator_upgrade:omitted → ltxi:fabricator_upgrade:2 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/fabricator_upgrade_3` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:fabricator_upgrade:2 → ltxi:fabricator_upgrade:3 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/fabricator_upgrade_4` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:fabricator_upgrade:3 → ltxi:fabricator_upgrade:4 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/flame_grenade_core_1` | ltxi:fabricating | yes | — | — | — → ltxi:flame_grenade_core:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/gloom_gas_grenade_core_1` | ltxi:fabricating | yes | — | — | — → ltxi:gloom_gas_grenade_core:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/gpm_parallel_3` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:gpm_parallel:2 → ltxi:gpm_parallel:3 | unknown | 実行時分類参照 | input, output | output-identity, ingredient-components, shared-item-id, machine-recipe, upgrade-toString-recursion-static |
| `ltxi:fabricating/upgrades/gpm_parallel_4` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:gpm_parallel:3 → ltxi:gpm_parallel:4 | unknown | 実行時分類参照 | input, output | output-identity, ingredient-components, shared-item-id, machine-recipe, upgrade-toString-recursion-static |
| `ltxi:fabricating/upgrades/hanabi_speed_boost_1` | ltxi:fabricating | yes | — | — | — → ltxi:hanabi_speed_boost:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/hanabi_speed_boost_2` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:hanabi_speed_boost:omitted → ltxi:hanabi_speed_boost:2 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/head_experience_capture_1` | ltxi:fabricating | yes | — | — | — → ltxi:head_experience_capture:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/mob_drops_capture_1` | ltxi:fabricating | yes | — | — | — → ltxi:mob_drops_capture:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/night_vision_1` | ltxi:fabricating | yes | — | — | — → ltxi:night_vision:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/no_anger_attacks_1` | ltxi:fabricating | yes | yes | — | — → ltxi:no_anger_attacks:omitted | minecraft:potion | 実行時分類参照 | 未検出 | output-identity, ingredient-components, machine-recipe |
| `ltxi:fabricating/upgrades/saturation_1` | ltxi:fabricating | yes | — | — | — → ltxi:saturation:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/targeting/all_1` | ltxi:fabricating | yes | — | — | — → ltxi:targeting/all:omitted | unknown | 実行時分類参照 | output | output-identity, machine-recipe, upgrade-toString-recursion-static |
| `ltxi:fabricating/upgrades/targeting/hostile_only_1` | ltxi:fabricating | yes | — | — | — → ltxi:targeting/hostile_only:omitted | unknown | 実行時分類参照 | output | output-identity, machine-recipe, upgrade-toString-recursion-static |
| `ltxi:fabricating/upgrades/targeting/neutral_enemy_1` | ltxi:fabricating | yes | — | — | — → ltxi:targeting/neutral_enemy:omitted | unknown | 実行時分類参照 | output | output-identity, machine-recipe, upgrade-toString-recursion-static |
| `ltxi:fabricating/upgrades/tool_netherite_level_1` | ltxi:fabricating | yes | — | — | — → ltxi:tool_netherite_level:omitted | unknown | 実行時分類参照 | output | output-identity, machine-recipe, upgrade-toString-recursion-static |
| `ltxi:fabricating/upgrades/tool_vibration_cancel_1` | ltxi:fabricating | yes | — | — | — → ltxi:tool_vibration_cancel:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/tree_vein_mine_1` | ltxi:fabricating | yes | — | — | — → ltxi:tree_vein_mine:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/turret_enchantment/looting_1` | ltxi:fabricating | yes | — | — | — → ltxi:turret_enchantment/looting:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/upgrades/turret_enchantment/looting_2` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:turret_enchantment/looting:omitted → ltxi:turret_enchantment/looting:2 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/turret_enchantment/looting_3` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:turret_enchantment/looting:2 → ltxi:turret_enchantment/looting:3 | unknown | 実行時分類参照 | 未検出 | output-identity, ingredient-components, shared-item-id, machine-recipe |
| `ltxi:fabricating/upgrades/ultimate_machine_systems_1` | ltxi:fabricating | yes | yes | ltxi:upgrade_module | ltxi:standard_machine_systems:6 → ltxi:ultimate_machine_systems:omitted | unknown | 実行時分類参照 | input, output | output-identity, ingredient-components, shared-item-id, machine-recipe, upgrade-toString-recursion-static |
| `ltxi:fabricating/upgrades/weapon_vibration_cancel_1` | ltxi:fabricating | yes | — | — | — → ltxi:weapon_vibration_cancel:omitted | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/wonderland_body` | ltxi:fabricating | yes | — | — | — → — | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/wonderland_feet` | ltxi:fabricating | yes | — | — | — → — | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/wonderland_head` | ltxi:fabricating | yes | — | — | — → — | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:fabricating/wonderland_legs` | ltxi:fabricating | yes | — | — | — → — | unknown | 実行時分類参照 | 未検出 | output-identity, machine-recipe |
| `ltxi:garden_simulating/acacia_leaves` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/acacia_log` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/acacia_sapling` | ltxi:garden_simulating | — | — | minecraft:acacia_sapling | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/allium` | ltxi:garden_simulating | — | — | minecraft:allium | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/apple` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/azalea` | ltxi:garden_simulating | — | — | minecraft:azalea | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/azalea_leaves` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/azure_bluet` | ltxi:garden_simulating | — | — | minecraft:azure_bluet | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/bamboo` | ltxi:garden_simulating | — | — | minecraft:bamboo | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/beetroot` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/birch_leaves` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/birch_log` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/birch_sapling` | ltxi:garden_simulating | — | — | minecraft:birch_sapling | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/blue_orchid` | ltxi:garden_simulating | — | — | minecraft:blue_orchid | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/brown_mushroom` | ltxi:garden_simulating | — | — | minecraft:brown_mushroom | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/cactus` | ltxi:garden_simulating | — | — | minecraft:cactus | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/carrot` | ltxi:garden_simulating | — | — | minecraft:carrot | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/cherry_leaves` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/cherry_log` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/cherry_sapling` | ltxi:garden_simulating | — | — | minecraft:cherry_sapling | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/chorus_fruit` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/cocoa_beans` | ltxi:garden_simulating | — | — | minecraft:cocoa_beans | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/cornflower` | ltxi:garden_simulating | — | — | minecraft:cornflower | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/crimson_fungus` | ltxi:garden_simulating | — | — | minecraft:crimson_fungus | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/crimson_stem` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/dandelion` | ltxi:garden_simulating | — | — | minecraft:dandelion | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/dark_oak_leaves` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/dark_oak_log` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/dark_oak_sapling` | ltxi:garden_simulating | — | — | minecraft:dark_oak_sapling | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/flowering_azalea` | ltxi:garden_simulating | — | — | minecraft:flowering_azalea | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/flowering_azalea_leaves` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/gloom_shroom` | ltxi:garden_simulating | — | — | ltxi:gloom_shroom | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/glow_berries` | ltxi:garden_simulating | — | — | minecraft:glow_berries | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/jungle_leaves` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/jungle_log` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/jungle_sapling` | ltxi:garden_simulating | — | — | minecraft:jungle_sapling | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/kelp` | ltxi:garden_simulating | — | — | minecraft:kelp | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/lilac` | ltxi:garden_simulating | — | — | minecraft:lilac | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/lily_of_the_valley` | ltxi:garden_simulating | — | — | minecraft:lily_of_the_valley | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/mangrove_leaves` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/mangrove_log` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/mangrove_propagule` | ltxi:garden_simulating | — | — | minecraft:mangrove_propagule | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/melon` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/nether_wart` | ltxi:garden_simulating | — | — | minecraft:nether_wart | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/nether_wart_block` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/oak_leaves` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/oak_log` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/oak_sapling` | ltxi:garden_simulating | — | — | minecraft:oak_sapling | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/orange_tulip` | ltxi:garden_simulating | — | — | minecraft:orange_tulip | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/oxeye_daisy` | ltxi:garden_simulating | — | — | minecraft:oxeye_daisy | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/peony` | ltxi:garden_simulating | — | — | minecraft:peony | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/pink_tulip` | ltxi:garden_simulating | — | — | minecraft:pink_tulip | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/pitcher_plant` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/poppy` | ltxi:garden_simulating | — | — | minecraft:poppy | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/potato` | ltxi:garden_simulating | — | — | minecraft:potato | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/pumpkin` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/red_mushroom` | ltxi:garden_simulating | — | — | minecraft:red_mushroom | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/red_tulip` | ltxi:garden_simulating | — | — | minecraft:red_tulip | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/rose_bush` | ltxi:garden_simulating | — | — | minecraft:rose_bush | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/sea_pickle` | ltxi:garden_simulating | — | — | minecraft:sea_pickle | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/spark_fruit` | ltxi:garden_simulating | — | — | ltxi:spark_fruit | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/spruce_leaves` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/spruce_log` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/spruce_sapling` | ltxi:garden_simulating | — | — | minecraft:spruce_sapling | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/sugar_cane` | ltxi:garden_simulating | — | — | minecraft:sugar_cane | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/sunflower` | ltxi:garden_simulating | — | — | minecraft:sunflower | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/sweet_berries` | ltxi:garden_simulating | — | — | minecraft:sweet_berries | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/torchflower` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/vitriol_berries` | ltxi:garden_simulating | — | — | ltxi:vitriol_berries | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/warped_fungus` | ltxi:garden_simulating | — | — | minecraft:warped_fungus | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/warped_stem` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/warped_wart_block` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/wheat` | ltxi:garden_simulating | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:garden_simulating/white_tulip` | ltxi:garden_simulating | — | — | minecraft:white_tulip | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:garden_simulating/wither_rose` | ltxi:garden_simulating | — | — | minecraft:wither_rose | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:geo_synthesis/andesite` | ltxi:geo_synthesis | — | — | minecraft:andesite | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:geo_synthesis/basalt` | ltxi:geo_synthesis | — | — | minecraft:basalt | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:geo_synthesis/blackstone` | ltxi:geo_synthesis | — | — | minecraft:blackstone | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:geo_synthesis/cobbled_deepslate` | ltxi:geo_synthesis | — | — | minecraft:cobbled_deepslate | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:geo_synthesis/cobblestone` | ltxi:geo_synthesis | — | — | minecraft:cobblestone | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:geo_synthesis/deepslate` | ltxi:geo_synthesis | — | — | minecraft:deepslate | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:geo_synthesis/diorite` | ltxi:geo_synthesis | — | — | minecraft:diorite | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:geo_synthesis/dripstone_block` | ltxi:geo_synthesis | — | — | minecraft:dripstone_block | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:geo_synthesis/granite` | ltxi:geo_synthesis | — | — | minecraft:granite | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:geo_synthesis/obsidian` | ltxi:geo_synthesis | — | — | minecraft:obsidian | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:geo_synthesis/stone` | ltxi:geo_synthesis | — | — | minecraft:stone | — → — | unknown | 固定item/component、個数可変可 | 未検出 | shared-item-id, machine-recipe |
| `ltxi:grinding/acidic_biomass` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/carbon_dust` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/cobblestone` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/electric_chemical` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/extract_green_group_dyes` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/gravel` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_bamboo` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_coal_ores` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_copper_ores` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_debris` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_deepslate` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_diamond_ores` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_emerald_ores` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_gold_ores` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_iron_ores` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_lapis_ores` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_lead_ores` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_nickel_ores` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_niobium_clusters` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_niobium_ores` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_osmium_ores` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_quartz_ores` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_raw_copper_materials` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_raw_gold_materials` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_raw_iron_materials` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_raw_lead_materials` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_raw_nickel_materials` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_raw_niobium_materials` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_raw_osmium_materials` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_raw_silver_materials` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_raw_tin_materials` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_raw_titanium_materials` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_raw_uranium_materials` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_redstone_ores` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_silver_ores` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_sugar_cane` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_tin_ores` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_titanium_clusters` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_titanium_ores` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/grind_uranium_ores` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/lime_dye` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/sand` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:grinding/shrooms_to_dye` | ltxi:grinding | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/black_neon_light` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/blue_neon_light` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/brown_neon_light` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/cyan_neon_light` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/echo_shard` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/electric_chartreuse_neon_light` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/energy_blue_neon_light` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/gloom_blue_neon_light` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/gray_neon_light` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/green_neon_light` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/light_blue_neon_light` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/light_gray_neon_light` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/lime_neon_light` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/ltx_lime_neon_light` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/magenta_neon_light` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/orange_neon_light` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/pebble_netherite` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/pink_neon_light` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/purple_neon_light` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/red_neon_light` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/scrap_netherite` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/sculk` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/slatesteel_ingot` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/titanium_glass` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/viridic_green_neon_light` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/white_neon_light` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:material_fusing/yellow_neon_light` | ltxi:material_fusing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:mixing/monomer_chemical` | ltxi:mixing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:mixing/mud` | ltxi:mixing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:mixing/viridic_acid` | ltxi:mixing | — | — | — | — → — | unknown | 固定item/component、個数可変可 | 未検出 | machine-recipe |
| `ltxi:shaped_recipes/assembler` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/auto_fabricator` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/black_neon_light` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/blue_neon_light` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/brown_neon_light` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/chem_lab` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/cyan_neon_light` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/digital_blast_furnace` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/digital_furnace` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/digital_smoker` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/electric_chartreuse_neon_light` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/electrocentrifuge` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/empty_fabrication_blueprint` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/empty_upgrade_module` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/energy_blue_neon_light` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/energy_cell_array` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/energy_io_config_card` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/epsilon_wrench` | minecraft:crafting_shaped | yes | — | — | — → — | unknown | fixed JSON result | 未検出 | output-identity |
| `ltxi:shaped_recipes/fabricator` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/fluids_io_config_card` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/geo_synthesizer` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/geo_synthesizer_parallel_1` | minecraft:crafting_shaped | yes | — | — | — → ltxi:geo_synthesizer_parallel:omitted | minecraft:lava_bucket, minecraft:water_bucket | fixed JSON result | output | output-identity, upgrade-toString-recursion-static |
| `ltxi:shaped_recipes/geo_synthesizer_parallel_2` | minecraft:crafting_shaped | yes | yes | ltxi:upgrade_module | ltxi:geo_synthesizer_parallel:omitted → ltxi:geo_synthesizer_parallel:2 | unknown | fixed JSON result | input, output | output-identity, ingredient-components, shared-item-id, upgrade-toString-recursion-static |
| `ltxi:shaped_recipes/geo_synthesizer_parallel_3` | minecraft:crafting_shaped | yes | yes | ltxi:upgrade_module | ltxi:geo_synthesizer_parallel:2 → ltxi:geo_synthesizer_parallel:3 | unknown | fixed JSON result | input, output | output-identity, ingredient-components, shared-item-id, upgrade-toString-recursion-static |
| `ltxi:shaped_recipes/gloom_blue_neon_light` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/gpm_parallel_1` | minecraft:crafting_shaped | yes | — | — | — → ltxi:gpm_parallel:omitted | unknown | fixed JSON result | output | output-identity, upgrade-toString-recursion-static |
| `ltxi:shaped_recipes/gpm_parallel_2` | minecraft:crafting_shaped | yes | yes | ltxi:upgrade_module | ltxi:gpm_parallel:omitted → ltxi:gpm_parallel:2 | unknown | fixed JSON result | input, output | output-identity, ingredient-components, shared-item-id, upgrade-toString-recursion-static |
| `ltxi:shaped_recipes/gray_neon_light` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/green_neon_light` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/grinder` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/items_io_config_card` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/light_blue_neon_light` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/light_gray_neon_light` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/lime_neon_light` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/ltx_lime_neon_light` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/magenta_neon_light` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/material_fusing_chamber` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/mixer` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/niobium_ingots_to_block` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/niobium_nuggets_to_ingot` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/optical_tech_part` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/orange_neon_light` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/pack_9_raw_niobium` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/pack_9_raw_titanium` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/pink_neon_light` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/purple_neon_light` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/red_neon_light` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/slatesteel_gear` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/slatesteel_ingots_to_block` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/slatesteel_nuggets_to_ingot` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/slatesteel_panel` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/smooth_slatesteel_panel` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/smooth_titanium_panel` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/standard_machine_systems_1` | minecraft:crafting_shaped | yes | — | — | — → ltxi:standard_machine_systems:omitted | unknown | fixed JSON result | output | output-identity, upgrade-toString-recursion-static |
| `ltxi:shaped_recipes/standard_machine_systems_2` | minecraft:crafting_shaped | yes | yes | ltxi:upgrade_module | ltxi:standard_machine_systems:omitted → ltxi:standard_machine_systems:2 | unknown | fixed JSON result | input, output | output-identity, ingredient-components, shared-item-id, upgrade-toString-recursion-static |
| `ltxi:shaped_recipes/standard_machine_systems_3` | minecraft:crafting_shaped | yes | yes | ltxi:upgrade_module | ltxi:standard_machine_systems:2 → ltxi:standard_machine_systems:3 | unknown | fixed JSON result | input, output | output-identity, ingredient-components, shared-item-id, upgrade-toString-recursion-static |
| `ltxi:shaped_recipes/standard_machine_systems_4` | minecraft:crafting_shaped | yes | yes | ltxi:upgrade_module | ltxi:standard_machine_systems:3 → ltxi:standard_machine_systems:4 | unknown | fixed JSON result | input, output | output-identity, ingredient-components, shared-item-id, upgrade-toString-recursion-static |
| `ltxi:shaped_recipes/standard_machine_systems_5` | minecraft:crafting_shaped | yes | yes | ltxi:upgrade_module | ltxi:standard_machine_systems:4 → ltxi:standard_machine_systems:5 | unknown | fixed JSON result | input, output | output-identity, ingredient-components, shared-item-id, upgrade-toString-recursion-static |
| `ltxi:shaped_recipes/standard_machine_systems_6` | minecraft:crafting_shaped | yes | yes | ltxi:upgrade_module | ltxi:standard_machine_systems:5 → ltxi:standard_machine_systems:6 | unknown | fixed JSON result | input, output | output-identity, ingredient-components, shared-item-id, upgrade-toString-recursion-static |
| `ltxi:shaped_recipes/t1_circuit` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/t2_circuit` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/tiled_slatesteel_panel` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/tiled_titanium_panel` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/titanium_gear` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/titanium_ingots_to_block` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/titanium_nuggets_to_ingot` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/titanium_panel` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/upgrade_station` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/viridic_green_neon_light` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/voltaic_injector` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/wayfinder` | minecraft:crafting_shaped | yes | — | — | — → — | unknown | fixed JSON result | output | output-identity, upgrade-toString-recursion-static |
| `ltxi:shaped_recipes/white_neon_light` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shaped_recipes/yellow_neon_light` | minecraft:crafting_shaped | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shapeless_recipes/guide_tablet` | minecraft:crafting_shapeless | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shapeless_recipes/niobium_block_to_ingots` | minecraft:crafting_shapeless | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shapeless_recipes/niobium_ingot_to_nuggets` | minecraft:crafting_shapeless | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shapeless_recipes/slatesteel_block_to_ingots` | minecraft:crafting_shapeless | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shapeless_recipes/slatesteel_ingot_to_nuggets` | minecraft:crafting_shapeless | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shapeless_recipes/titanium_block_to_ingots` | minecraft:crafting_shapeless | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shapeless_recipes/titanium_ingot_to_nuggets` | minecraft:crafting_shapeless | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shapeless_recipes/unpack_9_raw_niobium` | minecraft:crafting_shapeless | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:shapeless_recipes/unpack_9_raw_titanium` | minecraft:crafting_shapeless | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:smelting/smelt_coal_ore_pebbles` | minecraft:smelting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:smelting/smelt_copper_ore_pebbles` | minecraft:smelting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:smelting/smelt_deepslate_titanium` | minecraft:smelting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:smelting/smelt_diamond_ore_pebbles` | minecraft:smelting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:smelting/smelt_emerald_ore_pebbles` | minecraft:smelting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:smelting/smelt_gold_ore_pebbles` | minecraft:smelting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:smelting/smelt_iron_ore_pebbles` | minecraft:smelting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:smelting/smelt_lapis_ore_pebbles` | minecraft:smelting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:smelting/smelt_netherite_ore_pebbles` | minecraft:smelting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:smelting/smelt_niobium_ore` | minecraft:smelting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:smelting/smelt_niobium_ore_pebbles` | minecraft:smelting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:smelting/smelt_quartz_ore_pebbles` | minecraft:smelting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:smelting/smelt_raw_niobium` | minecraft:smelting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:smelting/smelt_raw_titanium` | minecraft:smelting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:smelting/smelt_redstone_ore_pebbles` | minecraft:smelting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:smelting/smelt_stone_titanium` | minecraft:smelting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
| `ltxi:smelting/smelt_titanium_ore_pebbles` | minecraft:smelting | — | — | — | — → — | unknown | fixed JSON result | 未検出 | baseline-unverified |
<!-- END GENERATED RECIPE INVENTORY -->

## 実測代表表

診断サーバー3882 assertions時点。系列比較のproviderはテスト実装で、startTaskまで実RS。別途、実ブロック試験も下記のとおり実施した。`実行成功` と `開始成功` を区別する。

| Recipe | Type | Custom output component | Custom input component | RS pattern creation | RS planning | RS execution | Result |
|---|---|---|---|---|---|---|---|
| sticks / assembler | crafting | — | — | codec往復成功 | exact/fuzzy成功 | Task COMPLETED | 対照成功 |
| GPM1 / Standard1 | shaped | upgrade | — | codec検証、GPM1は実Gridも検証 | exact/fuzzy成功 | startTask再帰、dispatch前停止 | component文字列化の相互運用不具合 |
| GPM2 / Standard2 exact | shaped | upgrade | upgrade | codec往復成功 | 成功 | startTask再帰 | 同一IDでもrankは分離 |
| GPM2 / Standard2 fuzzy | shaped | upgrade | upgrade | codec往復成功 | 候補component欠落で失敗 | 未開始 | 別のingredient問題 |
| Ultimate1 / Fortune1 / targeting-all1 | Fabricator → Processing | upgrade | recipeごと | Processing保存・解決成功 | 成功 | startTask再帰、dispatch前停止 | Processing化でも回避せず |
| Ammo Scavenger1 / Looting1 / ECA Capacity1 / Fabricator Upgrade1 | Fabricator → Processing | upgrade | recipeごと | Processing保存・解決成功 | 成功 | providerへの開始成功、実機加工未測定 | upgrade module全般の故障ではない |
| Geo Synthesizer Parallel1 | shaped | upgrade | — | 保存・解決成功 | exact/fuzzy成功 | startTask再帰 | 直接Task実行では空バケツ2個返却 |
| diagnostic equivalent_gpm | 登録custom CraftingRecipe | upgrade | — | 実recipe match/assemble・resolve成功 | 成功 | 同じstartTask再帰 | LTXI recipe固有ではない |

GPM1は手動matrix設定とJEIが利用するサーバー転送APIで、実PatternGridが同一CraftingPatternStateを生成し双方停止した。実GUIクリック・パケット往復は未測定。詳細と10の質問への回答は [調査報告](investigation-rs-ltxi-autocrafting.md) を参照。

Customの動的挙動は、Fabricatorの装備出力に `onUpgradeRefresh` によるcomponent再計算があることを静的に確認した。Upgrade Moduleはこの分岐外。全行のJSON分類が装備の実出力状態を完全に表すわけではない。

## 全26候補の開始試験

診断サーバー3882 assertions時点。各行で実recipeの結果を実PatternGridに設定し、blank消費・保存型・保存input/output一致を確認して、入力・出力resourceとpattern codecをdumpした。FabricatorはProcessingとしての開始試験であり、実機加工は対象外。

| Recipe | Type | Output component | Input component | Pattern | Planning | Execution / Result |
|---|---|---|---|---|---|---|
| `ltxi:fabricating/upgrades/default/wayfinder_1` | ltxi:fabricating | yes | — | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:fabricating/upgrades/enchantment/fortune_1` | ltxi:fabricating | yes | — | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:fabricating/upgrades/enchantment/fortune_2` | ltxi:fabricating | yes | yes | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:fabricating/upgrades/enchantment/fortune_3` | ltxi:fabricating | yes | yes | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:fabricating/upgrades/enchantment/fortune_4` | ltxi:fabricating | yes | yes | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:fabricating/upgrades/enchantment/fortune_5` | ltxi:fabricating | yes | yes | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:fabricating/upgrades/enchantment/silk_touch_1` | ltxi:fabricating | yes | — | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:fabricating/upgrades/gpm_parallel_3` | ltxi:fabricating | yes | yes | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:fabricating/upgrades/gpm_parallel_4` | ltxi:fabricating | yes | yes | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:fabricating/upgrades/targeting/all_1` | ltxi:fabricating | yes | — | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:fabricating/upgrades/targeting/hostile_only_1` | ltxi:fabricating | yes | — | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:fabricating/upgrades/targeting/neutral_enemy_1` | ltxi:fabricating | yes | — | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:fabricating/upgrades/tool_netherite_level_1` | ltxi:fabricating | yes | — | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:fabricating/upgrades/ultimate_machine_systems_1` | ltxi:fabricating | yes | yes | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:shaped_recipes/geo_synthesizer_parallel_1` | minecraft:crafting_shaped | yes | — | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:shaped_recipes/geo_synthesizer_parallel_2` | minecraft:crafting_shaped | yes | yes | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:shaped_recipes/geo_synthesizer_parallel_3` | minecraft:crafting_shaped | yes | yes | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:shaped_recipes/gpm_parallel_1` | minecraft:crafting_shaped | yes | — | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:shaped_recipes/gpm_parallel_2` | minecraft:crafting_shaped | yes | yes | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:shaped_recipes/standard_machine_systems_1` | minecraft:crafting_shaped | yes | — | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:shaped_recipes/standard_machine_systems_2` | minecraft:crafting_shaped | yes | yes | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:shaped_recipes/standard_machine_systems_3` | minecraft:crafting_shaped | yes | yes | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:shaped_recipes/standard_machine_systems_4` | minecraft:crafting_shaped | yes | yes | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:shaped_recipes/standard_machine_systems_5` | minecraft:crafting_shaped | yes | yes | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:shaped_recipes/standard_machine_systems_6` | minecraft:crafting_shaped | yes | yes | 保存・解決成功 | 成功 | StackOverflow、provider追加前停止 |
| `ltxi:shaped_recipes/wayfinder` | minecraft:crafting_shaped | yes | — | 保存・解決成功 | 成功 | providerへの開始成功。静的再帰候補の偽陽性 |

`run-diagnostics/diagnostic-report.txt` の `SWEEP_PATTERN`、`SWEEP_INPUT_RESOURCE`、`SWEEP_OUTPUT_RESOURCE`、`SWEEP_VERIFIED` に各行の証拠を出力する。

## 実ブロック構成での結果

| 構成・試行 | 結果 |
|---|---|
| Creative Controller + 1k Storage + Autocrafter、棒 | 実network接続・給電後、自然tickで棒4個、task完了 |
| 同構成、GPM1 Crafting | 実startTaskでStackOverflow、task追加なし、出力0 |
| north前面にChest、GPM1 Processing | EXTERNAL root選択・sink接続成功、ただし開始例外で投入0・素材未消費 |
| 実networkから素材抽出、診断側で実recipe実行、完成品返却 | 物理1k Storage Blockにcomponent付きGPM1個 |

全候補のPatternGrid保存試験はserver levelを設定したBlockEntityオブジェクトで実保存処理を呼ぶ。上記の物理ブロック試験とは区別し、GUI操作の証拠として扱わない。外部制作は診断コードでのrecipe実行であり、外部機械やImporterの自動運転の証拠ではない。


<!-- BEGIN RUNTIME RECIPE CLASSIFICATION -->
## 実行時 remainder / Fabricator 出力分類

入力証拠: `recipe-classification.json` / SHA-256: `0d255a5181e73e7bd4e7b00f5dd2046d488267a85c304b37529d62d290ec247a`。通常craftingとFabricatorの全 202 recipe IDを同梱inventoryと照合しています。

再生成時は `--runtime-classification run-diagnostics/recipe-classification.json` を通常の `--markdown` コマンドに追加します。このオプションを省略した静的再生成は実行時セクションを保持します。

以下は実行時JSONの観測値です。no_remainder_observedは検査した入力で返却が観測されないという意味で、全component状態・全タグ組合せの不存在証明ではありません。upgrade_refreshは出力Itemが再計算分岐に入ること、components_changedは検査したbefore/afterの差です。機械の実運転完了とは区別します。

測定範囲: Packaged recipe components plus registered Ingredient.items default stacks; every admitted alternative passes Ingredient.test. Each alternative is exercised in its slot against the actual recipe. Arbitrary added components and Cartesian cross-slot combinations are not enumerated; observed absence is limited to these representations.

集計（実行時JSON記載）: `{"crafting_loaded": 81, "crafting_total": 82, "crafting_unloaded": 1, "equipment_refresh_recipes": 20, "fabricating_loaded": 120, "fabricating_total": 120, "remainder_positive_recipes": 1}`

### 通常crafting remainder

| Recipe ID | Loaded | Status | Candidate stacks | Checked grids | Returned stacks | Limitations |
|---|---|---|---|---|---|---|
| ltxi:shaped_recipes/assembler | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/auto_fabricator | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/black_neon_light | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/blue_neon_light | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/brown_neon_light | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/chem_lab | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/cyan_neon_light | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/digital_blast_furnace | true | no_remainder_observed | 41 | 41 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/digital_furnace | true | no_remainder_observed | 41 | 41 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/digital_smoker | true | no_remainder_observed | 41 | 41 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/electric_chartreuse_neon_light | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/electrocentrifuge | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/empty_fabrication_blueprint | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/empty_upgrade_module | true | no_remainder_observed | 89 | 89 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/energy_blue_neon_light | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/energy_cell_array | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/energy_io_config_card | true | no_remainder_observed | 5 | 5 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/epsilon_wrench | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/fabricator | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/fluids_io_config_card | true | no_remainder_observed | 5 | 5 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/geo_synthesizer | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/geo_synthesizer_parallel_1 | true | observed_present | 9 | 9 | [{"count": 1, "id": "minecraft:bucket"}] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/geo_synthesizer_parallel_2 | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/geo_synthesizer_parallel_3 | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/gloom_blue_neon_light | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/gpm_parallel_1 | true | no_remainder_observed | 5 | 5 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/gpm_parallel_2 | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/gray_neon_light | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/green_neon_light | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/grinder | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/items_io_config_card | true | no_remainder_observed | 5 | 5 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/light_blue_neon_light | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/light_gray_neon_light | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/lime_neon_light | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/ltx_lime_neon_light | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/magenta_neon_light | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/material_fusing_chamber | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/mixer | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/niobium_ingots_to_block | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/niobium_nuggets_to_ingot | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/optical_tech_part | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/orange_neon_light | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/pack_9_raw_niobium | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/pack_9_raw_titanium | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/pink_neon_light | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/purple_neon_light | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/red_neon_light | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/slatesteel_gear | true | no_remainder_observed | 8 | 8 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/slatesteel_ingots_to_block | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/slatesteel_nuggets_to_ingot | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/slatesteel_panel | true | no_remainder_observed | 8 | 8 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/smooth_slatesteel_panel | true | no_remainder_observed | 8 | 8 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/smooth_titanium_panel | true | no_remainder_observed | 8 | 8 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/standard_machine_systems_1 | true | no_remainder_observed | 5 | 5 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/standard_machine_systems_2 | true | no_remainder_observed | 5 | 5 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/standard_machine_systems_3 | true | no_remainder_observed | 5 | 5 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/standard_machine_systems_4 | true | no_remainder_observed | 5 | 5 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/standard_machine_systems_5 | true | no_remainder_observed | 5 | 5 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/standard_machine_systems_6 | true | no_remainder_observed | 5 | 5 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/t1_circuit | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/t2_circuit | true | no_remainder_observed | 7 | 7 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/tiled_slatesteel_panel | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/tiled_titanium_panel | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/titanium_gear | true | no_remainder_observed | 8 | 8 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/titanium_ingots_to_block | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/titanium_nuggets_to_ingot | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/titanium_panel | true | no_remainder_observed | 8 | 8 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/upgrade_station | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/viridic_green_neon_light | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/voltaic_injector | true | no_remainder_observed | 9 | 9 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/wayfinder | true | no_remainder_observed | 8 | 8 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/white_neon_light | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shaped_recipes/yellow_neon_light | true | no_remainder_observed | 4 | 4 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shapeless_recipes/guide_tablet | false | unloaded_conditional | — | — | [] | not supplied |
| ltxi:shapeless_recipes/niobium_block_to_ingots | true | no_remainder_observed | 1 | 1 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shapeless_recipes/niobium_ingot_to_nuggets | true | no_remainder_observed | 1 | 1 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shapeless_recipes/slatesteel_block_to_ingots | true | no_remainder_observed | 1 | 1 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shapeless_recipes/slatesteel_ingot_to_nuggets | true | no_remainder_observed | 1 | 1 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shapeless_recipes/titanium_block_to_ingots | true | no_remainder_observed | 1 | 1 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shapeless_recipes/titanium_ingot_to_nuggets | true | no_remainder_observed | 1 | 1 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shapeless_recipes/unpack_9_raw_niobium | true | no_remainder_observed | 1 | 1 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |
| ltxi:shapeless_recipes/unpack_9_raw_titanium | true | no_remainder_observed | 1 | 1 | [] | All registered item identities exposed by Ingredient.items and packaged component stacks; one-slot variations against valid baseline. Arbitrary extra components and cross-slot Cartesian combinations are not exhaustively tested. |

### Fabricator 動的出力

| Recipe ID | Loaded | Status | Output item | Upgrade refresh branch | Components changed |
|---|---|---|---|---|---|
| ltxi:fabricating/arc_turret | true | executed | ltxi:arc_turret | false | false |
| ltxi:fabricating/aurora | true | executed | ltxi:aurora | true | true |
| ltxi:fabricating/daybreak | true | executed | ltxi:daybreak | true | false |
| ltxi:fabricating/digital_garden | true | executed | ltxi:digital_garden | false | false |
| ltxi:fabricating/epsilon_axe | true | executed | ltxi:epsilon_axe | true | true |
| ltxi:fabricating/epsilon_brush | true | executed | ltxi:epsilon_brush | true | true |
| ltxi:fabricating/epsilon_drill | true | executed | ltxi:epsilon_drill | true | true |
| ltxi:fabricating/epsilon_fishing_rod | true | executed | ltxi:epsilon_fishing_rod | true | true |
| ltxi:fabricating/epsilon_hoe | true | executed | ltxi:epsilon_hoe | true | true |
| ltxi:fabricating/epsilon_lighter | true | executed | ltxi:epsilon_lighter | true | true |
| ltxi:fabricating/epsilon_shears | true | executed | ltxi:epsilon_shears | true | true |
| ltxi:fabricating/epsilon_shovel | true | executed | ltxi:epsilon_shovel | true | true |
| ltxi:fabricating/epsilon_sword | true | executed | ltxi:epsilon_sword | true | true |
| ltxi:fabricating/hanabi | true | executed | ltxi:hanabi | true | true |
| ltxi:fabricating/mirage | true | executed | ltxi:mirage | true | false |
| ltxi:fabricating/nova | true | executed | ltxi:nova | true | false |
| ltxi:fabricating/railgun_turret | true | executed | ltxi:railgun_turret | false | false |
| ltxi:fabricating/rocket_turret | true | executed | ltxi:rocket_turret | false | false |
| ltxi:fabricating/serenity | true | executed | ltxi:serenity | true | false |
| ltxi:fabricating/stargazer | true | executed | ltxi:stargazer | true | false |
| ltxi:fabricating/t4_circuit | true | executed | ltxi:t4_circuit | false | false |
| ltxi:fabricating/t5_circuit | true | executed | ltxi:t5_circuit | false | false |
| ltxi:fabricating/upgrades/acid_grenade_core_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/armor_defense_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/armor_defense_2 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/armor_defense_3 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/armor_defense_4 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/armor_passive_shield_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/armor_passive_shield_2 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/armor_passive_shield_3 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/armor_passive_shield_4 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/breathing_unit_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/creative_flight_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/cryo_grenade_core_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/default/aurora_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/default/epsilon_melee_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/default/epsilon_shovel_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/default/epsilon_wrench_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/default/mirage_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/default/nova_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/default/serenity_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/default/stargazer_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/default/wayfinder_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/default/wonderland_body_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/default/wonderland_feet_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/default/wonderland_head_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/default/wonderland_legs_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/eca_capacity_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/eca_capacity_2 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/eca_capacity_3 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/eca_capacity_4 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/eca_capacity_5 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/electric_grenade_core_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/ammo_scavenger_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/ammo_scavenger_2 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/ammo_scavenger_3 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/ammo_scavenger_4 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/ammo_scavenger_5 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/efficiency_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/efficiency_2 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/efficiency_3 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/efficiency_4 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/efficiency_5 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/fortune_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/fortune_2 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/fortune_3 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/fortune_4 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/fortune_5 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/looting_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/looting_2 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/looting_3 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/looting_4 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/looting_5 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/razor_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/razor_2 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/razor_3 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/razor_4 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/razor_5 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/enchantment/silk_touch_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/epsilon_fishing_lure_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/epsilon_fishing_lure_2 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/epsilon_fishing_lure_3 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/epsilon_fishing_lure_4 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/epsilon_fishing_lure_5 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/epsilon_omni_drill_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/equipment_block_drops_capture_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/equipment_energy_upgrade_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/equipment_energy_upgrade_2 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/equipment_energy_upgrade_3 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/equipment_energy_upgrade_4 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/fabricator_upgrade_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/fabricator_upgrade_2 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/fabricator_upgrade_3 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/fabricator_upgrade_4 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/flame_grenade_core_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/gloom_gas_grenade_core_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/gpm_parallel_3 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/gpm_parallel_4 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/hanabi_speed_boost_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/hanabi_speed_boost_2 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/head_experience_capture_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/mob_drops_capture_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/night_vision_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/no_anger_attacks_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/saturation_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/targeting/all_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/targeting/hostile_only_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/targeting/neutral_enemy_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/tool_netherite_level_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/tool_vibration_cancel_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/tree_vein_mine_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/turret_enchantment/looting_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/turret_enchantment/looting_2 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/turret_enchantment/looting_3 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/ultimate_machine_systems_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/upgrades/weapon_vibration_cancel_1 | true | executed | ltxi:upgrade_module | false | false |
| ltxi:fabricating/wonderland_body | true | executed | ltxi:wonderland_body | true | true |
| ltxi:fabricating/wonderland_feet | true | executed | ltxi:wonderland_feet | true | true |
| ltxi:fabricating/wonderland_head | true | executed | ltxi:wonderland_head | true | true |
| ltxi:fabricating/wonderland_legs | true | executed | ltxi:wonderland_legs | true | true |
<!-- END RUNTIME RECIPE CLASSIFICATION -->
