# SegmentedRow

3 つほどの選択肢を横に並べ、1 つを選ぶ行。設定画面のテーマ（システム・ライト・ダーク）に使う。

- 上の段：アイコン（22・`ink-secondary`）と名前（`body-large`・`ink`）、間は `space-12`。
- 下の段：高さ `size-touch`（44）以上、枠 `outline` の 1px、角丸 `radius-full`。選択肢は同じ幅で、間を `outline` の 1px で区切る。
- 文字は `section`（14・700）。選んでいる項目は面 `primary-container`・文字 `primary-strong`、ほかは面なし・`ink-secondary`。
- 行の内側は上下 `space-12`・左右 `space-16`、段の間は `space-10`。
- 読み上げではラジオボタンとして扱い、選んでいるかどうかを伝える。選択肢が多いとき（言語など）は、別の画面で SettingsRow のチェックを使う。
