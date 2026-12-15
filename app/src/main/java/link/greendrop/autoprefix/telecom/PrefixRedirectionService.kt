package link.greendrop.autoprefix.telecom

import android.content.Intent
import android.net.Uri
import android.telecom.CallRedirectionService
import android.telecom.PhoneAccountHandle
import android.telephony.TelephonyManager
import link.greendrop.autoprefix.core.CallHandle
import link.greendrop.autoprefix.core.PrefixRule
import link.greendrop.autoprefix.core.PrefixRule.Decision
import link.greendrop.autoprefix.core.decideCall
import link.greendrop.autoprefix.log.EventLog
import link.greendrop.autoprefix.log.FileEventLog
import link.greendrop.autoprefix.log.NumberMask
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
        respond("4arg", handle, originalHandle, initialPhoneAccount, allowInteractiveResponse)
    }

    override fun onPlaceCall(
        handle: Uri,
        initialPhoneAccount: PhoneAccountHandle,
        allowInteractiveResponse: Boolean,
    ) {
        respond("3arg", handle, null, initialPhoneAccount, allowInteractiveResponse)
    }

    override fun onRedirectionTimeout() {
        record("onRedirectionTimeout")
    }

    private fun respond(
        variant: String,
        handle: Uri,
        originalHandle: Uri?,
        account: PhoneAccountHandle,
        allowInteractive: Boolean,
    ) {
        val start = System.nanoTime()
        var decision: Decision? = null
        var error: Exception? = null
        try {
            val result = decide(handle, originalHandle)
            decision = result
            when (result) {
                is Decision.Prefixed ->
                    if (allowInteractive) {
                        // PoC: 応答を保留して選択画面を出す。
                        holdAndAsk(variant, handle, result, account, start)
                        return
                    } else {
                        record("poc allowInteractive=false -> unmodified")
                        placeCallUnmodified()
                    }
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

    // ---- PoC ここから ----

    private fun holdAndAsk(
        variant: String,
        handle: Uri,
        a: Decision.Prefixed,
        account: PhoneAccountHandle,
        start: Long,
    ) {
        val masked = NumberMask.maskExceptLast4(handle.schemeSpecificPart.orEmpty())
        val settings = SharedPreferencesSettingsRepository(this)
        val prefixA = settings.prefix
        val number = handle.schemeSpecificPart.orEmpty()
        val b = PrefixRule(POC_PREFIX_B).decide(number)
        val c = PrefixRule(POC_PREFIX_C).decide(number)
        val holdMs = getSharedPreferences("poc", MODE_PRIVATE).getLong("hold_ms", 4000L)
        fun ms() = (System.nanoTime() - start) / 1_000_000

        val pending = PocPicker.Pending(
            maskedNumber = masked,
            labelA = prefixA,
            labelB = POC_PREFIX_B,
            labelC = POC_PREFIX_C,
            startNanos = start,
            allowInteractive = true,
        ) { choice, note ->
            try {
                when (choice) {
                    PocPicker.Choice.A -> redirectCall(telUri(a.number), account, false)
                    PocPicker.Choice.B ->
                        if (b is Decision.Prefixed) redirectCall(telUri(b.number), account, false)
                        else placeCallUnmodified()
                    PocPicker.Choice.C ->
                        if (c is Decision.Prefixed) redirectCall(telUri(c.number), account, false)
                        else placeCallUnmodified()
                    PocPicker.Choice.NONE, PocPicker.Choice.TIMEOUT, PocPicker.Choice.ERROR ->
                        placeCallUnmodified()
                    PocPicker.Choice.CANCEL -> cancelCall()
                }
                record("poc $variant $masked resolved=$choice $note at=${ms()}ms hold=${holdMs}ms")
            } catch (e: Exception) {
                record("poc $variant resolve failed ${e.javaClass.simpleName} at=${ms()}ms")
            }
        }
        PocPicker.register(pending, holdMs)
        record("poc $variant $masked held allowInteractive=true hold=${holdMs}ms at=${ms()}ms")
        try {
            val intent = Intent(this, PocPickerActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS)
            startActivity(intent)
            record("poc startActivity returned at=${ms()}ms")
        } catch (e: Exception) {
            record("poc startActivity failed ${e.javaClass.simpleName} at=${ms()}ms")
            PocPicker.resolve(pending, PocPicker.Choice.ERROR, "startActivity")
        }
    }

    // ---- PoC ここまで ----

    private fun decide(handle: Uri, originalHandle: Uri?): Decision {
        val settings = SharedPreferencesSettingsRepository(this)
        return decideCall(
            handle = handle.toCallHandle(),
            originalHandle = originalHandle?.toCallHandle(),
            enabled = settings.enabled,
            prefix = settings.prefix,
            excludedNumbers = settings.excludedNumbers,
            // PoC: エミュレータは国コードが us のため、poc/force_jp=true で日本とみなす。
            networkCountryIso = if (getSharedPreferences("poc", MODE_PRIVATE).getBoolean("force_jp", false)) {
                "jp"
            } else {
                getSystemService(TelephonyManager::class.java)?.networkCountryIso
            },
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

    private companion object {
        /** PoC の選択肢。A は設定画面のプレフィックス（G-Call なら 0063）。 */
        const val POC_PREFIX_B = "184"
        const val POC_PREFIX_C = "186"
    }

    private fun telUri(number: String): Uri = Uri.fromParts("tel", number, null)
}
