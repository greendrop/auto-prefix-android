package link.greendrop.autoprefix.core

/**
 * 番号の正規化。発信の判定と除外番号の登録・照合で、同じものを使う。
 */
object PhoneNumber {

    /**
     * 使える文字は、数字（半角）・空白・`-`・`()`・先頭の `+` だけ。`tel:` 始まりも受け付ける。
     *
     * `*` `#` `,` `;` などを捨てて判定すると後ろの入力が失われうるため、それ以外の文字があれば null にする。
     *
     * @return `+81` 始まりは先頭 0 の国内形式、ほかの国番号は `+` 付き、それ以外は数字のみ。解釈できなければ null。
     */
    fun normalize(raw: String): String? {
        val body = raw.removePrefix("tel:").trim()
        val international = body.startsWith("+")
        val rest = if (international) body.drop(1) else body
        if (!rest.all { it in '0'..'9' || it.isWhitespace() || it in SEPARATORS }) return null

        val digits = rest.filter { it in '0'..'9' }
        return when {
            digits.isEmpty() -> null
            !international -> digits
            !digits.startsWith("81") -> "+$digits"
            digits.length > 2 -> "0" + digits.drop(2)
            else -> null
        }
    }

    private const val SEPARATORS = "-()"
}
