# Create Sifting Adapted

Minecraft 26.1.2、Java 25、NeoForge 26.1.2.130、Create: Adapted 1.31 向けの開発版です。MOD ID と基本の登録名は `createsifter` を使用します。

## ビルド

リポジトリルートの `mods/` に Create: Adapted の指定 JAR と `jei-26.1.2-neoforge-29.16.0.46.jar` を用意し、以下を実行します。ルートの `mods/` は参照用です。

```sh
cd create-sifting-adapted
./gradlew clean build
./gradlew -PsiftingSmokeTests runSmokeTest
```

成果物は `build/libs/create-sifting-adapted-26.1.2-0.2.0.jar` です。実行時テストは `run-smoke-test/` の専用ワールドを利用します。

## インストール

| ゲームディレクトリからのパス | ファイル |
| --- | --- |
| `mods/` | `create-adapted-26.1.2-1.31-public-external-assets.jar` |
| `mods/` | `create-sifting-adapted-26.1.2-0.2.0.jar` |
| `config/create-adapted/external-assets/` | `create-1.21.1-6.0.10.jar`、クライアントのみ |
| `config/create-sifting-adapted/external-assets/` | `createsifter-1.21.1-2.3.0.jar`、クライアントのみ |

JEI はゲーム実行時には任意です。使う場合はクライアントに JEI を入れ、JEI のアイテム一覧で砂などを右クリックすると「ふるい分け」に用途が表示されます。マルチプレイではサーバーにも同じバージョンの Create Sifting Adapted が必要です。

元の 1.21.1 JAR は `config/` 配下に置いてください。`mods/` に置くと MOD ID が衝突します。Sifter のアセット JAR は指定配布版の SHA-256 を確認し、欠落や不一致はクライアントログに配置先とともに表示します。正規配布先とハッシュは [SOURCES.md](docs/SOURCES.md) にあります。

従来ワールドはバックアップを取り、コピーで確認してください。旧在庫タグの取り込み経路はありますが、1.21.1 からのワールド移行と他 MOD のアイテムは実データで未検証です。

## 使い方

下の軸または水平の小歯車から動力を接続します。通常 Sifter は Advanced メッシュを受け付けません。メッシュを装着してから材料を上から落とすか、右クリックまたは搬送で投入します。空手で出力、続いて入力を回収できます。在庫が空なら Shift と空手の右クリックでメッシュを外せます。Brass Sifter は最大8個を一度に処理し、レッドストーン信号で停止します。

手動では通常メッシュと材料をそれぞれの手に持ち、メッシュを使います。使用完了時に材料と耐久を消費します。

[機能差分](docs/FEATURES.md) · [検証結果](docs/VERIFICATION.md) · [ライセンス監査](docs/LICENSE_AUDIT.md)
