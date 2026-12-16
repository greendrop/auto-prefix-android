package link.greendrop.autoprefix.ui

import link.greendrop.autoprefix.core.PrefixEntry
import link.greendrop.autoprefix.core.PrefixRule.Decision
import link.greendrop.autoprefix.core.PrefixRule.Reason
import link.greendrop.autoprefix.core.PrefixValidator
import link.greendrop.autoprefix.log.EventLog
import link.greendrop.autoprefix.settings.SettingsRepository
import link.greendrop.autoprefix.telecom.RoleState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** 番号はすべてダミー。 */
class MainViewModelTest {

    private class FakeSettings : SettingsRepository {
        override var prefixes: List<PrefixEntry> = PrefixEntry.presets()
        override var showDialog: Boolean = false

        /** 1 画面が操作する 1 件（184・186 以外）。 */
        private val user get() = prefixes.firstOrNull { !it.isPreset }
        val enabled: Boolean get() = user?.enabled ?: false
        val prefix: String get() = user?.number.orEmpty()
    }

    private class FakeEventLog : EventLog {
        val entries = mutableListOf<EventLog.Entry>()
        override fun append(message: String) {
            entries.add(0, EventLog.Entry(0, message))
        }
        override fun read(): List<EventLog.Entry> = entries.toList()
        override fun clear() = entries.clear()
    }

    private val settings = FakeSettings()
    private val log = FakeEventLog()
    private var role = RoleState.HELD
    private var country: String? = "jp"

    private fun viewModel() = MainViewModel(settings, log, { role }, { country })

    private val MainViewModel.state get() = uiState.value

    private fun ready() {
        settings.prefixes = listOf(PrefixEntry("u", "0000", "0000", true)) + PrefixEntry.presets()
    }

    @Test
    fun blockers_on_first_launch() {
        role = RoleState.NOT_HELD
        assertEquals(
            listOf(Blocker.ROLE_NOT_HELD, Blocker.NO_PREFIX, Blocker.DISABLED),
            viewModel().state.blockers,
        )
    }

    @Test
    fun blockers_disappear_by_following_the_guide() {
        role = RoleState.NOT_HELD
        val vm = viewModel()

        role = RoleState.HELD
        vm.refresh()
        vm.onPrefixInputChange("0000")
        vm.savePrefix()
        vm.setEnabled(true)

        assertEquals(emptyList<Blocker>(), vm.state.blockers)
        assertEquals(true, settings.enabled)
    }

    @Test
    fun blockers_for_environment_and_stored_values() {
        ready()
        role = RoleState.UNAVAILABLE
        country = "us"
        settings.prefixes = listOf(PrefixEntry("u", "1", "1", true))
        assertEquals(
            listOf(Blocker.ROLE_UNAVAILABLE, Blocker.INVALID_PREFIX, Blocker.OUTSIDE_JAPAN),
            viewModel().state.blockers,
        )
    }

    @Test
    fun prefix_is_applied_only_when_saved() {
        val vm = viewModel()
        vm.onPrefixInputChange("0000")
        assertEquals("", settings.prefix)

        vm.savePrefix()
        assertEquals("0000", settings.prefix)
        assertEquals("0000", vm.state.savedPrefix)
    }

    @Test
    fun invalid_prefix_is_rejected() {
        ready()
        val vm = viewModel()
        val cases = mapOf(
            "00" to PrefixValidator.Error.TOO_SHORT,
            "00a0" to PrefixValidator.Error.NOT_DIGITS,
            "1100" to PrefixValidator.Error.EMERGENCY,
            "0900" to PrefixValidator.Error.MOBILE,
        )
        for ((input, error) in cases) {
            vm.onPrefixInputChange(input)
            vm.savePrefix()
            assertEquals(error, vm.state.prefixError)
            assertEquals("0000", settings.prefix)
        }

        vm.onPrefixInputChange("000")
        assertNull(vm.state.prefixError)
    }

    @Test
    fun saving_empty_prefix_unsets_it() {
        ready()
        val vm = viewModel()
        vm.onPrefixInputChange("")
        vm.savePrefix()
        assertEquals("", settings.prefix)
        assertNull(vm.state.prefixError)
    }

    @Test
    fun check_result_follows_input_and_settings() {
        ready()
        val vm = viewModel()
        assertNull(vm.state.checkResult)

        vm.onCheckInputChange("090-1234-5678")
        assertEquals(Decision.Prefixed("000009012345678"), vm.state.checkResult)

        vm.setEnabled(false)
        assertEquals(Decision.Unchanged(Reason.DISABLED), vm.state.checkResult)

        vm.onCheckInputChange("")
        assertNull(vm.state.checkResult)
    }

    @Test
    fun check_does_not_change_emergency_numbers() {
        ready()
        val vm = viewModel()
        for (n in listOf("110", "118", "119")) {
            vm.onCheckInputChange(n)
            assertEquals(Decision.Unchanged(Reason.EMERGENCY), vm.state.checkResult)
        }
    }

    @Test
    fun log_is_refreshed_and_cleared() {
        val vm = viewModel()
        repeat(25) { log.append("entry$it") }
        vm.refresh()
        assertEquals(20, vm.state.logEntries.size)
        assertEquals("entry24", vm.state.logEntries.first().message)

        vm.clearLog()
        assertEquals(emptyList<EventLog.Entry>(), vm.state.logEntries)
        assertEquals(emptyList<EventLog.Entry>(), log.read())
    }

    @Test
    fun enabled_preset_is_shown_and_can_be_replaced() {
        settings.prefixes = PrefixEntry.presets().map { if (it.number == "186") it.copy(enabled = true) else it }
        val vm = viewModel()
        assertEquals("186", vm.state.savedPrefix)
        assertEquals(true, vm.state.enabled)

        vm.onPrefixInputChange("0000")
        vm.savePrefix()
        assertEquals("0000", settings.prefixes.first().number)
        assertEquals(true, settings.prefixes.first().enabled)
        // 184・186 は残る。
        assertEquals(3, settings.prefixes.size)
    }

    @Test
    fun clearing_enabled_preset_turns_it_off_without_deleting() {
        settings.prefixes = PrefixEntry.presets().map { if (it.number == "186") it.copy(enabled = true) else it }
        val vm = viewModel()
        vm.onPrefixInputChange("")
        vm.savePrefix()
        assertEquals(PrefixEntry.presets(), settings.prefixes)
    }
}
