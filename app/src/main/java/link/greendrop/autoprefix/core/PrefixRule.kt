package link.greendrop.autoprefix.core

/**
 * 発信番号にプレフィックスを付与するか判定し、付与後の番号を作る。
 *
 * Android 依存を持たない純粋な Kotlin。MVP でも流用する想定。
 * 確実に付与対象と判定できた場合のみ [Decision.Prefixed] を返し、
 * それ以外はすべて [Decision.Unchanged]（番号を変更しない）とする。
 */
class PrefixRule(private val prefix: String) {

    sealed interface Decision {
        /** プレフィックス付きの番号（数字のみ、国内形式）。 */
        data class Prefixed(val number: String) : Decision

        /** 番号を変更しない。 */
        data class Unchanged(val reason: Reason) : Decision
    }

    enum class Reason {
        /** プレフィックスが未設定。 */
        NO_PREFIX,

        /** プレフィックスが [PrefixValidator] を通らない。 */
        INVALID_PREFIX,

        /** 番号として解釈できない。 */
        INVALID,

        /** 緊急通報番号（110・118・119）。 */
        EMERGENCY,

        /** 3桁以下の短縮番号。 */
        SHORT_NUMBER,

        /** すでにプレフィックスで始まっている（二重付与防止）。 */
        ALREADY_PREFIXED,

        /** 除外対象（フリーダイヤル、0570、184・186、050、020 など）。 */
        EXCLUDED,

        /** +81 以外の国際番号。対象外。 */
        INTERNATIONAL,

        /** 付与対象と確実に判定できない。 */
        UNKNOWN,

        // ここから下は decideCall だけが返す。

        /** `tel` 以外のスキーム。 */
        NOT_TEL,

        /** 付与が無効になっている。 */
        DISABLED,

        /** 日本国外のネットワークに接続している。 */
        OUTSIDE_JAPAN,

        /** `handle` と `originalHandle` の付与結果が食い違う。 */
        HANDLE_MISMATCH,

        /** ユーザーが登録した除外番号。 */
        USER_EXCLUDED,
    }

    /**
     * @param number ダイヤルされた番号。`+81 90-1234-5678`、`tel:+819012345678` のような形式も受け付ける（[PhoneNumber.normalize]）。
     */
    fun decide(number: String): Decision {
        PrefixValidator.validate(prefix)?.let { error ->
            val empty = error == PrefixValidator.Error.EMPTY
            return Decision.Unchanged(if (empty) Reason.NO_PREFIX else Reason.INVALID_PREFIX)
        }

        val domestic = PhoneNumber.normalize(number) ?: return Decision.Unchanged(Reason.INVALID)
        if (domestic.startsWith("+")) return Decision.Unchanged(Reason.INTERNATIONAL)

        if (domestic in NumberHeads.EMERGENCY) return Decision.Unchanged(Reason.EMERGENCY)
        if (domestic.length <= 3) return Decision.Unchanged(Reason.SHORT_NUMBER)
        if (domestic.startsWith(prefix)) return Decision.Unchanged(Reason.ALREADY_PREFIXED)
        if (EXCLUDED_HEADS.any { domestic.startsWith(it) }) return Decision.Unchanged(Reason.EXCLUDED)

        return if (isMobile(domestic) || isFixedLine(domestic)) {
            Decision.Prefixed(prefix + domestic)
        } else {
            Decision.Unchanged(Reason.UNKNOWN)
        }
    }

    /** 070・080・090 の 11 桁。 */
    private fun isMobile(n: String): Boolean =
        n.length == 11 && n.take(3) in NumberHeads.MOBILE

    /** 国内固定電話: 0 + 市外局番始まりの 10 桁（070・080・090・00 始まりは除く）。 */
    private fun isFixedLine(n: String): Boolean =
        n.length == 10 && n[0] == '0' && n[1] in '1'..'9' && n.take(3) !in NumberHeads.MOBILE

    private companion object {
        // 010 は国際電話の識別番号（010 + 国番号 + 番号で 10 桁になりうる）。
        // フリーダイヤル・ナビダイヤル・発信者番号通知設定・IP電話・有料情報サービス・国際/事業者識別番号・テレドーム・伝言ダイヤル・M2M など
        val EXCLUDED_HEADS = listOf("0120", "0800", "0570", "184", "186", "050", "0990", "00", "010", "0180", "0170", "020")
    }
}
