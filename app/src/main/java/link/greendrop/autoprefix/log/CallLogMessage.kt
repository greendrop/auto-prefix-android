package link.greendrop.autoprefix.log

import link.greendrop.autoprefix.core.PrefixRule.Decision

/** これを超えた応答は遅いとみなし、記録に [SLOW_MARK] を付ける（設計の目安は 100ms）。 */
const val SLOW_THRESHOLD_MS = 100L

const val SLOW_MARK = "SLOW"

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
    val slow = if (elapsedMs > SLOW_THRESHOLD_MS) " $SLOW_MARK" else ""
    return "onPlaceCall[$variant] handle=$handle original=$original result=$result elapsed=${elapsedMs}ms$slow"
}

/** 画面に出すための、[callLogMessage] の読み取り結果。 */
data class ParsedCallLog(
    val variant: String,
    val handle: String,
    val original: String?,
    val redirected: Boolean,
    /** [Decision.Unchanged] の理由名、または `ERROR(例外名)`。理由がなければ null。 */
    val reason: String?,
    val elapsedMs: Long,
    val slow: Boolean,
)

private val CALL_LOG_PATTERN = Regex(
    """onPlaceCall\[(\S+)] handle=(\S+) original=(\S+) result=(Redirect|Unmodified)""" +
        """(?: reason=(\S+))? elapsed=(\d+)ms( $SLOW_MARK)?""",
)

/** [callLogMessage] の形式でなければ null（その場合は元の文字列をそのまま表示する）。 */
fun parseCallLog(message: String): ParsedCallLog? {
    val m = CALL_LOG_PATTERN.matchEntire(message) ?: return null
    val g = m.groupValues
    return ParsedCallLog(
        variant = g[1],
        handle = g[2],
        original = g[3].takeIf { it != "-" },
        redirected = g[4] == "Redirect",
        reason = g[5].ifEmpty { null },
        elapsedMs = g[6].toLongOrNull() ?: return null,
        slow = g[7].isNotEmpty(),
    )
}
