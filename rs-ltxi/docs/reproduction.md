# 再現と検証

## 対象

| 要素 | バージョン |
|---|---|
| Minecraft | 26.1.2 |
| NeoForge（診断環境） | 26.1.2.94 |
| Java | Corretto 25.0.3 |
| Refined Storage | 3.2.1 |
| Refined Storage JEI integration | 2.0.1 |
| LTX Industries | 26.1.2-1.1.3 |
| LimaCore | 26.1.2-2.4.0 |
| JEI | 26.1.2-neoforge-29.16.0.46 |

依存 jar は `../mods` を参照する。他の mod をまとめて投入しない。元のワールドは変更せず、診断専用サーバーを `run-diagnostics` に作る。

検証に使ったjarのSHA-256:

```text
refinedstorage-neoforge-3.2.1.jar 689916dbd53de7215175cbe89c3904b326db3d28460827d8c03d2694e5762ccf
refinedstorage-jei-integration-neoforge-2.0.1.jar 00fd84c8e6164836b9e8b190d545b49a9cb288792984268e13acb776aa5018d1
ltxi-26.1.2-1.1.3.jar 43c9b75d50211c959a91cb978e09cddd812ca55338f1aeb78a059631ba16dfd9
limacore-26.1.2-2.4.0.jar c1ff33ea414d0602a5ea5029aebd09cecbf4b8d5a8f87ee371cde37efc864ffd
jei-26.1.2-neoforge-29.16.0.46.jar da75569b2828ea3a4792b66986700a5a2af3325e91b22dba3b8d606e4135abb3
```

## 自動診断

このディレクトリで実行する。

```sh
rtk proxy /home/mahcialet/.sdkman/candidates/gradle/current/bin/gradle runDiagnosticServer
rtk proxy python3 scripts/scan_recipes.py ../mods/ltxi-26.1.2-1.1.3.jar --markdown docs/recipe-compat-matrix.md --runtime-classification run-diagnostics/recipe-classification.json
```

Gradle 9.6.1、Java 25 が必要。診断 mod は mod 本体にパッチを適用しない。サーバーは loopback のランダムポートに限定する。開発環境の EULA 処理を利用し、同意ファイルを自動生成しない。

`run-diagnostics/diagnostic-result.txt` が成功判定、`diagnostic-report.txt` が詳細記録。ログには registry ID / codec JSON を使い、問題のある component オブジェクトの無制限な文字列化を避ける。各実行で結果を更新する。

`recipe-classification.json` には通常crafting82件とFabricator120件のロード状況、ingredient候補、返却物、装備出力の生成前後を記録する。通常craftingの1件（Guide Tablet）は `guideme` 不在で未ロード。タグ内の候補と定義済みcomponentを検証するが、任意の追加component状態を全探索する試験ではない。上のスキャナーコマンドが全202件の結果を互換性表へ反映する。`--runtime-classification` を省略すると静的表のみ更新し、実行時分類と手動追記を保持する。

診断は Minecraft の実 recipe manager、LTXI component codec、RS PatternResolver / planner / startTask / TaskImpl を使用する。PatternProvider のテスト実装で `addTask` 到達回数を観測する。これは実ブロック配線・GUI 操作・パケット往復のエンドツーエンド試験ではない。

さらに `RealBlockProbe` が下記の実ブロック配置で自然server tickを観測する。全26候補の実PatternGrid保存と全体分類も含めて3882 assertions。GUI操作・パケット往復は含まない。

## 実測済みの最小ブロック配置

| Block ID | 座標 | 向き・設定 |
|---|---|---|
| `refinedstorage:creative_controller` | (8,100,8) | クリエイティブ電源。追加FE配線不要 |
| `refinedstorage:1k_storage_block` | (9,100,8) | default state |
| `refinedstorage:autocrafter` | (7,100,8) | north向き、default state |
| `minecraft:chest` | (7,100,7) | Autocrafterのnorth前面、single chest |

RSの3ブロックは直接隣接し、ケーブル不要。診断専用worldのchunk(0,0)を試験中ロードする。80自然tick後に接続と電力を確認し、Autocrafterへ設定した棒/GPM1パターンを使って実networkの要求を開始する。棒はoak planks2個から4個、GPM1は下記の5個の素材をstorageへ入れる。

180自然tick時点で、棒4個・対照task完了、GPM要求の開始例外・追加taskなしを検証する。RS要求外でGPMを制作して戻す段階では、実storageから材料を取り出し実recipeを呼び、完成品が物理1k blockへ入ることまで確認する。これは外部機械を設置した試験ではない。

140 tickではGPMをProcessing Patternへ差し替える。実計画のrootがそのpatternのUUIDとEXTERNAL型であること、chestへの搬送先がSIMULATEでACCEPTEDであることを確認する。それでも開始例外となり、chest投入0・素材未消費・新規taskなしとなる。実inventoryへ搬送する回避策も、搬送開始前に止まる。

再実行時は上記4座標だけをAIRに戻して配置し直す。在庫・pattern・taskの初期状態を検証し、終了時と失敗時にforceしたchunkを解除する。診断用world以外に適用しない。

## GUI 再現手順（この環境では未実測）

1. 新規テストワールドに、給電された RS Controller、Storage、Pattern Grid、Grid、Autocrafter、Autocrafting Monitor を同一ネットワークで接続する。各ブロックが active であることを確認する。
2. 対照として sticks 等の単純な Crafting Pattern を Autocrafter に入れ、必要素材を収納して完成まで確認する。対照も失敗する場合はネットワーク構成を先に点検する。
3. GPM MultiThreading 1/4 の Crafting Pattern を Pattern Grid で手動作成する。fuzzy を無効にする。レシピの配置は次のとおり。

```text
 c 
gmg
 c 

c = ltxi:t1_circuit（合計2）
g = ltxi:titanium_gear（合計2）
m = ltxi:empty_upgrade_module（合計1）
```

4. パターンを Autocrafter に入れ、上記5個の素材を storage に収納する。Grid から GPM MultiThreading 1/4 を1個要求し Preview で素材が Stored であることを確認して開始する。
5. 期待値は `ltxi:upgrade_module` 1個、component は `{"ltxi:upgrade":{"upgrade":"ltxi:gpm_parallel"}}`（rank は既定値1）。依頼者の観測は Preview の Pending が解消せず完成品がない状態。
6. サーバーログを確認する。診断結果と同じ故障なら `AutocraftingNetworkComponentImpl.addTask` からの `StackOverflowError` と、`Upgrade` / HolderSet / Holder.Reference の繰り返しが現れる。単なる UI 表示だけで同じ原因と断定しない。
7. JEI 転送で作成した同じパターン、rank:1 を明示したテスト出力、Processing Pattern を別々に比較する。各試行の前に前回の未完了要求を区別し、素材・設定・ログを記録する。

## 証拠の読み方

758 assertionsを通した診断では、通常素材出力の assembler は `startTask` で provider へ追加され、GPM1/2・Standard1/2 は計画可能な場合でも `StackOverflowError` により追加回数0となった。同じ計画を TaskImpl に直接渡す診断では `COMPLETED` かつ完成品1個を確認した。この直接実行は停止点の切り分けであり、製品上の回避策ではない。実ブロックの棒対照は別途、通常tickで完成まで検証している。

全26静的候補の `SWEEP_VERIFIED` を記録し、25 moduleレシピの開始失敗とWayfinderの開始成功を確認した。`generateSweepInventory` がscannerから候補リストを生成するため、手書き代表リストだけの検証ではない。

実PatternGridの手動matrix設定と、JEIが利用する `transferCraftingRecipe` のサーバー側呼出しでは、blank patternを消費して同じGPM1 CraftingPatternStateを保存する。レポートの `GRID_PATTERN transfer=false/true` が両経路のdump。いずれもstartTaskで同じ例外を検出する。`CUSTOM_RECIPE` / `CUSTOM_PATTERN` は独自serializerで登録した同一出力recipe、`GPM_PROCESSING_PATTERN` は外部投入へ到達しないProcessing比較の証拠。

GUI の Pending は request 応答待ちを表す。内部 TaskState に Pending という値があることを意味しない。実GUI操作としての手動対JEIとパケット往復は未検証。外部inventoryへの搬送試験は実Chestで実施したが、外部機械自体の製造やImporterの回収運転は未検証である。
