package link.greendrop.autoprefix.core

import link.greendrop.autoprefix.core.PrefixRule.Reason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 番号はすべてダミー。 */
class CallPlanTest {

    private fun tel(number: String) = CallHandle("tel", number)

    private val list = listOf(
        PrefixEntry("a", "A社", "0000", enabled = true),
        PrefixEntry("b", "B社", "0001", enabled = false),
        PrefixEntry("c", "C社", "0002", enabled = true),
    )

    private fun plan(
        number: String = "09012345678",
        showDialog: Boolean = true,
        prefixes: List<PrefixEntry> = list,
        country: String? = "jp",
    ) = planCall(tel(number), tel(number), showDialog, prefixes, country)

    private fun CallPlan.reason() = (this as CallPlan.Unchanged).reason

    @Test
    fun options_are_the_enabled_prefixes_in_list_order() {
        val ask = plan() as CallPlan.Ask
        assertEquals(listOf("a", "c"), ask.options.map { it.id })
        assertEquals(listOf("000009012345678", "000209012345678"), ask.options.map { it.number })
        assertEquals(listOf("0000", "0002"), ask.options.map { it.prefix })
    }

    @Test
    fun a_single_enabled_prefix_still_asks() {
        val one = list.filter { it.id == "a" }
        assertEquals(1, (plan(prefixes = one) as CallPlan.Ask).options.size)
    }

    @Test
    fun dialog_off_never_asks_or_prefixes() {
        assertEquals(Reason.DISABLED, plan(showDialog = false).reason())
    }

    @Test
    fun no_enabled_prefix() {
        assertEquals(Reason.NO_PREFIX, plan(prefixes = list.map { it.copy(enabled = false) }).reason())
        assertEquals(Reason.NO_PREFIX, plan(prefixes = emptyList()).reason())
    }

    @Test
    fun emergency_numbers_never_ask() {
        for (n in listOf("110", "118", "119")) {
            assertEquals(Reason.EMERGENCY, plan(number = n).reason())
        }
    }

    @Test
    fun special_numbers_never_ask() {
        for (n in listOf("0120123456", "0800123456", "0570123456")) {
            assertEquals(n, Reason.EXCLUDED, plan(number = n).reason())
        }
    }

    @Test
    fun numbers_already_prefixed_with_184_or_186_do_not_ask() {
        assertEquals(Reason.EXCLUDED, plan(number = "18409012345678").reason())
        assertEquals(Reason.EXCLUDED, plan(number = "18609012345678").reason())
    }

    @Test
    fun number_already_starting_with_one_of_the_prefixes_does_not_ask() {
        val prefixes = listOf(
            PrefixEntry("a", "A", "0123", enabled = true),
            PrefixEntry("c", "C", "0000", enabled = true),
        )
        assertEquals(Reason.ALREADY_PREFIXED, plan(number = "0123456789", prefixes = prefixes).reason())
    }

    @Test
    fun outside_japan_does_not_ask() {
        assertEquals(Reason.OUTSIDE_JAPAN, plan(country = "us").reason())
    }

    @Test
    fun unknown_country_is_treated_as_japan() {
        assertTrue(plan(country = null) is CallPlan.Ask)
        assertTrue(plan(country = "") is CallPlan.Ask)
    }

    @Test
    fun non_tel_and_international_do_not_ask() {
        assertEquals(
            Reason.NOT_TEL,
            planCall(CallHandle("sip", "09012345678"), null, true, list, "jp").reason(),
        )
        assertEquals(Reason.INTERNATIONAL, plan(number = "+14155550100").reason())
    }

    @Test
    fun unusable_saved_prefix_is_skipped() {
        val prefixes = listOf(
            PrefixEntry("x", "X", "12", enabled = true),
            PrefixEntry("a", "A", "0000", enabled = true),
        )
        assertEquals(listOf("a"), (plan(prefixes = prefixes) as CallPlan.Ask).options.map { it.id })
        assertEquals(Reason.INVALID_PREFIX, plan(prefixes = prefixes.take(1)).reason())
    }
}
