package link.greendrop.autoprefix.core

import link.greendrop.autoprefix.core.PrefixValidator.Error
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** プレフィックスはすべてダミー（184 は検証用に許可する値）。 */
class PrefixValidatorTest {

    @Test
    fun valid() {
        for (p in listOf("000", "0000", "000000", "184")) {
            assertNull(p, PrefixValidator.validate(p))
        }
    }

    @Test
    fun empty_not_digits_too_short() {
        assertEquals(Error.EMPTY, PrefixValidator.validate(""))
        for (p in listOf("00-00", "0000 ", "+000", "abc", "000#", "０００")) {
            assertEquals(p, Error.NOT_DIGITS, PrefixValidator.validate(p))
        }
        assertEquals(Error.TOO_SHORT, PrefixValidator.validate("00"))
    }

    @Test
    fun emergency_heads_are_rejected() {
        for (p in listOf("110", "118", "119", "1100")) {
            assertEquals(p, Error.EMERGENCY, PrefixValidator.validate(p))
        }
    }

    @Test
    fun mobile_heads_are_rejected() {
        for (p in listOf("070", "080", "090", "09000")) {
            assertEquals(p, Error.MOBILE, PrefixValidator.validate(p))
        }
    }
}
