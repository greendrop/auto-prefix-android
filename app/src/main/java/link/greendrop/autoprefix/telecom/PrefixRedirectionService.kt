package link.greendrop.autoprefix.telecom

import android.app.KeyguardManager
import android.content.Intent
import android.net.Uri
import android.os.Process
import android.os.SystemClock
import android.telecom.CallRedirectionService
import android.telecom.PhoneAccountHandle
import android.telephony.TelephonyManager
import android.view.accessibility.AccessibilityManager
import link.greendrop.autoprefix.core.CallHandle
import link.greendrop.autoprefix.core.CallPlan
import link.greendrop.autoprefix.core.PrefixOption
import link.greendrop.autoprefix.core.PrefixRule.Decision
import link.greendrop.autoprefix.core.planCall
import link.greendrop.autoprefix.log.EventLog
import link.greendrop.autoprefix.log.FileEventLog
import link.greendrop.autoprefix.log.GatedEventLog
import link.greendrop.autoprefix.log.NumberMask
import link.greendrop.autoprefix.log.SelectionOutcome
import link.greendrop.autoprefix.log.callLogMessage
import link.greendrop.autoprefix.log.selectionLogMessage
import link.greendrop.autoprefix.settings.SharedPreferencesSettingsRepository
import link.greendrop.autoprefix.ui.PrefixPickerActivity

/**
 * 発信ごとに呼ばれ、[planCall] の結果に従う。
 *
 * - ダイアログを出さない発信（緊急番号・特番・国外・184・186 付き・オフ・ロック中・音声操作）は、すぐ無変更で応答する。
 * - ダイアログを出す発信は、選択まで応答を保留する。保留は [HOLD_MS] まで（プロセスの起動直後は、[holdTimeMs] で短くする）。超えたら自分で無変更にする。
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
        // 4 引数の `onPlaceCall` の handle は E.164、originalHandle はダイヤルされたままの形式。
        respond("4arg", handle, originalHandle, initialPhoneAccount, allowInteractiveResponse)
    }

    override fun onPlaceCall(
        handle: Uri,
        initialPhoneAccount: PhoneAccountHandle,
        allowInteractiveResponse: Boolean,
    ) {
        respond("3arg", handle, null, initialPhoneAccount, allowInteractiveResponse)
    }

    /** このサービスが保留している発信。 */
    private var ownPending: PendingSelection? = null

    override fun onRedirectionTimeout() {
        // すでに応答できないため、応答はせず画面だけ閉じる。自分の保留だけを閉じる。
        ownPending?.let { if (isOwnTimeout(it.remainingMs(SystemClock.elapsedRealtime()))) it.abandon() }
        record("onRedirectionTimeout")
    }

    private fun respond(
        variant: String,
        handle: Uri,
        originalHandle: Uri?,
        account: PhoneAccountHandle,
        allowInteractive: Boolean,
    ) {
        val startNanos = System.nanoTime()
        val processAgeMs = coldStartAgeMs()
        val number = handle.schemeSpecificPart.orEmpty()
        val original = originalHandle?.schemeSpecificPart
        fun elapsedMs() = (System.nanoTime() - startNanos) / 1_000_000

        try {
            val settings = SharedPreferencesSettingsRepository(this)
            val plan = planCall(
                handle = handle.toCallHandle(),
                originalHandle = originalHandle?.toCallHandle(),
                showDialog = settings.showDialog,
                prefixes = settings.prefixes,
                networkCountryIso = getSystemService(TelephonyManager::class.java)?.networkCountryIso,
            )
            when {
                plan is CallPlan.Unchanged -> {
                    placeCallUnmodified()
                    record(callLogMessage(variant, number, original, Decision.Unchanged(plan.reason), null, elapsedMs()))
                }
                plan is CallPlan.Ask && isLocked() -> {
                    placeCallUnmodified()
                    record(selectionLogMessage(variant, number, original, SelectionOutcome.Locked, elapsedMs()))
                }
                // 画面読み上げ（TalkBack）では 3.5 秒で読み終わらず、選べないまま時間切れになる。出さない。
                plan is CallPlan.Ask && isScreenReaderOn() -> {
                    placeCallUnmodified()
                    record(selectionLogMessage(variant, number, original, SelectionOutcome.ScreenReader, elapsedMs()))
                }
                plan is CallPlan.Ask && !allowInteractive -> {
                    placeCallUnmodified()
                    record(selectionLogMessage(variant, number, original, SelectionOutcome.NotInteractive, elapsedMs()))
                }
                plan is CallPlan.Ask -> {
                    val holdMs = holdTimeMs((System.nanoTime() - startNanos) / 1_000_000, processAgeMs)
                    if (holdMs <= 0) {
                        placeCallUnmodified()
                        record(selectionLogMessage(variant, number, original, SelectionOutcome.ColdStart, elapsedMs()))
                    } else {
                        holdAndAsk(variant, number, original, plan.options, account, startNanos, holdMs)
                    }
                }
            }
        } catch (e: Exception) {
            safely { placeCallUnmodified() }
            record(selectionLogMessage(variant, number, original, SelectionOutcome.Failed(e), elapsedMs()))
        }
    }

    /** 選択画面を出し、選択・時間切れ・失敗のどれかで 1 回だけ応答する。 */
    private fun holdAndAsk(
        variant: String,
        number: String,
        original: String?,
        options: List<PrefixOption>,
        account: PhoneAccountHandle,
        startNanos: Long,
        holdMs: Long,
    ) {
        val startedAtMs = SystemClock.elapsedRealtime() - (System.nanoTime() - startNanos) / 1_000_000
        lateinit var pending: PendingSelection
        pending = PendingSelection(
            options = options,
            maskedNumber = NumberMask.maskExceptLast4(number),
            holdMs = holdMs,
            deadlineAtMs = SystemClock.elapsedRealtime() + holdMs,
            timer = HandlerTimer,
        ) { selection ->
            val outcome = respondTo(selection, account)
            PendingSelections.clear(pending)
            if (ownPending === pending) ownPending = null
            val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000
            val shownMs = pending.shownAtMs?.let { it - startedAtMs }
            record(selectionLogMessage(variant, number, original, outcome, elapsedMs, shownMs))
        }
        ownPending = pending
        PendingSelections.set(pending)
        val picker = Intent(this, PrefixPickerActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS)
        try {
            startActivity(picker)
            // 通話画面に隠れたら出し直す。出し直せなくても、時間切れで無変更にする。
            pending.keepInFront {
                safely { startActivity(Intent(picker).addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)) }
            }
        } catch (e: Exception) {
            pending.resolve(Selection.Failed(e))
        }
    }

    /** 選択に従って応答する。うまくいかないときは無変更に倒す。 */
    private fun respondTo(selection: Selection, account: PhoneAccountHandle): SelectionOutcome = try {
        when (selection) {
            is Selection.Chosen -> {
                redirectCall(telUri(selection.option.number), account, false)
                SelectionOutcome.Chosen(selection.option.prefix)
            }
            Selection.NoPrefix -> placeCallUnmodified().let { SelectionOutcome.NoPrefix }
            Selection.TimedOut -> placeCallUnmodified().let { SelectionOutcome.TimedOut }
            Selection.Replaced -> placeCallUnmodified().let { SelectionOutcome.Replaced }
            Selection.Canceled -> cancelCall().let { SelectionOutcome.Canceled }
            is Selection.Failed -> placeCallUnmodified().let { SelectionOutcome.Failed(selection.error) }
        }
    } catch (e: Exception) {
        safely { placeCallUnmodified() }
        SelectionOutcome.Failed(e)
    }

    /** 画面の状態を確認できないときは、ロック中とみなす（ダイアログを出さない）。 */
    private fun isLocked(): Boolean =
        getSystemService(KeyguardManager::class.java)?.isKeyguardLocked ?: true

    /** 画面読み上げ（タッチ探索）が有効か。確認できないときは無効とみなす。 */
    private fun isScreenReaderOn(): Boolean =
        getSystemService(AccessibilityManager::class.java)?.isTouchExplorationEnabled ?: false

    private fun Uri.toCallHandle() = CallHandle(scheme, schemeSpecificPart.orEmpty())

    private inline fun safely(block: () -> Unit) {
        try {
            block()
        } catch (_: Exception) {
        }
    }

    /** ログの失敗で発信を妨げない。 */
    private fun record(message: String) {
        safely {
            val settings = SharedPreferencesSettingsRepository(this)
            GatedEventLog(FileEventLog(this)) { settings.diagnosticsEnabled }.append(message)
        }
    }

    private fun telUri(number: String): Uri = Uri.fromParts("tel", number, null)

    companion object {
        private var firstCallHandled = false

        /**
         * このプロセスで最初の発信で、起動して間もないときだけ、起動してからの時間を返す。
         * 起動に時間がかかると、Telecom の時間切れまでの残りが短い。
         */
        private fun coldStartAgeMs(): Long? {
            if (firstCallHandled) return null
            firstCallHandled = true
            val age = SystemClock.elapsedRealtime() - Process.getStartElapsedRealtime()
            return age.takeIf { it < TELECOM_DEADLINE_MS }
        }
    }
}
