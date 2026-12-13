package link.greendrop.autoprefix.log

import org.junit.Assert.assertEquals
import org.junit.Test

/** 番号はすべてダミー。 */
class NumberMaskTest {

    @Test
    fun last4_only() {
        assertEquals("*******5678", NumberMask.maskExceptLast4("09012345678"))
    }

    @Test
    fun last4_keeps_plus_and_drops_symbols() {
        assertEquals("+********5678", NumberMask.maskExceptLast4("+819012345678"))
        assertEquals("+********5678", NumberMask.maskExceptLast4("+81-90-1234-5678"))
    }

    @Test
    fun last4_strips_scheme_text() {
        assertEquals("*******5678", NumberMask.maskExceptLast4("tel:09012345678"))
    }

    @Test
    fun keep_edges_shows_prefix() {
        assertEquals("0000*******5678", NumberMask.maskKeepEdges("000009012345678"))
        assertEquals("0901***5678", NumberMask.maskKeepEdges("09012345678"))
    }

    @Test
    fun short_numbers_are_kept() {
        assertEquals("110", NumberMask.maskExceptLast4("110"))
        assertEquals("1234", NumberMask.maskExceptLast4("1234"))
    }

    @Test
    fun empty_and_non_digit() {
        assertEquals("", NumberMask.maskExceptLast4(""))
        assertEquals("", NumberMask.maskExceptLast4("abc"))
    }
}
