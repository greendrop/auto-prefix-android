package link.greendrop.autoprefix.log

import android.content.Context
import java.io.File

/**
 * `onPlaceCall` の入力・応答・タイムアウトの記録。
 *
 * 番号は伏せてから渡すこと（発信の判定は [callLogMessage] を使う）。
 */
interface EventLog {

    data class Entry(val timeMillis: Long, val message: String)

    fun append(message: String)

    /** 新しい順。 */
    fun read(): List<Entry>

    fun clear()
}

/**
 * [EventLog] の端末内ファイル実装。Logcat には一切出さない。最新 [MAX_LINES] 件だけ残す。
 */
class FileEventLog(context: Context) : EventLog {

    private val file = File(context.applicationContext.filesDir, FILE_NAME)

    override fun append(message: String) {
        synchronized(LOCK) {
            val line = "${System.currentTimeMillis()}\t${message.replace('\n', ' ')}"
            val lines = readLines() + line
            file.writeText(lines.takeLast(MAX_LINES).joinToString("\n", postfix = "\n"))
        }
    }

    override fun read(): List<EventLog.Entry> = synchronized(LOCK) {
        readLines().mapNotNull { line ->
            val t = line.substringBefore('\t').toLongOrNull() ?: return@mapNotNull null
            EventLog.Entry(t, line.substringAfter('\t'))
        }.asReversed()
    }

    override fun clear() {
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
