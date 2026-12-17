package link.greendrop.autoprefix.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import link.greendrop.autoprefix.ui.theme.AutoPrefixRadius
import link.greendrop.autoprefix.ui.theme.AutoPrefixSize
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme
import link.greendrop.autoprefix.ui.theme.AutoPrefixType

private val BadgeMinWidth = 56.dp

/** プレフィックス番号のバッジ（docs/design-system/components/PrefixBadge.md）。 */
@Composable
fun PrefixBadge(code: String, modifier: Modifier = Modifier) {
    val colors = AutoPrefixTheme.colors
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = BadgeMinWidth)
            .height(AutoPrefixSize.badge)
            .background(colors.primaryContainer, AutoPrefixRadius.sm)
            .padding(horizontal = AutoPrefixSpacing.space10),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = code, style = AutoPrefixType.label, color = colors.primaryStrong)
    }
}

@ThemePreviews
@Composable
private fun PrefixBadgePreview() {
    PreviewSurface {
        Row(horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space12), verticalAlignment = Alignment.CenterVertically) {
            PrefixBadge("0000")
            PrefixBadge("184")
            PrefixBadge("186")
            PrefixBadge("00000000")
        }
    }
}
