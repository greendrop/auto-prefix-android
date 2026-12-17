package link.greendrop.autoprefix.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

/**
 * アプリで選べる言語。選んだ言語は [AppCompatDelegate] が保存する。
 * API 33 以上は OS のアプリごとの言語設定に、API 32 以下はアプリ内の保存（`AppLocalesMetadataHolderService`）に載る。
 */
enum class AppLanguage(val tag: String) {
    /** 端末の言語に従う。 */
    SYSTEM(""),
    JAPANESE("ja"),
    ENGLISH("en"),
    ;

    companion object {
        /** いま選ばれている言語。対応していない言語タグは [SYSTEM] とみなす。 */
        fun current(): AppLanguage {
            val tag = AppCompatDelegate.getApplicationLocales().toLanguageTags()
            return entries.firstOrNull { it != SYSTEM && tag.startsWith(it.tag) } ?: SYSTEM
        }

        /** 言語を切り替える。表示中の画面は作り直される。 */
        fun apply(language: AppLanguage) {
            AppCompatDelegate.setApplicationLocales(
                if (language == SYSTEM) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(language.tag),
            )
        }
    }
}
