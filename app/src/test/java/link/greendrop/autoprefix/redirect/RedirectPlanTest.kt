package link.greendrop.autoprefix.redirect

import link.greendrop.autoprefix.rule.PrefixRule
import org.junit.Assert.assertEquals
import org.junit.Test

/** 番号はすべてダミー。 */
class RedirectPlanTest {

    private val rule = PrefixRule("0000")
    private val mobile = "09012345678"
    private val prefixedMobile = "000009012345678"

    @Test
    fun pass_never_changes() {
        assertEquals(RedirectAction.PlaceUnmodified, planRedirect(RedirectMode.PASS, rule, mobile))
    }

    @Test
    fun gateway_redirects_target_numbers() {
        assertEquals(RedirectAction.Redirect(prefixedMobile), planRedirect(RedirectMode.GATEWAY, rule, mobile))
    }

    @Test
    fun alternate_uses_alternate_number() {
        assertEquals(RedirectAction.Alternate(prefixedMobile), planRedirect(RedirectMode.ALTERNATE, rule, mobile))
    }

    @Test
    fun cancel_cancels_normal_numbers() {
        assertEquals(RedirectAction.Cancel, planRedirect(RedirectMode.CANCEL, rule, mobile))
    }

    @Test
    fun undecidable_numbers_are_placed_unmodified_in_every_mode() {
        for (mode in listOf(RedirectMode.PASS, RedirectMode.GATEWAY, RedirectMode.ALTERNATE)) {
            assertEquals(RedirectAction.PlaceUnmodified, planRedirect(mode, rule, "0120123456"))
            assertEquals(RedirectAction.PlaceUnmodified, planRedirect(mode, rule, "06012345678"))
        }
    }

    @Test
    fun emergency_is_placed_unmodified_in_every_mode_including_cancel() {
        for (mode in RedirectMode.entries) {
            for (n in listOf("110", "118", "119")) {
                assertEquals("$mode $n", RedirectAction.PlaceUnmodified, planRedirect(mode, rule, n))
            }
        }
    }

    @Test
    fun blank_prefix_never_redirects() {
        val noPrefix = PrefixRule("")
        assertEquals(RedirectAction.PlaceUnmodified, planRedirect(RedirectMode.GATEWAY, noPrefix, mobile))
        assertEquals(RedirectAction.PlaceUnmodified, planRedirect(RedirectMode.ALTERNATE, noPrefix, mobile))
    }
}
