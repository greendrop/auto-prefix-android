package link.greendrop.autoprefix.ui

import androidx.lifecycle.ViewModel
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import link.greendrop.autoprefix.core.CallHandle
import link.greendrop.autoprefix.core.PrefixEntry
import link.greendrop.autoprefix.core.firstEnabled
import link.greendrop.autoprefix.core.withEnabled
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
                enabled = primary()?.enabled ?: false,
                savedPrefix = primary()?.number.orEmpty(),
                prefixInput = primary()?.number.orEmpty(),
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

    /**
     * 1 画面のあいだ、操作の対象にする 1 件。184・186 以外で最初の件。なければ、有効な 184・186。
     * 一覧の画面ができるまでの暫定。
     */
    private fun primary(): PrefixEntry? =
        settings.prefixes.firstOrNull { !it.isPreset } ?: settings.prefixes.firstEnabled()

    fun setEnabled(enabled: Boolean) {
        // 発信は選択ダイアログ経由になった。スイッチの画面ができるまでは、オンにしたときにダイアログも有効にする。
        if (enabled) settings.showDialog = true
        primary()?.let { settings.prefixes = settings.prefixes.withEnabled(it.id, enabled) }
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
        savePrimary(prefix)
        update { it.copy(savedPrefix = prefix, prefixError = null) }
    }

    fun onCheckInputChange(value: String) {
        update { it.copy(checkInput = value) }
    }

    fun clearLog() {
        eventLog.clear()
        update { it.copy(logEntries = emptyList()) }
    }

    /** 空なら取り除く。ない場合は、いまのスイッチの状態で追加する。 */
    private fun savePrimary(number: String) {
        val current = primary()
        val list = settings.prefixes
        settings.prefixes = when {
            // 184・186 は消さず、付与をやめる。
            number.isEmpty() && current?.isPreset == true -> list.withEnabled(current.id, false)
            number.isEmpty() -> list.filterNot { it.id == current?.id }
            current == null || current.isPreset -> listOf(PrefixEntry(UUID.randomUUID().toString(), number, number, _uiState.value.enabled)) + list
            else -> list.map { if (it.id == current.id) it.copy(number = number, name = if (it.name == it.number) number else it.name) else it }
        }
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
                networkCountryIso = countryIso,
            )
        }
        return state.copy(blockers = blockers, checkResult = checkResult)
    }

    private companion object {
        const val LOG_LIMIT = 20
    }
}
