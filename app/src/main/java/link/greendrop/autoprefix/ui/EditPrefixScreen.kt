package link.greendrop.autoprefix.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.core.PrefixNameValidator
import link.greendrop.autoprefix.ui.component.DestructiveButton
import link.greendrop.autoprefix.ui.component.PrimaryButton
import link.greendrop.autoprefix.ui.component.AutoPrefixTextField
import link.greendrop.autoprefix.ui.component.CallExampleCard
import link.greendrop.autoprefix.ui.component.ScreenTopBar
import link.greendrop.autoprefix.ui.component.TertiaryButton
import link.greendrop.autoprefix.ui.theme.AutoPrefixRadius
import link.greendrop.autoprefix.ui.theme.AutoPrefixSpacing
import link.greendrop.autoprefix.ui.theme.AutoPrefixTheme
import link.greendrop.autoprefix.ui.theme.AutoPrefixType

/** 発信される番号の例に使う、ダミーの番号。 */
private const val EXAMPLE_NUMBER = "090-1234-5678"

/** 「プレフィックスの設定」画面。保存・削除できたら [onDone] で戻る。 */
@Composable
fun EditPrefixScreen(viewModel: PrefixEditViewModel, onBack: () -> Unit, onDone: () -> Unit, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    EditPrefixContent(
        state = state,
        onNameChange = viewModel::setName,
        onNumberChange = viewModel::setNumber,
        onSave = { if (viewModel.save()) onDone() },
        onDelete = {
            viewModel.delete()
            onDone()
        },
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
internal fun EditPrefixContent(
    state: PrefixEditState,
    onNameChange: (String) -> Unit,
    onNumberChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    confirmingDelete: Boolean = false,
) {
    val colors = AutoPrefixTheme.colors
    var confirming by rememberSaveable { mutableStateOf(confirmingDelete) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgPage)
            .padding(horizontal = AutoPrefixSpacing.space16),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(AutoPrefixSpacing.space16),
        ) {
            ScreenTopBar(
                title = stringResource(R.string.edit_title),
                navigationIconRes = R.drawable.ic_arrow_back,
                navigationDescription = stringResource(R.string.edit_back),
                onNavigate = onBack,
            )
            AutoPrefixTextField(
                label = stringResource(R.string.edit_name_label),
                value = state.name,
                onValueChange = onNameChange,
                error = state.nameError?.let { nameErrorText(it) },
            )
            AutoPrefixTextField(
                label = stringResource(R.string.edit_number_label),
                value = state.number,
                onValueChange = onNumberChange,
                large = true,
                supporting = stringResource(R.string.edit_number_hint),
                error = state.numberError?.let { numberErrorText(it) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            CallExampleCard(
                title = stringResource(R.string.edit_example_title),
                prefix = state.number.trim().ifEmpty { "---" },
                number = EXAMPLE_NUMBER,
            )
            if (state.isEditing) {
                DestructiveButton(text = stringResource(R.string.edit_delete), onClick = { confirming = true })
            }
        }
        PrimaryButton(
            text = stringResource(R.string.edit_save),
            onClick = onSave,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = AutoPrefixSpacing.space16),
        )
    }
    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            containerColor = colors.surfaceDialog,
            shape = AutoPrefixRadius.xl,
            title = { Text(stringResource(R.string.edit_delete_confirm_title), style = AutoPrefixType.titleScreen, color = colors.ink) },
            text = {
                Text(
                    stringResource(R.string.edit_delete_confirm_message, state.name.trim()),
                    style = AutoPrefixType.bodySmall,
                    color = colors.inkMuted,
                )
            },
            confirmButton = {
                DestructiveButton(text = stringResource(R.string.edit_delete_confirm), onClick = {
                    confirming = false
                    onDelete()
                })
            },
            dismissButton = {
                TertiaryButton(text = stringResource(R.string.edit_delete_cancel), onClick = { confirming = false })
            },
        )
    }
}

@Composable
private fun nameErrorText(error: PrefixNameValidator.Error): String = when (error) {
    PrefixNameValidator.Error.EMPTY -> stringResource(R.string.edit_error_name_empty)
    PrefixNameValidator.Error.TOO_LONG -> stringResource(R.string.edit_error_name_too_long, PrefixNameValidator.MAX_LENGTH)
}

@Composable
private fun numberErrorText(issue: NumberIssue): String = stringResource(
    when (issue) {
        NumberIssue.EMPTY -> R.string.edit_error_number_empty
        NumberIssue.NOT_DIGITS -> R.string.edit_error_number_not_digits
        NumberIssue.TOO_SHORT -> R.string.edit_error_number_too_short
        NumberIssue.EMERGENCY -> R.string.edit_error_number_emergency
        NumberIssue.MOBILE -> R.string.edit_error_number_mobile
        NumberIssue.DUPLICATE -> R.string.edit_error_number_duplicate
    },
)

@Preview(name = "編集・ライト", widthDp = 390, heightDp = 760)
@Preview(name = "編集・ダーク", widthDp = 390, heightDp = 760, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun EditPrefixPreview() {
    AutoPrefixTheme {
        EditPrefixContent(PrefixEditState("非通知", "184", isEditing = true), {}, {}, {}, {}, {})
    }
}

@Preview(name = "エラー・ライト", widthDp = 390, heightDp = 760)
@Preview(name = "エラー・ダーク", widthDp = 390, heightDp = 760, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun EditPrefixErrorPreview() {
    AutoPrefixTheme {
        EditPrefixContent(
            PrefixEditState("", "11", isEditing = false, PrefixNameValidator.Error.EMPTY, NumberIssue.TOO_SHORT),
            {}, {}, {}, {}, {},
        )
    }
}
