# Just Hammers Material Compat

Just Hammers の全25種のハンマーで、石や鉱石に加えて、砂利・土・砂・原木・板材などを範囲採掘できるようにする NeoForge Mod です。Minecraft 標準の `mineable/shovel` と `mineable/axe` タグを参照するため、これらのタグを持つ他 Mod のブロックも対象になります。

| 必要環境 | バージョン |
| --- | --- |
| Minecraft | 26.1.2 |
| NeoForge | 26.1.2.94 以降 |
| Java | 25 |
| Just Hammers | 26.1.2.1 |

## ビルドと導入

1. `just-hammers-neoforge-26.1.2.1.jar` をリポジトリ直下の `mods/` に配置します。
2. このディレクトリで Java 25 を選択し、`./gradlew build` を実行します。Windows では `gradlew.bat build` を使用できます。
3. `build/libs/just-hammers-material-compat-1.0.0.jar` と Just Hammers の JAR を、ゲームの `mods/` に入れます。マルチプレイでは専用サーバーと各クライアントに両方の JAR を導入してください。

通常のビルドは互換性の下限となる NeoForge 26.1.2.94 を使用します。開発・検証に使うバージョンは `-Pneo_version=26.1.2.130` のように指定できます。配布 JAR は Minecraft 26.1.2 用です。

## 使い方と制約

Just Hammers のハンマーで普段どおり採掘します。範囲はハンマーの種類に従い、Shift を押すと単体採掘になります。元の採掘 Tier、耐久設定、範囲破壊の除外タグが適用されます。土系・木材系の拡張は両方とも有効です。独自の設定項目はありません。

[実装と検証手順](docs/verification.md)
