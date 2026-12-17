package link.greendrop.autoprefix.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import link.greendrop.autoprefix.settings.SettingsRepository
import link.greendrop.autoprefix.settings.ThemeMode

/** 設定画面の状態。 */
data class SettingsUiState(
    val themeMode: ThemeMode,
    /** 「バージョン」に出す文字列（`1.0 (1)`）。 */
    val version: String,
)

/**
 * 設定画面の状態と操作。テーマは画面全体に効くため、アクティビティの ViewModel として持つ。
 *
 * @param version 「バージョン」に出す文字列。
 */
class SettingsViewModel(
    private val settings: SettingsRepository,
    version: String,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState(settings.themeMode, version))
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        settings.themeMode = mode
        _uiState.update { it.copy(themeMode = mode) }
    }
}
