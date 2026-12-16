package link.greendrop.autoprefix.core

/** プレフィックスの表示名として使える文字列かを調べる。番号は [PrefixValidator] で調べる。 */
object PrefixNameValidator {

    enum class Error {
        /** 未入力、または空白のみ。 */
        EMPTY,

        /** [MAX_LENGTH] 文字を超える。 */
        TOO_LONG,
    }

    const val MAX_LENGTH = 20

    /** @return 使えない理由。使える場合は null。 */
    fun validate(name: String): Error? = when {
        name.isBlank() -> Error.EMPTY
        name.length > MAX_LENGTH -> Error.TOO_LONG
        else -> null
    }
}
