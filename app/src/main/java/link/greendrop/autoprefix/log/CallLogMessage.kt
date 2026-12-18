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
    /** `onPlaceCall()` から選択画面の最初の表示までの時間。表示していなければ null。 */
    val shownMs: Long? = null,
    /** 発信を取りやめた（`Cancel`）。 */
    val canceled: Boolean = false,
)

private val CALL_LOG_PATTERN = Regex(
    """onPlaceCall\[(\S+)] handle=(\S+) original=(\S+) result=(Redirect|Unmodified|Cancel)""" +
        """(?: reason=(\S+))? elapsed=(\d+)ms(?: shown=(\d+)ms)?( $SLOW_MARK)?""",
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
        shownMs = g[7].toLongOrNull(),
        slow = g[8].isNotEmpty(),
        canceled = g[4] == "Cancel",
    )
}

/** ダイアログを使った発信の結果。 */
sealed interface SelectionOutcome {
    /** [prefix] を選んだ。プレフィックスは電話番号ではないので記録してよい。 */
    data class Chosen(val prefix: String) : SelectionOutcome
    data object NoPrefix : SelectionOutcome
    data object Canceled : SelectionOutcome
    data object TimedOut : SelectionOutcome

    /** 次の発信が来たため、ダイアログをやめて無変更にした。 */
    data object Replaced : SelectionOutcome

    /** ロック中のため、ダイアログを出さなかった。 */
    data object Locked : SelectionOutcome

    /** TalkBack などの画面読み上げが有効で、3.5 秒では読み上げが終わらないため、ダイアログを出さなかった。 */
    data object ScreenReader : SelectionOutcome

    /** プロセスの起動に時間がかかり、選ぶ時間が残っていないため、ダイアログを出さなかった。 */
    data object ColdStart : SelectionOutcome

    /** `allowInteractiveResponse=false` のため、ダイアログを出さなかった。 */
    data object NotInteractive : SelectionOutcome
    data class Failed(val error: Exception) : SelectionOutcome
}

/**
 * ダイアログを使った発信の結果を [EventLog] の 1 行にする。形式は [callLogMessage] と同じ。
 * 番号は下 4 桁以外を伏せる。例外はメッセージに番号が含まれうるため、種類だけを残す。
 */
fun selectionLogMessage(
    variant: String,
    number: String,
    originalNumber: String?,
    outcome: SelectionOutcome,
    elapsedMs: Long,
    shownMs: Long? = null,
): String {
    val result = when (outcome) {
        is SelectionOutcome.Chosen -> "Redirect reason=SELECTED(${outcome.prefix})"
        SelectionOutcome.NoPrefix -> "Unmodified reason=NO_PREFIX_CHOSEN"
        SelectionOutcome.Canceled -> "Cancel reason=CANCELED"
        SelectionOutcome.TimedOut -> "Unmodified reason=TIMEOUT"
        SelectionOutcome.Replaced -> "Unmodified reason=REPLACED"
        SelectionOutcome.Locked -> "Unmodified reason=LOCKED"
        SelectionOutcome.NotInteractive -> "Unmodified reason=NOT_INTERACTIVE"
        SelectionOutcome.ScreenReader -> "Unmodified reason=SCREEN_READER"
        SelectionOutcome.ColdStart -> "Unmodified reason=COLD_START"
        is SelectionOutcome.Failed -> "Unmodified reason=ERROR(${outcome.error.javaClass.simpleName})"
    }
    val handle = NumberMask.maskExceptLast4(number)
    val original = originalNumber?.let { NumberMask.maskExceptLast4(it) } ?: "-"
    // 選択を待った時間は遅さではないので、待たずに応答した場合だけ印を付ける。
    val waited = outcome is SelectionOutcome.Chosen || outcome == SelectionOutcome.NoPrefix ||
        outcome == SelectionOutcome.Canceled || outcome == SelectionOutcome.TimedOut ||
        outcome == SelectionOutcome.Replaced
    val slow = if (!waited && elapsedMs > SLOW_THRESHOLD_MS) " $SLOW_MARK" else ""
    val shown = shownMs?.let { " shown=${it}ms" } ?: ""
    return "onPlaceCall[$variant] handle=$handle original=$original result=$result elapsed=${elapsedMs}ms$shown$slow"
}
