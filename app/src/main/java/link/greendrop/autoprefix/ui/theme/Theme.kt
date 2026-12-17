package link.greendrop.autoprefix.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import link.greendrop.autoprefix.settings.ThemeMode

/**
 * アプリのテーマ。色・文字は docs/design-system のデザインシステムに従う。
 * ブランドの色を保つため、Android 12 以降の壁紙の色（ダイナミックカラー）は使わない。
 */
@Composable
fun AutoPrefixTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkAutoPrefixColors else LightAutoPrefixColors
    CompositionLocalProvider(LocalAutoPrefixColors provides colors) {
        MaterialTheme(
            colorScheme = colors.toColorScheme(darkTheme),
            typography = Typography,
            content = content,
        )
    }
}

/** 選んだ配色で、暗い配色にするか。[ThemeMode.SYSTEM] は端末の設定に合わせる。 */
@Composable
@ReadOnlyComposable
fun ThemeMode.isDark(): Boolean = when (this) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

/** 画面からデザインシステムの色を使うための入口（`AutoPrefixTheme.colors.primary` など）。 */
object AutoPrefixTheme {
    val colors: AutoPrefixColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAutoPrefixColors.current
}

/** Material 3 の部品（Switch・Button など）が使う色を、デザインシステムの色に対応させる。 */
private fun AutoPrefixColors.toColorScheme(darkTheme: Boolean): ColorScheme {
    val base = if (darkTheme) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = primaryStrong,
        background = bgPage,
        onBackground = ink,
        surface = surface,
        onSurface = ink,
        surfaceVariant = bgPage,
        onSurfaceVariant = inkMuted,
        surfaceContainerHigh = surfaceDialog,
        outline = outline,
        outlineVariant = divider,
        error = error,
        scrim = scrim,
    )
}
