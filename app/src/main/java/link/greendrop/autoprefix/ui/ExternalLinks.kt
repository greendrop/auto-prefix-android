package link.greendrop.autoprefix.ui

/**
 * 設定画面から開く外部リンク。ブラウザで開くため、`INTERNET` の権限は要らない。
 *
 * 利用規約・評価のリンク先は、まだ決めていない。null の間は、設定画面にその行を出さない。
 *
 * [PRIVACY] は、Play Console にも同じ URL を登録する。`docs/privacy.md` は移動・改名しない。
 */
object ExternalLinks {
    const val SOURCE_CODE: String = "https://github.com/greendrop/auto-prefix-android"
    val TERMS: String? = null
    val PRIVACY: String? = "$SOURCE_CODE/blob/main/docs/privacy.md"
    val REVIEW: String? = null
}
