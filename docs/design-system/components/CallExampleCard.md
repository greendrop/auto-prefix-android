# CallExampleCard

入力中のプレフィックスを電話番号の前に付けた形を見せるカード。プレフィックスの設定画面で、番号の欄のすぐ下に置く。

- 面 `primary-container`、角丸 `radius-inner`、内側は上下 `space-14`・左右 `space-16`、要素の間 `space-4`。
- 見出しは `overline`（11・700）・`primary-strong`。
- 番号は 20 で数字を等幅にする。プレフィックスは `title-screen`（700）・`primary-strong`、元の番号は太さ 400・`ink`。
- プレフィックスが空のときは「---」を出す。
- 番号はダミー（090-0000-0000 など）を使い、実在の番号は出さない。
