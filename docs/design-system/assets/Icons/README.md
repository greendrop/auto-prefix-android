# Icons

画面で使っている線のアイコン（24×24、角を丸めた線、塗りなし）。ファイルは見本として `ink`（#17201B）の線で書いてある。使うときは線の色を置き換える（ヘッダーは `ink-secondary`、並べ替えハンドルは `ink-faint`、`primary` の面の上は `on-primary`）。

- 線の太さ：多くは 2。ヘッダーの `settings`・`language`・`theme` は 1.8、空の状態の `log-empty` は 1.6。
- 大きさ：ヘッダーのアイコンは 22、行の中は 20、ボタンの中は 18。
- Android では Vector Drawable に変換し、色は `tint` で付ける。
- `check` は言語の選択画面で選んでいる行の印（`primary`・20）。`res/drawable` の `ic_check` と同じ形。
