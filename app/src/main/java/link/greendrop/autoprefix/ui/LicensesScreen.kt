package link.greendrop.autoprefix.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.ui.component.ScreenTopBar
import link.greendrop.autoprefix.ui.theme.AutoPrefixRadius
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme
import link.greendrop.autoprefix.ui.theme.AutoPrefixType

/** 「オープンソースライセンス」画面。上にこのアプリ自体がオープンソースであることを書き、使っているライブラリを並べる。 */
@Composable
fun LicensesScreen(
    viewModel: LicensesViewModel,
    onBack: () -> Unit,
    onSelect: (LibraryLicense) -> Unit,
    onOpenSource: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LicensesContent(state, onBack, onSelect, onOpenSource, modifier)
}

@Composable
internal fun LicensesContent(
    state: LicensesUiState,
    onBack: () -> Unit,
    onSelect: (LibraryLicense) -> Unit,
    onOpenSource: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AutoPrefixTheme.colors
    val libraries = state.libraries
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgPage)
            .padding(horizontal = AutoPrefixSpacing.space16),
    ) {
        ScreenTopBar(
            title = stringResource(R.string.licenses_title),
            navigationIconRes = R.drawable.ic_arrow_back,
            navigationDescription = stringResource(R.string.settings_back),
            onNavigate = onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8),
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(AutoPrefixRadius.lg)
                        .background(colors.primaryContainer)
                        .clickable(role = Role.Button, onClick = onOpenSource)
                        .padding(AutoPrefixSpacing.space16),
                    verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space4),
                ) {
                    Text(
                        text = stringResource(R.string.licenses_intro_title),
                        style = AutoPrefixType.titleCard,
                        color = colors.ink,
                    )
                    Text(
                        text = stringResource(R.string.licenses_intro_body),
                        style = AutoPrefixType.bodySmall,
                        color = colors.inkSecondary,
                    )
                }
            }
            if (libraries != null) {
                if (libraries.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.licenses_empty),
                            style = AutoPrefixType.bodySmall,
                            color = colors.inkMuted,
                            modifier = Modifier.padding(AutoPrefixSpacing.space16),
                        )
                    }
                } else {
                    items(libraries, key = { it.id }) { lib ->
                        LibraryRow(lib, onClick = { onSelect(lib) })
                    }
                }
            }
            item { Column(modifier = Modifier.padding(bottom = AutoPrefixSpacing.space24)) {} }
        }
    }
}

@Composable
private fun LibraryRow(lib: LibraryLicense, onClick: () -> Unit) {
    val colors = AutoPrefixTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AutoPrefixRadius.lg)
            .background(colors.surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = AutoPrefixSpacing.space16, vertical = AutoPrefixSpacing.space12),
        verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space2),
    ) {
        Text(text = lib.name, style = AutoPrefixType.bodyLarge, color = colors.ink)
        if (lib.provider.isNotEmpty()) {
            Text(text = lib.provider, style = AutoPrefixType.bodySmall, color = colors.inkSecondary)
        }
        if (lib.licenseNames.isNotEmpty()) {
            Text(text = lib.licenseNames.joinToString(" / "), style = AutoPrefixType.caption, color = colors.inkMuted)
        }
    }
}

/** ライブラリ 1 件のライセンス本文。 */
@Composable
fun LicenseDetailScreen(
    library: LibraryLicense,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AutoPrefixTheme.colors
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgPage)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AutoPrefixSpacing.space16),
        verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8),
    ) {
        ScreenTopBar(
            title = library.name,
            navigationIconRes = R.drawable.ic_arrow_back,
            navigationDescription = stringResource(R.string.settings_back),
            onNavigate = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AutoPrefixRadius.lg)
                .background(colors.surface)
                .padding(AutoPrefixSpacing.space16),
            verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space4),
        ) {
            val meta = listOfNotNull(
                library.provider.ifEmpty { null },
                library.version.ifEmpty { null },
                library.licenseNames.joinToString(" / ").ifEmpty { null },
            )
            meta.forEach { Text(text = it, style = AutoPrefixType.bodySmall, color = colors.inkSecondary) }
            Text(
                text = library.licenseText.ifEmpty { stringResource(R.string.licenses_no_text) },
                style = AutoPrefixType.caption.copy(fontFamily = FontFamily.Monospace),
                color = colors.ink,
                modifier = Modifier.padding(top = AutoPrefixSpacing.space8),
            )
        }
        Column(modifier = Modifier.padding(bottom = AutoPrefixSpacing.space24)) {}
    }
}

private val sample = listOf(
    LibraryLicense("a:a", "Example Library", "1.0", "Example Org", null, listOf("Apache License 2.0"), "Apache License\nVersion 2.0 ..."),
    LibraryLicense("b:b", "Another Library", "2.1", "", null, listOf("MIT License"), "MIT License ..."),
)

@Preview(name = "ライセンス・ライト", widthDp = 390, heightDp = 700)
@Preview(name = "ライセンス・ダーク", widthDp = 390, heightDp = 700, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LicensesPreview() {
    AutoPrefixTheme {
        LicensesContent(LicensesUiState(sample), onBack = {}, onSelect = {}, onOpenSource = {})
    }
}

@Preview(name = "ライセンス本文・ライト", widthDp = 390, heightDp = 500)
@Preview(name = "ライセンス本文・ダーク", widthDp = 390, heightDp = 500, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LicenseDetailPreview() {
    AutoPrefixTheme {
        LicenseDetailScreen(sample[0], onBack = {})
    }
}
