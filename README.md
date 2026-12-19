# McMacros

かんたんに作って動かせる、日本語のマクロmodです（Minecraft Java版 1.21.11 / Fabric）。

- JavaScriptで書いたマクロを、キー1つでオン・オフ
- サーバーに入った時など、決まったタイミングで自動実行
- 切断しても、入り直したら自動で再開
- 動いているマクロを画面の右上に表示
- 黒基調の見やすい画面と日本語表示

## 入れ方

1. [Fabric Loader](https://fabricmc.net/) と [Fabric API](https://modrinth.com/mod/fabric-api) を入れます。
2. [Releases](https://github.com/zqkmz/McMacros/releases) から `mcmacros-*.jar` をダウンロードして、`mods` フォルダに入れます。
3. ゲーム内で **K** キーを押すと、McMacrosの画面が開きます。

マクロのファイルは `config/McMacros/Macros/` に置きます。

## ビルド

```
./gradlew :fabric:1.21.11:build
```

`fabric/versions/1.21.11/build/libs/` にjarができます。

## ライセンス

[MPL-2.0](LICENSE)。詳しくは [NOTICE.md](NOTICE.md) を見てください。
