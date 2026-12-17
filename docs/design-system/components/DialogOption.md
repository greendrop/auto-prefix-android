# DialogOption

発信時の選択ダイアログの候補。タップするとすぐにそのプレフィックスを付けて発信する。

- ダイアログ：面 `surface-dialog`、角丸 `radius-xl`（28）、影 `shadow-dialog`、後ろに `scrim`。約 3.5 秒で選ばなければプレフィックスなしで発信する。焦らせないよう、残り時間のバー・注意書き・補足は出さない（見出し・候補・「キャンセル」だけにする）。
- 候補の行：最小の高さ 64、内側は上下 `space-12`・左 `space-24`・右 `space-20`、区切り `divider`（1px）。最後の候補にも線を引く。
- 名前は `body-large`（16・500）、下に発信する番号のプレビュー（`body-small`・`ink-muted`・数字は等幅）。
- 右端に発信アイコンの丸（40、面 `primary-container`、アイコン `primary` の `phone` 18）。
- 選んでいる候補は面を `primary-container-subtle` にする。
- 読み上げは「〇〇で発信」とする。
