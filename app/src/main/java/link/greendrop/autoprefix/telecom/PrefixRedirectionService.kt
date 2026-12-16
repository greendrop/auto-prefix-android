package link.greendrop.autoprefix.telecom

import android.net.Uri
import android.telecom.CallRedirectionService
import android.telecom.PhoneAccountHandle
import android.telephony.TelephonyManager
import link.greendrop.autoprefix.core.CallHandle
import link.greendrop.autoprefix.core.PrefixRule.Decision
import link.greendrop.autoprefix.core.decideCall
import link.greendrop.autoprefix.core.firstEnabled
import link.greendrop.autoprefix.log.EventLog
import link.greendrop.autoprefix.log.FileEventLog
import link.greendrop.autoprefix.log.callLogMessage
import link.greendrop.autoprefix.settings.SharedPreferencesSettingsRepository

/**
 * 発信ごとに呼ばれ、[decideCall] が付与すると判定した番号はプレフィックスを付けて発信し直す。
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
        respond("4arg", handle, originalHandle, initialPhoneAccount)
    }

    override fun onPlaceCall(
        handle: Uri,
        initialPhoneAccount: PhoneAccountHandle,
        allowInteractiveResponse: Boolean,
    ) {
        respond("3arg", handle, null, initialPhoneAccount)
    }

    override fun onRedirectionTimeout() {
        record("onRedirectionTimeout")
    }

    private fun respond(variant: String, handle: Uri, originalHandle: Uri?, account: PhoneAccountHandle) {
        val start = System.nanoTime()
        var decision: Decision? = null
        var error: Exception? = null
        try {
            val result = decide(handle, originalHandle)
            decision = result
            when (result) {
                // 確認ダイアログは出さない。
                is Decision.Prefixed -> redirectCall(telUri(result.number), account, false)
                is Decision.Unchanged -> placeCallUnmodified()
            }
        } catch (e: Exception) {
            error = e
            placeCallUnmodified()
        }
        val elapsedMs = (System.nanoTime() - start) / 1_000_000
        // 記録は応答した後に行う。
        record(
            callLogMessage(
                variant = variant,
                number = handle.schemeSpecificPart.orEmpty(),
                originalNumber = originalHandle?.schemeSpecificPart,
                decision = decision,
                error = error,
                elapsedMs = elapsedMs,
            ),
        )
    }

    private fun decide(handle: Uri, originalHandle: Uri?): Decision {
        // 選択ダイアログができるまでは、並び順で最初の有効なプレフィックスを付ける。
        val active = SharedPreferencesSettingsRepository(this).prefixes.firstEnabled()
        return decideCall(
            handle = handle.toCallHandle(),
            originalHandle = originalHandle?.toCallHandle(),
            enabled = active != null,
            prefix = active?.number.orEmpty(),
            networkCountryIso = getSystemService(TelephonyManager::class.java)?.networkCountryIso,
        )
    }

    private fun Uri.toCallHandle() = CallHandle(scheme, schemeSpecificPart.orEmpty())

    /** ログの失敗で発信を妨げない。 */
    private fun record(message: String) {
        try {
            FileEventLog(this).append(message)
        } catch (_: Exception) {
        }
    }

    private fun telUri(number: String): Uri = Uri.fromParts("tel", number, null)
}
