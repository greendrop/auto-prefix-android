package link.greendrop.autoprefix.core

import link.greendrop.autoprefix.core.PrefixRule.Decision
import link.greendrop.autoprefix.core.PrefixRule.Reason

/** 発信先の URI を scheme と番号に分けたもの。番号がログに出ないよう、data class にしない。 */
class CallHandle(val scheme: String?, val number: String)

/**
 * 1 回の発信にプレフィックスを付けるかを判定する。
 *
 * @param originalHandle ダイヤルされたままの形式。渡されない端末では null。
 * @param excludedNumbers ユーザーが登録した除外番号。
 * @param networkCountryIso 接続中のネットワークの国コード。取得できなければ null か空。
 */
fun decideCall(
    handle: CallHandle,
    originalHandle: CallHandle?,
    enabled: Boolean,
    prefix: String,
    excludedNumbers: Set<String>,
    networkCountryIso: String?,
): Decision {
    val handles = listOfNotNull(handle, originalHandle)
    if (handles.any { it.scheme != "tel" }) return Decision.Unchanged(Reason.NOT_TEL)
    if (!enabled) return Decision.Unchanged(Reason.DISABLED)
    if (isOutsideJapan(networkCountryIso)) return Decision.Unchanged(Reason.OUTSIDE_JAPAN)

    // 両方が同じ付与結果のときだけ付与する。プレフィックスの検証は PrefixRule が行う。
    val rule = PrefixRule(prefix)
    val decisions = handles.map { rule.decide(it.number) }
    decisions.firstOrNull { it is Decision.Unchanged }?.let { return it }
    val decision = decisions.distinct().singleOrNull()
        ?: return Decision.Unchanged(Reason.HANDLE_MISMATCH)

    val number = PhoneNumber.normalize(handle.number)
    if (excludedNumbers.any { PhoneNumber.normalize(it) == number }) {
        return Decision.Unchanged(Reason.USER_EXCLUDED)
    }
    return decision
}

/** 国コードが取得できて日本以外のときだけ true。取得できない場合は日本とみなす。 */
fun isOutsideJapan(networkCountryIso: String?): Boolean =
    !networkCountryIso.isNullOrEmpty() && !networkCountryIso.equals("jp", ignoreCase = true)
