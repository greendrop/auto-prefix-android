package link.greendrop.autoprefix.ui.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import link.greendrop.autoprefix.ui.theme.AutoPrefixRadius
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme

/** スイッチの大きさ。大はスイッチ帯、小はリストの行で使う。 */
enum class SwitchSize(val width: Dp, val height: Dp, val thumb: Dp, val inset: Dp) {
    Large(width = 52.dp, height = 32.dp, thumb = 24.dp, inset = 4.dp),
    Small(width = 44.dp, height = 26.dp, thumb = 20.dp, inset = 3.dp),
}

/**
 * オン／オフのスイッチ（docs/design-system/components/Switch.md）。
 *
 * @param onCheckedChange null のときは表示だけ（行全体をタップで切り替える場合など）。
 * @param inverted `primary` の面の上に置くとき true（スイッチ帯）。トラックとつまみの色を反転する。
 */
@Composable
fun AutoPrefixSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    size: SwitchSize = SwitchSize.Small,
    inverted: Boolean = false,
    enabled: Boolean = true,
) {
    val colors = AutoPrefixTheme.colors
    val track = when {
        checked && inverted -> colors.onPrimary
        checked -> colors.primary
        else -> colors.switchTrackOff
    }
    val thumb = when {
        checked && inverted -> colors.primary
        checked -> colors.switchThumbOn
        else -> colors.switchThumbOff
    }
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) size.width - size.thumb - size.inset else size.inset,
        label = "thumbOffset",
    )
    val toggle = if (onCheckedChange != null) {
        Modifier.toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .then(toggle)
            .size(width = size.width, height = size.height)
            .background(track, AutoPrefixRadius.full),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .offset(x = thumbOffset)
                .size(size.thumb)
                .background(thumb, AutoPrefixRadius.full),
        )
    }
}

@ThemePreviews
@Composable
private fun AutoPrefixSwitchPreview() {
    PreviewSurface {
        Row(horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space16)) {
            AutoPrefixSwitch(checked = true, onCheckedChange = {}, size = SwitchSize.Large)
            AutoPrefixSwitch(checked = false, onCheckedChange = {}, size = SwitchSize.Large)
            AutoPrefixSwitch(checked = true, onCheckedChange = {})
            AutoPrefixSwitch(checked = false, onCheckedChange = {})
        }
    }
}
