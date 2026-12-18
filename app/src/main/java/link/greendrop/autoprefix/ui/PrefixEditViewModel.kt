package link.greendrop.autoprefix.ui

import androidx.lifecycle.ViewModel
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import link.greendrop.autoprefix.core.PrefixEntry
import link.greendrop.autoprefix.core.PrefixNameValidator
import link.greendrop.autoprefix.core.PrefixValidator
import link.greendrop.autoprefix.core.hasNumber
import link.greendrop.autoprefix.core.removed
import link.greendrop.autoprefix.core.upserted
import link.greendrop.autoprefix.settings.SettingsRepository

/** 番号を保存できない理由。[PrefixValidator.Error] に、一覧との重複を足したもの。 */
enum class NumberIssue { EMPTY, NOT_DIGITS, TOO_SHORT, EMERGENCY, MOBILE, DUPLICATE }

/** 「プレフィックスの設定」画面の状態。 */
data class PrefixEditState(
    val name: String,
    val number: String,
    /** 既存の項目を編集しているとき true。削除ができる。 */
    val isEditing: Boolean,
    /** 保存を押したあとにだけ入る。入力し直すと消える。 */
    val nameError: PrefixNameValidator.Error? = null,
    val numberError: NumberIssue? = null,
)

/**
 * 「プレフィックスの設定」画面の状態と操作。追加と編集で共通。
 *
 * @param editingId 編集する項目の id。追加なら null。
 * @param seed 追加のときの、入力欄の初期値（候補から選んだ場合）。編集では使わない。
 */
class PrefixEditViewModel(
    private val settings: SettingsRepository,
    private val editingId: String? = null,
    seed: PrefixEntry? = null,
    /** 保存された名前を、入力欄に出す名前にする。候補で名前未変更なら、いまの言語の名前にする。 */
    private val displayName: (id: String, name: String) -> String = { _, name -> name },
    private val newId: () -> String = { UUID.randomUUID().toString() },
) : ViewModel() {

    private val original: PrefixEntry? = editingId?.let { id -> settings.prefixes.firstOrNull { it.id == id } }

    private val _uiState = MutableStateFlow(
        PrefixEditState(
            name = original?.let { displayName(it.id, it.name) } ?: seed?.name.orEmpty(),
            number = original?.number ?: seed?.number.orEmpty(),
            isEditing = original != null,
        ),
    )
    val uiState: StateFlow<PrefixEditState> = _uiState.asStateFlow()

    private val seedId: String? = if (original == null) seed?.id else null

    fun setName(name: String) = _uiState.update { it.copy(name = name, nameError = null) }

    fun setNumber(number: String) = _uiState.update { it.copy(number = number, numberError = null) }

    /**
     * 入力を確かめて保存する。
     * @return 保存できたら true。できなければ理由を状態に入れる。
     */
    fun save(): Boolean {
        val current = _uiState.value
        val name = current.name.trim()
        val number = current.number.trim()
        val nameError = PrefixNameValidator.validate(name)
        val numberError = numberIssue(number)
        if (nameError != null || numberError != null) {
            _uiState.update { it.copy(nameError = nameError, numberError = numberError) }
            return false
        }
        val list = settings.prefixes
        val id = original?.id ?: uniqueId(list)
        // 候補の既定の名前のまま保存するときは、名前を持たせない（表示のときの言語で訳すため）。
        val storedName = if (PrefixEntry.isDefaultName(id, name)) "" else name
        val entry = original?.copy(name = storedName, number = number)
            ?: PrefixEntry(id = id, name = storedName, number = number, enabled = true)
        settings.prefixes = list.upserted(entry)
        return true
    }

    /** 編集中の項目を一覧から消す。追加のときは何もしない。 */
    fun delete() {
        val id = original?.id ?: return
        settings.prefixes = settings.prefixes.removed(id)
    }

    private fun numberIssue(number: String): NumberIssue? = when (PrefixValidator.validate(number)) {
        PrefixValidator.Error.EMPTY -> NumberIssue.EMPTY
        PrefixValidator.Error.NOT_DIGITS -> NumberIssue.NOT_DIGITS
        PrefixValidator.Error.TOO_SHORT -> NumberIssue.TOO_SHORT
        PrefixValidator.Error.EMERGENCY -> NumberIssue.EMERGENCY
        PrefixValidator.Error.MOBILE -> NumberIssue.MOBILE
        null -> if (settings.prefixes.hasNumber(number, exceptId = original?.id)) NumberIssue.DUPLICATE else null
    }

    /** 候補（184・186）から追加するときは候補の id を使う。すでに使われていれば作り直す。 */
    private fun uniqueId(list: List<PrefixEntry>): String {
        val preferred = seedId
        return if (preferred != null && list.none { it.id == preferred }) preferred else newId()
    }
}
