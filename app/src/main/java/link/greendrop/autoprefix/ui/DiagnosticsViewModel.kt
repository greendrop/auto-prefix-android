package link.greendrop.autoprefix.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import link.greendrop.autoprefix.log.EventLog
import link.greendrop.autoprefix.settings.SettingsRepository

/** 診断画面の状態。 */
data class DiagnosticsUiState(
    /** 判定を記録する。 */
    val enabled: Boolean,
    /** 新しい順。 */
    val entries: List<EventLog.Entry>,
)

/**
 * 診断（判定の記録）画面の状態と操作。表示と消去だけで、共有・コピーなど外部への出力は持たない。
 * 記録をオフにしても、これまでの記録は残る（消すのは [clear] だけ）。
 */
class DiagnosticsViewModel(
    private val settings: SettingsRepository,
    private val log: EventLog,
) : ViewModel() {

    private val _uiState = MutableStateFlow(read())
    val uiState: StateFlow<DiagnosticsUiState> = _uiState.asStateFlow()

    /** 画面の外で増える記録を読み直す。 */
    fun refresh() {
        _uiState.update { read() }
    }

    fun setEnabled(enabled: Boolean) {
        settings.diagnosticsEnabled = enabled
        _uiState.update { it.copy(enabled = enabled) }
    }

    fun clear() {
        log.clear()
        _uiState.update { it.copy(entries = emptyList()) }
    }

    private fun read() = DiagnosticsUiState(settings.diagnosticsEnabled, log.read())
}
