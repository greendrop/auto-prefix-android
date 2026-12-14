package link.greendrop.autoprefix.settings

import android.content.Context
import androidx.core.content.edit

/** [SettingsRepository] の SharedPreferences 実装。 */
class SharedPreferencesSettingsRepository(context: Context) : SettingsRepository {

    private val prefs = context.applicationContext
        .getSharedPreferences(NAME, Context.MODE_PRIVATE)

    override var enabled: Boolean
        get() = prefs.getBoolean(KEY_ENABLED, false)
        set(value) = prefs.edit { putBoolean(KEY_ENABLED, value) }

    override var prefix: String
        get() = prefs.getString(KEY_PREFIX, "").orEmpty()
        set(value) = prefs.edit { putString(KEY_PREFIX, value) }

    // getStringSet が返す集合は変更してはいけないため、コピーして受け渡す。
    override var excludedNumbers: Set<String>
        get() = prefs.getStringSet(KEY_EXCLUDED_NUMBERS, null)?.toSet().orEmpty()
        set(value) = prefs.edit { putStringSet(KEY_EXCLUDED_NUMBERS, value.toSet()) }

    private companion object {
        const val NAME = "settings"
        const val KEY_PREFIX = "prefix"
        const val KEY_ENABLED = "enabled"
        const val KEY_EXCLUDED_NUMBERS = "excludedNumbers"
    }
}
