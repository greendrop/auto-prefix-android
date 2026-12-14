package link.greendrop.autoprefix.settings

import android.content.Context
import androidx.core.content.edit

/**
 * プレフィックスの設定。
 *
 * `onPlaceCall()` は 5 秒以内の応答が必要なため、同期で読める SharedPreferences を使う。
 */
class PrefixSettings(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(NAME, Context.MODE_PRIVATE)

    /** 未設定（空）のときは何も付与しない。 */
    var prefix: String
        get() = prefs.getString(KEY_PREFIX, "").orEmpty()
        set(value) = prefs.edit { putString(KEY_PREFIX, value) }

    private companion object {
        const val NAME = "settings"
        const val KEY_PREFIX = "prefix"
    }
}
