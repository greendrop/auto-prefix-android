package link.greendrop.autoprefix.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.ui.theme.AutoPrefixRadius
import link.greendrop.autoprefix.ui.theme.AutoPrefixSize
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme
import link.greendrop.autoprefix.ui.theme.AutoPrefixType

private val OptionMinHeight = 56.dp
private val BadgeMinWidth = 56.dp
private val ClockIconSize = 18.dp
private val DashWidth = 1.dp

/**
 * 発信時の選択ダイアログの候補（docs/design-system/components/DialogOption.md）。
 * タップするとすぐに、そのプレフィックスを付けて発信する。
 * 一覧と同じ「番号のバッジ＋表示名」の 1 行にする。
 *
 * @param code バッジに出すプレフィックスの番号。
 * @param label 読み上げの文言（「〇〇で発信」）。
 */
@Composable
fun DialogOption(
    name: String,
    code: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
) {
    val colors = AutoPrefixTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        OptionRow(
            name = name,
            label = label,
            onClick = onClick,
            background = colors.surfaceDialog,
            fill = null,
        ) {
            PrefixBadge(code)
        }
        if (showDivider) DialogDivider()
    }
}

/**
 * 「プレフィックスなし」の候補。時間切れのときの既定の動作として見せる
 * （点線のバッジ・時計アイコン・薄い背景）。背景は [fillProgress] の分だけ左から満ちる。
 *
 * @param fillProgress 満ちた割合（0 = 始まり、1 = 時間切れ）。毎フレーム変わるので、読み上げには出さない。
 */
@Composable
fun DialogNoPrefixOption(
    name: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fillProgress: () -> Float = { 0f },
) {
    val colors = AutoPrefixTheme.colors
    val dashColor = colors.primaryStrong
    Column(modifier = modifier.fillMaxWidth()) {
        OptionRow(
            name = name,
            label = label,
            onClick = onClick,
            background = colors.primaryContainerSubtle,
            fill = fillProgress,
        ) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = BadgeMinWidth)
                    .height(AutoPrefixSize.badge)
                    .drawBehind {
                        val stroke = Stroke(
                            width = DashWidth.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())),
                        )
                        // 番号のバッジ（PrefixBadge）と同じ角丸にする。
                        val outline = AutoPrefixRadius.sm.createOutline(size, layoutDirection, this)
                        drawOutline(outline, color = dashColor, style = stroke)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_clock),
                    contentDescription = null,
                    tint = dashColor,
                    modifier = Modifier.size(ClockIconSize),
                )
            }
        }
    }
}

@Composable
private fun OptionRow(
    name: String,
    label: String,
    onClick: () -> Unit,
    background: Color,
    fill: (() -> Float)?,
    leading: @Composable () -> Unit,
) {
    val colors = AutoPrefixTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = OptionMinHeight)
            .background(if (fill == null) background else colors.surfaceDialog)
            .then(
                if (fill == null) {
                    Modifier
                } else {
                    Modifier.drawBehind {
                        drawRect(background, size = Size(size.width * fill().coerceIn(0f, 1f), size.height))
                    }
                },
            )
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = label }
            .padding(
                start = AutoPrefixSpacing.space24,
                end = AutoPrefixSpacing.space20,
                top = AutoPrefixSpacing.space8,
                bottom = AutoPrefixSpacing.space8,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space14),
    ) {
        leading()
        Text(text = name, style = AutoPrefixType.bodyLarge, color = colors.ink, modifier = Modifier.weight(1f))
    }
}

/** 選択ダイアログの区切り線（`divider` の 1px）。見出しと候補の境目にも使う。 */
@Composable
fun DialogDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier = modifier, thickness = 1.dp, color = AutoPrefixTheme.colors.divider)
}

@ThemePreviews
@Composable
private fun DialogOptionPreview() {
    PreviewSurface {
        Column(
            modifier = Modifier
                .clip(AutoPrefixRadius.xl)
                .background(AutoPrefixTheme.colors.surfaceDialog),
        ) {
            DialogOption(name = "通話サービスA", code = "0000", label = "通話サービスAで発信", onClick = {})
            DialogOption(name = "番号を通知しない", code = "184", label = "番号を通知しないで発信", onClick = {})
            DialogNoPrefixOption(
                name = "プレフィックスなし",
                label = "プレフィックスなしで発信",
                onClick = {},
                fillProgress = { 0.4f },
            )
        }
    }
}
