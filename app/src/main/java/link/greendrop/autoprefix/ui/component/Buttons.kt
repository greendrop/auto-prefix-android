package link.greendrop.autoprefix.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.ui.theme.AutoPrefixRadius
import link.greendrop.autoprefix.ui.theme.AutoPrefixSize
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme
import link.greendrop.autoprefix.ui.theme.AutoPrefixType

/*
 * ボタンの 4 種類とアイコンボタン（docs/design-system/components/Button.md）。
 * 高さはすべて size-touch（44）、角丸は radius-full。画面の主な操作（追加）は AddFab を使う。
 */

/** 塗りのボタン。カードの中の主な操作（「設定する」）。 */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val colors = AutoPrefixTheme.colors
    Button(
        onClick = onClick,
        modifier = modifier.height(AutoPrefixSize.touch),
        enabled = enabled,
        shape = AutoPrefixRadius.full,
        colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
        contentPadding = PaddingValues(horizontal = AutoPrefixSpacing.space16),
    ) {
        Text(text = text, style = AutoPrefixType.section)
    }
}

/** 枠線のボタン。ダイアログのキャンセルなど、取り消しの操作。 */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int? = null,
    enabled: Boolean = true,
) {
    val colors = AutoPrefixTheme.colors
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(AutoPrefixSize.touch),
        enabled = enabled,
        shape = AutoPrefixRadius.full,
        border = BorderStroke(1.dp, colors.outline),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.inkSecondary),
        contentPadding = PaddingValues(start = AutoPrefixSpacing.space14, end = 18.dp),
    ) {
        if (iconRes != null) {
            Icon(painter = painterResource(iconRes), contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(AutoPrefixSpacing.space8))
        }
        Text(text = text, style = AutoPrefixType.label)
    }
}

/** テキストのボタン。補助の操作。 */
@Composable
fun TertiaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    PlainTextButton(text, onClick, AutoPrefixTheme.colors.primary, modifier, enabled)
}

/** 削除などの破壊的な操作のボタン。押したら確認をはさむこと。 */
@Composable
fun DestructiveButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    PlainTextButton(text, onClick, AutoPrefixTheme.colors.error, modifier, enabled)
}

@Composable
private fun PlainTextButton(text: String, onClick: () -> Unit, color: Color, modifier: Modifier, enabled: Boolean) {
    TextButton(
        onClick = onClick,
        modifier = modifier.height(AutoPrefixSize.touch),
        enabled = enabled,
        shape = AutoPrefixRadius.full,
        colors = ButtonDefaults.textButtonColors(contentColor = color),
        contentPadding = PaddingValues(horizontal = AutoPrefixSpacing.space4),
    ) {
        Text(text = text, style = AutoPrefixType.label)
    }
}

/** アイコンだけのボタン（44×44、アイコン 22）。[contentDescription] は必ず付ける。 */
@Composable
fun AutoPrefixIconButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(AutoPrefixSize.touch),
        colors = IconButtonDefaults.iconButtonColors(contentColor = AutoPrefixTheme.colors.inkSecondary),
    ) {
        Icon(painter = painterResource(iconRes), contentDescription = contentDescription, modifier = Modifier.size(AutoPrefixSize.icon))
    }
}

@ThemePreviews
@Composable
private fun ButtonsPreview() {
    PreviewSurface {
        Row(horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8), verticalAlignment = Alignment.CenterVertically) {
            PrimaryButton(text = "設定する", onClick = {})
            SecondaryButton(text = "キャンセル", onClick = {}, iconRes = R.drawable.ic_phone_off)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8), verticalAlignment = Alignment.CenterVertically) {
            TertiaryButton(text = "すべて表示", onClick = {})
            DestructiveButton(text = "このプレフィックスを削除", onClick = {})
        }
        Row(horizontalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8)) {
            AutoPrefixIconButton(iconRes = R.drawable.ic_settings, contentDescription = "アプリの設定", onClick = {})
            AutoPrefixIconButton(iconRes = R.drawable.ic_arrow_back, contentDescription = "戻る", onClick = {})
            AutoPrefixIconButton(iconRes = R.drawable.ic_close, contentDescription = "閉じる", onClick = {})
        }
    }
}
