package link.greendrop.autoprefix.ui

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

    private class FakeSettings(
        override var enabled: Boolean = false,
        override var prefix: String = "",
        override var excludedNumbers: Set<String> = emptySet(),
    ) : SettingsRepository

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
        settings.enabled = true
        settings.prefix = "0000"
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
        settings.prefix = "1"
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
        settings.prefix = "0000"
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
        settings.prefix = "0000"
        val vm = viewModel()
        vm.onPrefixInputChange("")
        vm.savePrefix()
        assertEquals("", settings.prefix)
        assertNull(vm.state.prefixError)
    }

    @Test
    fun add_and_remove_excluded_numbers() {
        val vm = viewModel()
        vm.onExcludedInputChange("+81 90-1234-5678")
        vm.addExcludedNumber()
        assertEquals(setOf("09012345678"), settings.excludedNumbers)
        assertEquals(listOf("09012345678"), vm.state.excludedNumbers)
        assertEquals("", vm.state.excludedInput)

        vm.removeExcludedNumber("09012345678")
        assertEquals(emptySet<String>(), settings.excludedNumbers)
        assertEquals(emptyList<String>(), vm.state.excludedNumbers)
    }

    @Test
    fun invalid_or_duplicate_excluded_number_is_rejected() {
        settings.excludedNumbers = setOf("09012345678")
        val vm = viewModel()

        vm.onExcludedInputChange("090#")
        vm.addExcludedNumber()
        assertEquals(ExcludedNumberError.INVALID, vm.state.excludedError)

        vm.onExcludedInputChange("090-1234-5678")
        vm.addExcludedNumber()
        assertEquals(ExcludedNumberError.DUPLICATE, vm.state.excludedError)
        assertEquals("090-1234-5678", vm.state.excludedInput)
        assertEquals(setOf("09012345678"), settings.excludedNumbers)
    }

    @Test
    fun check_result_follows_input_and_settings() {
        ready()
        val vm = viewModel()
        assertNull(vm.state.checkResult)

        vm.onCheckInputChange("090-1234-5678")
        assertEquals(Decision.Prefixed("000009012345678"), vm.state.checkResult)

        vm.onExcludedInputChange("09012345678")
        vm.addExcludedNumber()
        assertEquals(Decision.Unchanged(Reason.USER_EXCLUDED), vm.state.checkResult)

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
}
