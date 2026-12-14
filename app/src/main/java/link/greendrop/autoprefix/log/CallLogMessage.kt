package link.greendrop.autoprefix.log

import link.greendrop.autoprefix.core.PrefixRule.Decision

/**
 * 1 回の発信の判定を [EventLog] に残す 1 行にする。Android 依存なし。
 *
 * 番号はここで下 4 桁以外を伏せるため、呼び出し側は生の番号を渡してよい。
 *
 * @param decision 判定結果。[error] があるときは使わない。
 * @param error 例外で無変更にした場合の例外。メッセージに番号が含まれうるため、種類だけを残す。
 */
fun callLogMessage(
    variant: String,
    number: String,
    originalNumber: String?,
    decision: Decision?,
    error: Exception?,
    elapsedMs: Long,
): String {
    val result = when {
        error != null -> "Unmodified reason=ERROR(${error.javaClass.simpleName})"
        decision is Decision.Prefixed -> "Redirect"
        decision is Decision.Unchanged -> "Unmodified reason=${decision.reason}"
        else -> "Unmodified"
    }
    val handle = NumberMask.maskExceptLast4(number)
    val original = originalNumber?.let { NumberMask.maskExceptLast4(it) } ?: "-"
    return "onPlaceCall[$variant] handle=$handle original=$original result=$result elapsed=${elapsedMs}ms"
}
