package link.greendrop.autoprefix.redirect

import android.net.Uri
import android.telecom.CallRedirectionService
import android.telecom.PhoneAccountHandle
import link.greendrop.autoprefix.rule.PrefixRule

/**
 * 発信ごとに呼ばれ、設定中の検証モードに従って応答する（PoC・使い捨て）。
 *
 * - 5 秒以内に応答しないと発信がキャンセルされるため、重い処理は置かない。
 * - 番号はログに出さない。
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
        respond(originalHandle, initialPhoneAccount)
    }

    override fun onPlaceCall(
        handle: Uri,
        initialPhoneAccount: PhoneAccountHandle,
        allowInteractiveResponse: Boolean,
    ) {
        respond(handle, initialPhoneAccount)
    }

    private fun respond(handle: Uri, account: PhoneAccountHandle) {
        try {
            if (handle.scheme != "tel") {
                placeCallUnmodified()
                return
            }
            val settings = PocSettings(this)
            val action = planRedirect(
                mode = settings.mode,
                rule = PrefixRule(settings.prefix),
                number = handle.schemeSpecificPart.orEmpty(),
            )
            when (action) {
                RedirectAction.PlaceUnmodified -> placeCallUnmodified()
                RedirectAction.Cancel -> cancelCall()
                is RedirectAction.Redirect ->
                    redirectCall(telUri(action.number), account, settings.confirmFirst)
                is RedirectAction.Alternate ->
                    placeCallToAlternateNumber(telUri(action.number), account, settings.confirmFirst)
            }
        } catch (e: Exception) {
            // 例外の内容に番号が含まれうるためメッセージは出さない。
            placeCallUnmodified()
        }
    }

    private fun telUri(number: String): Uri = Uri.fromParts("tel", number, null)
}
