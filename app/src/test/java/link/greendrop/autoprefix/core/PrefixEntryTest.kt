package link.greendrop.autoprefix.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 番号はすべてダミー。 */
class PrefixEntryTest {

    private val a = PrefixEntry("a", "A", "0000", true)
    private val b = PrefixEntry("b", "B", "0001", false)
    private val c = PrefixEntry("c", "C", "0002", true)

    @Test
    fun presets_are_valid_and_off() {
        val presets = PrefixEntry.presets()
        assertEquals(listOf("184", "186"), presets.map { it.number })
        assertTrue(presets.all { !it.enabled && it.isPreset })
        assertTrue(presets.all { PrefixValidator.validate(it.number) == null })
        assertTrue(!a.isPreset)
    }

    @Test
    fun default_name_is_detected_only_for_unchanged_presets() {
        assertTrue(PrefixEntry.presets().all { it.hasDefaultName })
        assertTrue(PrefixEntry(PrefixEntry.ID_184, "非通知（184）", "184", true).hasDefaultName)
        assertTrue(PrefixEntry(PrefixEntry.ID_184, "Hide number", "184", true).hasDefaultName)
        assertTrue(PrefixEntry(PrefixEntry.ID_186, "番号通知", "186", true).hasDefaultName)
        assertTrue(!PrefixEntry(PrefixEntry.ID_184, "会社用", "184", true).hasDefaultName)
        // 名前が同じでも、候補でなければ訳さない。
        assertTrue(!PrefixEntry("x", "非通知", "184", true).hasDefaultName)
    }

    @Test
    fun first_enabled_follows_order() {
        assertEquals(a, listOf(b, a, c).firstEnabled())
        assertEquals(c, listOf(b, c, a).firstEnabled())
        assertNull(listOf(b).firstEnabled())
        assertNull(emptyList<PrefixEntry>().firstEnabled())
    }

    @Test
    fun move_and_remove_and_toggle() {
        val list = listOf(a, b, c)
        assertEquals(listOf(b, a, c), list.moved("b", -1))
        assertEquals(listOf(a, c, b), list.moved("b", 1))
        assertEquals(list, list.moved("a", -1))
        assertEquals(list, list.moved("c", 1))
        assertEquals(list, list.moved("x", 1))
        assertEquals(listOf(a, c), list.removed("b"))
        assertEquals(listOf(a, b.copy(enabled = true), c), list.withEnabled("b", true))
    }

    @Test
    fun name_validation() {
        assertEquals(PrefixNameValidator.Error.EMPTY, PrefixNameValidator.validate(""))
        assertEquals(PrefixNameValidator.Error.EMPTY, PrefixNameValidator.validate("  "))
        assertNull(PrefixNameValidator.validate("a".repeat(PrefixNameValidator.MAX_LENGTH)))
        assertEquals(
            PrefixNameValidator.Error.TOO_LONG,
            PrefixNameValidator.validate("a".repeat(PrefixNameValidator.MAX_LENGTH + 1)),
        )
    }
}

class PrefixEntryListTest {
    private val list = listOf(PrefixEntry("a", "A", "0000", true), PrefixEntry("b", "B", "0011", false))

    @org.junit.Test
    fun upserted_replaces_same_id_or_appends() {
        val replaced = list.upserted(PrefixEntry("a", "A2", "0022", false))
        org.junit.Assert.assertEquals(listOf("A2", "B"), replaced.map { it.name })
        val appended = list.upserted(PrefixEntry("c", "C", "0033", true))
        org.junit.Assert.assertEquals(listOf("a", "b", "c"), appended.map { it.id })
    }

    @org.junit.Test
    fun hasNumber_ignores_the_given_id() {
        org.junit.Assert.assertTrue(list.hasNumber("0011"))
        org.junit.Assert.assertFalse(list.hasNumber("0011", exceptId = "b"))
        org.junit.Assert.assertFalse(list.hasNumber("0099"))
    }
}
