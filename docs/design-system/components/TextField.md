# TextField

ラベル付きの 1 行の入力欄。プレフィックスの設定画面で、番号と表示名の入力に使う。

- ラベルは欄の上に `section`（14・700）・`ink-secondary`。ラベル・欄・補足の間は `space-6`、ラベルと補足の左右の内側は `space-4`。
- 欄：最小の高さ `size-row-min`（56）、面 `surface`、角丸 `radius-md`、左右の内側 `space-16`。カーソルは `primary`。
- 文字は `body`（15・500）・`ink`。番号の欄（`large`）は `title-screen`（20・700）。どちらも数字は等幅。
- 枠：ふだんは `outline` の 1px、フォーカス中は `primary` の 2px、エラーのときは `error` の 2px（フォーカスより優先）。
- 下の文言は `caption`（12）。補足は `ink-muted`、エラーは `error`。エラーがあるときは補足の代わりにエラーを出し、枠の色だけで伝えない。
