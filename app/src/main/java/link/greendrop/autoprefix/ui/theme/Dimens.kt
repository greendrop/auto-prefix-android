// docs/design-system/tokens.json と同じ値。トークンを変えたら、ここも合わせて直す。
package link.greendrop.autoprefix.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** 余白。名前は dp の値そのもの（space16 = 16.dp）。 */
object AutoPrefixSpacing {
    /** ごく小さな間隔（ラベルと値の縦の間）。 */
    val space2 = 2.dp
    /** タイトルと説明の間、見出し行の左右の内側。 */
    val space4 = 4.dp
    /** アイコンと文字の間（小）。 */
    val space6 = 6.dp
    /** リストの見出しとカードの間、ボタン内のアイコンと文字。 */
    val space8 = 8.dp
    /** バッジの左右の内側、行の左の内側。 */
    val space10 = 10.dp
    /** 行の中の要素の間、ヘッダーの右の内側。 */
    val space12 = 12.dp
    /** 行の右の内側、カード内の要素の間。 */
    val space14 = 14.dp
    /** 画面の左右の余白、FAB の右の位置。 */
    val space16 = 16.dp
    /** セクション同士の間、ヘッダーの上と左。 */
    val space20 = 20.dp
    /** FAB の下の位置、セットアップ画面の左右の余白。 */
    val space24 = 24.dp
    /** 大きなまとまりの間。 */
    val space28 = 28.dp
    /** セットアップ画面の上下の大きな余白。 */
    val space40 = 40.dp
}

/** 角丸。 */
object AutoPrefixRadius {
    /** 診断ログのラベル。 */
    val xs = RoundedCornerShape(8.dp)
    /** プレフィックス番号のバッジ。 */
    val sm = RoundedCornerShape(10.dp)
    /** 入力欄、小さめのカード。 */
    val md = RoundedCornerShape(16.dp)
    /** 角丸カードの内側に入れる面（注意カードの中の設定項目など）。 */
    val inner = RoundedCornerShape(14.dp)
    /** FAB（追加ボタン）。 */
    val fab = RoundedCornerShape(18.dp)
    /** カード・リストのまとまり・メインのスイッチ帯。 */
    val lg = RoundedCornerShape(20.dp)
    /** ダイアログ。 */
    val xl = RoundedCornerShape(28.dp)
    /** スイッチ、つまみ、丸いアイコンボタン（高さの半分の角丸）。 */
    val full = CircleShape
}

/** 大きさ。 */
object AutoPrefixSize {
    /** タップできる最小の大きさ。アイコンボタン、テキストボタンの高さ。 */
    val touch = 44.dp
    /** リストの行の最小の高さ。 */
    val rowMin = 56.dp
    /** FAB の高さ。 */
    val fab = 56.dp
    /** プレフィックス番号のバッジの高さ（最小幅は 56px）。 */
    val badge = 36.dp
    /** ヘッダーのアイコン。線の太さは 1.8。 */
    val icon = 22.dp
    /** メインのスイッチの幅（高さ 32px、つまみ 24px）。小さいスイッチは 44×26、つまみ 20。 */
    val switchW = 52.dp
}
