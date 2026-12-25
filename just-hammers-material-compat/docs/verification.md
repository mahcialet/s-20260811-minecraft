# 実装と検証

## 実装

Just Hammers 26.1.2.1 の `HammerItem` を調べ、範囲内の候補に対して `Tool.isCorrectForDrops` を使い、採掘速度は耐久による停止判定のあとに Minecraft の `Item.getDestroySpeed` に委ねることを確認した。

NeoForge の `ModifyDefaultComponentsEvent` で `HammerItem` の既定の `DataComponents.TOOL` を拡張する。既存ルールの順序を保ったまま、ツルハシ用の速度を使うシャベル・斧のルールを末尾に追加する。元の Tier によるドロップ拒否が先に評価されるため、複数の採掘タグに属する鉱石にも制限が適用される。既定速度、ブロックあたりの耐久消費、クリエイティブの破壊可否をコピーする。

範囲破壊、Shift、耐久停止、ドロップ・経験値処理、除外タグと保護イベントは Just Hammers が実行する。Mod 側の変更はハンマーの既定コンポーネントに限られる。アイテム単位で `minecraft:tool` を上書きしたスタックには、その個別設定が優先される。将来は二つの追加ルールを起動時設定で選択できるが、クライアントとサーバーでの整合性を保つため初期版は両方を常時有効にした。

## 専用サーバーでの自動検証

Java 25 を使い、リポジトリ直下の `mods/` に Just Hammers の JAR を置いてから、このプロジェクト内で実行する。

```bash
./gradlew build
./gradlew runCompatTestServer
./gradlew -Pbaseline=true runCompatTestServer
./gradlew -Pcompat_jar=build/libs/just-hammers-material-compat-1.0.0.jar runCompatTestServer
./gradlew -Pneo_version=26.1.2.130 -Pcompat_jar=build/libs/just-hammers-material-compat-1.0.0.jar runCompatTestServer
```

テスト用 Mod がループバックで起動した専用サーバー上で、プレイヤーの破壊処理 `ServerPlayerGameMode.destroyBlock` を実行する。標準の実行では互換 Mod の開発クラス、`-Pcompat_jar` では指定した配布 JAR を読み込む。`-Pbaseline=true` は Just Hammers 本体のみを比較対象にする。各実行の `logs/latest.log` と `compat-test-result.txt` は、それぞれ `run-compat-tests/`、`run-packaged-tests/`、`run-baseline/` に出力される。

全25種について、石・砂利・土・原木・板材の適正ツール判定、速度、破壊範囲、ドロップ数、耐久消費を検査する。代表ケースで Shift、残り耐久1、クリエイティブ、鉱石 Tier と経験値、保護イベントのキャンセル、チェスト、岩盤、破壊禁止タグを検査する。テスト用データではダイヤモンド鉱石と岩盤を斧タグにも含め、追加ルールが Tier 制限や破壊不能判定を上書きしないことを確認する。通常の鉄製ツルハシ・斧・シャベルも検査する。

## 検証結果

Java 25 と Gradle 9.6.1 で `./gradlew build` が成功した。下表のサーバーテストはすべて成功し、各実行で37,395件のアサーションを通過した。配布 JAR の内容は互換 Mod のクラスとメタデータで、Just Hammers 本体とテスト用 Mod は含まれていない。

| NeoForge | サーバー構成 | 結果 |
| --- | --- | --- |
| 26.1.2.94 | Just Hammers と互換 Mod の開発クラス | 成功 |
| 26.1.2.94 | Just Hammers 本体のみ | 成功。石の範囲破壊と、砂利・土・木材の単体破壊を確認 |
| 26.1.2.94 | Just Hammers と配布 JAR | 成功 |
| 26.1.2.130 | Just Hammers と同じ配布 JAR | 成功 |

クライアントの操作と描画、個別の外部保護 Mod との組み合わせは未検証。保護のキャンセルはテスト用 Mod で再現した。

## クライアントでの追加確認

導入したクライアントでクリエイティブのテストワールドを作成し、側面と上面から石・砂利・土・砂・原木・板材を採掘する。次にサバイバルで範囲とドロップを確認し、同じ配置で Shift を押した場合に狙った1ブロックだけが壊れることを確認する。保護 Mod を導入する構成では、保護境界をまたいで狙い、範囲内の保護ブロックが残ることを確認する。
