package link.greendrop.autoprefix.telecom

import android.os.Handler
import android.os.Looper

/** メインスレッドで実行する [Timer]。 */
object HandlerTimer : Timer {

    private val handler by lazy { Handler(Looper.getMainLooper()) }

    override fun schedule(delayMs: Long, block: () -> Unit): () -> Unit {
        val runnable = Runnable(block)
        handler.postDelayed(runnable, delayMs)
        return { handler.removeCallbacks(runnable) }
    }
}
