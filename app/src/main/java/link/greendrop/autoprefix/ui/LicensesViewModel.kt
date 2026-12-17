package link.greendrop.autoprefix.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** ライセンス一覧の状態。[libraries] が null の間は読み込み中。 */
data class LicensesUiState(val libraries: List<LibraryLicense>? = null)

/** ライセンス一覧の読み込み。ファイルを読むので、メインスレッドの外で行う。 */
class LicensesViewModel(private val load: () -> String) : ViewModel() {
    private val _uiState = MutableStateFlow(LicensesUiState())
    val uiState: StateFlow<LicensesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val libraries = withContext(Dispatchers.Default) {
                try {
                    parseLicenses(load())
                } catch (_: Exception) {
                    emptyList()
                }
            }
            _uiState.value = LicensesUiState(libraries)
        }
    }
}
