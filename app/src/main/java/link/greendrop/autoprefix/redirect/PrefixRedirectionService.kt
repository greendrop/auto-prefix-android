package link.greendrop.autoprefix.redirect

import android.net.Uri
import android.telecom.CallRedirectionService
import android.telecom.PhoneAccountHandle
import link.greendrop.autoprefix.log.EventLog
import link.greendrop.autoprefix.log.NumberMask
import link.greendrop.autoprefix.rule.PrefixRule

/**
 * 発信ごとに呼ばれ、設定中の検証モードに従って応答する（PoC・使い捨て）。
 *
 * - 5 秒以内に応答しないと発信がキャンセルされるため、重い処理は置かない。
 * - 番号は Logcat に出さない。[EventLog] には下 4 桁以外を伏せて記録する。
 * - 想定外のときは必ず `placeCallUnmodified()` に倒す。
 */
class PrefixRedirectionService : CallRedirectionService() {

    override fun onPlaceCall(
        handle: Uri,
        originalHandle: Uri,
        initialPhoneAccount: PhoneAccountHandle,
        allowInteractiveResponse: Boolean,
    ) {
        // 4 引数版の handle は E.164、originalHandle はダイヤルされたままの形式。
        respond(
            variant = "4arg",
            number = originalHandle,
            handle = handle,
            original = originalHandle,
            account = initialPhoneAccount,
            allowInteractive = allowInteractiveResponse,
        )
    }

    override fun onPlaceCall(
        handle: Uri,
        initialPhoneAccount: PhoneAccountHandle,
        allowInteractiveResponse: Boolean,
    ) {
        respond(
            variant = "3arg",
            number = handle,
            handle = handle,
            original = null,
            account = initialPhoneAccount,
            allowInteractive = allowInteractiveResponse,
        )
    }

    override fun onRedirectionTimeout() {
        record("onRedirectionTimeout")
    }

    private fun respond(
        variant: String,
        number: Uri,
        handle: Uri,
        original: Uri?,
        account: PhoneAccountHandle,
        allowInteractive: Boolean,
    ) {
        val start = System.nanoTime()
        var mode: RedirectMode? = null
        var confirmFirst: Boolean? = null
        var actionName: String
        try {
            if (number.scheme != "tel") {
                actionName = "PlaceUnmodified(non-tel)"
                placeCallUnmodified()
            } else {
                val settings = PocSettings(this)
                val currentMode = settings.mode
                val confirm = settings.confirmFirst
                mode = currentMode
                confirmFirst = confirm
                val action = planRedirect(
                    mode = currentMode,
                    rule = PrefixRule(settings.prefix),
                    number = number.schemeSpecificPart.orEmpty(),
                )
                actionName = action.javaClass.simpleName
                when (action) {
                    RedirectAction.PlaceUnmodified -> placeCallUnmodified()
                    RedirectAction.Cancel -> cancelCall()
                    is RedirectAction.Redirect ->
                        redirectCall(telUri(action.number), account, confirm)
                    is RedirectAction.Alternate ->
                        placeCallToAlternateNumber(telUri(action.number), account, confirm)
                }
            }
        } catch (e: Exception) {
            // 例外メッセージに番号が含まれうるため、種類だけを記録する。
            actionName = "Error(${e.javaClass.simpleName}) -> PlaceUnmodified"
            placeCallUnmodified()
        }
        val elapsedMs = (System.nanoTime() - start) / 1_000_000
        record(
            "onPlaceCall[$variant] handle=${mask(handle)} original=${original?.let { mask(it) } ?: "-"} " +
                "scheme=${handle.scheme} interactive=$allowInteractive mode=${mode ?: "-"} " +
                "confirmFirst=${confirmFirst ?: "-"} action=$actionName elapsed=${elapsedMs}ms",
        )
    }

    private fun mask(uri: Uri): String = NumberMask.maskExceptLast4(uri.schemeSpecificPart.orEmpty())

    /** ログの失敗で発信を妨げない。 */
    private fun record(message: String) {
        try {
            EventLog(this).append(message)
        } catch (_: Exception) {
        }
    }

    private fun telUri(number: String): Uri = Uri.fromParts("tel", number, null)
}
