package link.greendrop.autoprefix.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.ui.theme.AutoPrefixRadius
import link.greendrop.autoprefix.ui.theme.AutoPrefixSize
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme
import link.greendrop.autoprefix.ui.theme.AutoPrefixType

/*
 * 追加・編集の画面で使う部品。入力欄、上端のバー、一覧の外に出す行、番号の例。
 */

/** 下の階層の画面の上端（docs/design-system/components/ScreenTopBar.md）。左にアイコンボタン（戻る・閉じる）、右にタイトル。 */
@Composable
fun ScreenTopBar(
    title: String,
    navigationIconRes: Int,
    navigationDescription: String,
    onNavigate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8),
    ) {
        AutoPrefixIconButton(iconRes = navigationIconRes, contentDescription = navigationDescription, onClick = onNavigate)
        Text(
            text = title,
            style = AutoPrefixType.titleScreen,
            color = AutoPrefixTheme.colors.ink,
            modifier = Modifier.semantics { heading() },
        )
    }
}

/**
 * ラベル付きの入力欄（docs/design-system/components/TextField.md）。フォーカス中は primary の太い枠、[error] があるときは error の枠にして文言を出す。
 * [error] がなければ [supporting] を ink-muted で出す。
 */
@Composable
fun AutoPrefixTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    error: String? = null,
    large: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val colors = AutoPrefixTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor = when {
        error != null -> colors.error
        focused -> colors.primary
        else -> colors.outline
    }
    val borderWidth = if (error != null || focused) 2.dp else 1.dp
    val textStyle: TextStyle = (if (large) AutoPrefixType.titleScreen else AutoPrefixType.body)
        .copy(color = colors.ink, fontFeatureSettings = "tnum")
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space6)) {
        Text(text = label, style = AutoPrefixType.section, color = colors.inkSecondary, modifier = Modifier.padding(horizontal = AutoPrefixSpacing.space4))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = textStyle,
            cursorBrush = SolidColor(colors.primary),
            keyboardOptions = keyboardOptions,
            interactionSource = interaction,
            decorationBox = { inner ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = AutoPrefixSize.rowMin)
                        .background(colors.surface, AutoPrefixRadius.md)
                        .border(borderWidth, borderColor, AutoPrefixRadius.md)
                        .padding(horizontal = AutoPrefixSpacing.space16),
                    contentAlignment = Alignment.CenterStart,
                ) { inner() }
            },
        )
        val message = error ?: supporting
        if (message != null) {
            Text(
                text = message,
                style = AutoPrefixType.caption,
                color = if (error != null) colors.error else colors.inkMuted,
                modifier = Modifier.padding(horizontal = AutoPrefixSpacing.space4),
            )
        }
    }
}

/** 一覧の外に置く、タップすると次の画面へ進む行（点線の丸いアイコン、右に矢印）。docs/design-system/components/NavigationRow.md を参照。 */
@Composable
fun NavigationRow(title: String, iconRes: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AutoPrefixTheme.colors
    val dash = colors.outline
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surface, AutoPrefixRadius.lg)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = AutoPrefixSize.rowMin)
            .padding(horizontal = AutoPrefixSpacing.space12, vertical = AutoPrefixSpacing.space10),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space12),
    ) {
        Box(
            modifier = Modifier
                .size(AutoPrefixSize.badge + AutoPrefixSpacing.space8)
                .drawBehind {
                    val stroke = 1.5.dp.toPx()
                    drawCircle(
                        color = dash,
                        radius = (size.minDimension - stroke) / 2,
                        style = Stroke(width = stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))),
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(painter = painterResource(iconRes), contentDescription = null, tint = colors.inkSecondary, modifier = Modifier.size(18.dp))
        }
        Text(text = title, style = AutoPrefixType.bodyLarge.copy(fontWeight = FontWeight.W700), color = colors.ink, modifier = Modifier.weight(1f))
        Icon(
            painter = painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = colors.inkMuted,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** 候補の行（docs/design-system/components/NavigationRow.md）。番号のバッジと名前を左に、「›」を右に出す。[ListGroup] の中に置く。 */
@Composable
fun SuggestionRow(
    name: String,
    code: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
) {
    val colors = AutoPrefixTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .heightIn(min = AutoPrefixSize.rowMin)
                .padding(horizontal = AutoPrefixSpacing.space16, vertical = AutoPrefixSpacing.space10),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space12),
        ) {
            PrefixBadge(code)
            Text(text = name, style = AutoPrefixType.bodyLarge.copy(fontWeight = FontWeight.W700), color = colors.ink, modifier = Modifier.weight(1f))
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = colors.inkMuted,
                modifier = Modifier.size(20.dp),
            )
        }
        if (showDivider) HorizontalDivider(thickness = 1.dp, color = colors.divider)
    }
}

/** 「発信される番号の例」（docs/design-system/components/CallExampleCard.md）。プレフィックスを強調して、元の番号の前に付けた形を見せる。 */
@Composable
fun CallExampleCard(title: String, prefix: String, number: String, modifier: Modifier = Modifier) {
    val colors = AutoPrefixTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.primaryContainer, AutoPrefixRadius.inner)
            .padding(horizontal = AutoPrefixSpacing.space16, vertical = AutoPrefixSpacing.space14),
        verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space4),
    ) {
        Text(text = title, style = AutoPrefixType.overline, color = colors.primaryStrong)
        Row {
            Text(text = prefix, style = AutoPrefixType.titleScreen.copy(fontFeatureSettings = "tnum"), color = colors.primaryStrong)
            Text(text = " $number", style = AutoPrefixType.titleScreen.copy(fontWeight = FontWeight.W400, fontFeatureSettings = "tnum"), color = colors.ink)
        }
    }
}

@ThemePreviews
@Composable
private fun FormComponentsPreview() {
    PreviewSurface {
        ScreenTopBar(title = "プレフィックスの設定", navigationIconRes = R.drawable.ic_arrow_back, navigationDescription = "戻る", onNavigate = {})
        AutoPrefixTextField(label = "表示名", value = "非通知", onValueChange = {})
        AutoPrefixTextField(label = "プレフィックス番号", value = "18", onValueChange = {}, large = true, error = "3桁以上で入力してください")
        AutoPrefixTextField(label = "プレフィックス番号", value = "", onValueChange = {}, large = true, supporting = "数字のみ、3桁以上で入力します")
        CallExampleCard(title = "発信される番号の例", prefix = "184", number = "090-1234-5678")
        NavigationRow(title = "番号を自分で入力", iconRes = R.drawable.ic_edit, onClick = {})
        ListGroup {
            SuggestionRow(name = "非通知", code = "184", onClick = {})
            SuggestionRow(name = "番号通知", code = "186", onClick = {}, showDivider = false)
        }
    }
}
