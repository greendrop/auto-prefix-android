// docs/design-system/tokens.json と同じ値。トークンを変えたら、ここも合わせて直す。
package link.greendrop.autoprefix.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** デザインシステムの色。画面では `AutoPrefixTheme.colors` から使う。 */
@Immutable
data class AutoPrefixColors(
    /** 画面の背景。 */
    val bgPage: Color,
    /** カード・リストのまとまり・入力欄の面。bg-page の上に置く。 */
    val surface: Color,
    /** 発信時の選択ダイアログなど、画面より手前に出す面。 */
    val surfaceDialog: Color,
    /** 本文・見出し・リスト項目名。surface / bg-page の上の基本の文字色。 */
    val ink: Color,
    /** セクション見出し（h2）、アイコンボタンの線、補助の強めの文字。 */
    val inkSecondary: Color,
    /** 説明文・キャプション・ヒント（「長押しで並べ替え」など）。 */
    val inkMuted: Color,
    /** 並べ替えハンドルなど装飾のアイコン。文字には使わない（コントラスト不足）。 注意：白の上で 2.6:1 と、アイコンに必要な 3:1 に届いていない（元デザインのまま）。 */
    val inkFaint: Color,
    /** アクセント。メインのスイッチ帯、FAB、オンのスイッチ、選択中のリング、リンク。 */
    val primary: Color,
    /** primary の上の文字・アイコン。 */
    val onPrimary: Color,
    /** primary-container の上の文字（プレフィックス番号のバッジ）、リンクのホバー。 */
    val primaryStrong: Color,
    /** プレフィックス番号のバッジ、選択中の項目の面。 */
    val primaryContainer: Color,
    /** ダイアログで選んでいる候補の面。 */
    val primaryContainerSubtle: Color,
    /** オンのスイッチのつまみ（primary のトラックの上）。 */
    val switchThumbOn: Color,
    /** オフのスイッチのトラック。 注意：surface との差が 1.6:1 と小さい（元デザインのまま）。つまみの位置とラベルで状態が分かるようにする。 */
    val switchTrackOff: Color,
    /** オフのスイッチのつまみ。 */
    val switchThumbOff: Color,
    /** 入力欄・カードの1px の枠線。 */
    val outline: Color,
    /** リストの行の区切り線（1px）。 */
    val divider: Color,
    /** 診断ログの中立なラベル（ink-secondary の文字と組む）。 */
    val chipNeutral: Color,
    /** 選んでいないラジオボタンのリング。 */
    val radioRingOff: Color,
    /** 設定が終わっていないときの案内カード、遅延などの注意ラベルの面。 */
    val warningContainer: Color,
    /** warning-container の上の文字。 */
    val onWarningContainer: Color,
    /** warning-container の枠線。 */
    val warningOutline: Color,
    /** 削除ボタンなど破壊的な操作の文字。 */
    val error: Color,
    /** ダイアログの後ろを暗くする幕。 */
    val scrim: Color,
)

val LightAutoPrefixColors = AutoPrefixColors(
    bgPage = Color(0xFFF4F7F7),
    surface = Color(0xFFFFFFFF),
    surfaceDialog = Color(0xFFFFFFFF),
    ink = Color(0xFF17201B),
    inkSecondary = Color(0xFF3F4A44),
    inkMuted = Color(0xFF5B6560),
    inkFaint = Color(0xFF9AA39E),
    primary = Color(0xFF0F766E),
    onPrimary = Color(0xFFFFFFFF),
    primaryStrong = Color(0xFF115E59),
    primaryContainer = Color(0xFFDDF1EF),
    primaryContainerSubtle = Color(0xFFEAF6F5),
    switchThumbOn = Color(0xFFFFFFFF),
    switchTrackOff = Color(0xFFC9D0CC),
    switchThumbOff = Color(0xFFFFFFFF),
    outline = Color(0xFFC9D0CC),
    divider = Color(0xFFE8ECE9),
    chipNeutral = Color(0xFFE6ECEC),
    radioRingOff = Color(0xFF8A948F),
    warningContainer = Color(0xFFFFF4E0),
    onWarningContainer = Color(0xFF6B4300),
    warningOutline = Color(0xFFF0D3A0),
    error = Color(0xFFB3261E),
    scrim = Color(red = 17, green = 24, blue = 20, alpha = (0.55f * 255).toInt()),
)

val DarkAutoPrefixColors = AutoPrefixColors(
    bgPage = Color(0xFF101515),
    surface = Color(0xFF1C2320),
    surfaceDialog = Color(0xFF232B27),
    ink = Color(0xFFE4EAE6),
    inkSecondary = Color(0xFFC3CCC7),
    inkMuted = Color(0xFF9DA8A2),
    inkFaint = Color(0xFF6F7A74),
    primary = Color(0xFF6FD6CC),
    onPrimary = Color(0xFF042F2C),
    primaryStrong = Color(0xFF99E2D9),
    primaryContainer = Color(0xFF173A38),
    primaryContainerSubtle = Color(0xFF1F3634),
    switchThumbOn = Color(0xFF0B3B37),
    switchTrackOff = Color(0xFF4A544F),
    switchThumbOff = Color(0xFF9DA8A2),
    outline = Color(0xFF4A544F),
    divider = Color(0xFF2A322E),
    chipNeutral = Color(0xFF2A322E),
    radioRingOff = Color(0xFF7F8A84),
    warningContainer = Color(0xFF33270F),
    onWarningContainer = Color(0xFFFFD9A0),
    warningOutline = Color(0xFF5A4420),
    error = Color(0xFFF2B8B5),
    scrim = Color(red = 0, green = 0, blue = 0, alpha = (0.6f * 255).toInt()),
)

val LocalAutoPrefixColors = staticCompositionLocalOf { LightAutoPrefixColors }
