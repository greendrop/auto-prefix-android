package link.greendrop.autoprefix.settings

import android.content.SharedPreferences
import link.greendrop.autoprefix.core.PrefixEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 番号はすべてダミー。メモリ上の SharedPreferences で調べる。 */
class SharedPreferencesSettingsRepositoryTest {

    private class FakePrefs(val map: MutableMap<String, Any?> = mutableMapOf()) : SharedPreferences {
        override fun getAll(): MutableMap<String, *> = map
        override fun getString(key: String, defValue: String?) = map[key] as String? ?: defValue
        override fun getStringSet(key: String, defValues: MutableSet<String>?) = defValues
        override fun getInt(key: String, defValue: Int) = defValue
        override fun getLong(key: String, defValue: Long) = defValue
        override fun getFloat(key: String, defValue: Float) = defValue
        override fun getBoolean(key: String, defValue: Boolean) = map[key] as Boolean? ?: defValue
        override fun contains(key: String) = key in map
        override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
        override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
        override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
            private val pending = mutableMapOf<String, Any?>()
            private val removed = mutableSetOf<String>()
            override fun putString(key: String, value: String?) = apply { pending[key] = value }
            override fun putStringSet(key: String, values: MutableSet<String>?) = apply { pending[key] = values }
            override fun putInt(key: String, value: Int) = apply { pending[key] = value }
            override fun putLong(key: String, value: Long) = apply { pending[key] = value }
            override fun putFloat(key: String, value: Float) = apply { pending[key] = value }
            override fun putBoolean(key: String, value: Boolean) = apply { pending[key] = value }
            override fun remove(key: String) = apply { removed += key }
            override fun clear() = apply { map.clear() }
            override fun commit(): Boolean {
                removed.forEach(map::remove)
                map.putAll(pending)
                return true
            }
            override fun apply() {
                commit()
            }
        }
    }

    private val prefs = FakePrefs()
    private fun repo() = SharedPreferencesSettingsRepository(prefs) { "new" }

    @Test
    fun first_launch_names_presets_in_current_language() {
        val english = PrefixEntry.presets("Hide number", "Show number")
        val repo = SharedPreferencesSettingsRepository(prefs, presets = { english }) { "new" }
        assertEquals(english, repo.prefixes)
        // 作ったあとは、保存した名前をそのまま使う。
        val later = SharedPreferencesSettingsRepository(prefs, presets = { PrefixEntry.presets("非通知", "番号通知") }) { "x" }
        assertEquals(english, later.prefixes)
    }

    @Test
    fun first_launch_has_presets_off_and_dialog_off() {
        val repo = repo()
        assertEquals(PrefixEntry.presets(), repo.prefixes)
        assertFalse(repo.showDialog)
    }

    @Test
    fun legacy_settings_are_migrated_once_and_removed() {
        prefs.map["enabled"] = true
        prefs.map["prefix"] = "0000"
        prefs.map["excludedNumbers"] = setOf("09012345678")

        val expected = listOf(PrefixEntry("new", "0000", "0000", true)) + PrefixEntry.presets()
        assertEquals(expected, repo().prefixes)
        assertTrue(listOf("enabled", "prefix", "excludedNumbers").none { it in prefs.map })

        // 2 回目以降は保存済みの一覧を読む。
        assertEquals(expected, SharedPreferencesSettingsRepository(prefs) { "other" }.prefixes)
    }

    @Test
    fun legacy_enabled_turns_the_dialog_on_even_if_it_is_read_first() {
        prefs.map["enabled"] = true
        prefs.map["prefix"] = "0000"
        assertTrue(repo().showDialog)
        // 2 回目以降も保たれる。
        assertTrue(SharedPreferencesSettingsRepository(prefs) { "other" }.showDialog)
    }

    @Test
    fun legacy_enabled_with_a_preset_number_turns_the_dialog_on() {
        prefs.map["enabled"] = true
        prefs.map["prefix"] = "186"
        assertTrue(repo().showDialog)
    }

    @Test
    fun legacy_disabled_or_unusable_prefix_keeps_the_dialog_off() {
        prefs.map["enabled"] = false
        prefs.map["prefix"] = "0000"
        assertFalse(repo().showDialog)

        prefs.map.clear()
        prefs.map["enabled"] = true
        prefs.map["prefix"] = "12"
        assertFalse(repo().showDialog)
    }

    @Test
    fun saved_list_and_dialog_flag_are_read_back() {
        val list = listOf(PrefixEntry("a", "会社", "0000", true))
        repo().apply {
            prefixes = list
            showDialog = true
        }
        val reread = repo()
        assertEquals(list, reread.prefixes)
        assertTrue(reread.showDialog)
    }

    @Test
    fun empty_list_is_kept_and_not_migrated_again() {
        repo().prefixes = emptyList()
        assertEquals(emptyList<PrefixEntry>(), repo().prefixes)
    }

    @Test
    fun theme_defaults_to_system_and_is_kept() {
        assertEquals(ThemeMode.SYSTEM, repo().themeMode)
        repo().themeMode = ThemeMode.DARK
        assertEquals(ThemeMode.DARK, repo().themeMode)
    }

    @Test
    fun unknown_theme_value_falls_back_to_system() {
        prefs.map["themeMode"] = "SEPIA"
        assertEquals(ThemeMode.SYSTEM, repo().themeMode)
    }

    @Test
    fun diagnostics_is_off_by_default_and_is_kept() {
        assertFalse(repo().diagnosticsEnabled)
        repo().diagnosticsEnabled = true
        assertTrue(repo().diagnosticsEnabled)
    }
}
