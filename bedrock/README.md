# McMacros 統合版

Minecraft 統合版（Windows）用のマクロアプリです。Java版の McMacros と同じ見た目で、
統合版にはmodを入れられないため、Minecraft の外からキーとマウスを操作します。

- マクロは JavaScript（`%APPDATA%\McMacrosBE\Macros` の .js ファイル）
- Minecraft が前にある時だけ動き、別の画面に切り替えると止まって待ちます
- キーでオン・オフ、画面右上に動作中のマクロを表示
- クリック録画でショップなどの操作をマクロにできます
- 座標の読み取り（Windows の文字認識）と、画面の色チェック

書き方はアプリが作る `Macros\_使い方.txt`（このフォルダの `Samples/_使い方.txt`）を見てください。

## ビルド

.NET 8 SDK（Windows Desktop を含む公式版）で:

```
dotnet publish -c Release -o out
```

`out/McMacrosBE.exe` が1ファイルで動く実行ファイルです。
