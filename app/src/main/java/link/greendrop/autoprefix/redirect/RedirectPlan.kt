package link.greendrop.autoprefix.redirect

import link.greendrop.autoprefix.rule.PrefixRule

/** 検証モード。[PrefixRedirectionService] の応答を切り替える。 */
enum class RedirectMode {
    /** `placeCallUnmodified()`: 発信の捕捉だけを確認（Q1）。 */
    PASS,

    /** `redirectCall()`: ゲートウェイ経由（Q2）。 */
    GATEWAY,

    /** `placeCallToAlternateNumber()`: 別番号で発信（Q3）。 */
    ALTERNATE,

    /** `cancelCall()`: 捕捉と応答経路の確認用。 */
    CANCEL,
}

/** サービスが Telecom に返す応答。 */
sealed interface RedirectAction {
    data object PlaceUnmodified : RedirectAction
    data object Cancel : RedirectAction
    data class Redirect(val number: String) : RedirectAction
    data class Alternate(val number: String) : RedirectAction
}

/**
 * モードと番号から応答を決める。Android 依存なし。
 *
 * 緊急番号はモードにかかわらず必ず無変更で通す。
 * 付与対象と判定できない番号も無変更。
 */
fun planRedirect(mode: RedirectMode, rule: PrefixRule, number: String): RedirectAction {
    val decision = rule.decide(number)
    if (decision == PrefixRule.Decision.Unchanged(PrefixRule.Reason.EMERGENCY)) {
        return RedirectAction.PlaceUnmodified
    }
    return when (mode) {
        RedirectMode.PASS -> RedirectAction.PlaceUnmodified
        RedirectMode.CANCEL -> RedirectAction.Cancel
        RedirectMode.GATEWAY -> when (decision) {
            is PrefixRule.Decision.Prefixed -> RedirectAction.Redirect(decision.number)
            is PrefixRule.Decision.Unchanged -> RedirectAction.PlaceUnmodified
        }
        RedirectMode.ALTERNATE -> when (decision) {
            is PrefixRule.Decision.Prefixed -> RedirectAction.Alternate(decision.number)
            is PrefixRule.Decision.Unchanged -> RedirectAction.PlaceUnmodified
        }
    }
}
