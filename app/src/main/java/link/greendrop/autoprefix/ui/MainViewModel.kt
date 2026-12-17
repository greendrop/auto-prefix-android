package link.greendrop.autoprefix.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import link.greendrop.autoprefix.core.moved
import link.greendrop.autoprefix.core.withEnabled
import link.greendrop.autoprefix.settings.SettingsRepository
import link.greendrop.autoprefix.telecom.RoleState

/**
 * メイン画面の状態と操作。
 *
 * @param roleState 通話リダイレクトのロールの現在の状態を返す。
 */
class MainViewModel(
    private val settings: SettingsRepository,
    private val roleState: () -> RoleState,
) : ViewModel() {

    private val _uiState = MutableStateFlow(read())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    /** 画面の外で変わる値（ロール、設定）を読み直す。 */
    fun refresh() {
        _uiState.update { read() }
    }

    fun setShowDialog(show: Boolean) {
        settings.showDialog = show
        _uiState.update { it.copy(showDialog = show) }
    }

    fun setPrefixEnabled(id: String, enabled: Boolean) {
        settings.prefixes = settings.prefixes.withEnabled(id, enabled)
        _uiState.update { it.copy(prefixes = settings.prefixes) }
    }

    /** [id] の行を [delta] 行ずらす（負で上へ）。 */
    fun movePrefix(id: String, delta: Int) {
        if (delta == 0) return
        settings.prefixes = settings.prefixes.moved(id, delta)
        _uiState.update { it.copy(prefixes = settings.prefixes) }
    }

    private fun read(): UiState {
        val role = roleState()
        // ロールを取得できた（すでに設定済みの端末を含む）なら、案内は済んだものとして保存する。
        if (role == RoleState.HELD && !settings.onboardingDone) settings.onboardingDone = true
        return UiState(
            roleState = role,
            showDialog = settings.showDialog,
            prefixes = settings.prefixes,
            onboardingDone = settings.onboardingDone,
        )
    }
}
