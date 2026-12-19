package link.greendrop.autoprefix.ui

import link.greendrop.autoprefix.core.PrefixEntry
import link.greendrop.autoprefix.core.PrefixNameValidator
import link.greendrop.autoprefix.settings.SettingsRepository
import link.greendrop.autoprefix.settings.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 番号はすべてダミー。 */
class PrefixEditViewModelTest {

    private class FakeSettings : SettingsRepository {
        override var prefixes: List<PrefixEntry> = listOf(
            PrefixEntry("a", "通話サービスA", "0000", true),
            PrefixEntry(PrefixEntry.ID_184, "非通知", "184", false),
        )
        override var showDialog: Boolean = false
        override var onboardingDone: Boolean = false
        override var themeMode: ThemeMode = ThemeMode.SYSTEM
        override var diagnosticsEnabled: Boolean = false
    }

    private val settings = FakeSettings()

    private fun add(seed: PrefixEntry? = null) = PrefixEditViewModel(settings, null, seed) { "new" }
    private fun edit(id: String) = PrefixEditViewModel(settings, id) { "new" }

    private fun PrefixEditViewModel.input(name: String, number: String) {
        setName(name)
        setNumber(number)
    }

    private val PrefixEditViewModel.state get() = uiState.value

    @Test
    fun add_appends_enabled_entry_with_trimmed_input() {
        val vm = add()
        vm.input("  新しいサービス ", " 0033 ")
        assertTrue(vm.save())
        assertEquals(PrefixEntry("new", "新しいサービス", "0033", true), settings.prefixes.last())
        assertEquals(3, settings.prefixes.size)
    }

    @Test
    fun seed_fills_fields_and_keeps_preset_id() {
        settings.prefixes = settings.prefixes.filter { it.id != PrefixEntry.ID_184 }
        val vm = add(PrefixEntry(PrefixEntry.ID_184, "非通知", "184", true))
        assertEquals("184", vm.state.number)
        assertEquals("非通知", vm.state.name)
        assertTrue(vm.save())
        assertEquals(PrefixEntry.ID_184, settings.prefixes.last().id)
    }

    @Test
    fun edit_loads_entry_and_keeps_id_and_enabled() {
        val vm = edit("a")
        assertTrue(vm.state.isEditing)
        assertEquals("0000", vm.state.number)
        vm.input("名前変更", "0011")
        assertTrue(vm.save())
        assertEquals(PrefixEntry("a", "名前変更", "0011", true), settings.prefixes.first())
        assertEquals(2, settings.prefixes.size)
    }

    @Test
    fun same_number_can_be_saved_twice() {
        val vm = add()
        vm.input("別名", "0000")
        assertTrue(vm.save())
        assertEquals(listOf("0000", "184", "0000"), settings.prefixes.map { it.number })
    }

    @Test
    fun preset_184_can_be_added_even_when_registered() {
        val vm = add(PrefixEntry(PrefixEntry.ID_184, "非通知", "184", true))
        assertTrue(vm.save())
        assertEquals(listOf("0000", "184", "184"), settings.prefixes.map { it.number })
        assertEquals(listOf("a", PrefixEntry.ID_184, "new"), settings.prefixes.map { it.id })
    }

    @Test
    fun editing_to_another_entrys_number_is_allowed() {
        val vm = edit("a")
        vm.setNumber("184")
        assertTrue(vm.save())
        assertEquals("184", settings.prefixes.first().number)
    }

    @Test
    fun blank_name_is_rejected_with_reason() {
        val vm = add()
        vm.input("  ", "0033")
        assertFalse(vm.save())
        assertEquals(PrefixNameValidator.Error.EMPTY, vm.state.nameError)
        assertNull(vm.state.numberError)
        assertEquals(2, settings.prefixes.size)
    }

    @Test
    fun number_problems_are_reported() {
        val cases = mapOf(
            "" to NumberIssue.EMPTY,
            "00a3" to NumberIssue.NOT_DIGITS,
            "０００３" to NumberIssue.NOT_DIGITS,
            "00" to NumberIssue.TOO_SHORT,
            "110" to NumberIssue.EMERGENCY,
            "1190" to NumberIssue.EMERGENCY,
            "070" to NumberIssue.MOBILE,
            "0801" to NumberIssue.MOBILE,
            "090" to NumberIssue.MOBILE,
        )
        for ((number, issue) in cases) {
            val vm = add()
            vm.input("名前", number)
            assertFalse(number, vm.save())
            assertEquals(number, issue, vm.state.numberError)
        }
        assertEquals(2, settings.prefixes.size)
    }

    @Test
    fun errors_clear_when_the_field_is_edited() {
        val vm = add()
        vm.input("", "1")
        vm.save()
        vm.setName("名前")
        assertNull(vm.state.nameError)
        assertEquals(NumberIssue.TOO_SHORT, vm.state.numberError)
        vm.setNumber("0033")
        assertNull(vm.state.numberError)
    }

    @Test
    fun delete_removes_only_when_editing() {
        add().delete()
        assertEquals(2, settings.prefixes.size)
        edit("a").delete()
        assertEquals(listOf(PrefixEntry.ID_184), settings.prefixes.map { it.id })
    }

    @Test
    fun preset_id_in_use_falls_back_to_new_id() {
        val vm = add(PrefixEntry(PrefixEntry.ID_184, "非通知", "1840", true))
        assertTrue(vm.save())
        assertEquals("new", settings.prefixes.last().id)
    }
}
