package link.greendrop.autoprefix.core

import link.greendrop.autoprefix.core.PrefixRule.Decision
import link.greendrop.autoprefix.core.PrefixRule.Reason
import org.junit.Assert.assertEquals
import org.junit.Test

/** 番号はすべてダミー。 */
class PrefixRuleTest {

    private val rule = PrefixRule("0000")

    private fun prefixed(number: String) = Decision.Prefixed(number)
    private fun unchanged(reason: Reason) = Decision.Unchanged(reason)

    // --- 付与する ---

    @Test
    fun mobile_domestic() {
        assertEquals(prefixed("000009012345678"), rule.decide("09012345678"))
        assertEquals(prefixed("000008012345678"), rule.decide("08012345678"))
        assertEquals(prefixed("000007012345678"), rule.decide("07012345678"))
    }

    @Test
    fun mobile_e164() {
        assertEquals(prefixed("000009012345678"), rule.decide("+819012345678"))
    }

    @Test
    fun mobile_with_symbols_and_tel_scheme() {
        assertEquals(prefixed("000009012345678"), rule.decide("090-1234-5678"))
        assertEquals(prefixed("000009012345678"), rule.decide("+81 90-1234-5678"))
        assertEquals(prefixed("000009012345678"), rule.decide("tel:+819012345678"))
    }

    @Test
    fun fixedLine() {
        assertEquals(prefixed("00000312345678"), rule.decide("0312345678"))
        assertEquals(prefixed("00000612345678"), rule.decide("06-1234-5678"))
        assertEquals(prefixed("00000312345678"), rule.decide("+81312345678"))
    }

    @Test
    fun parentheses_and_surrounding_spaces() {
        assertEquals(prefixed("00000312345678"), rule.decide(" (03) 1234-5678 "))
    }

    // --- 二重付与の防止 ---

    @Test
    fun already_prefixed() {
        assertEquals(unchanged(Reason.ALREADY_PREFIXED), rule.decide("000009012345678"))
        assertEquals(unchanged(Reason.ALREADY_PREFIXED), rule.decide("00000312345678"))
    }

    // --- 緊急番号・短縮番号 ---

    @Test
    fun emergency_numbers_are_never_changed() {
        for (n in listOf("110", "118", "119")) {
            assertEquals(n, unchanged(Reason.EMERGENCY), rule.decide(n))
        }
    }

    @Test
    fun short_numbers_are_not_changed() {
        assertEquals(unchanged(Reason.SHORT_NUMBER), rule.decide("104"))
        assertEquals(unchanged(Reason.SHORT_NUMBER), rule.decide("117"))
        assertEquals(unchanged(Reason.SHORT_NUMBER), rule.decide("188"))
    }

    // --- 除外 ---

    @Test
    fun excluded_special_numbers() {
        assertEquals(unchanged(Reason.EXCLUDED), rule.decide("0120123456"))
        assertEquals(unchanged(Reason.EXCLUDED), rule.decide("08001234567"))
        assertEquals(unchanged(Reason.EXCLUDED), rule.decide("0570123456"))
        assertEquals(unchanged(Reason.EXCLUDED), rule.decide("05012345678"))
        assertEquals(unchanged(Reason.EXCLUDED), rule.decide("0990123456"))
        assertEquals(unchanged(Reason.EXCLUDED), rule.decide("00331010"))
    }

    @Test
    fun excluded_0180_0170_020() {
        assertEquals(unchanged(Reason.EXCLUDED), rule.decide("0180123456"))
        assertEquals(unchanged(Reason.EXCLUDED), rule.decide("0170123456"))
        assertEquals(unchanged(Reason.EXCLUDED), rule.decide("0200123456"))
        assertEquals(unchanged(Reason.EXCLUDED), rule.decide("02001234567"))
        assertEquals(unchanged(Reason.EXCLUDED), rule.decide("+81180123456"))
    }

    @Test
    fun excluded_184_186() {
        assertEquals(unchanged(Reason.EXCLUDED), rule.decide("18409012345678"))
        assertEquals(unchanged(Reason.EXCLUDED), rule.decide("18609012345678"))
    }

    @Test
    fun excluded_international_access_code() {
        // 010 + 国番号 + 4 桁 = 10 桁。固定電話と同じ桁数でも付与しない。
        assertEquals(unchanged(Reason.EXCLUDED), rule.decide("0106831234"))
        assertEquals(unchanged(Reason.EXCLUDED), rule.decide("01012025550100"))
    }

    // --- 緊急番号まわり ---

    @Test
    fun emergency_numbers_with_surrounding_forms() {
        for (n in listOf("tel:110", " 119 ", "1 1 8", "(110)", "-119-")) {
            assertEquals(n, unchanged(Reason.EMERGENCY), rule.decide(n))
        }
    }

    @Test
    fun emergency_numbers_behind_other_heads_are_not_changed() {
        assertEquals(unchanged(Reason.EXCLUDED), rule.decide("184110"))
        assertEquals(unchanged(Reason.EXCLUDED), rule.decide("186119"))
        assertEquals(unchanged(Reason.UNKNOWN), rule.decide("+81110"))
        assertEquals(unchanged(Reason.INVALID), rule.decide("#9110"))
        assertEquals(unchanged(Reason.INVALID), rule.decide("*110"))
        assertEquals(unchanged(Reason.INVALID), rule.decide("110,1"))
    }

    @Test
    fun emergency_numbers_are_never_changed_for_any_prefix() {
        for (p in listOf("0000", "0033", "1234", "0077777")) {
            for (n in listOf("110", "118", "119")) {
                assertEquals("$p $n", unchanged(Reason.EMERGENCY), PrefixRule(p).decide(n))
            }
        }
    }

    // --- 判定不能は無変更 ---

    @Test
    fun international_other_than_81() {
        assertEquals(unchanged(Reason.INTERNATIONAL), rule.decide("+12025550100"))
    }

    @Test
    fun unknown_numbers_are_not_changed() {
        assertEquals(unchanged(Reason.UNKNOWN), rule.decide("06012345678")) // 060
        assertEquals(unchanged(Reason.UNKNOWN), rule.decide("0901234567")) // 090 の 10 桁
        assertEquals(unchanged(Reason.UNKNOWN), rule.decide("090123456789")) // 12 桁
        assertEquals(unchanged(Reason.UNKNOWN), rule.decide("12345678")) // 先頭 0 なし
        assertEquals(unchanged(Reason.UNKNOWN), rule.decide("031234")) // 桁不足
    }

    @Test
    fun invalid_input() {
        assertEquals(unchanged(Reason.INVALID), rule.decide(""))
        assertEquals(unchanged(Reason.INVALID), rule.decide("abc"))
        assertEquals(unchanged(Reason.INVALID), rule.decide("+"))
    }

    @Test
    fun numbers_with_other_characters_are_not_changed() {
        val numbers = listOf(
            "09012345678,123",
            "09012345678;123",
            "09012345678#",
            "*09012345678",
            "090abc12345678",
            "090.1234.5678",
            "090+12345678",
            "++819012345678",
            "０９０１２３４５６７８", // 全角
        )
        for (n in numbers) {
            assertEquals(n, unchanged(Reason.INVALID), rule.decide(n))
        }
    }

    @Test
    fun empty_prefix_never_changes_anything() {
        assertEquals(unchanged(Reason.NO_PREFIX), PrefixRule("").decide("09012345678"))
    }

    @Test
    fun invalid_prefix_never_changes_anything() {
        for (p in listOf("abc", "00-00", "00", "110", "09000")) {
            assertEquals(p, unchanged(Reason.INVALID_PREFIX), PrefixRule(p).decide("09012345678"))
        }
    }
}
