package link.greendrop.autoprefix.telecom

import link.greendrop.autoprefix.core.PrefixOption

/** ダイアログでの選択の結果。 */
sealed interface Selection {
    data class Chosen(val option: PrefixOption) : Selection
    data object NoPrefix : Selection
    data object Canceled : Selection
    data object TimedOut : Selection

    /** 次の発信が来て、この保留をやめた。前の発信は無変更で発信する。 */
    data object Replaced : Selection
    data class Failed(val error: Exception) : Selection
}

/** 一定時間後に実行する仕組み。本番はメインスレッドの Handler。テストでは差し替える。 */
interface Timer {
    /** [delayMs] 後に [block] を実行する。戻り値は取り消し用。 */
    fun schedule(delayMs: Long, block: () -> Unit): () -> Unit
}

/**
 * 保留中の発信 1 件。選択画面と発信サービスの間で受け渡す。Android 依存なし。
 *
 * 応答は 1 回だけ。選択・時間切れ・失敗のどれかが先に来た結果を [onResolved] に渡し、あとは無視する。
 *
 * @param holdMs 応答を保留する上限。超えたら [Selection.TimedOut] で自分で応答する。
 * @param deadlineAtMs 保留の期限（`SystemClock.elapsedRealtime()` の値）。残り時間の表示に使う。
 */
class PendingSelection(
    val options: List<PrefixOption>,
    /** 下 4 桁以外を伏せた、発信先の番号。 */
    val maskedNumber: String,
    val holdMs: Long,
    val deadlineAtMs: Long,
    private val timer: Timer,
    private val onResolved: (Selection) -> Unit,
) {
    private var cancelTimer: (() -> Unit)? = null
    private var onClose: (() -> Unit)? = null
    private var cancelFrontCheck: (() -> Unit)? = null

    /** 選択画面が見えている（`onStart` から `onStop` まで）。 */
    @Volatile
    var visible: Boolean = false

    @Volatile
    var done: Boolean = false
        private set

    /** 選択画面が最初に表示された時刻（`SystemClock.elapsedRealtime()` の値）。表示前なら null。起動で失う時間の計測に使う。 */
    @Volatile
    var shownAtMs: Long? = null
        private set

    /** 選択画面の最初の表示を記録する。2 回目以降は無視する。 */
    fun markShown(nowMs: Long) {
        synchronized(this) {
            if (shownAtMs == null) shownAtMs = nowMs
        }
    }

    init {
        cancelTimer = timer.schedule(holdMs) { resolve(Selection.TimedOut) }
    }

    /** 選択画面が自分を閉じるための手段を登録する。すでに終わっていれば、すぐ閉じる。 */
    fun attach(close: () -> Unit) {
        synchronized(this) { onClose = close }
        if (done) close()
    }

    fun detach() {
        synchronized(this) { onClose = null }
    }

    /**
     * 選択待ちの間、[FRONT_CHECK_MS] ごとに、選択画面が見えていなければ [bringToFront] を呼ぶ。
     *
     * 起動の順番が逆になると、電話アプリの通話画面に隠される。画面が作られる前に隠れると、
     * 画面の側では気づけない（`onCreate` も `onStop` も呼ばれない）ため、保留の側で確認する。
     */
    fun keepInFront(bringToFront: () -> Unit) {
        if (done) return
        cancelFrontCheck = timer.schedule(FRONT_CHECK_MS) {
            if (!done) {
                if (!visible) bringToFront()
                keepInFront(bringToFront)
            }
        }
    }

    /** 最初の 1 回だけ [onResolved] を呼び、画面を閉じる。例外が出ても画面は閉じる。 */
    fun resolve(selection: Selection) {
        synchronized(this) {
            if (done) return
            done = true
        }
        cancelTimers()
        try {
            onResolved(selection)
        } finally {
            val close = synchronized(this) { onClose }
            close?.invoke()
        }
    }

    /** 期限までの残り時間。 */
    fun remainingMs(nowMs: Long): Long = deadlineAtMs - nowMs

    /** `onRedirectionTimeout()` のあと。応答はせず、画面だけ閉じる。 */
    fun abandon() {
        synchronized(this) {
            if (done) return
            done = true
        }
        cancelTimers()
        val close = synchronized(this) { onClose }
        close?.invoke()
    }

    private fun cancelTimers() {
        cancelTimer?.invoke()
        cancelFrontCheck?.invoke()
    }
}

/** 保留中の発信（同時に 1 件）。同じプロセス内なので、静的な保持で足りる。 */
object PendingSelections {

    @Volatile
    var current: PendingSelection? = null
        private set

    /** 前の保留が残っていれば、無変更で応答して閉じてから置き換える（放置して Telecom に中止させない）。 */
    fun set(selection: PendingSelection) {
        val previous = current
        current = selection
        previous?.resolve(Selection.Replaced)
    }

    fun clear(selection: PendingSelection) {
        if (current === selection) current = null
    }
}

/** 選択画面が見えているかを確認する間隔。 */
const val FRONT_CHECK_MS = 300L

/** 保留の上限。応答の上限（5 秒未満）に余裕を持たせる。設定項目にしない。 */
const val HOLD_MS = 3_500L

/** プロセスが起動してすぐの発信で、Telecom の時間切れまでにこの時間は残したい（実測の時間切れは約 5.2 秒）。 */
const val TELECOM_DEADLINE_MS = 4_500L

/** これより短くしか保留できないなら、選ぶ時間がないので、ダイアログを出さない。 */
const val MIN_HOLD_MS = 1_500L

/**
 * 今回の保留の長さ。0 以下なら、ダイアログを出さずに無変更で応答する。
 *
 * @param usedMs `onPlaceCall()` に入ってから、ここまでの時間。
 * @param processAgeMs プロセスの起動直後（最初の発信）なら、起動してからの時間。それ以外は null。
 *   Telecom の時間は、サービスをつなぐ前から数えられる。プロセスの起動に時間がかかった分は、残りが短い。
 */
fun holdTimeMs(usedMs: Long, processAgeMs: Long?): Long {
    val own = HOLD_MS - usedMs
    val telecom = processAgeMs?.let { TELECOM_DEADLINE_MS - it - usedMs } ?: Long.MAX_VALUE
    val hold = minOf(own, telecom)
    return if (hold < MIN_HOLD_MS) 0 else hold
}

/** 期限までの残りがこれ以下なら、Telecom の時間切れはこの保留の発信のものとみなす。 */
const val TIMEOUT_MATCH_MS = 1_000L

/**
 * `onRedirectionTimeout()` が、いまの保留の発信のものか。
 * どの発信の時間切れかは分からない。前の発信の時間切れが、新しい保留（期限まで遠い）を閉じないようにする。
 */
fun isOwnTimeout(remainingMs: Long): Boolean = remainingMs <= TIMEOUT_MATCH_MS
