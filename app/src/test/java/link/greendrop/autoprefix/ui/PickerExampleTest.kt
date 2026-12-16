package link.greendrop.autoprefix.ui

import link.greendrop.autoprefix.core.PrefixOption
import org.junit.Assert.assertEquals
import org.junit.Test

class PickerExampleTest {
    @Test
    fun keeps_the_prefix_and_masks_all_but_the_last_4_digits() {
        assertEquals("0000 *******5678", exampleNumber(PrefixOption("a", "A", "0000", "000009012345678")))
    }
}
