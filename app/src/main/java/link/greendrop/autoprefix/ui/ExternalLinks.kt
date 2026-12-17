package link.greendrop.autoprefix.ui

/**
 * 設定画面から開く外部リンク。ブラウザで開くため、`INTERNET` の権限は要らない。
 *
 * 利用規約・プライバシーポリシー・評価のリンク先は、公開の準備で決める。null の間は、設定画面にその行を出さない。
 */
object ExternalLinks {
    const val SOURCE_CODE: String = "https://github.com/greendrop/auto-prefix-android"
    val TERMS: String? = null
    val PRIVACY: String? = null
    val REVIEW: String? = null
}
