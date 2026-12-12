# RS / LTXI Autocrafting 調査

## 調査状態

Minecraft 26.1.2、NeoForge 26.1.2.94、RS 3.2.1、LTXI 1.1.3、LimaCore 2.4.0 を対象に調査中。本体 mod の修正は行わない。以下では実行時検証と静的解析を区別する。GUI の Pending 表示は依頼者の観測であり、この環境での画面実測はまだない。

## 確認した停止点

RS `api.network.impl.autocrafting.AutocraftingNetworkComponentImpl#addTask` は、provider の存在確認時に次のエラーメッセージを無条件で生成する。

```java
CoreValidations.validateNotNull(
    providerByPattern.get(plan.rootPattern()),
    "No provider for pattern " + plan.rootPattern()
);
provider.addTask(task);
```

provider が存在していても pattern 全体の `toString()` が評価される。jar の `javap -c -p` でも `String.valueOf` が `validateNotNull`、`PatternProvider.addTask` より前にあることを確認した。実際の RS `startTask` を呼ぶ診断では、GPM1/2・Standard1/2 の計画可能なケースが `StackOverflowError` で停止し、登録済み provider の `addTask` 到達回数は0だった。通常素材出力の assembler は同じ構成で追加回数1となった。

LTXI の `Upgrade` は record で、`exclusiveSet` が HolderSet を含む。`gpm_parallel` の `exclusive_set` は自身を含む `#ltxi:parallel_ops`。自動生成された文字列化が Upgrade → HolderSet → Holder.Reference → Upgrade と再帰する。

RS `common.support.packet.c2s.AutocraftingRequestPacket#handle` は同期的な `provider.startTask` の後に成功・失敗応答を送る。ここで例外になると応答へ到達しない。`AutocraftingPreviewScreen#confirm` は送信前にボタンを Pending にする。Preview の表示が継続する説明はこのコード経路に基づく。画面とパケット往復自体はまだ実測していない。

停止は素材予約・消費の前、実 Autocrafter のタスクキューへの追加前である。TaskImpl オブジェクトは生成されるが、通常運転へ登録されない。`Pending` は内部 TaskState ではない。同じ成功計画を診断で直接 TaskImpl に渡すと `COMPLETED` になり、正しい component 付き出力1個を storage に確認した。この診断用の直接実行は実ユーザー向け回避策ではない。

主因の分類は **I（RS / LTXI 相互運用）**。RS 側の最小地点は **F（実行開始・登録処理）**、LTXI 側は codec 不整合ではなく循環データの自動 `toString`。B を「codec/canonicalization 不具合」として採用する根拠はない。

| 要求された追跡段階 | GPM1 の観測 |
|---|---|
| requested resource | component付きItemResourceを要求 |
| pattern selected | 実resolverのpatternを登録、実plannerがplanを作成 |
| ingredients reserved | planは初期必要量を算出するが、実storageからのextractはまだ行わない |
| crafter selected | providerByPatternへ登録済み。ただし検証メッセージ生成で再帰 |
| craft request dispatched | provider.addTask到達0回 |
| ingredients inserted | 未到達。Processing比較でも外部投入0回 |
| expected / actual result | planにはcomponent付きexpected outputがある。通常startTaskではactual outputなし |
| job completion | 未到達。同planを直接実行した切り分けのみCOMPLETED |

内部状態は `READY` → `EXTRACTING_INITIAL_RESOURCES` → `RUNNING` → `COMPLETED`（必要に応じ `RETURNING_INTERNAL_STORAGE`）。通常の失敗経路は生成したTaskをproviderへ渡す前に例外となるため、運転中jobがRUNNING内で止まるケースとは異なる。

## Component と ingredient の解析

- `UpgradeEntry` は `(Holder<Upgrade> upgrade, int rank)` の record。CODEC は `optionalFieldOf("rank", 1)`。省略と明示的な 1 は同じ値になる。
- RS `ItemResource` は item と DataComponentPatch を比較・ハッシュする。item ID のみを使うという仮説とは一致しない。
- Crafting Pattern item は出力や recipe ID を直接保存しない。`PatternState` は UUID/type、`CraftingPatternState` は位置付き入力 ItemStacks と fuzzy 設定を保存する。入力の component は `ItemStack.OPTIONAL_CODEC` が保存し、出力は解決時に再生成される。「output component が pattern item の専用出力欄に保存される」という前提を置かない。
- `PatternResolver` は通常入力を `ItemResource.ofItemStack`、出力を `recipe.assemble` の結果から作る。
- fuzzy 入力候補は `Ingredient.items()` の Holder を item に戻し、component のない `ItemResource(item)` を作る。
- 実測でも GPM2 / Standard2 は exact なら計画可能、fuzzy では component 付き素材を収納していても計画なしとなった。これは GPM1 の実行開始時再帰とは別の **C/E/I（component ingredient 候補展開）** 問題。
- NeoForge `DataComponentIngredient#items` は item Holder の列挙、`isSimple` は false。`test` は item と component predicate を照合する。`display` は component を持つ ItemStackTemplate を作る。この区別を無視した候補展開は component ingredient の意味を保持できない。
- JEI integration 2.0.1 の `PatternGridCraftingRecipeTransferHandler` → `SlotUtil.getItems` → `ItemResource.ofItemStack` → `PatternGridContainerMenu.transferCraftingRecipe` は component を保持する。これは静的解析であり、GUI 転送の成功を実測したという意味ではない。

## RS 3 の実行モデル

通常の Crafting Pattern は外部機械への dispatch と異なる。`PatternResolver` の解決時に recipe matching / assemble が行われ、`InternalTaskPattern#step` は内部資材を消費し、解決済み pattern の outputs / byproducts を storage に挿入する。各実行で実際の crafting grid に投入し直して assemble するモデルではない。したがって「実行時 grid の誤投入」を前提に停止原因を判定しない。

## 実測した代表ケース

診断サーバーで758 assertionsが成功した時点の結果。系列比較は `startTask` まで実 RS 実装、provider は到達回数を記録するテスト実装。別途、下記の実ブロック試験でも停止点を確認した。Processing の成功は dispatch の成功であり、Fabricator 実機での加工完了ではない。

| 対象 | Pattern / 計画 | startTask | 実行の切り分け |
|---|---|---|---|
| Vanilla sticks / LTXI assembler | exact・fuzzy とも成功 | provider 追加1回 | TaskImpl COMPLETED、所定個数出力 |
| GPM1 / Standard1 | exact・fuzzy とも成功 | StackOverflow、追加0回 | 同planの直接実行は完成 |
| GPM2 / Standard2 exact | component保持、計画成功 | StackOverflow、追加0回 | 同planの直接実行は完成 |
| GPM2 / Standard2 fuzzy | component候補消失、計画なし | 開始不可 | rank1開始時の停止とは別問題 |
| Ultimate1 / Fortune1 / targeting-all1 | Processing保存・解決・計画成功 | StackOverflow、追加0回 | 機械へdispatch前に停止 |
| Ammo Scavenger1 / Looting1 / ECA Capacity1 / Fabricator Upgrade1 | Processing保存・解決・計画成功 | provider 追加1回 | 機械の実加工は未検証 |
| Geo Synthesizer Parallel1 | 実recipe matching、bucket remainder2個 | 同じ再帰停止 | 直接Task実行で空バケツ2個をstorageに返却 |
| GPM1 手動 / JEIサーバー転送経路 | 実PatternGridで同一CraftingPatternState保存 | 両方とも再帰停止 | クライアントのクリック・パケット送受信は未測定 |
| 同一GPM1出力の独自test recipe | 登録serializer・RecipeManager・assemble・resolve成功 | 同じ再帰停止 | LTXI固有recipe実装を使わなくても再現 |
| GPM1 Processing | 保存・解決・計画成功 | 追加0回、外部投入0回 | Processing化では回避しない |

同一item IDであっても系列により結果が分かれる。`ltxi:upgrade` を持つ全アイテムが失敗するわけではない。静的な参照グラフでは、循環内15 upgrade、循環に到達するもの16、該当 component 出力26レシピ（うち module25とwayfinder1）、入力該当15レシピ。これらは今回のjarでは出力該当集合に含まれ、和集合26。

追加の全26件比較では、module25件は `startTask` で再帰停止したが、Wayfinderは開始できた。Wayfinderのcomponentは単体 `ltxi:upgrade` と異なる `ltxi:upgrades`。参照グラフの循環だけでは実際の文字列化再帰を断定できず、静的候補26件と実測失敗25件を区別する。

この差は `Upgrades#toString` の独自実装で説明できる。installed upgrade の文字列化は `LimaRegistryUtil.getNonNullRegistryId(holder)` → `holder.unwrapKey()` でIDとrankだけを出し、Holderの値や `Upgrade.toString` を展開しない。一方 `UpgradeEntry` の自動record文字列化はHolderを展開する。同じ `default/wayfinder` を参照していても、単体moduleと装備上のinstalled-upgradesで結果が異なる。

全26件はGradleがscannerの候補から生成したリストを読み、実RecipeManagerで検証した。Fabricator14件は実 `generateItemResult(level)` とJSON出力の一致も確認し、その結果をProcessingPatternStateへ設定した。`consume_chance:0` 入力の機械上の再利用動作は普通のProcessing入力への写像では保証できないため、対応するdumpに制約を記録した。

全26件のpattern itemは実 `PatternGridBlockEntity#createPattern` で作成した。blank pattern消費と保存型を確認し、crafting12件では入力codec、processing14件では入力・出力resourceの一致を検証した。server levelを設定したBlockEntityオブジェクトを使い、サーバー側の実保存処理を通した証拠である。worldにPattern Gridを配置してGUI操作したという意味ではない。

## 要求された10点への回答

| 論点 | 結果と根拠 |
|---|---|
| 1. GPM1 outputの保存 | 出力自体はCraftingPatternStateに保存しない。実PatternGridが保存した入力からresolveし直したcomponent付きoutputを検証済み。 |
| 2. plannerはitem IDのみか | いいえ。ItemResourceはDataComponentPatchを含み、rank/種類を分離する。exact計画成功。 |
| 3. 実行時recipe matching | matchingはresolve時に成功。RS内部クラフトは実行時に再matchingしない。 |
| 4. grid投入input | 実PatternGridへのmatrix設定とJEIが使うサーバー転送APIで同じ配置付き入力を保存、実recipe managerで照合。実GUI操作は未検証。 |
| 5. assembleのcomponent | GPM1/2等の実recipe assemble結果が正しいUpgradeEntryを持つ。 |
| 6. completion mismatch | 同planの直接Task実行で正しいcomponentと個数をstorageに確認。通常開始はcompletionより前で停止。 |
| 7. storage lookup | exact ResourceKeyで素材と出力を照合できる。今回の開始失敗はlookupではなく診断文の文字列化。 |
| 8. rank省略と明示1 | codec・ResourceKeyは同値。明示1でもstartTaskの再帰停止は変わらない。 |
| 9. NeoForge ingredient | fuzzy候補展開でcomponentが失われる別問題を確認。exactでは計画可能。 |
| 10. JEI限定か | ユーザーの再現はJEI作成。実PatternGridの手動matrix設定とJEIが使うtransferCraftingRecipeの双方で同一pattern保存・同停止。JEI限定の故障ではない。クライアントGUI操作・転送パケットは未測定。 |

## 回避策の比較

- rank:1 を明示しても ResourceKey は同一で、startTask の再帰を回避しなかった。
- Processing Pattern も共通の `addTask` を通る。Ultimate / Fortune / targeting-all では外部機械へのdispatch前に同じ再帰で停止した。
- fuzzy を無効にすると component 入力の計画不成立は回避するが、循環componentの開始時停止は残る。
- 同一出力の直接構成した internal PatternLayout でも系列ごとの成功・失敗が一致した。ただし登録custom Recipeの検証とは区別する。
- 加えて、診断専用 `rs_ltxi_diagnostics:equivalent` serializer を登録し、stickから同じGPM1出力を返す `equivalent_gpm` recipe を実RecipeManagerで解決した場合も同じ停止を確認した。単なるPatternLayout直接構成に依存する結果ではない。
- RS要求を介さず実recipeの matches / assemble を呼び、完成品をRS root storageに戻す操作は成功し、component付きResourceKeyで取り出せた。この範囲では外部制作した完成品の保管が可能。外部機械ブロックを配置した連続自動化・Importer運転は未測定。

## 残る検証

クライアントGUIでのPending表示・実際のJEIクリックとパケット往復は未検証。サーバーAPIでの再現と混同しない。実Autocrafterの通常tickによる対照クラフトと、実チェストへの外部搬送を試みた結果は下記で確認した。外部機械自体の加工運転やImporterによる回収は試しておらず、外部制作後の収納はnetwork APIで検証した。全レシピのデータ分類は [recipe-compat-matrix.md](recipe-compat-matrix.md) を参照。

## 実ブロック・実ネットワークの追加試験

全候補の実Grid保存と以下の実配線試験を含めて758 assertionsが成功した。診断worldにCreative Controller・1k Storage Block・Autocrafter・前面Chestを配置し、テスト用providerを介さず通常のサーバーtickで検証した。座標は [再現手順](reproduction.md) を参照。

- 80 tick後、実Autocrafterと物理ストレージが同一networkへ参加し、電力が供給され、GPM1 patternが公開されていることを確認。
- 実storageにoak planks2個とGPM素材5個を収納。同一構成で棒の要求は受理されたが、GPM1要求は `addTask` のStackOverflowで停止。Autocrafterのtask数は増えず、GPM出力は0個。
- 180 tick時点で棒4個がstorageに入り、対照taskが完了してqueueが空になった。手動のTaskImpl.step呼出しによる結果ではない。
- 対照taskの遷移は80 tickでREADY、81 tickでRUNNING、83 tickでqueueが空。140 tickではGPMのpatternをProcessingへ差し替え、実planのroot UUIDとEXTERNAL型を確認した。
- 前面ChestへのsinkはSIMULATEでACCEPTED。接続不備ではないが、ProcessingのstartTaskも同じ例外となり、task追加0・chest投入0・素材未消費。180 tickでもchestは空だった。
- その後、GPM素材を実networkから取り出し、実recipeのmatches/assembleで制作してnetworkへ戻した。exact lookupと物理1k Storage Blockの内容でGPM1個を確認した。

この試験は給電・接続・Autocrafterの通常運転の不備と、componentを含む要求の開始失敗を区別する。最後の外部制作は診断側によるrecipe実行であり、外部機械やImporterの運転試験ではない。証拠は `diagnostic-report.txt` の `REAL_BLOCK`、`REAL_GPM_START`、`REAL_BLOCK_PROBE_COMPLETE` と関連CHECK行。

再実行時は専用worldの対象4座標をAIRへ戻して新しいblock entityを作り、在庫・pattern・taskが空であることを確認する。成功・失敗時とも試験でforceしたchunkを解除する。実行前に旧reportとPASS markerを削除するため、起動失敗時に過去の結果を今回の成功と混同しない。

## 最小の将来修正候補

RS の `addTask` の診断文を pattern の UUID のみにする、または provider が実際に欠落したときだけ安全な値から生成する。正常な task 登録で component graph の文字列化を強制する必要はない。LTXI の `Upgrade.toString` で HolderSet の内容を再帰展開しない防御も別候補。fuzzy ingredient は `items()` の item ID 列挙だけで component predicate を代替しない解決が別途必要。いずれもこの調査では本体修正していない。

## Custom / dynamic と remainder の追加分類

LimaCore `LimaCustomRecipe#generateItemResults(input, random)` は入力componentをコピーせず、定義済み ItemResult から生成する。`ItemResult#getResource` は item + DataComponentPatch、`RecipeResult#createResource` は `count.rollCount` で個数を決める。基底 `assemble` は空stackであり、これらの機械recipeを通常Crafting Patternに流す前提は成立しない。非Fabricatorの機械レシピ178件・9型はこの継承経路に分類し、装備状態の再計算とは区別する。静的スキャナーは確認済みLTXI/LimaCoreのハッシュが一致した場合だけ、この実装に基づく分類を適用する。

Fabricator は別経路の `FabricatingRecipe#generateItemResult(Level)` を使う。出力が `UpgradableEquipmentItem` なら `onUpgradeRefresh` で enchantments / attribute modifiers / energy capacity・transfer・usage 等を再計算する。装備出力は JSON の単なる固定stackと区別する。Upgrade Module はこの装備分岐に入らない。count以外の状態を持つ出力は、upgrade種類・rankだけでなく、この装備状態も含む。

通常craftingの `geo_synthesizer_parallel_1` は水・溶岩バケツを使い、実 `getRemainingItems` で空バケツ2個、同planの直接Task実行でstorageへの返却2個を確認した。主因の開始時停止とは独立して、解決済みbyproductの扱いは機能している。

全体分類では、同梱82件の通常craftingのうち81件が診断環境でロードされた。残る `shapeless_recipes/guide_tablet` は `guideme` 条件が成立せず未ロードであり、返却なしとは判定しない。ロード済み81件について、タグを含む `Ingredient.items()` の各候補とレシピ指定component付きstackを `Ingredient.test` に通し、成立する672通りのslot置換gridで実recipeの `getRemainingItems` を確認した。返却を観測したのは上記Geo Synthesizerの1件、残り80件では調べた入力に返却を観測しなかった。任意に追加されたcomponent状態を全探索した結果ではない。

Fabricatorは同梱120件すべてがロードされ、実 `generateItemResult(Level)` を呼んだ。出力Itemが `UpgradableEquipmentItem` の20件は再計算分岐の対象で、previewとのcomponent比較では15件が変化、5件が同値だった。同値の5件も再計算分岐外とは扱わない。残る100件はこの装備分岐を通らない。全recipe IDごとの結果は [互換性表の実行時分類](recipe-compat-matrix.md#実行時-remainder--fabricator-出力分類)、候補stack・返却物・生成前後のcomponentは `run-diagnostics/recipe-classification.json` に記録する。この出力生成試験はFabricatorブロックの加工運転を検証するものではない。

Fabricator用 `no_anger_attacks_1` の不可視ポーションは `minecraft:potion_contents` を要求する component ingredient の別例。静的解析では `FabricatorBlockEntity#startCrafting` → `consumeItemInputs` が入力をextractし、`stopCrafting` が生成出力を挿入する。ここには通常crafting remainderを呼んで瓶を返す処理はない。`consume_chance` による入力非消費を瓶の返却と混同しない。この機械の実運転は未測定。
