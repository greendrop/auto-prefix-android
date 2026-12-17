package link.greendrop.autoprefix.ui.theme

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/*
 * デザインシステムの見本帳。Android Studio のプレビューで、ライトとダークのトークンを並べて確認する。
 * アプリの画面からは使わない（リリースビルドでは使われないので最適化で取り除かれる）。
 */

@Preview(name = "ライト", widthDp = 360, heightDp = 1400, showBackground = true)
@Preview(name = "ダーク", widthDp = 360, heightDp = 1400, showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DesignSystemCatalogPreview() {
    AutoPrefixTheme {
        val c = AutoPrefixTheme.colors
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.bgPage)
                .padding(AutoPrefixSpacing.space16),
            verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space20),
        ) {
            CatalogSection("色") {
                ColorRow("bg-page", c.bgPage)
                ColorRow("surface", c.surface)
                ColorRow("surface-dialog", c.surfaceDialog)
                ColorRow("ink", c.ink)
                ColorRow("ink-secondary", c.inkSecondary)
                ColorRow("ink-muted", c.inkMuted)
                ColorRow("ink-faint", c.inkFaint)
                ColorRow("primary", c.primary)
                ColorRow("on-primary", c.onPrimary)
                ColorRow("primary-strong", c.primaryStrong)
                ColorRow("primary-container", c.primaryContainer)
                ColorRow("primary-container-subtle", c.primaryContainerSubtle)
                ColorRow("outline", c.outline)
                ColorRow("divider", c.divider)
                ColorRow("warning-container", c.warningContainer)
                ColorRow("on-warning-container", c.onWarningContainer)
                ColorRow("error", c.error)
            }
            CatalogSection("文字") {
                TypeRow("display", AutoPrefixType.display)
                TypeRow("title-app", AutoPrefixType.titleApp)
                TypeRow("title-screen", AutoPrefixType.titleScreen)
                TypeRow("title-card", AutoPrefixType.titleCard)
                TypeRow("body-large", AutoPrefixType.bodyLarge)
                TypeRow("body", AutoPrefixType.body)
                TypeRow("label 0036", AutoPrefixType.label)
                TypeRow("section", AutoPrefixType.section)
                TypeRow("body-small", AutoPrefixType.bodySmall)
                TypeRow("caption", AutoPrefixType.caption)
                TypeRow("overline", AutoPrefixType.overline)
            }
            CatalogSection("余白") {
                listOf(
                    "space-4" to AutoPrefixSpacing.space4,
                    "space-8" to AutoPrefixSpacing.space8,
                    "space-12" to AutoPrefixSpacing.space12,
                    "space-16" to AutoPrefixSpacing.space16,
                    "space-20" to AutoPrefixSpacing.space20,
                    "space-24" to AutoPrefixSpacing.space24,
                    "space-40" to AutoPrefixSpacing.space40,
                ).forEach { (name, value) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(value).height(12.dp).background(c.primary))
                        Text(name, style = AutoPrefixType.caption, color = c.inkMuted, modifier = Modifier.padding(start = AutoPrefixSpacing.space8))
                    }
                }
            }
            CatalogSection("角丸") {
                Row(horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space12)) {
                    RadiusSample("sm", AutoPrefixRadius.sm)
                    RadiusSample("md", AutoPrefixRadius.md)
                    RadiusSample("lg", AutoPrefixRadius.lg)
                    RadiusSample("xl", AutoPrefixRadius.xl)
                    RadiusSample("full", AutoPrefixRadius.full)
                }
            }
        }
    }
}

@Composable
private fun CatalogSection(title: String, content: @Composable () -> Unit) {
    val c = AutoPrefixTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8)) {
        Text(title, style = AutoPrefixType.section, color = c.inkSecondary)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.surface, AutoPrefixRadius.lg)
                .padding(AutoPrefixSpacing.space14),
            verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8),
        ) { content() }
    }
}

@Composable
private fun ColorRow(name: String, color: Color) {
    val c = AutoPrefixTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(28.dp)
                .background(color, RoundedCornerShape(8.dp))
                .border(1.dp, c.divider, RoundedCornerShape(8.dp)),
        )
        Text(name, style = AutoPrefixType.body, color = c.ink, modifier = Modifier.padding(start = AutoPrefixSpacing.space12))
    }
}

@Composable
private fun TypeRow(name: String, style: TextStyle) {
    Text("$name あいう", style = style, color = AutoPrefixTheme.colors.ink)
}

@Composable
private fun RadiusSample(name: String, shape: Shape) {
    val c = AutoPrefixTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(44.dp).background(c.primaryContainer, shape))
        Text(name, style = AutoPrefixType.caption, color = c.inkMuted)
    }
}
