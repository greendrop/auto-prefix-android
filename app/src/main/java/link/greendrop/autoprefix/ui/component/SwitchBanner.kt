package link.greendrop.autoprefix.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import link.greendrop.autoprefix.ui.theme.AutoPrefixRadius
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme
import link.greendrop.autoprefix.ui.theme.AutoPrefixType

/**
 * 一覧の一番上の、アプリ全体の動きを切り替える帯（docs/design-system/components/SwitchBanner.md）。
 * 帯全体がスイッチとして働く。
 */
@Composable
fun SwitchBanner(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AutoPrefixTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(AutoPrefixRadius.lg)
            .background(if (checked) colors.primary else colors.surface)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = 18.dp, vertical = AutoPrefixSpacing.space16),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space14),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space4),
        ) {
            Text(text = title, style = AutoPrefixType.titleCard, color = if (checked) colors.onPrimary else colors.ink)
            Text(
                text = description,
                style = AutoPrefixType.bodySmall,
                color = if (checked) colors.onPrimary else colors.inkMuted,
                modifier = Modifier.alpha(if (checked) 0.92f else 1f),
            )
        }
        // 帯全体が切り替えを受けるので、スイッチは表示だけにする。
        AutoPrefixSwitch(checked = checked, onCheckedChange = null, size = SwitchSize.Large, inverted = checked)
    }
}

@ThemePreviews
@Composable
private fun SwitchBannerPreview() {
    PreviewSurface {
        SwitchBanner(
            title = "発信時に選択ダイアログを表示",
            description = "標準の電話アプリで発信すると、ここで選んだ候補が表示されます",
            checked = true,
            onCheckedChange = {},
        )
        SwitchBanner(
            title = "発信時に選択ダイアログを表示",
            description = "オフのときは、プレフィックスを付けずにそのまま発信します",
            checked = false,
            onCheckedChange = {},
        )
    }
}
