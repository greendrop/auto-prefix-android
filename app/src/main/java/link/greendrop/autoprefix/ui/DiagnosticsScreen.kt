package link.greendrop.autoprefix.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.core.PrefixRule.Reason
import link.greendrop.autoprefix.log.EventLog
import link.greendrop.autoprefix.log.ParsedCallLog
import link.greendrop.autoprefix.log.parseCallLog
import link.greendrop.autoprefix.ui.component.DiagnosticLogRow
import link.greendrop.autoprefix.ui.component.EmptyStateCard
import link.greendrop.autoprefix.ui.component.LogChipTone
import link.greendrop.autoprefix.ui.component.ScreenTopBar
import link.greendrop.autoprefix.ui.component.SwitchCard
import link.greendrop.autoprefix.ui.theme.AutoPrefixSize
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme
import link.greendrop.autoprefix.ui.theme.AutoPrefixType

/** 「診断」画面。判定の記録のオン/オフ、一覧、消去だけで、外へ出す操作は持たない。 */
@Composable
fun DiagnosticsScreen(viewModel: DiagnosticsViewModel, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // 発信のたびに記録が増えるため、画面に戻ったときに読み直す。
    LifecycleResumeEffect(viewModel) {
        viewModel.refresh()
        onPauseOrDispose {}
    }
    DiagnosticsContent(
        state = state,
        onBack = onBack,
        onEnabledChange = viewModel::setEnabled,
        onClear = viewModel::clear,
        modifier = modifier,
    )
}

@Composable
internal fun DiagnosticsContent(
    state: DiagnosticsUiState,
    onBack: () -> Unit,
    onEnabledChange: (Boolean) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AutoPrefixTheme.colors
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    // 形式が合わない行（このアプリの記録ではない行）は出さない。
    val rows = state.entries.mapNotNull { entry -> parseCallLog(entry.message)?.let { entry to it } }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgPage)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AutoPrefixSpacing.space16),
        verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8),
    ) {
        ScreenTopBar(
            title = stringResource(R.string.diag_title),
            navigationIconRes = R.drawable.ic_arrow_back,
            navigationDescription = stringResource(R.string.settings_back),
            onNavigate = onBack,
        )
        SwitchCard(
            title = stringResource(R.string.diag_toggle_title),
            description = stringResource(R.string.diag_toggle_description),
            checked = state.enabled,
            onCheckedChange = onEnabledChange,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = AutoPrefixSpacing.space4, top = AutoPrefixSpacing.space12),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.diag_section),
                style = AutoPrefixType.section,
                color = colors.inkSecondary,
                modifier = Modifier.semantics { heading() },
            )
            val canClear = rows.isNotEmpty()
            Box(
                modifier = Modifier
                    .heightIn(min = AutoPrefixSize.touch)
                    .clickable(enabled = canClear, role = Role.Button, onClick = onClear)
                    .padding(horizontal = AutoPrefixSpacing.space12),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.diag_clear),
                    style = AutoPrefixType.section,
                    color = if (canClear) colors.inkSecondary else colors.inkMuted,
                )
            }
        }
        if (rows.isEmpty()) {
            EmptyStateCard(
                title = stringResource(R.string.diag_empty),
                iconRes = R.drawable.ic_log_empty,
                description = if (state.enabled) null else stringResource(R.string.diag_empty_hint),
            )
        } else {
            Column(
                modifier = Modifier.padding(bottom = AutoPrefixSpacing.space24),
                verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space8),
            ) {
                rows.forEach { (entry, parsed) -> LogRow(entry, parsed, locale) }
            }
        }
    }
}

@Composable
private fun LogRow(entry: EventLog.Entry, parsed: ParsedCallLog, locale: Locale) {
    val (result, tone) = when {
        parsed.redirected -> R.string.diag_result_redirect to LogChipTone.Positive
        parsed.canceled -> R.string.diag_result_cancel to LogChipTone.Neutral
        else -> R.string.diag_result_unmodified to LogChipTone.Neutral
    }
    DiagnosticLogRow(
        time = SimpleDateFormat("MM/dd HH:mm:ss", locale).format(Date(entry.timeMillis)),
        number = parsed.handle,
        result = stringResource(result),
        resultTone = tone,
        reason = reasonText(parsed),
        elapsed = parsed.shownMs?.let { stringResource(R.string.diag_elapsed_shown, it, parsed.elapsedMs) }
            ?: stringResource(R.string.diag_elapsed, parsed.elapsedMs),
        slowLabel = if (parsed.slow) stringResource(R.string.diag_slow) else null,
    )
}

/**
 * 記録の理由の文言。判定の理由（[Reason]）と、選択ダイアログの結果の理由を分ける。
 * 「遅い」は理由ではないため、ここには出さない（100ms を超えた印として別に出す）。
 */
@Composable
private fun reasonText(parsed: ParsedCallLog): String {
    val reason = parsed.reason ?: return stringResource(R.string.diag_reason_redirect)
    if (reason.startsWith("ERROR(")) {
        return stringResource(R.string.diag_reason_error, reason.removePrefix("ERROR(").removeSuffix(")"))
    }
    if (reason.startsWith("SELECTED(")) {
        return stringResource(R.string.diag_reason_selected, reason.removePrefix("SELECTED(").removeSuffix(")"))
    }
    val res = reasonRes(reason) ?: return stringResource(R.string.diag_reason_unknown)
    return stringResource(res)
}

internal fun reasonRes(reason: String): Int? = when (reason) {
    "NO_PREFIX_CHOSEN" -> R.string.diag_reason_no_prefix_chosen
    "CANCELED" -> R.string.diag_reason_canceled
    "TIMEOUT" -> R.string.diag_reason_timeout
    "REPLACED" -> R.string.diag_reason_replaced
    "LOCKED" -> R.string.diag_reason_locked
    "NOT_INTERACTIVE" -> R.string.diag_reason_not_interactive
    "SCREEN_READER" -> R.string.diag_reason_screen_reader
    "COLD_START" -> R.string.diag_reason_cold_start
    else -> Reason.entries.firstOrNull { it.name == reason }?.let(::decisionReasonRes)
}

private fun decisionReasonRes(reason: Reason): Int = when (reason) {
    Reason.NO_PREFIX -> R.string.reason_no_prefix
    Reason.INVALID_PREFIX -> R.string.reason_invalid_prefix
    Reason.INVALID -> R.string.reason_invalid
    Reason.EMERGENCY -> R.string.reason_emergency
    Reason.SHORT_NUMBER -> R.string.reason_short_number
    Reason.ALREADY_PREFIXED -> R.string.reason_already_prefixed
    Reason.EXCLUDED -> R.string.reason_excluded
    Reason.INTERNATIONAL -> R.string.reason_international
    Reason.UNKNOWN -> R.string.reason_unknown
    Reason.NOT_TEL -> R.string.reason_not_tel
    Reason.DISABLED -> R.string.reason_disabled
    Reason.OUTSIDE_JAPAN -> R.string.reason_outside_japan
    Reason.HANDLE_MISMATCH -> R.string.reason_handle_mismatch
}

private val sampleEntries = listOf(
    EventLog.Entry(1_765_900_865_000, "onPlaceCall[4arg] handle=*******5678 original=- result=Redirect reason=SELECTED(184) elapsed=12ms"),
    EventLog.Entry(1_765_890_000_000, "onPlaceCall[4arg] handle=*******1234 original=- result=Unmodified reason=LOCKED elapsed=143ms SLOW"),
    EventLog.Entry(1_765_880_000_000, "onPlaceCall[4arg] handle=*******9012 original=- result=Unmodified reason=DISABLED elapsed=6ms"),
    EventLog.Entry(1_765_870_000_000, "onPlaceCall[4arg] handle=*******3456 original=- result=Cancel reason=CANCELED elapsed=2100ms"),
)

@Preview(name = "診断（オン・記録あり）・ライト", widthDp = 390, heightDp = 760)
@Preview(name = "診断（オン・記録あり）・ダーク", widthDp = 390, heightDp = 760, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DiagnosticsPreview() {
    AutoPrefixTheme { DiagnosticsContent(DiagnosticsUiState(true, sampleEntries), {}, {}, {}) }
}

@Preview(name = "診断（オン・記録なし）・ライト", widthDp = 390, heightDp = 500)
@Preview(name = "診断（オン・記録なし）・ダーク", widthDp = 390, heightDp = 500, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DiagnosticsEmptyPreview() {
    AutoPrefixTheme { DiagnosticsContent(DiagnosticsUiState(true, emptyList()), {}, {}, {}) }
}

@Preview(name = "診断（オフ）・ライト", widthDp = 390, heightDp = 500)
@Preview(name = "診断（オフ）・ダーク", widthDp = 390, heightDp = 500, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DiagnosticsOffPreview() {
    AutoPrefixTheme { DiagnosticsContent(DiagnosticsUiState(false, emptyList()), {}, {}, {}) }
}
