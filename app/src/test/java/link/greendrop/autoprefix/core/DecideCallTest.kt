package link.greendrop.autoprefix.core

import link.greendrop.autoprefix.core.PrefixRule.Decision
import link.greendrop.autoprefix.core.PrefixRule.Reason
import org.junit.Assert.assertEquals
import org.junit.Test

/** 番号はすべてダミー。 */
class DecideCallTest {

    private fun tel(number: String) = CallHandle("tel", number)

    private fun decide(
        handle: CallHandle = tel("+819012345678"),
        originalHandle: CallHandle? = tel("090-1234-5678"),
        enabled: Boolean = true,
        prefix: String = "0000",
        excludedNumbers: Set<String> = emptySet(),
        networkCountryIso: String? = "jp",
    ) = decideCall(handle, originalHandle, enabled, prefix, excludedNumbers, networkCountryIso)

    private val prefixed = Decision.Prefixed("000009012345678")
    private fun unchanged(reason: Reason) = Decision.Unchanged(reason)

    @Test
    fun prefixed_with_and_without_original_handle() {
        assertEquals(prefixed, decide())
        assertEquals(prefixed, decide(originalHandle = null))
    }

    @Test
    fun non_tel_scheme() {
        val sip = CallHandle("sip", "09012345678")
        assertEquals(unchanged(Reason.NOT_TEL), decide(handle = sip))
        assertEquals(unchanged(Reason.NOT_TEL), decide(originalHandle = sip))
        assertEquals(unchanged(Reason.NOT_TEL), decide(handle = CallHandle(null, "09012345678")))
    }

    @Test
    fun disabled() {
        assertEquals(unchanged(Reason.DISABLED), decide(enabled = false))
    }

    @Test
    fun empty_or_invalid_prefix() {
        assertEquals(unchanged(Reason.NO_PREFIX), decide(prefix = ""))
        assertEquals(unchanged(Reason.INVALID_PREFIX), decide(prefix = "00"))
    }

    @Test
    fun network_country() {
        assertEquals(unchanged(Reason.OUTSIDE_JAPAN), decide(networkCountryIso = "us"))
        assertEquals(prefixed, decide(networkCountryIso = "JP"))
        assertEquals(prefixed, decide(networkCountryIso = ""))
        assertEquals(prefixed, decide(networkCountryIso = null))
    }

    @Test
    fun emergency_numbers_are_never_changed() {
        for (n in listOf("110", "118", "119")) {
            assertEquals(n, unchanged(Reason.EMERGENCY), decide(tel(n), tel(n)))
            assertEquals(n, unchanged(Reason.EMERGENCY), decide(tel(n), null))
            // 片方だけが緊急番号でも変えない。
            assertEquals(n, unchanged(Reason.EMERGENCY), decide(originalHandle = tel(n)))
            assertEquals(n, unchanged(Reason.EMERGENCY), decide(handle = tel(n)))
        }
    }

    @Test
    fun international_handle_with_domestic_original() {
        assertEquals(
            unchanged(Reason.INTERNATIONAL),
            decide(handle = tel("+12025550100"), originalHandle = tel("09012345678")),
        )
    }

    @Test
    fun original_handle_with_pause_is_not_changed() {
        assertEquals(unchanged(Reason.INVALID), decide(originalHandle = tel("09012345678,123")))
    }

    @Test
    fun different_results_are_not_changed() {
        assertEquals(unchanged(Reason.HANDLE_MISMATCH), decide(originalHandle = tel("08012345678")))
    }

    @Test
    fun user_excluded_number() {
        for (registered in listOf("09012345678", "090-1234-5678", "+81 90-1234-5678")) {
            assertEquals(
                registered,
                unchanged(Reason.USER_EXCLUDED),
                decide(excludedNumbers = setOf(registered)),
            )
        }
    }

    @Test
    fun excluded_numbers_require_exact_match() {
        val others = setOf("0901234567", "090123456789", "08012345678", "abc")
        assertEquals(prefixed, decide(excludedNumbers = others))
    }

    // --- 保存値が使えない場合（設定が壊れた状態）は、発信を変えない ---

    @Test
    fun unusable_stored_prefix_never_changes_the_call() {
        // 空、全角、空白入り、緊急番号・携帯番号始まり、記号入り、短すぎる値。
        val broken = listOf("", " ", "０００", "00 00", "0000 ", "1101", "0900", "00-00", "00", "null")
        for (p in broken) {
            val result = decide(prefix = p)
            assertEquals(p, true, result is Decision.Unchanged)
        }
    }

    @Test
    fun unusable_excluded_entries_do_not_break_decision() {
        // 壊れた除外番号は何にも一致せず、例外も出さない。
        val broken = setOf("", " ", "abc", "+", "tel:", "09012345678,1", "０９０１２３４５６７８")
        assertEquals(prefixed, decide(excludedNumbers = broken))
    }

    @Test
    fun unusable_excluded_entries_do_not_exclude_emergency_decision() {
        // 除外番号に壊れた値があっても、緊急番号は変わらず緊急番号として扱う。
        assertEquals(unchanged(Reason.EMERGENCY), decide(tel("110"), tel("110"), excludedNumbers = setOf("", "abc")))
    }

    @Test
    fun unparseable_handle_is_not_changed() {
        assertEquals(unchanged(Reason.INVALID), decide(handle = tel(""), originalHandle = null))
        assertEquals(unchanged(Reason.INVALID), decide(handle = tel("abc"), originalHandle = null))
    }
}
