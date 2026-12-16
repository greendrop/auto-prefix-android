package link.greendrop.autoprefix.core

import link.greendrop.autoprefix.core.PrefixRule.Decision
import link.greendrop.autoprefix.core.PrefixRule.Reason

/** 選択ダイアログの 1 行。[number] は、この行を選んだときに発信する、プレフィックス付きの番号。 */
class PrefixOption(val id: String, val name: String, val prefix: String, val number: String)

/** 1 回の発信の扱い。 */
sealed interface CallPlan {
    /** ダイアログを出さず、番号を変えずに発信する。 */
    data class Unchanged(val reason: Reason) : CallPlan

    /** ダイアログで選ばせる。選択肢は一覧の順。「プレフィックスなし」は含まない。 */
    class Ask(val options: List<PrefixOption>) : CallPlan
}

/**
 * 発信のたびに、ダイアログを出すか、出さずに無変更にするかを決める。Android 依存なし。
 *
 * 緊急番号・特番・国外・すでに 184・186 などが付いた番号は、ダイアログを出さない。
 * 有効なプレフィックスのどれか 1 つでも二重付与になる番号は、判定できないものとして無変更にする。
 *
 * @param showDialog オフのときは付与しない（ダイアログも出さない）。
 * @param prefixes 一覧。有効なものだけを選択肢にする。
 */
fun planCall(
    handle: CallHandle,
    originalHandle: CallHandle?,
    showDialog: Boolean,
    prefixes: List<PrefixEntry>,
    networkCountryIso: String?,
): CallPlan {
    val candidates = prefixes.filter { it.enabled }
    val results = candidates.map {
        it to decideCall(handle, originalHandle, enabled = showDialog, prefix = it.number, networkCountryIso)
    }
    if (!showDialog) return CallPlan.Unchanged(Reason.DISABLED)
    if (candidates.isEmpty()) return CallPlan.Unchanged(Reason.NO_PREFIX)

    val unchanged = results.mapNotNull { (_, d) -> (d as? Decision.Unchanged)?.reason }
    if (Reason.ALREADY_PREFIXED in unchanged) return CallPlan.Unchanged(Reason.ALREADY_PREFIXED)

    val options = results.mapNotNull { (entry, d) ->
        (d as? Decision.Prefixed)?.let { PrefixOption(entry.id, entry.name, entry.number, it.number) }
    }
    // 1 つでも付与できない（番号の種類・国外など）なら、全体を無変更にする。
    val firstUnchanged = unchanged.firstOrNull { it != Reason.INVALID_PREFIX }
    if (firstUnchanged != null) return CallPlan.Unchanged(firstUnchanged)
    if (options.isEmpty()) return CallPlan.Unchanged(Reason.INVALID_PREFIX)
    return CallPlan.Ask(options)
}
