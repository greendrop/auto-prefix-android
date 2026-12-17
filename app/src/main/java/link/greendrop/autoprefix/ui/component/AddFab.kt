package link.greendrop.autoprefix.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.ui.theme.AutoPrefixRadius
import link.greendrop.autoprefix.ui.theme.AutoPrefixSize
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme
import link.greendrop.autoprefix.ui.theme.AutoPrefixType

private val FabPadding = PaddingValues(start = 18.dp, end = 22.dp)

/**
 * 画面の主な操作（プレフィックスの追加）のボタン（docs/design-system/components/Fab.md）。
 * 置く位置（右から space16、下から space24）は呼び出し側で決める。
 */
@Composable
fun AddFab(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AutoPrefixTheme.colors
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(AutoPrefixSize.fab)
            .shadow(elevation = 6.dp, shape = AutoPrefixRadius.fab, clip = false),
        shape = AutoPrefixRadius.fab,
        color = colors.primary,
        contentColor = colors.onPrimary,
    ) {
        Row(
            modifier = Modifier.padding(FabPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_add),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
            Text(text = text, style = AutoPrefixType.label)
        }
    }
}

@ThemePreviews
@Composable
private fun AddFabPreview() {
    PreviewSurface {
        AddFab(text = "追加", onClick = {})
    }
}
