# DiagnosticLogRow

診断画面に出す、発信の判定の記録 1 件。上の段に日時・伏せた番号・結果の印、下の段に理由と応答時間を置く。

- 面 `surface`、角丸 `radius-md`、内側は上下 `space-12`・左右 `space-16`、段の間 `space-4`。記録どうしの間は `space-8`。
- 上の段：日時は `label`（15・700）・`ink`、番号は `body`・`ink-secondary`、間は `space-12`。数字は等幅。
- 下の段：理由と応答時間は `body-small`・`ink-muted`、間は `space-8`。
- 印（`LogChip`）：文字は `overline`（11・700）、角丸 `radius-xs`、内側は上下 `space-4`・左右 `space-8`。色合いは 3 つ：付与は `primary-container` に `primary-strong`、そのまま・キャンセルは `chip-neutral` に `ink-secondary`、遅いは `warning-container` に `on-warning-container`。
- 「遅い」は理由ではなく、自動の判定の応答が 100ms を超えたとき（選択を待った発信には付けない）に下の段の右端へ足す印。
- 番号は下 4 桁以外を必ず伏せる。共有やコピーのボタンは付けない。
