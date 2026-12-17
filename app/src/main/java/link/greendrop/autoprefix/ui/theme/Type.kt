// docs/design-system/tokens.json と同じ値。トークンを変えたら、ここも合わせて直す。
package link.greendrop.autoprefix.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/** 文字のスタイル。書体はシステムの日本語フォント（デザインは Noto Sans JP）。 */
object AutoPrefixType {
    /** 初回セットアップの大見出し。 */
    val display = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.W700, lineHeight = 1.4.em)
    /** 一覧画面のアプリ名（トップの見出し）。 */
    val titleApp = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.W700)
    /** 下の階層の画面名、ダイアログのタイトル。 */
    val titleScreen = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.W700)
    /** カードやスイッチ帯の見出し、主要なボタンの文字。 */
    val titleCard = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.W700)
    /** 設定画面・ダイアログの選択肢の名前。 */
    val bodyLarge = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.W500)
    /** リスト項目の名前、入力欄の文字。 */
    val body = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.W500)
    /** FAB・テキストボタンの文字、プレフィックス番号（数字は等幅）。 */
    val label = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.W700, fontFeatureSettings = "tnum")
    /** セクションの見出し（h2）。色は ink-secondary。 */
    val section = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.W700)
    /** 説明文。長い説明は行間 1.6。色は ink-muted。 */
    val bodySmall = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.W400, lineHeight = 1.5.em)
    /** ヒント・補足（「長押しで並べ替え」など）。色は ink-muted。 */
    val caption = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.W400)
    /** ライセンス名など小さなラベル。 */
    val overline = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.W700)
}

/** Material 3 の部品が使う文字。デザインシステムのスタイルに合わせる。 */
val Typography = Typography(
    titleLarge = AutoPrefixType.titleApp,
    titleMedium = AutoPrefixType.titleScreen,
    titleSmall = AutoPrefixType.titleCard,
    bodyLarge = AutoPrefixType.bodyLarge,
    bodyMedium = AutoPrefixType.body,
    bodySmall = AutoPrefixType.bodySmall,
    labelLarge = AutoPrefixType.label,
    labelMedium = AutoPrefixType.section,
    labelSmall = AutoPrefixType.caption,
)
