package link.greendrop.autoprefix.ui

import android.app.role.RoleManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.core.PrefixRule.Decision
import link.greendrop.autoprefix.core.PrefixRule.Reason
import link.greendrop.autoprefix.core.PrefixValidator
import link.greendrop.autoprefix.log.EventLog
import link.greendrop.autoprefix.log.SLOW_THRESHOLD_MS
import link.greendrop.autoprefix.log.parseCallLog
import link.greendrop.autoprefix.telecom.RoleState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MainScreen(viewModel: MainViewModel, modifier: Modifier = Modifier) {
    // 入力欄のカーソルがずれないように、状態は Main.immediate で受け取る。
    val state by viewModel.uiState.collectAsStateWithLifecycle(context = Dispatchers.Main.immediate)

    // 設定アプリや電話アプリから戻ったときに、ロールと記録を読み直す。
    LifecycleResumeEffect(viewModel) {
        viewModel.refresh()
        onPauseOrDispose {}
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.emergency_warning), style = MaterialTheme.typography.bodySmall)
        StatusSection(state, onRoleResult = viewModel::refresh)
        EnabledSwitch(state.enabled, viewModel::setEnabled)
        PrefixSection(state, viewModel::onPrefixInputChange, viewModel::savePrefix)
        ExcludedSection(
            state,
            viewModel::onExcludedInputChange,
            viewModel::addExcludedNumber,
            viewModel::removeExcludedNumber,
        )
        CheckSection(state, viewModel::onCheckInputChange)
        LogSection(state, viewModel::clearLog)
    }
}

@Composable
private fun Section(title: Int, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HorizontalDivider()
        Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
        content()
    }
}

@Composable
private fun StatusSection(state: UiState, onRoleResult: () -> Unit) {
    val context = LocalContext.current
    val roleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        onRoleResult()
    }

    Section(R.string.status_title) {
        Text(
            stringResource(if (state.blockers.isEmpty()) R.string.status_active else R.string.status_inactive),
            style = MaterialTheme.typography.titleLarge,
            color = if (state.blockers.isEmpty()) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.error
            },
        )
        state.blockers.forEach { Text(stringResource(it.message())) }
        if (state.roleState == RoleState.NOT_HELD) {
            Button(onClick = {
                val rm = context.getSystemService(RoleManager::class.java)
                roleLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_CALL_REDIRECTION))
            }) { Text(stringResource(R.string.role_request)) }
            Text(stringResource(R.string.role_request_hint), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun EnabledSwitch(enabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = enabled, role = Role.Switch, onValueChange = onChange),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.enabled_label))
        Switch(checked = enabled, onCheckedChange = null)
    }
}

@Composable
private fun PrefixSection(state: UiState, onInputChange: (String) -> Unit, onSave: () -> Unit) {
    val changed = state.prefixInput != state.savedPrefix
    val savedInvalid = !changed && Blocker.INVALID_PREFIX in state.blockers
    Section(R.string.prefix_title) {
        OutlinedTextField(
            value = state.prefixInput,
            onValueChange = onInputChange,
            label = { Text(stringResource(R.string.prefix_label)) },
            isError = state.prefixError != null || savedInvalid,
            supportingText = {
                Text(
                    when {
                        state.prefixError != null -> stringResource(state.prefixError.message())
                        changed -> stringResource(R.string.prefix_unsaved)
                        savedInvalid -> stringResource(R.string.blocker_invalid_prefix)
                        state.savedPrefix.isEmpty() -> stringResource(R.string.prefix_empty)
                        else -> stringResource(R.string.prefix_saved)
                    },
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onSave() }),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(onClick = onSave, enabled = changed) { Text(stringResource(R.string.save)) }
    }
}

@Composable
private fun ExcludedSection(
    state: UiState,
    onInputChange: (String) -> Unit,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit,
) {
    Section(R.string.excluded_title) {
        Text(stringResource(R.string.excluded_description), style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(
            value = state.excludedInput,
            onValueChange = onInputChange,
            label = { Text(stringResource(R.string.number_label)) },
            isError = state.excludedError != null,
            supportingText = state.excludedError?.let { error ->
                { Text(stringResource(error.message())) }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onAdd() }),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(onClick = onAdd, enabled = state.excludedInput.isNotBlank()) {
            Text(stringResource(R.string.add))
        }
        if (state.excludedNumbers.isEmpty()) {
            Text(stringResource(R.string.excluded_empty), style = MaterialTheme.typography.bodySmall)
        }
        state.excludedNumbers.forEach { number ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(number)
                TextButton(onClick = { onRemove(number) }) { Text(stringResource(R.string.delete)) }
            }
        }
    }
}

@Composable
private fun CheckSection(state: UiState, onInputChange: (String) -> Unit) {
    Section(R.string.check_title) {
        Text(stringResource(R.string.check_description), style = MaterialTheme.typography.bodySmall)
        // 入力したときに、入力欄と結果をまとめてキーボードより上に出す。
        // 設定の変更で結果だけが変わったときは、画面を動かさない。
        val bringIntoView = remember { BringIntoViewRequester() }
        LaunchedEffect(state.checkInput) {
            if (state.checkResult != null) bringIntoView.bringIntoView()
        }
        Column(
            modifier = Modifier.bringIntoViewRequester(bringIntoView),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = state.checkInput,
                onValueChange = onInputChange,
                label = { Text(stringResource(R.string.number_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            when (val result = state.checkResult) {
                null -> Unit
                is Decision.Prefixed -> {
                    Text(stringResource(R.string.check_prefixed, result.number))
                    // ロールがないとサービスが呼ばれないため、判定どおりにはならない。
                    if (state.roleState != RoleState.HELD) {
                        Text(stringResource(R.string.check_needs_role), color = MaterialTheme.colorScheme.error)
                    }
                }
                is Decision.Unchanged ->
                    Text(stringResource(R.string.check_unchanged, stringResource(result.reason.message())))
            }
        }
    }
}

@Composable
private fun LogSection(state: UiState, onClear: () -> Unit) {
    Section(R.string.log_title) {
        if (state.logEntries.isEmpty()) {
            Text(stringResource(R.string.log_empty), style = MaterialTheme.typography.bodySmall)
        } else {
            OutlinedButton(onClick = onClear) { Text(stringResource(R.string.log_clear)) }
        }
        state.logEntries.forEach { LogEntryRow(it) }
    }
}

@Composable
private fun LogEntryRow(entry: EventLog.Entry) {
    val parsed = parseCallLog(entry.message)
    if (parsed == null) {
        Text("${formatTime(entry.timeMillis)}  ${entry.message}", style = MaterialTheme.typography.bodySmall)
        return
    }
    val result = stringResource(if (parsed.redirected) R.string.log_result_redirect else R.string.log_result_unmodified)
    Column {
        Text(
            "${formatTime(entry.timeMillis)}  $result",
            style = MaterialTheme.typography.bodyMedium,
            color = if (parsed.redirected) MaterialTheme.colorScheme.primary else Color.Unspecified,
        )
        parsed.reason?.let {
            Text(stringResource(R.string.log_reason, logReasonText(it)), style = MaterialTheme.typography.bodySmall)
        }
        val original = parsed.original?.let { stringResource(R.string.log_original, it) }.orEmpty()
        Text(
            stringResource(R.string.log_number, parsed.handle) + original,
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            stringResource(R.string.log_elapsed, parsed.elapsedMs) +
                if (parsed.slow) stringResource(R.string.log_slow, SLOW_THRESHOLD_MS) else "",
            style = MaterialTheme.typography.bodySmall,
            color = if (parsed.slow) MaterialTheme.colorScheme.error else Color.Unspecified,
        )
    }
}

@Composable
private fun logReasonText(reason: String): String {
    if (reason.startsWith("ERROR(")) return stringResource(R.string.log_reason_error, reason.removePrefix("ERROR(").removeSuffix(")"))
    val known = Reason.entries.firstOrNull { it.name == reason }
    return if (known != null) stringResource(known.message()) else reason
}

private fun formatTime(millis: Long): String =
    SimpleDateFormat("MM/dd HH:mm:ss", Locale.JAPAN).format(Date(millis))

private fun Blocker.message(): Int = when (this) {
    Blocker.ROLE_UNAVAILABLE -> R.string.blocker_role_unavailable
    Blocker.ROLE_NOT_HELD -> R.string.blocker_role_not_held
    Blocker.NO_PREFIX -> R.string.blocker_no_prefix
    Blocker.INVALID_PREFIX -> R.string.blocker_invalid_prefix
    Blocker.DISABLED -> R.string.blocker_disabled
    Blocker.OUTSIDE_JAPAN -> R.string.blocker_outside_japan
}

private fun PrefixValidator.Error.message(): Int = when (this) {
    PrefixValidator.Error.EMPTY -> R.string.prefix_empty
    PrefixValidator.Error.NOT_DIGITS -> R.string.prefix_error_not_digits
    PrefixValidator.Error.TOO_SHORT -> R.string.prefix_error_too_short
    PrefixValidator.Error.EMERGENCY -> R.string.prefix_error_emergency
    PrefixValidator.Error.MOBILE -> R.string.prefix_error_mobile
}

private fun ExcludedNumberError.message(): Int = when (this) {
    ExcludedNumberError.INVALID -> R.string.excluded_error_invalid
    ExcludedNumberError.DUPLICATE -> R.string.excluded_error_duplicate
}

private fun Reason.message(): Int = when (this) {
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
    Reason.USER_EXCLUDED -> R.string.reason_user_excluded
}
