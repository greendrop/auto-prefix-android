package link.greendrop.autoprefix.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** 番号はすべてダミー。 */
class PhoneNumberTest {

    @Test
    fun same_number_in_different_formats() {
        val inputs = listOf(
            "09012345678",
            "090-1234-5678",
            "(090) 1234 5678",
            "+819012345678",
            "+81 90-1234-5678",
            "tel:+819012345678",
        )
        for (input in inputs) {
            assertEquals(input, "09012345678", PhoneNumber.normalize(input))
        }
    }

    @Test
    fun other_country_keeps_plus() {
        assertEquals("+12025550100", PhoneNumber.normalize("+1 (202) 555-0100"))
    }

    @Test
    fun invalid_input() {
        for (input in listOf("", " ", "+", "+81", "-", "abc", "090#1234", "090,1234")) {
            assertNull(input, PhoneNumber.normalize(input))
        }
    }
}
