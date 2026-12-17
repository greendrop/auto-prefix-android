package link.greendrop.autoprefix.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.ui.theme.AutoPrefixRadius
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme
import link.greendrop.autoprefix.ui.theme.AutoPrefixType

private val OptionMinHeight = 64.dp
private val CallIconCircle = 40.dp
private val NoteIconSize = 16.dp

/**
 * 発信時の選択ダイアログの候補（docs/design-system/components/DialogOption.md）。
 * タップするとすぐに、そのプレフィックスを付けて発信する。
 *
 * @param preview 発信する番号のプレビュー（プレフィックス＋番号）。
 * @param label 読み上げの文言（「〇〇で発信」）。あとに [previewDescription] を続けて読み上げる。
 * @param previewDescription プレビューの読み上げ。伏せ字（*）を含む [preview] をそのまま読ませないときに渡す。
 */
@Composable
fun DialogOption(
    name: String,
    preview: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    showDivider: Boolean = true,
    previewDescription: String = preview,
) {
    val colors = AutoPrefixTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = OptionMinHeight)
                .background(if (selected) colors.primaryContainerSubtle else colors.surfaceDialog)
                .clickable(role = Role.Button, onClick = onClick)
                .semantics(mergeDescendants = true) { contentDescription = "$label $previewDescription" }
                .padding(
                    start = AutoPrefixSpacing.space24,
                    end = AutoPrefixSpacing.space20,
                    top = AutoPrefixSpacing.space12,
                    bottom = AutoPrefixSpacing.space12,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space14),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space2),
            ) {
                Text(text = name, style = AutoPrefixType.bodyLarge, color = colors.ink)
                Text(
                    text = preview,
                    style = AutoPrefixType.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = colors.inkMuted,
                )
            }
            Box(
                modifier = Modifier
                    .size(CallIconCircle)
                    .background(colors.primaryContainer, AutoPrefixRadius.full),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_phone_line),
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        if (showDivider) {
            DialogDivider()
        }
    }
}

/** 選択ダイアログの区切り線（`divider` の 1px）。見出しと候補、候補と注意書きの境目にも使う。 */
@Composable
fun DialogDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier = modifier, thickness = 1.dp, color = AutoPrefixTheme.colors.divider)
}

/** 選択ダイアログの注意書き（時計のアイコン付き。「選ばない場合は…」）。 */
@Composable
fun DialogNote(text: String, modifier: Modifier = Modifier) {
    val colors = AutoPrefixTheme.colors
    Row(
        modifier = modifier.padding(horizontal = AutoPrefixSpacing.space24),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_clock),
            contentDescription = null,
            tint = colors.primaryStrong,
            modifier = Modifier.size(NoteIconSize),
        )
        Text(
            text = text,
            style = AutoPrefixType.bodySmall.copy(fontWeight = FontWeight.W500),
            color = colors.primaryStrong,
        )
    }
}

/**
 * 選択ダイアログの上端の、残り時間のバー。
 * @param remaining 残りの割合（1 = 始まり、0 = 時間切れ）。
 * @param description 読み上げの文言（「残り時間（約3.5秒）」）。
 */
@Composable
fun CountdownBar(remaining: Float, description: String, modifier: Modifier = Modifier) {
    val colors = AutoPrefixTheme.colors
    val value = remaining.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .background(colors.chipNeutral)
            .semantics {
                // 毎フレーム変わる進捗は公開しない。TalkBack のイベントで選択肢の読み上げを妨げないため。
                contentDescription = description
            },
    ) {
        Box(
            Modifier
                .fillMaxWidth(value)
                .fillMaxHeight()
                .background(colors.primary),
        )
    }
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
            CountdownBar(remaining = 0.6f, description = "残り時間")
            DialogOption(
                name = "通話サービスA",
                preview = "0000 090-0000-0000",
                label = "通話サービスAで発信",
                onClick = {},
                selected = true,
            )
            DialogOption(
                name = "番号を通知しない",
                preview = "184 090-0000-0000",
                label = "番号を通知しないで発信",
                onClick = {},
                showDivider = false,
            )
        }
    }
}
