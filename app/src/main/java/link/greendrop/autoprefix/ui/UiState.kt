package link.greendrop.autoprefix.ui

import link.greendrop.autoprefix.core.PrefixRule.Decision
import link.greendrop.autoprefix.core.PrefixValidator
import link.greendrop.autoprefix.log.EventLog
import link.greendrop.autoprefix.telecom.RoleState

/** プレフィックスが付与されない理由。画面には、この順で表示する。 */
enum class Blocker {
    ROLE_UNAVAILABLE,
    ROLE_NOT_HELD,
    NO_PREFIX,

    /** 保存済みの値が [PrefixValidator] を通らない（以前の画面で保存した場合）。 */
    INVALID_PREFIX,
    DISABLED,
    OUTSIDE_JAPAN,
}

/** 除外番号を追加できない理由。 */
enum class ExcludedNumberError { INVALID, DUPLICATE }

/**
 * 画面の状態。
 *
 * 入力中の番号が含まれるため、data class の `toString()` をログに出さないこと。
 */
data class UiState(
    val roleState: RoleState,
    val enabled: Boolean,
    /** 保存済みのプレフィックス。 */
    val savedPrefix: String,
    /** 入力欄の値。「保存」を押すまで反映しない。 */
    val prefixInput: String,
    val prefixError: PrefixValidator.Error? = null,
    /** 全桁。本人の確認用。 */
    val excludedNumbers: List<String>,
    val excludedInput: String = "",
    val excludedError: ExcludedNumberError? = null,
    val checkInput: String = "",
    /** [checkInput] に発信した場合の判定。未入力なら null。 */
    val checkResult: Decision? = null,
    /** 新しい順。番号は下 4 桁以外を伏せてある。 */
    val logEntries: List<EventLog.Entry>,
    val blockers: List<Blocker> = emptyList(),
)
