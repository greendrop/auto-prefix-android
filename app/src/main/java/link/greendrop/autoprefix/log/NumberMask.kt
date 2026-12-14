package link.greendrop.autoprefix.log

/**
 * 番号の表示用マスク。Android 依存なし。
 *
 * 数字は末尾 4 桁だけ残し、残りを `*` にする。先頭の `+` 以外の記号は落とす。
 */
object NumberMask {

    /** 下 4 桁以外を伏せる（EventLog 用）。 */
    fun maskExceptLast4(number: String): String {
        val digitCount = number.count { it.isDigit() }
        val sb = StringBuilder()
        if (number.trimStart().startsWith("+")) sb.append('+')
        var i = 0
        for (c in number) {
            if (!c.isDigit()) continue
            sb.append(if (i >= digitCount - 4) c else '*')
            i++
        }
        return sb.toString()
    }
}
