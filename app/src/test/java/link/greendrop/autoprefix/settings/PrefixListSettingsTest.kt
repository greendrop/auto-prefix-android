package link.greendrop.autoprefix.settings

import link.greendrop.autoprefix.core.PrefixEntry
import org.junit.Assert.assertEquals
import org.junit.Test

/** 番号はすべてダミー。 */
class PrefixListSettingsTest {

    private val presets = PrefixEntry.presets()

    @Test
    fun codec_round_trip_keeps_order_and_special_characters() {
        val list = listOf(
            PrefixEntry("x", "会社, 用\nA", "0000", true),
            PrefixEntry("y", "B", "0001", false),
        ) + presets
        assertEquals(list, PrefixListCodec.decode(PrefixListCodec.encode(list)))
        assertEquals(emptyList<PrefixEntry>(), PrefixListCodec.decode(PrefixListCodec.encode(emptyList())))
    }

    @Test
    fun codec_drops_broken_lines() {
        val text = listOf("a,1,A,0000", "garbage", "b,1,B,12", "c,1,%ZZ,0002", ",1,D,0003").joinToString("\n")
        assertEquals(listOf(PrefixEntry("a", "A", "0000", true)), PrefixListCodec.decode(text))
    }

    @Test
    fun migrate_keeps_enabled_prefix_first() {
        assertEquals(
            listOf(PrefixEntry("n", "0000", "0000", true)) + presets,
            migrateLegacySettings(enabled = true, prefix = "0000") { "n" },
        )
        assertEquals(
            listOf(PrefixEntry("n", "0000", "0000", false)) + presets,
            migrateLegacySettings(enabled = false, prefix = "0000") { "n" },
        )
    }

    @Test
    fun migrate_without_usable_prefix_gives_presets_only() {
        for (p in listOf("", "00", "1101", "0900", "00a0")) {
            assertEquals(p, presets, migrateLegacySettings(enabled = true, prefix = p) { "n" })
        }
    }

    @Test
    fun migrate_prefix_equal_to_preset_enables_that_preset() {
        val expected = presets.map { if (it.number == "186") it.copy(enabled = true) else it }
        assertEquals(expected, migrateLegacySettings(enabled = true, prefix = "186") { "n" })
    }
}
