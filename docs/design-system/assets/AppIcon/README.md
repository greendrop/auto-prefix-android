# AppIcon

アプリアイコン「受話器＋プラス」。背景 `primary`（#0F766E）、前景は白（#FFFFFF）の線、線の太さ 2.6（48px 基準）。

- `app-icon.svg`：マスター（512px、正方形の背景つき）。Play ストアのアイコンはここから書き出す。
- `app-icon-512.png`：`app-icon.svg` から書き出した Play ストア用の 512px。
- `app-icon-foreground.svg`：Android のアダプティブアイコンの前景（背景なし）。マークがセーフゾーンに収まるよう、外側に余白を足してある。背景レイヤーは `primary` の単色。
- `app-icon-monochrome.svg`：テーマアイコン用の単色（黒）。Android が壁紙に合わせて色を付ける。
- `app-icon-themed-dark.svg`：テーマアイコンの見え方の参考（`primary-container` のダーク #173A38 に `primary-strong` のダーク #99E2D9）。
- 前景とセーフゾーンの収まりは、Android Studio の Image Asset で確認してから使う。
