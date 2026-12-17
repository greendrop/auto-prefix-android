package link.greendrop.autoprefix.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.settings.AppLanguage
import link.greendrop.autoprefix.ui.component.ListGroup
import link.greendrop.autoprefix.ui.component.ScreenTopBar
import link.greendrop.autoprefix.ui.component.SettingsRow
import link.greendrop.autoprefix.ui.component.SettingsTrailing
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme
import link.greendrop.autoprefix.ui.theme.AutoPrefixType

/** 言語の表示名。「日本語」「English」は、どの言語で表示していても、その言語の名前で出す。 */
fun AppLanguage.labelRes(): Int = when (this) {
    AppLanguage.SYSTEM -> R.string.language_system
    AppLanguage.JAPANESE -> R.string.language_ja
    AppLanguage.ENGLISH -> R.string.language_en
}

/** 「言語」画面。選ぶと、その場でアプリの言語が切り替わる。 */
@Composable
fun LanguageScreen(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AutoPrefixTheme.colors.bgPage)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AutoPrefixSpacing.space16),
        verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8),
    ) {
        ScreenTopBar(
            title = stringResource(R.string.language_title),
            navigationIconRes = R.drawable.ic_arrow_back,
            navigationDescription = stringResource(R.string.language_back),
            onNavigate = onBack,
        )
        ListGroup {
            AppLanguage.entries.forEachIndexed { index, language ->
                val isSelected = language == selected
                SettingsRow(
                    title = stringResource(language.labelRes()),
                    trailing = if (isSelected) SettingsTrailing.Check else null,
                    onClick = { onSelect(language) },
                    showDivider = index != AppLanguage.entries.lastIndex,
                    modifier = Modifier.semantics { this.selected = isSelected },
                )
            }
        }
        Text(
            text = stringResource(R.string.language_note),
            style = AutoPrefixType.caption,
            color = AutoPrefixTheme.colors.inkMuted,
            modifier = Modifier.padding(horizontal = AutoPrefixSpacing.space4, vertical = AutoPrefixSpacing.space4),
        )
    }
}

@Preview(name = "言語・ライト", widthDp = 390, heightDp = 500)
@Preview(name = "言語・ダーク", widthDp = 390, heightDp = 500, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LanguagePreview() {
    AutoPrefixTheme {
        LanguageScreen(selected = AppLanguage.SYSTEM, onSelect = {}, onBack = {})
    }
}
