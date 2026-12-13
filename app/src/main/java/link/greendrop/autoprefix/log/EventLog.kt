package link.greendrop.autoprefix.log

import android.content.Context
import java.io.File

/**
 * `onPlaceCall` の入力・応答・タイムアウトを端末内のファイルだけに記録する。
 *
 * 番号は呼び出し側で [NumberMask.maskExceptLast4] を通してから渡すこと。
 * Logcat には一切出さない。最新 [MAX_LINES] 件だけ残す。
 */
class EventLog(context: Context) {

    private val file = File(context.applicationContext.filesDir, FILE_NAME)

    data class Entry(val timeMillis: Long, val message: String)

    fun append(message: String) {
        synchronized(LOCK) {
            val line = "${System.currentTimeMillis()}\t${message.replace('\n', ' ')}"
            val lines = readLines() + line
            file.writeText(lines.takeLast(MAX_LINES).joinToString("\n", postfix = "\n"))
        }
    }

    /** 新しい順。 */
    fun read(): List<Entry> = synchronized(LOCK) {
        readLines().mapNotNull { line ->
            val t = line.substringBefore('\t').toLongOrNull() ?: return@mapNotNull null
            Entry(t, line.substringAfter('\t'))
        }.asReversed()
    }

    fun clear() {
        synchronized(LOCK) { file.delete() }
    }

    private fun readLines(): List<String> =
        if (file.exists()) file.readLines().filter { it.isNotBlank() } else emptyList()

    private companion object {
        const val FILE_NAME = "event_log.txt"
        const val MAX_LINES = 200
        val LOCK = Any()
    }
}
