package link.greendrop.autoprefix.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.ui.theme.AutoPrefixRadius
import link.greendrop.autoprefix.ui.theme.AutoPrefixSize
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme
import link.greendrop.autoprefix.ui.theme.AutoPrefixType

/*
 * 設定画面と診断画面で使う部品。設定の行、3 択の切り替え、スイッチのカード、記録の行、空の表示。
 */

/** 設定の行の右端。 */
sealed interface SettingsTrailing {
    /** 次の画面へ進む。 */
    data object Chevron : SettingsTrailing

    /** ブラウザなど、アプリの外で開く。 */
    data object External : SettingsTrailing

    /** 選んでいる行の印。 */
    data object Check : SettingsTrailing

    /** 値を見せるだけ（タップできない行）。 */
    data class Value(val text: String) : SettingsTrailing
}

/**
 * [ListGroup] の中に置く設定の行（docs/design-system/components/SettingsRow.md）。[onClick] が null のときは、タップできない行になる。
 *
 * @param subtitle 名前の下の説明や現在の値。
 * @param leadingIconRes 左のアイコン。
 */
@Composable
fun SettingsRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIconRes: Int? = null,
    trailing: SettingsTrailing? = null,
    onClick: (() -> Unit)? = null,
    showDivider: Boolean = true,
) {
    val colors = AutoPrefixTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
                .heightIn(min = AutoPrefixSize.rowMin)
                .padding(horizontal = AutoPrefixSpacing.space16, vertical = AutoPrefixSpacing.space10),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space12),
        ) {
            if (leadingIconRes != null) {
                Icon(
                    painter = painterResource(leadingIconRes),
                    contentDescription = null,
                    tint = colors.inkSecondary,
                    modifier = Modifier.size(AutoPrefixSize.icon),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space2)) {
                Text(text = title, style = AutoPrefixType.bodyLarge, color = colors.ink)
                if (subtitle != null) {
                    Text(text = subtitle, style = AutoPrefixType.bodySmall, color = colors.inkMuted)
                }
            }
            when (trailing) {
                SettingsTrailing.Chevron -> TrailingIcon(R.drawable.ic_chevron_right)
                SettingsTrailing.External -> TrailingIcon(R.drawable.ic_open_external)
                SettingsTrailing.Check -> Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(20.dp),
                )
                is SettingsTrailing.Value -> Text(text = trailing.text, style = AutoPrefixType.bodySmall, color = colors.inkMuted)
                null -> Unit
            }
        }
        if (showDivider) HorizontalDivider(thickness = 1.dp, color = colors.divider)
    }
}

@Composable
private fun TrailingIcon(iconRes: Int) {
    Icon(
        painter = painterResource(iconRes),
        contentDescription = null,
        tint = AutoPrefixTheme.colors.inkMuted,
        modifier = Modifier.size(20.dp),
    )
}

/**
 * 名前とアイコンの下に、3 つほどの選択肢を横に並べて 1 つ選ぶ行（docs/design-system/components/SegmentedRow.md）。
 * 選んでいる項目は `primary-container` の面にする。
 */
@Composable
fun SegmentedRow(
    title: String,
    leadingIconRes: Int,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
) {
    val colors = AutoPrefixTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(horizontal = AutoPrefixSpacing.space16, vertical = AutoPrefixSpacing.space12),
            verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space10),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space12)) {
                Icon(
                    painter = painterResource(leadingIconRes),
                    contentDescription = null,
                    tint = colors.inkSecondary,
                    modifier = Modifier.size(AutoPrefixSize.icon),
                )
                Text(text = title, style = AutoPrefixType.bodyLarge, color = colors.ink)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .clip(AutoPrefixRadius.full)
                    .border(1.dp, colors.outline, AutoPrefixRadius.full)
                    .selectableGroup(),
            ) {
                options.forEachIndexed { index, label ->
                    val selected = index == selectedIndex
                    if (index > 0) Box(Modifier.fillMaxHeight().width(1.dp).background(colors.outline))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = AutoPrefixSize.touch)
                            .background(if (selected) colors.primaryContainer else Color.Transparent)
                            .selectable(selected = selected, role = Role.RadioButton, onClick = { onSelect(index) }),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = AutoPrefixType.section,
                            color = if (selected) colors.primaryStrong else colors.inkSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
        if (showDivider) HorizontalDivider(thickness = 1.dp, color = colors.divider)
    }
}

/** 名前と説明を左に、スイッチを右に置いた白いカード（docs/design-system/components/SwitchCard.md）。カード全体がスイッチとして働く。 */
@Composable
fun SwitchCard(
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
            .background(colors.surface)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = 18.dp, vertical = AutoPrefixSpacing.space16),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space14),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space4)) {
            Text(text = title, style = AutoPrefixType.titleCard, color = colors.ink)
            Text(text = description, style = AutoPrefixType.bodySmall, color = colors.inkMuted)
        }
        AutoPrefixSwitch(checked = checked, onCheckedChange = null, size = SwitchSize.Large)
    }
}

/** 記録の行の右上の印の色合い。 */
enum class LogChipTone {
    /** プレフィックスを付けた。 */
    Positive,

    /** 付けなかった、取りやめた。 */
    Neutral,

    /** 応答が遅い。 */
    Warning,
}

/** 診断の記録の小さな印（「付与」「そのまま」「遅い」）。 */
@Composable
fun LogChip(text: String, tone: LogChipTone, modifier: Modifier = Modifier) {
    val colors = AutoPrefixTheme.colors
    val (container, content) = when (tone) {
        LogChipTone.Positive -> colors.primaryContainer to colors.primaryStrong
        LogChipTone.Neutral -> colors.chipNeutral to colors.inkSecondary
        LogChipTone.Warning -> colors.warningContainer to colors.onWarningContainer
    }
    Text(
        text = text,
        style = AutoPrefixType.overline,
        color = content,
        modifier = modifier
            .background(container, AutoPrefixRadius.xs)
            .padding(horizontal = AutoPrefixSpacing.space8, vertical = AutoPrefixSpacing.space4),
    )
}

/**
 * 診断の記録 1 件（docs/design-system/components/DiagnosticLogRow.md）。上に日時と伏せた番号と結果の印、下に理由と応答時間。
 *
 * @param slowLabel 応答が遅かったときの印。遅くなければ null。
 */
@Composable
fun DiagnosticLogRow(
    time: String,
    number: String,
    result: String,
    resultTone: LogChipTone,
    reason: String,
    elapsed: String,
    modifier: Modifier = Modifier,
    slowLabel: String? = null,
) {
    val colors = AutoPrefixTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surface, AutoPrefixRadius.md)
            .padding(horizontal = AutoPrefixSpacing.space16, vertical = AutoPrefixSpacing.space12),
        verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space4),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space12)) {
            Text(text = time, style = AutoPrefixType.label, color = colors.ink)
            Text(text = number, style = AutoPrefixType.body.copy(fontFeatureSettings = "tnum"), color = colors.inkSecondary, modifier = Modifier.weight(1f))
            LogChip(text = result, tone = resultTone)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8)) {
            Text(text = reason, style = AutoPrefixType.bodySmall, color = colors.inkMuted, modifier = Modifier.weight(1f))
            Text(text = elapsed, style = AutoPrefixType.bodySmall.copy(fontFeatureSettings = "tnum"), color = colors.inkMuted)
            if (slowLabel != null) LogChip(text = slowLabel, tone = LogChipTone.Warning)
        }
    }
}

/** 中身がないときの表示（docs/design-system/components/EmptyStateCard.md）。白いカードに、アイコン・見出し・補足を中央に置く。 */
@Composable
fun EmptyStateCard(title: String, iconRes: Int, modifier: Modifier = Modifier, description: String? = null) {
    val colors = AutoPrefixTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surface, AutoPrefixRadius.lg)
            .padding(horizontal = AutoPrefixSpacing.space24, vertical = AutoPrefixSpacing.space28),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8),
    ) {
        Icon(painter = painterResource(iconRes), contentDescription = null, tint = colors.inkSecondary, modifier = Modifier.size(AutoPrefixSize.icon + AutoPrefixSpacing.space8))
        Text(text = title, style = AutoPrefixType.bodyLarge.copy(fontWeight = FontWeight.W700), color = colors.ink)
        if (description != null) {
            Text(text = description, style = AutoPrefixType.bodySmall, color = colors.inkMuted, textAlign = TextAlign.Center)
        }
    }
}

@ThemePreviews
@Composable
private fun SettingsComponentsPreview() {
    PreviewSurface {
        ListGroup {
            SettingsRow(title = "言語", subtitle = "システムのデフォルト（日本語）", leadingIconRes = R.drawable.ic_language, trailing = SettingsTrailing.Chevron)
            SegmentedRow(title = "テーマ", leadingIconRes = R.drawable.ic_theme, options = listOf("システム", "ライト", "ダーク"), selectedIndex = 0, onSelect = {})
        }
        ListGroup {
            SettingsRow(title = "利用規約", trailing = SettingsTrailing.External, onClick = {})
            SettingsRow(title = "バージョン", trailing = SettingsTrailing.Value("1.0 (1)"), showDivider = false)
        }
        SwitchCard(title = "判定を記録する", description = "オフのときは記録しません。記録は端末の中だけに残り、外部には送られません", checked = true, onCheckedChange = {})
        DiagnosticLogRow(time = "12/16 22:41:05", number = "*******5678", result = "付与", resultTone = LogChipTone.Positive, reason = "選択：184", elapsed = "12ms")
        DiagnosticLogRow(
            time = "12/16 21:10:32", number = "*******1234", result = "そのまま", resultTone = LogChipTone.Neutral,
            reason = "応答が遅い", elapsed = "143ms", slowLabel = "遅い",
        )
        EmptyStateCard(title = "記録はありません", iconRes = R.drawable.ic_log_empty, description = "「判定を記録する」をオンにすると、ここに表示されます")
    }
}
