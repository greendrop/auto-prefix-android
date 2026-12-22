# SwitchCard

名前と説明を左に、スイッチを右に置いた白いカード。診断画面の「判定を記録する」に使う。

- 面 `surface`、角丸 `radius-lg`、内側は上下 `space-16`・左右 18、要素の間 `space-14`。
- 名前は `title-card`（16・700）・`ink`、説明は `body-small`・`ink-muted`。間は `space-4`。
- スイッチは大（52×32）で、色は通常のまま（反転しない）。カード全体がスイッチとして働く。
- SwitchBanner と違い、オンでも面の色を変えない。`primary` の帯は、一覧の一番上の SwitchBanner だけに使う。
