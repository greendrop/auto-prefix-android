package link.greendrop.autoprefix.log

import link.greendrop.autoprefix.core.PrefixRule.Decision
import link.greendrop.autoprefix.core.PrefixRule.Reason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 番号はすべてダミー。 */
class CallLogMessageTest {

    private fun message(decision: Decision?, error: Exception? = null, original: String? = null) =
        callLogMessage("3arg", "09012345678", original, decision, error, 5)

    @Test
    fun redirect_does_not_contain_the_prefixed_number() {
        assertEquals(
            "onPlaceCall[3arg] handle=*******5678 original=- result=Redirect elapsed=5ms",
            message(Decision.Prefixed("000009012345678")),
        )
    }

    @Test
    fun unchanged_has_the_reason_and_masks_both_numbers() {
        assertEquals(
            "onPlaceCall[3arg] handle=*******5678 original=*******5678 " +
                "result=Unmodified reason=DISABLED elapsed=5ms",
            message(Decision.Unchanged(Reason.DISABLED), original = "090-1234-5678"),
        )
    }

    @Test
    fun error_records_only_the_type() {
        assertEquals(
            "onPlaceCall[3arg] handle=*******5678 original=- " +
                "result=Unmodified reason=ERROR(IllegalStateException) elapsed=5ms",
            message(null, IllegalStateException("09012345678")),
        )
    }
}

class CallLogMessageDiagnosticsTest {

    private fun message(elapsedMs: Long, decision: Decision? = Decision.Unchanged(Reason.DISABLED)) =
        callLogMessage("3arg", "09012345678", "+81-90-1234-5678", decision, null, elapsedMs)

    @Test
    fun slow_mark_is_added_only_above_100ms() {
        assertEquals(false, message(100).endsWith(" SLOW"))
        assertEquals(true, message(101).endsWith(" SLOW"))
    }

    @Test
    fun full_number_never_appears_in_the_message() {
        val prefixed = Decision.Prefixed("000009012345678")
        listOf(message(5), message(500), message(5, prefixed)).forEach {
            assertEquals(false, it.contains("09012345678"))
            assertEquals(false, it.contains("9012345678"))
            assertEquals(false, it.contains("1234-5678"))
            assertEquals(false, it.contains("0000"))
            // 数字の連続は、下 4 桁と elapsed だけ。
            assertEquals(false, Regex("""\d{5,}""").containsMatchIn(it))
        }
    }

    @Test
    fun parse_reads_back_the_message() {
        val parsed = parseCallLog(message(150))!!
        assertEquals("3arg", parsed.variant)
        assertEquals("*******5678", parsed.handle)
        assertEquals("DISABLED", parsed.reason)
        assertEquals(150L, parsed.elapsedMs)
        assertEquals(true, parsed.slow)
        assertEquals(false, parsed.redirected)
    }

    @Test
    fun parse_handles_redirect_and_unknown_text() {
        val parsed = parseCallLog(message(5, Decision.Prefixed("000009012345678")))!!
        assertEquals(true, parsed.redirected)
        assertEquals(null, parsed.reason)
        assertEquals(null, parseCallLog("onRedirectionTimeout"))
    }
}

class SelectionLogMessageTest {

    private fun message(outcome: SelectionOutcome, elapsedMs: Long = 5) =
        selectionLogMessage("4arg", "+819012345678", "090-1234-5678", outcome, elapsedMs)

    private val head = "onPlaceCall[4arg] handle=+********5678 original=*******5678 "

    @Test
    fun each_outcome_has_a_reason_and_masks_the_numbers() {
        assertEquals(head + "result=Redirect reason=SELECTED(0000) elapsed=5ms", message(SelectionOutcome.Chosen("0000")))
        assertEquals(head + "result=Unmodified reason=NO_PREFIX_CHOSEN elapsed=5ms", message(SelectionOutcome.NoPrefix))
        assertEquals(head + "result=Cancel reason=CANCELED elapsed=5ms", message(SelectionOutcome.Canceled))
        assertEquals(head + "result=Unmodified reason=TIMEOUT elapsed=5ms", message(SelectionOutcome.TimedOut))
        assertEquals(head + "result=Unmodified reason=LOCKED elapsed=5ms", message(SelectionOutcome.Locked))
        assertEquals(head + "result=Unmodified reason=NOT_INTERACTIVE elapsed=5ms", message(SelectionOutcome.NotInteractive))
        assertEquals(head + "result=Unmodified reason=SCREEN_READER elapsed=5ms", message(SelectionOutcome.ScreenReader))
        assertEquals(head + "result=Unmodified reason=REPLACED elapsed=5ms", message(SelectionOutcome.Replaced))
        assertEquals(head + "result=Unmodified reason=COLD_START elapsed=5ms", message(SelectionOutcome.ColdStart))
    }

    @Test
    fun failure_records_only_the_exception_type() {
        assertEquals(
            head + "result=Unmodified reason=ERROR(IllegalStateException) elapsed=5ms",
            message(SelectionOutcome.Failed(IllegalStateException("09012345678"))),
        )
    }

    @Test
    fun waiting_for_the_user_is_not_marked_slow_but_an_immediate_response_is() {
        assertFalse(message(SelectionOutcome.TimedOut, 3_500).endsWith(" SLOW"))
        assertFalse(message(SelectionOutcome.Chosen("0000"), 2_000).endsWith(" SLOW"))
        assertTrue(message(SelectionOutcome.Locked, 101).endsWith(" SLOW"))
    }

    @Test
    fun the_screen_can_read_the_message_back() {
        val parsed = parseCallLog(message(SelectionOutcome.Canceled))!!
        assertEquals(false, parsed.redirected)
        assertEquals("CANCELED", parsed.reason)
        assertEquals(true, parseCallLog(message(SelectionOutcome.Chosen("0000")))!!.redirected)
    }

    @Test
    fun parses_cancel_as_canceled_and_not_redirected() {
        val message = selectionLogMessage("4arg", "09012345678", null, SelectionOutcome.Canceled, 2_000)
        val parsed = parseCallLog(message)!!
        assertTrue(parsed.canceled)
        assertFalse(parsed.redirected)
        assertEquals("CANCELED", parsed.reason)
        assertEquals("*******5678", parsed.handle)
    }

    @Test
    fun records_the_time_until_the_dialog_was_first_shown() {
        val message = selectionLogMessage("4arg", "+819012345678", "090-1234-5678", SelectionOutcome.NoPrefix, 3_500, shownMs = 420)
        assertEquals(head + "result=Unmodified reason=NO_PREFIX_CHOSEN elapsed=3500ms shown=420ms", message)
        assertEquals(420L, parseCallLog(message)!!.shownMs)
        assertEquals(null, parseCallLog(message(SelectionOutcome.Canceled))!!.shownMs)
    }
}
