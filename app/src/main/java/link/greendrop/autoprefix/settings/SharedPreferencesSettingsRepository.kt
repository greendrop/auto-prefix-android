package link.greendrop.autoprefix.settings

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import java.util.UUID
import link.greendrop.autoprefix.core.PrefixEntry

/** [SettingsRepository] の SharedPreferences 実装。 */
class SharedPreferencesSettingsRepository(
    private val prefs: SharedPreferences,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) : SettingsRepository {

    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(NAME, Context.MODE_PRIVATE),
    )

    override var prefixes: List<PrefixEntry>
        get() = prefs.getString(KEY_PREFIXES, null)?.let(PrefixListCodec::decode) ?: migrate()
        set(value) = prefs.edit { putString(KEY_PREFIXES, PrefixListCodec.encode(value)) }

    override var showDialog: Boolean
        get() = prefs.getBoolean(KEY_SHOW_DIALOG, false)
        set(value) = prefs.edit { putBoolean(KEY_SHOW_DIALOG, value) }

    /** 以前の設定（`enabled`・`prefix`）から一覧を作って保存し、古い値を消す。 */
    private fun migrate(): List<PrefixEntry> {
        val list = migrateLegacySettings(
            enabled = prefs.getBoolean(LEGACY_ENABLED, false),
            prefix = prefs.getString(LEGACY_PREFIX, "").orEmpty(),
            newId = newId,
        )
        prefs.edit {
            putString(KEY_PREFIXES, PrefixListCodec.encode(list))
            remove(LEGACY_ENABLED)
            remove(LEGACY_PREFIX)
            remove(LEGACY_EXCLUDED_NUMBERS)
        }
        return list
    }

    private companion object {
        const val NAME = "settings"
        const val KEY_PREFIXES = "prefixes"
        const val KEY_SHOW_DIALOG = "showDialog"
        const val LEGACY_ENABLED = "enabled"
        const val LEGACY_PREFIX = "prefix"
        const val LEGACY_EXCLUDED_NUMBERS = "excludedNumbers"
    }
}
