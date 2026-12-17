package link.greendrop.autoprefix.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.ui.theme.AutoPrefixRadius
import link.greendrop.autoprefix.ui.theme.AutoPrefixSize
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme
import link.greendrop.autoprefix.ui.theme.AutoPrefixType

/** セクションの見出しと、右端のヒント（「長押しで並べ替え」など）。 */
@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, hint: String? = null) {
    val colors = AutoPrefixTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AutoPrefixSpacing.space4),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = title, style = AutoPrefixType.section, color = colors.inkSecondary)
        if (hint != null) {
            Text(text = hint, style = AutoPrefixType.caption, color = colors.inkMuted)
        }
    }
}

/** 行をまとめる角丸の面。行の区切り線は各行が持つ。 */
@Composable
fun ListGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(AutoPrefixRadius.lg)
            .background(AutoPrefixTheme.colors.surface),
        content = content,
    )
}

/**
 * 一覧画面のプレフィックスの行（docs/design-system/components/ListRow.md）。
 * 行をタップすると [onClick]、スイッチで [onEnabledChange]。並べ替えは呼び出し側で長押しを扱う。
 */
@Composable
fun PrefixListRow(
    code: String,
    name: String,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
) {
    val colors = AutoPrefixTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = AutoPrefixSize.rowMin)
                .clickable(onClick = onClick)
                .padding(
                    start = AutoPrefixSpacing.space10,
                    end = AutoPrefixSpacing.space14,
                    top = AutoPrefixSpacing.space10,
                    bottom = AutoPrefixSpacing.space10,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space12),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_drag_handle),
                contentDescription = null,
                tint = colors.inkFaint,
                modifier = Modifier.size(20.dp),
            )
            PrefixBadge(code)
            Text(
                text = name,
                style = AutoPrefixType.body,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            AutoPrefixSwitch(checked = enabled, onCheckedChange = onEnabledChange)
        }
        if (showDivider) {
            HorizontalDivider(thickness = 1.dp, color = colors.divider)
        }
    }
}

@ThemePreviews
@Composable
private fun PrefixListRowPreview() {
    PreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8)) {
            SectionHeader(title = "ダイアログに出すプレフィックス", hint = "長押しで並べ替え")
            ListGroup {
                PrefixListRow(code = "0000", name = "通話サービスA", enabled = true, onEnabledChange = {}, onClick = {})
                PrefixListRow(code = "184", name = "番号を通知しない", enabled = true, onEnabledChange = {}, onClick = {})
                PrefixListRow(
                    code = "186",
                    name = "番号を通知する（とても長い名前の場合は省略される）",
                    enabled = false,
                    onEnabledChange = {},
                    onClick = {},
                    showDivider = false,
                )
            }
        }
    }
}
