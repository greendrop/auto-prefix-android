# SettingsRow

設定画面・言語画面の行。左にアイコン（任意）、名前と説明、右端に行き先や値を置く。

- 最小の高さ `size-row-min`（56）、内側は上下 `space-10`・左右 `space-16`、要素の間 `space-12`。角丸のまとまり（ListRow と同じ `surface`・`radius-lg`）の中に並べ、区切りは `divider` の 1px（最後の行は線なし）。
- 名前は `body-large`（16・500）・`ink`、説明や今の値は `body-small`・`ink-muted`。名前と説明の間は `space-2`。左のアイコンは 22・`ink-secondary`。
- 右端は次のどれか 1 つ：`chevron-right`（アプリの中の次の画面）、`open-external`（ブラウザなどアプリの外）、`check`（選んでいる行）、値の文字（`body-small`・`ink-muted`）。アイコンは 20 で、色は `ink-muted`、`check` だけ `primary`。
- 値を見せるだけの行（バージョン）はタップできない行にする。
