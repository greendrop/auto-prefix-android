package link.greendrop.autoprefix.settings

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import java.util.UUID
import link.greendrop.autoprefix.R
import link.greendrop.autoprefix.core.PrefixEntry

/** [SettingsRepository] の SharedPreferences 実装。 */
class SharedPreferencesSettingsRepository(
    private val prefs: SharedPreferences,
    /** 初めて一覧を作るときに入れる候補。名前はそのときの言語で作る。 */
    private val presets: () -> List<PrefixEntry> = { PrefixEntry.presets() },
    private val newId: () -> String = { UUID.randomUUID().toString() },
) : SettingsRepository {

    constructor(context: Context) : this(
        context.applicationContext.getSharedPreferences(NAME, Context.MODE_PRIVATE),
        presets = presetsIn(context.applicationContext),
    )

    override var prefixes: List<PrefixEntry>
        get() = prefs.getString(KEY_PREFIXES, null)?.let(PrefixListCodec::decode) ?: migrate()
        set(value) = prefs.edit { putString(KEY_PREFIXES, PrefixListCodec.encode(value)) }

    override var showDialog: Boolean
        get() {
            // 移行で値が決まることがあるため、先に一覧を読んで移行を済ませる。
            prefixes
            return prefs.getBoolean(KEY_SHOW_DIALOG, false)
        }
        set(value) = prefs.edit { putBoolean(KEY_SHOW_DIALOG, value) }

    override var onboardingDone: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING_DONE, false)
        set(value) = prefs.edit { putBoolean(KEY_ONBOARDING_DONE, value) }

    override var themeMode: ThemeMode
        get() = ThemeMode.entries.firstOrNull { it.name == prefs.getString(KEY_THEME_MODE, null) } ?: ThemeMode.SYSTEM
        set(value) = prefs.edit { putString(KEY_THEME_MODE, value.name) }

    override var diagnosticsEnabled: Boolean
        get() = prefs.getBoolean(KEY_DIAGNOSTICS, false)
        set(value) = prefs.edit { putBoolean(KEY_DIAGNOSTICS, value) }

    /**
     * 以前の設定（`enabled`・`prefix`）から一覧を作って保存し、古い値を消す。
     * 以前に付与が有効で、引き継げる値があったなら、選択ダイアログも有効にする（更新後も発信に反映されるように）。
     */
    private fun migrate(): List<PrefixEntry> {
        val list = migrateLegacySettings(
            enabled = prefs.getBoolean(LEGACY_ENABLED, false),
            prefix = prefs.getString(LEGACY_PREFIX, "").orEmpty(),
            presets = presets(),
            newId = newId,
        )
        val wasActive = prefs.getBoolean(LEGACY_ENABLED, false) && list.any { it.enabled }
        prefs.edit {
            putString(KEY_PREFIXES, PrefixListCodec.encode(list))
            if (wasActive) putBoolean(KEY_SHOW_DIALOG, true)
            remove(LEGACY_ENABLED)
            remove(LEGACY_PREFIX)
            remove(LEGACY_EXCLUDED_NUMBERS)
        }
        return list
    }

    private companion object {
        /** 保持するのは Application の Context だけにする（Activity を残さない）。 */
        fun presetsIn(app: Context): () -> List<PrefixEntry> = {
            PrefixEntry.presets(
                name184 = app.getString(R.string.add_184_name),
                name186 = app.getString(R.string.add_186_name),
            )
        }

        const val NAME = "settings"
        const val KEY_PREFIXES = "prefixes"
        const val KEY_SHOW_DIALOG = "showDialog"
        const val KEY_ONBOARDING_DONE = "onboardingDone"
        const val KEY_THEME_MODE = "themeMode"
        const val KEY_DIAGNOSTICS = "diagnosticsEnabled"
        const val LEGACY_ENABLED = "enabled"
        const val LEGACY_PREFIX = "prefix"
        const val LEGACY_EXCLUDED_NUMBERS = "excludedNumbers"
    }
}
