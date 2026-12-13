package link.greendrop.autoprefix.log

/**
 * 番号の表示用マスク。Android 依存なし。
 *
 * 数字は先頭 [head] 桁と末尾 [tail] 桁だけ残し、残りを `*` にする。
 * 先頭の `+` 以外の記号は落とす。
 */
object NumberMask {

    /** 下 4 桁以外を伏せる（EventLog 用）。 */
    fun maskExceptLast4(number: String): String = mask(number, head = 0, tail = 4)

    /** 先頭 4 桁と下 4 桁を残す（通話履歴の表示用。プレフィックスの有無が見える）。 */
    fun maskKeepEdges(number: String): String = mask(number, head = 4, tail = 4)

    fun mask(number: String, head: Int, tail: Int): String {
        val digitCount = number.count { it.isDigit() }
        val sb = StringBuilder()
        if (number.trimStart().startsWith("+")) sb.append('+')
        var i = 0
        for (c in number) {
            if (!c.isDigit()) continue
            sb.append(if (i < head || i >= digitCount - tail) c else '*')
            i++
        }
        return sb.toString()
    }
}
