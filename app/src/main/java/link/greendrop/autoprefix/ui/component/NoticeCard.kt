package link.greendrop.autoprefix.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.ui.theme.AutoPrefixRadius
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme
import link.greendrop.autoprefix.ui.theme.AutoPrefixType

/**
 * アプリが期待どおりに動かない状態を知らせるカード（docs/design-system/components/NoticeCard.md）。
 * 中に設定項目を 1 つ置き、[actionLabel] のボタンで設定へ進む。
 */
@Composable
fun NoticeCard(
    title: String,
    description: String,
    itemLabel: String,
    itemStatus: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AutoPrefixTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(AutoPrefixRadius.lg)
            .background(colors.warningContainer)
            .border(1.dp, colors.warningOutline, AutoPrefixRadius.lg)
            .padding(AutoPrefixSpacing.space16),
        verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space12),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space10)) {
            Icon(
                painter = painterResource(R.drawable.ic_warning),
                contentDescription = null,
                tint = colors.onWarningContainer,
                modifier = Modifier.size(22.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space4)) {
                Text(
                    text = title,
                    style = AutoPrefixType.titleCard,
                    color = colors.onWarningContainer,
                    modifier = Modifier.semantics { heading() },
                )
                Text(text = description, style = AutoPrefixType.bodySmall, color = colors.onWarningContainer)
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AutoPrefixRadius.inner)
                .background(colors.surface)
                .padding(
                    start = AutoPrefixSpacing.space14,
                    end = AutoPrefixSpacing.space12,
                    top = AutoPrefixSpacing.space10,
                    bottom = AutoPrefixSpacing.space10,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space12),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space2),
            ) {
                Text(text = itemLabel, style = AutoPrefixType.section.copy(fontWeight = FontWeight.W500), color = colors.ink)
                Text(
                    text = itemStatus,
                    style = AutoPrefixType.caption.copy(fontWeight = FontWeight.W700),
                    color = colors.onWarningContainer,
                )
            }
            PrimaryButton(text = actionLabel, onClick = onAction)
        }
    }
}

@ThemePreviews
@Composable
private fun NoticeCardPreview() {
    PreviewSurface {
        NoticeCard(
            title = "まだプレフィックスを付けられません",
            description = "発信の転送アプリに設定されるまで、発信はプレフィックスなしで行われます",
            itemLabel = "発信の転送アプリ",
            itemStatus = "未設定",
            actionLabel = "設定する",
            onAction = {},
        )
    }
}
