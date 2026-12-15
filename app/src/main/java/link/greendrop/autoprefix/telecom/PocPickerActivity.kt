package link.greendrop.autoprefix.telecom

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import link.greendrop.autoprefix.log.FileEventLog

/** PoC 専用の選択画面。選択肢は A・B・付けない・キャンセルの 4 つ。 */
class PocPickerActivity : Activity() {

    private var dialog: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        val p = PocPicker.pending
        if (p == null || p.done) {
            finish()
            return
        }
        p.activity = this
        p.activityShownNanos = System.nanoTime()
        try {
            val ms = (p.activityShownNanos - p.startNanos) / 1_000_000
            FileEventLog(this).append("poc activity onCreate at=${ms}ms")
        } catch (_: Exception) {
        }
        val labels = arrayOf(p.labelA, p.labelB, p.labelC, "付けない", "キャンセル")
        val choices = arrayOf(
            PocPicker.Choice.A, PocPicker.Choice.B, PocPicker.Choice.C,
            PocPicker.Choice.NONE, PocPicker.Choice.CANCEL,
        )
        dialog = AlertDialog.Builder(this)
            .setTitle("発信先 ${p.maskedNumber}")
            .setItems(labels) { _, which -> PocPicker.resolve(p, choices[which]); finish() }
            // 戻る・外側タップは中止として扱う。
            .setOnCancelListener { PocPicker.resolve(p, PocPicker.Choice.CANCEL, "dismissed"); finish() }
            .show()
    }

    override fun onDestroy() {
        dialog?.dismiss()
        super.onDestroy()
    }
}
