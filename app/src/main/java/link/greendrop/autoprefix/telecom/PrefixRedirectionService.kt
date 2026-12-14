package link.greendrop.autoprefix.telecom

import android.net.Uri
import android.telecom.CallRedirectionService
import android.telecom.PhoneAccountHandle
import link.greendrop.autoprefix.core.PrefixRule
import link.greendrop.autoprefix.log.EventLog
import link.greendrop.autoprefix.log.NumberMask
import link.greendrop.autoprefix.settings.PrefixSettings

/**
 * 発信ごとに呼ばれ、付与対象の番号にはプレフィックスを付けて発信し直す。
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
        var actionName = "PlaceUnmodified"
        try {
            val decision = if (number.scheme == "tel") {
                PrefixRule(PrefixSettings(this).prefix).decide(number.schemeSpecificPart.orEmpty())
            } else {
                null
            }
            if (decision is PrefixRule.Decision.Prefixed) {
                redirectCall(telUri(decision.number), account, false)
                actionName = "Redirect"
            } else {
                placeCallUnmodified()
            }
        } catch (e: Exception) {
            // 例外メッセージに番号が含まれうるため、種類だけを記録する。
            actionName = "Error(${e.javaClass.simpleName}) -> PlaceUnmodified"
            placeCallUnmodified()
        }
        val elapsedMs = (System.nanoTime() - start) / 1_000_000
        record(
            "onPlaceCall[$variant] handle=${mask(handle)} original=${original?.let { mask(it) } ?: "-"} " +
                "scheme=${handle.scheme} interactive=$allowInteractive action=$actionName elapsed=${elapsedMs}ms",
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
