package link.greendrop.autoprefix.core

/** プレフィックスとして使える文字列かを調べる。保存するときと、発信を判定するときに使う。 */
object PrefixValidator {

    enum class Error {
        /** 未入力。 */
        EMPTY,

        /** 数字（半角）以外を含む。 */
        NOT_DIGITS,

        /** 3 桁未満。 */
        TOO_SHORT,

        /** 緊急通報番号で始まる。 */
        EMERGENCY,

        /** 携帯番号（070・080・090）で始まる。 */
        MOBILE,
    }

    /** @return 使えない理由。使える場合は null。 */
    fun validate(prefix: String): Error? = when {
        prefix.isEmpty() -> Error.EMPTY
        !prefix.all { it in '0'..'9' } -> Error.NOT_DIGITS
        prefix.length < MIN_LENGTH -> Error.TOO_SHORT
        NumberHeads.EMERGENCY.any { prefix.startsWith(it) } -> Error.EMERGENCY
        NumberHeads.MOBILE.any { prefix.startsWith(it) } -> Error.MOBILE
        else -> null
    }

    private const val MIN_LENGTH = 3
}
