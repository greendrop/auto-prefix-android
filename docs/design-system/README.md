# 自動プレフィックス

発信時に電話番号へプレフィックスを自動で付ける Android アプリ「自動プレフィックス（AutoPrefix）」のデザインシステム。落ち着いたティール一色をアクセントに、白とごく淡いグレーの面で組む、静かで道具らしい見た目。

この内容は Claude のデザインシステム「自動プレフィックス デザインシステム」と同じもの。元は Claude のデザインキャンバス「自動プレフィックス 画面デザイン」の 27 画面（ライト／ダーク）から、実際に使われている値を抜き出してまとめたもの。新しい画面を作るときや実装するときは、ここのトークン名を使い、色・余白・角丸・文字サイズを直接数値で書かない。

## 使い方（実装する人・AI エージェント向け）

- 値はすべて `tokens.json` にある。色はライト／ダークの 2 テーマを持つ。
- Android（Jetpack Compose / Material 3）では、`app/src/main/java/link/greendrop/autoprefix/ui/theme/` の `AutoPrefixTheme.colors`・`AutoPrefixSpacing`・`AutoPrefixRadius`・`AutoPrefixSize`・`AutoPrefixType` を使う。見本は同じ場所の `DesignSystemCatalog.kt`（Android Studio のプレビュー）。トークン名とプロパティ名は対応している（`space-16` → `AutoPrefixSpacing.space16`、`ink-muted` → `AutoPrefixTheme.colors.inkMuted`、`radius-lg` → `AutoPrefixRadius.lg`）。
- 新しい値が必要になったら、まずこのシステムにトークンを追加してから使う。画面の中だけで新しい色や余白を作らない。
- 単位は Web では px、Android では dp / sp として読み替える（1px = 1dp、文字は sp）。

## 色

- **面は 3 段**：`bg-page`（画面の背景）→ `surface`（カード・リストのまとまり）→ `surface-dialog`（手前に出るダイアログ）。ライトでは `bg-page` が淡いグレーで、白い `surface` が浮いて見える。ダークでは奥ほど暗い。
- **文字は 3 段**：`ink`（本文・項目名）、`ink-secondary`（セクション見出し）、`ink-muted`（説明・ヒント）。`ink-faint` は装飾アイコン専用で、文字には使わない。
- **アクセントは `primary` 一色**。メインのスイッチ帯、FAB、オンのスイッチ、選択中のリング、リンクに使う。プレフィックス番号のバッジは `primary-container` の面に `primary-strong` の文字。
- **注意の色**：設定が終わっていないときの案内は `warning-container` に `on-warning-container`、枠線は `warning-outline`。破壊的な操作（削除）は `error` の文字だけで示し、面は塗らない。
- 状態を色だけで伝えない。スイッチはつまみの位置、選択はリングとチェックでも分かるようにする。

## 文字

- 書体は **Noto Sans JP**（400 / 500 / 700）。Android ではシステムの日本語フォントで代用してよい。
- 太さは実質 2 種類：見出し・ボタン・番号は 700、リスト項目名は 500、説明文は 400。
- 主な使い分け：一覧画面のアプリ名は `title-app`（22）、下の階層の画面名とダイアログのタイトルは `title-screen`（20）、セクション見出しは `section`（14・`ink-secondary`）、リスト項目名は `body`（15）、説明は `body-small`（13・行間 1.5）。
- プレフィックス番号は `label`（15・700）で、数字を等幅にする（`font-variant-numeric: tabular-nums` / Compose では `fontFeatureSettings = "tnum"`）。

## 余白

- 余白のトークン名は px の値そのもの（`space-16` = 16px）。使ってよいのは 2・4・6・8・10・12・14・16・20・24・28・40 だけ。
- 画面の左右の余白は `space-16`。セクション同士の間は `space-20`。セクション見出しとカードの間は `space-8`。
- リストの行は最小の高さ `size-row-min`（56）。行の中の要素の間は `space-12`、内側は左 `space-10`、右 `space-14`。
- FAB は右から `space-16`、下から `space-24` の位置。

## 角丸と影

- カードの内側に入れる面は `radius-inner`（14）。
- カード・リストのまとまり・スイッチ帯は `radius-lg`（20）、ダイアログは `radius-xl`（28）、FAB は `radius-fab`（18）、番号のバッジは `radius-sm`（10）。スイッチと丸いボタンは `radius-full`。
- 影は FAB（`shadow-fab`）とダイアログ（`shadow-dialog`）だけ。カードは影ではなく、面の色の差で区切る。

## コンポーネント

画面で繰り返し使う部品。詳しい寸法と色は各コンポーネントの説明にある。

- **Switch**：オン／オフ。大（スイッチ帯）と小（リストの行）。
- **PrefixBadge**：プレフィックス番号のバッジ。
- **ListRow**：一覧の行（ハンドル・バッジ・名前・スイッチ）と、その上のセクション見出し。
- **SwitchBanner**：一覧の一番上の「発信時に選択ダイアログを表示」の帯。
- **Fab**：追加ボタン。
- **DialogOption**：発信時の選択ダイアログと、その候補の行。
- **NoticeCard**：設定が終わっていないときの案内カード。
- **Button**：塗り・枠線・テキスト・削除の 4 種類と、アイコンボタン。
- **ScreenTopBar**：下の階層の画面の上端（戻る・閉じるとタイトル）。
- **TextField**：ラベル付きの入力欄。補足とエラーの文言を下に出す。
- **CallExampleCard**：「発信される番号の例」のカード。
- **NavigationRow**：次の画面へ進む行。単独のカードと、候補の行（`SuggestionRow`）。
- **SettingsRow**：設定の行。右端は「›」・外部リンク・チェック・値の 4 種類。
- **SegmentedRow**：3 つほどの選択肢を横に並べて 1 つ選ぶ行（テーマの切り替え）。
- **SwitchCard**：名前と説明とスイッチの白いカード（判定の記録のオン／オフ）。
- **DiagnosticLogRow**：診断の記録 1 件と、結果の印（`LogChip`）。
- **EmptyStateCard**：中身がないときの表示。

Compose の実装は `app/src/main/java/link/greendrop/autoprefix/ui/component/` にある。画面ではこれらを組み合わせ、同じ見た目を画面の中で作り直さない。各ファイルの `@Preview` で、ライトとダークの見本を確認できる。全部の部品をまとめて見るときは `ComponentCatalog.kt`、トークンの一覧は `ui/theme/DesignSystemCatalog.kt` を開く。

| デザインシステム | Compose |
| --- | --- |
| Switch | `AutoPrefixSwitch`（`SwitchSize.Large` / `Small`） |
| PrefixBadge | `PrefixBadge` |
| ListRow | `PrefixListRow`・`ListGroup`・`SectionHeader` |
| SwitchBanner | `SwitchBanner` |
| Fab | `AddFab` |
| DialogOption | `DialogOption`・`DialogNoPrefixOption` |
| NoticeCard | `NoticeCard` |
| Button | `PrimaryButton`・`SecondaryButton`・`TertiaryButton`・`DestructiveButton`・`AutoPrefixIconButton` |
| ScreenTopBar | `ScreenTopBar` |
| TextField | `AutoPrefixTextField` |
| CallExampleCard | `CallExampleCard` |
| NavigationRow | `NavigationRow`・`SuggestionRow` |
| SettingsRow | `SettingsRow`（`SettingsTrailing`） |
| SegmentedRow | `SegmentedRow` |
| SwitchCard | `SwitchCard` |
| DiagnosticLogRow | `DiagnosticLogRow`・`LogChip`（`LogChipTone`） |
| EmptyStateCard | `EmptyStateCard` |

アイコンは `res/drawable` の `ic_*`（`docs/design-system/assets/Icons/` の SVG と対応）。名前が違うのは `phone` → `ic_phone_line`、`timer` → `ic_clock` の 2 つ。`search` は今の画面では使っていないので、`res/drawable` にはない。初回案内のアプリタイルのマークは `ic_app_mark`（AppIcon から作成）。

## 部品の決まり

- **タップできる大きさ**は最低 `size-touch`（44）。アイコンだけのボタンには読み上げ用のラベルを付ける。
- **スイッチ**：メインは 52×32、つまみ 24。リストの中は 44×26、つまみ 20。オンはトラック `primary`・つまみ `switch-thumb-on`、オフはトラック `switch-track-off`・つまみ `switch-thumb-off`。
- **プレフィックス番号のバッジ**：高さ `size-badge`（36）、最小幅 56、左右の内側 `space-10`、`radius-sm`。
- **リスト**：`surface` のまとまりを `radius-lg` で角丸にし、行は `divider` の 1px で区切る。

## アイコン

- アセットの Icons に 16 個の線のアイコン（SVG）がある。アプリアイコンは AppIcon。

- 線のアイコン（ストローク 1.8〜2、角は丸め）。塗りのアイコンや絵文字は使わない。
- ヘッダーのアイコンは `size-icon`（22）。色は `ink-secondary`、装飾のハンドルは `ink-faint`。

## わかっている課題（元デザインのまま残しているもの）

- `ink-faint`（ライト）は白の上で 2.6:1 で、アイコンに必要な 3:1 に届いていない。
- `switch-track-off` は面との差が小さい。つまみの位置とラベルで状態が伝わるようにしてある。
