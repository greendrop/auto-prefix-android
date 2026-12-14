package link.greendrop.autoprefix.log

import link.greendrop.autoprefix.core.PrefixRule.Decision
import link.greendrop.autoprefix.core.PrefixRule.Reason
import org.junit.Assert.assertEquals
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
