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
import androidx.compose.ui.tooling.preview.Preview
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.core.PrefixEntry
import link.greendrop.autoprefix.ui.component.ListGroup
import link.greendrop.autoprefix.ui.component.NavigationRow
import link.greendrop.autoprefix.ui.component.ScreenTopBar
import link.greendrop.autoprefix.ui.component.SectionHeader
import link.greendrop.autoprefix.ui.component.SuggestionRow
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme
import link.greendrop.autoprefix.ui.theme.AutoPrefixType

/**
 * 「プレフィックスを追加」画面。番号を自分で入力するか、番号の通知（184・186）から選ぶ。
 * 検索欄は置かない（候補が 2 つだけで、事業者のプリセットも持たないため）。
 *
 * @param registeredNumbers すでに一覧にある番号。ある候補は出さない。
 * @param onCustom 「番号を自分で入力」を押した。
 * @param onPickPreset 候補を選んだ。入力欄を埋めた設定画面へ進む。
 */
@Composable
fun AddPrefixScreen(
    registeredNumbers: Set<String>,
    onClose: () -> Unit,
    onCustom: () -> Unit,
    onPickPreset: (PrefixEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AutoPrefixTheme.colors
    val presets = listOf(
        PrefixEntry(PrefixEntry.ID_184, stringResource(R.string.add_184_name), "184", true) to stringResource(R.string.add_184_description),
        PrefixEntry(PrefixEntry.ID_186, stringResource(R.string.add_186_name), "186", true) to stringResource(R.string.add_186_description),
    ).filter { (entry, _) -> entry.number !in registeredNumbers }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgPage)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AutoPrefixSpacing.space16),
        verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space20),
    ) {
        ScreenTopBar(
            title = stringResource(R.string.add_title),
            navigationIconRes = R.drawable.ic_close,
            navigationDescription = stringResource(R.string.add_close),
            onNavigate = onClose,
        )
        Column(verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8)) {
            NavigationRow(title = stringResource(R.string.add_custom), iconRes = R.drawable.ic_edit, onClick = onCustom)
            Text(
                text = stringResource(R.string.add_custom_hint),
                style = AutoPrefixType.caption,
                color = colors.inkMuted,
                modifier = Modifier.padding(horizontal = AutoPrefixSpacing.space4),
            )
        }
        if (presets.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8)) {
                SectionHeader(title = stringResource(R.string.add_caller_id_title))
                ListGroup {
                    presets.forEachIndexed { index, (entry, description) ->
                        SuggestionRow(
                            name = entry.name,
                            description = description,
                            code = entry.number,
                            onClick = { onPickPreset(entry) },
                            showDivider = index != presets.lastIndex,
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "ライト", widthDp = 390, heightDp = 560)
@Preview(name = "ダーク", widthDp = 390, heightDp = 560, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AddPrefixScreenPreview() {
    AutoPrefixTheme { AddPrefixScreen(emptySet(), {}, {}, {}) }
}
