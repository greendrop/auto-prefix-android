# NoticeCard

設定が終わっていないなど、アプリが期待どおりに動かない状態を知らせるカード。一覧の一番上、スイッチ帯の代わりに出す。

- 面 `warning-container`、枠 `warning-outline` の 1px、角丸 `radius-lg`、内側 `space-16`、要素の間 `space-12`。
- 見出しは `title-card`（16・700）、説明は `body-small`。どちらも `on-warning-container`。左に `warning` アイコン（22）。
- 中に設定項目の白い面（`surface`、角丸 `radius-inner`）を入れ、項目名・状態（「未設定」を `on-warning-container` の 12・700）・「設定する」ボタン（Button の塗り）を並べる。
- 色だけでなく見出しの文言で状態が分かるようにする。
