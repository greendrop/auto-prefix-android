package link.greendrop.autoprefix.ui

import link.greendrop.autoprefix.core.PrefixEntry
import link.greendrop.autoprefix.settings.SettingsRepository
import link.greendrop.autoprefix.settings.ThemeMode
import link.greendrop.autoprefix.telecom.RoleState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 番号はすべてダミー。 */
class MainViewModelTest {

    private class FakeSettings : SettingsRepository {
        override var prefixes: List<PrefixEntry> = PrefixEntry.presets() + PrefixEntry("u", "仕事", "0000", false)
        override var showDialog: Boolean = false
        override var onboardingDone: Boolean = false
        override var themeMode: ThemeMode = ThemeMode.SYSTEM
        override var diagnosticsEnabled: Boolean = false
    }

    private val settings = FakeSettings()
    private var role = RoleState.HELD

    private fun viewModel() = MainViewModel(settings) { role }

    private val MainViewModel.state get() = uiState.value
    private fun MainViewModel.ids() = state.prefixes.map { it.id }

    @Test
    fun initial_state_reflects_settings() {
        settings.showDialog = true
        val state = viewModel().state
        assertTrue(state.showDialog)
        assertEquals(settings.prefixes, state.prefixes)
    }

    @Test
    fun onboarding_is_shown_first_time_when_role_is_not_held() {
        role = RoleState.NOT_HELD
        val vm = viewModel()
        assertTrue(vm.state.showOnboarding)
        assertFalse(settings.onboardingDone)
    }

    @Test
    fun onboarding_is_saved_as_done_once_role_is_held() {
        role = RoleState.NOT_HELD
        val vm = viewModel()
        role = RoleState.HELD
        vm.refresh()
        assertFalse(vm.state.showOnboarding)
        assertTrue(settings.onboardingDone)
        // 後でロールが外れても、案内は出さない（メイン画面の注意カードで知らせる）。
        role = RoleState.NOT_HELD
        vm.refresh()
        assertFalse(vm.state.showOnboarding)
    }

    @Test
    fun onboarding_is_skipped_when_role_is_unavailable() {
        role = RoleState.UNAVAILABLE
        assertFalse(viewModel().state.showOnboarding)
    }

    @Test
    fun show_dialog_is_saved() {
        val vm = viewModel()
        vm.setShowDialog(true)
        assertTrue(settings.showDialog)
        assertTrue(vm.state.showDialog)
        vm.setShowDialog(false)
        assertFalse(settings.showDialog)
        assertFalse(vm.state.showDialog)
    }

    @Test
    fun prefix_enabled_is_saved_per_entry() {
        val vm = viewModel()
        vm.setPrefixEnabled("u", true)
        assertEquals(listOf(false, false, true), settings.prefixes.map { it.enabled })
        assertEquals(settings.prefixes, vm.state.prefixes)
        vm.setPrefixEnabled("u", false)
        assertEquals(listOf(false, false, false), vm.state.prefixes.map { it.enabled })
    }

    @Test
    fun move_reorders_and_saves() {
        val vm = viewModel()
        vm.movePrefix("u", -2)
        assertEquals(listOf("u", PrefixEntry.ID_184, PrefixEntry.ID_186), vm.ids())
        assertEquals(vm.ids(), settings.prefixes.map { it.id })

        // 端を越える移動は端で止まる。0 は何もしない。
        vm.movePrefix("u", -5)
        assertEquals("u", vm.ids().first())
        vm.movePrefix("u", 0)
        assertEquals("u", vm.ids().first())
    }

    @Test
    fun role_notice_follows_role_state() {
        role = RoleState.NOT_HELD
        val vm = viewModel()
        assertTrue(vm.state.needsRole)

        role = RoleState.HELD
        vm.refresh()
        assertFalse(vm.state.needsRole)

        // ロールが外れたときも、同じ案内を出す。
        role = RoleState.NOT_HELD
        vm.refresh()
        assertTrue(vm.state.needsRole)
    }

    @Test
    fun refresh_reads_settings_changed_elsewhere() {
        val vm = viewModel()
        settings.showDialog = true
        settings.prefixes = settings.prefixes.drop(1)
        vm.refresh()
        assertTrue(vm.state.showDialog)
        assertEquals(2, vm.state.prefixes.size)
    }
}
