package link.greendrop.autoprefix.redirect

import android.content.Context
import androidx.core.content.edit

/**
 * PoC の設定（検証モード・confirmFirst・プレフィックス）。
 *
 * `onPlaceCall()` は 5 秒以内の応答が必要なため、同期で読める SharedPreferences を使う。
 */
class PocSettings(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(NAME, Context.MODE_PRIVATE)

    var mode: RedirectMode
        get() = prefs.getString(KEY_MODE, null)
            ?.let { name -> RedirectMode.entries.firstOrNull { it.name == name } }
            ?: RedirectMode.PASS
        set(value) = prefs.edit { putString(KEY_MODE, value.name) }

    /** true のとき Telecom が確認ダイアログを出す。安全側の既定値は true。 */
    var confirmFirst: Boolean
        get() = prefs.getBoolean(KEY_CONFIRM_FIRST, true)
        set(value) = prefs.edit { putBoolean(KEY_CONFIRM_FIRST, value) }

    /** 未設定（空）のときは何も付与しない。 */
    var prefix: String
        get() = prefs.getString(KEY_PREFIX, "").orEmpty()
        set(value) = prefs.edit { putString(KEY_PREFIX, value) }

    private companion object {
        const val NAME = "poc_settings"
        const val KEY_MODE = "mode"
        const val KEY_CONFIRM_FIRST = "confirm_first"
        const val KEY_PREFIX = "prefix"
    }
}
