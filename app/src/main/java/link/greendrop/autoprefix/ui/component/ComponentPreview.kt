package link.greendrop.autoprefix.ui.component

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme

/** 部品のプレビューを、ライトとダークの両方で出す。 */
@Preview(name = "ライト", widthDp = 390, showBackground = true, backgroundColor = 0xFFF4F7F7)
@Preview(
    name = "ダーク",
    widthDp = 390,
    showBackground = true,
    backgroundColor = 0xFF101515,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
internal annotation class ThemePreviews

/** プレビュー用の台。テーマを当て、画面の背景の上に縦に並べる。 */
@Composable
internal fun PreviewSurface(content: @Composable ColumnScope.() -> Unit) {
    AutoPrefixTheme {
        Column(
            modifier = Modifier
                .background(AutoPrefixTheme.colors.bgPage)
                .padding(AutoPrefixSpacing.space16),
            verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space16),
            content = content,
        )
    }
}
