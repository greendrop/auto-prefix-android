package link.greendrop.autoprefix.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.settings.ThemeMode
import link.greendrop.autoprefix.ui.component.ListGroup
import link.greendrop.autoprefix.ui.component.ScreenTopBar
import link.greendrop.autoprefix.ui.component.SectionHeader
import link.greendrop.autoprefix.ui.component.SegmentedRow
import link.greendrop.autoprefix.ui.component.SettingsRow
import link.greendrop.autoprefix.ui.component.SettingsTrailing
import link.greendrop.autoprefix.settings.AppLanguage
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme

/** 「アプリの設定」画面。 */
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onOpenLink: (String) -> Unit,
    onOpenDiagnostics: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenLanguage: () -> Unit = {},
    /** オープンソースライセンスの画面（公開前 UI 9）。null の間は、行を押しても進まない。 */
    onOpenLicenses: (() -> Unit)? = null,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsContent(
        state = state,
        onBack = onBack,
        onThemeChange = viewModel::setThemeMode,
        onOpenLink = onOpenLink,
        onOpenDiagnostics = onOpenDiagnostics,
        onOpenLanguage = onOpenLanguage,
        onOpenLicenses = onOpenLicenses,
        language = AppLanguage.current(),
        modifier = modifier,
    )
}

private val themeModes = ThemeMode.entries

@Composable
internal fun SettingsContent(
    state: SettingsUiState,
    onBack: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onOpenLink: (String) -> Unit,
    onOpenDiagnostics: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenLanguage: () -> Unit = {},
    onOpenLicenses: (() -> Unit)? = null,
    language: AppLanguage = AppLanguage.SYSTEM,
    review: String? = ExternalLinks.REVIEW,
    terms: String? = ExternalLinks.TERMS,
    privacy: String? = ExternalLinks.PRIVACY,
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
            title = stringResource(R.string.settings_title),
            navigationIconRes = R.drawable.ic_arrow_back,
            navigationDescription = stringResource(R.string.settings_back),
            onNavigate = onBack,
        )
        SectionHeader(title = stringResource(R.string.settings_section_display))
        ListGroup {
            SettingsRow(
                title = stringResource(R.string.settings_language),
                subtitle = stringResource(language.labelRes()),
                leadingIconRes = R.drawable.ic_language,
                trailing = SettingsTrailing.Chevron,
                onClick = onOpenLanguage,
            )
            SegmentedRow(
                title = stringResource(R.string.settings_theme),
                leadingIconRes = R.drawable.ic_theme,
                options = listOf(
                    stringResource(R.string.settings_theme_system),
                    stringResource(R.string.settings_theme_light),
                    stringResource(R.string.settings_theme_dark),
                ),
                selectedIndex = themeModes.indexOf(state.themeMode),
                onSelect = { onThemeChange(themeModes[it]) },
                showDivider = false,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8)) {
            SectionHeader(
                title = stringResource(R.string.settings_section_about),
                modifier = Modifier.padding(top = AutoPrefixSpacing.space12),
            )
            // 外部リンクは、リンク先が決まっている行だけ出す。
            val links = listOfNotNull(
                review?.let { stringResource(R.string.settings_rate) to it },
                terms?.let { stringResource(R.string.settings_terms) to it },
                privacy?.let { stringResource(R.string.settings_privacy) to it },
            )
            ListGroup {
                links.forEach { (title, url) ->
                    SettingsRow(title = title, trailing = SettingsTrailing.External, onClick = { onOpenLink(url) })
                }
                SettingsRow(
                    title = stringResource(R.string.settings_licenses),
                    trailing = onOpenLicenses?.let { SettingsTrailing.Chevron },
                    onClick = onOpenLicenses,
                )
                SettingsRow(
                    title = stringResource(R.string.settings_source),
                    trailing = SettingsTrailing.External,
                    onClick = { onOpenLink(ExternalLinks.SOURCE_CODE) },
                )
                SettingsRow(
                    title = stringResource(R.string.settings_version),
                    trailing = SettingsTrailing.Value(state.version),
                    showDivider = false,
                )
            }
        }
        Column(
            modifier = Modifier.padding(bottom = AutoPrefixSpacing.space24),
            verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8),
        ) {
            SectionHeader(
                title = stringResource(R.string.settings_section_diagnostics),
                modifier = Modifier.padding(top = AutoPrefixSpacing.space12),
            )
            ListGroup {
                SettingsRow(
                    title = stringResource(R.string.settings_diagnostics),
                    subtitle = stringResource(R.string.settings_diagnostics_description),
                    trailing = SettingsTrailing.Chevron,
                    onClick = onOpenDiagnostics,
                    showDivider = false,
                )
            }
        }
    }
}

@Preview(name = "設定・ライト", widthDp = 390, heightDp = 860)
@Preview(name = "設定・ダーク", widthDp = 390, heightDp = 860, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettingsPreview() {
    AutoPrefixTheme {
        SettingsContent(
            state = SettingsUiState(ThemeMode.SYSTEM, "1.0 (1)"),
            onBack = {}, onThemeChange = {}, onOpenLink = {}, onOpenDiagnostics = {},
            onOpenLanguage = {}, onOpenLicenses = {},
            review = "https://example.com/review", terms = "https://example.com/terms", privacy = "https://example.com/privacy",
        )
    }
}

@Preview(name = "設定（リンク未定）・ライト", widthDp = 390, heightDp = 860)
@Composable
private fun SettingsWithoutLinksPreview() {
    AutoPrefixTheme {
        SettingsContent(
            state = SettingsUiState(ThemeMode.DARK, "1.0 (1)"),
            onBack = {}, onThemeChange = {}, onOpenLink = {}, onOpenDiagnostics = {},
        )
    }
}
