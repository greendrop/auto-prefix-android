package link.greendrop.autoprefix.telecom

import android.os.Handler
import android.os.Looper

/**
 * PoC 専用。保留中の発信 1 件を、サービスと選択画面の間で受け渡す。
 * 同じプロセス内なので、静的な保持で足りる。main には入れない。
 */
object PocPicker {

    enum class Choice { A, B, C, NONE, CANCEL, TIMEOUT, ERROR }

    class Pending(
        val maskedNumber: String,
        val labelA: String,
        val labelB: String,
        val labelC: String,
        val startNanos: Long,
        val allowInteractive: Boolean,
        val onChoice: (Choice, String) -> Unit,
    ) {
        var activityShownNanos: Long = 0
        var done = false

        /** 表示中の選択画面。解決したら閉じる。 */
        @Volatile var activity: android.app.Activity? = null
    }

    private val handler = Handler(Looper.getMainLooper())

    @Volatile
    var pending: Pending? = null
        private set

    /** 保留を登録し、[holdMs] 後に TIMEOUT として自分で閉じる。 */
    fun register(p: Pending, holdMs: Long) {
        pending = p
        handler.postDelayed({ resolve(p, Choice.TIMEOUT, "hold=${holdMs}ms") }, holdMs)
    }

    /** 1 回だけ応答する。 */
    fun resolve(p: Pending, choice: Choice, note: String = "") {
        synchronized(this) {
            if (p.done) return
            p.done = true
        }
        if (pending === p) pending = null
        p.onChoice(choice, note)
        handler.post { p.activity?.finish() }
    }
}
