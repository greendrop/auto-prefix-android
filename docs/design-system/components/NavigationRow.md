# NavigationRow

タップすると次の画面へ進む行。追加画面の「番号を自分で入力」と、184・186 の候補に使う。

- 単独の行（`NavigationRow`）：面 `surface`、角丸 `radius-lg`、最小の高さ `size-row-min`（56）、内側は上下 `space-10`・左右 `space-12`、要素の間 `space-12`。左に点線（`outline`・1.5px）の丸（44）と 18 のアイコン（`ink-secondary`）。
- 候補の行（`SuggestionRow`）：ListRow と同じ角丸のまとまりの中に並べる。内側は上下 `space-10`・左右 `space-16`、左に番号のバッジ（PrefixBadge）。区切りは `divider` の 1px（最後の行は線なし）。
- 名前はどちらも 16・700・`ink`、右端に `chevron-right`（20・`ink-muted`）。
- 行全体がボタン。候補を選ぶと、番号と名前が入った状態で設定画面へ進む。登録済みの番号でも選べる。
