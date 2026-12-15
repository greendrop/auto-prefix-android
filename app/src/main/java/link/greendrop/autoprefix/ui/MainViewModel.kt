package link.greendrop.autoprefix.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import link.greendrop.autoprefix.core.CallHandle
import link.greendrop.autoprefix.core.PhoneNumber
import link.greendrop.autoprefix.core.PrefixValidator
import link.greendrop.autoprefix.core.decideCall
import link.greendrop.autoprefix.core.isOutsideJapan
import link.greendrop.autoprefix.log.EventLog
import link.greendrop.autoprefix.settings.SettingsRepository
import link.greendrop.autoprefix.telecom.RoleState

/**
 * 1 画面の状態と操作。
 *
 * @param roleState 通話リダイレクトのロールの現在の状態を返す。
 * @param networkCountryIso 接続中のネットワークの国コードを返す。
 */
class MainViewModel(
    private val settings: SettingsRepository,
    private val eventLog: EventLog,
    private val roleState: () -> RoleState,
    private val networkCountryIso: () -> String?,
) : ViewModel() {

    private var countryIso = networkCountryIso()

    private val _uiState = MutableStateFlow(
        derive(
            UiState(
                roleState = roleState(),
                enabled = settings.enabled,
                savedPrefix = settings.prefix,
                prefixInput = settings.prefix,
                excludedNumbers = settings.excludedNumbers.sorted(),
                logEntries = readLog(),
            ),
        ),
    )
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    /** 画面の外で変わる値（ロール、国コード、判定の記録）を読み直す。 */
    fun refresh() {
        countryIso = networkCountryIso()
        update { it.copy(roleState = roleState(), logEntries = readLog()) }
    }

    fun setEnabled(enabled: Boolean) {
        settings.enabled = enabled
        update { it.copy(enabled = enabled) }
    }

    fun onPrefixInputChange(value: String) {
        update { it.copy(prefixInput = value, prefixError = null) }
    }

    /** 空で保存すると未設定に戻す。使えない値は保存しない。 */
    fun savePrefix() {
        val prefix = _uiState.value.prefixInput
        val error = if (prefix.isEmpty()) null else PrefixValidator.validate(prefix)
        if (error != null) {
            update { it.copy(prefixError = error) }
            return
        }
        settings.prefix = prefix
        update { it.copy(savedPrefix = prefix, prefixError = null) }
    }

    fun onExcludedInputChange(value: String) {
        update { it.copy(excludedInput = value, excludedError = null) }
    }

    fun addExcludedNumber() {
        val number = PhoneNumber.normalize(_uiState.value.excludedInput)
        val error = when (number) {
            null -> ExcludedNumberError.INVALID
            in settings.excludedNumbers -> ExcludedNumberError.DUPLICATE
            else -> null
        }
        if (number == null || error != null) {
            update { it.copy(excludedError = error) }
            return
        }
        saveExcludedNumbers(settings.excludedNumbers + number)
        update { it.copy(excludedInput = "", excludedError = null) }
    }

    fun removeExcludedNumber(number: String) {
        saveExcludedNumbers(settings.excludedNumbers - number)
    }

    fun onCheckInputChange(value: String) {
        update { it.copy(checkInput = value) }
    }

    fun clearLog() {
        eventLog.clear()
        update { it.copy(logEntries = emptyList()) }
    }

    private fun saveExcludedNumbers(numbers: Set<String>) {
        settings.excludedNumbers = numbers
        update { it.copy(excludedNumbers = numbers.sorted()) }
    }

    private fun readLog() = eventLog.read().take(LOG_LIMIT)

    private fun update(transform: (UiState) -> UiState) {
        _uiState.update { derive(transform(it)) }
    }

    /** ほかの値から決まる [UiState.blockers] と [UiState.checkResult] を作り直す。 */
    private fun derive(state: UiState): UiState {
        val blockers = buildList {
            when (state.roleState) {
                RoleState.UNAVAILABLE -> add(Blocker.ROLE_UNAVAILABLE)
                RoleState.NOT_HELD -> add(Blocker.ROLE_NOT_HELD)
                RoleState.HELD -> Unit
            }
            when (PrefixValidator.validate(state.savedPrefix)) {
                null -> Unit
                PrefixValidator.Error.EMPTY -> add(Blocker.NO_PREFIX)
                else -> add(Blocker.INVALID_PREFIX)
            }
            if (!state.enabled) add(Blocker.DISABLED)
            if (isOutsideJapan(countryIso)) add(Blocker.OUTSIDE_JAPAN)
        }
        // 発信サービスと同じ decideCall を使う。発信はしない。
        val checkResult = state.checkInput.takeIf { it.isNotBlank() }?.let {
            decideCall(
                handle = CallHandle("tel", it),
                originalHandle = null,
                enabled = state.enabled,
                prefix = state.savedPrefix,
                excludedNumbers = state.excludedNumbers.toSet(),
                networkCountryIso = countryIso,
            )
        }
        return state.copy(blockers = blockers, checkResult = checkResult)
    }

    private companion object {
        const val LOG_LIMIT = 20
    }
}
