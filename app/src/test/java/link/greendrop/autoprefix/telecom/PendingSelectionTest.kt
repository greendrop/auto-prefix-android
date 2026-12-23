package link.greendrop.autoprefix.telecom

import link.greendrop.autoprefix.core.PrefixOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 番号はすべてダミー。 */
class PendingSelectionTest {

    private class FakeTimer : Timer {
        var delayMs: Long? = null
        var block: (() -> Unit)? = null
        var canceled = false

        override fun schedule(delayMs: Long, block: () -> Unit): () -> Unit {
            this.delayMs = delayMs
            this.block = block
            return { canceled = true; this.block = null }
        }

        fun fire() = block?.invoke()
    }

    private val option = PrefixOption("a", "A社", "0000", "00009012345678")
    private val timer = FakeTimer()
    private val results = mutableListOf<Selection>()
    private var closed = 0

    private fun pending(holdMs: Long = 3_500, onResolved: (Selection) -> Unit = { results += it }) =
        PendingSelection(listOf(option), "*******5678", holdMs, 0, timer, onResolved).also {
            it.attach { closed++ }
        }

    @Test
    fun waits_for_the_hold_time_and_times_out_as_unmodified() {
        val p = pending()
        assertEquals(3_500L, timer.delayMs)
        assertTrue(results.isEmpty())
        timer.fire()
        assertEquals(listOf<Selection>(Selection.TimedOut), results)
        assertTrue(p.done)
        assertEquals(1, closed)
    }

    @Test
    fun hold_time_is_below_the_5_second_limit() {
        assertTrue(HOLD_MS in 3_000L..4_000L)
    }

    @Test
    fun choice_responds_once_stops_the_timer_and_closes() {
        val p = pending()
        p.resolve(Selection.Chosen(option))
        assertEquals(1, results.size)
        assertEquals(option, (results[0] as Selection.Chosen).option)
        assertTrue(timer.canceled)
        assertEquals(1, closed)
    }

    @Test
    fun later_events_are_ignored_after_the_first() {
        val p = pending()
        p.resolve(Selection.Canceled)
        p.resolve(Selection.NoPrefix)
        timer.fire()
        assertEquals(listOf<Selection>(Selection.Canceled), results)
        assertEquals(1, closed)
    }

    @Test
    fun screen_is_closed_even_if_responding_throws() {
        val p = pending(onResolved = { error("boom") })
        try {
            p.resolve(Selection.NoPrefix)
        } catch (_: IllegalStateException) {
        }
        assertEquals(1, closed)
    }

    @Test
    fun abandon_closes_without_responding() {
        val p = pending()
        p.abandon()
        p.resolve(Selection.NoPrefix)
        assertTrue(results.isEmpty())
        assertEquals(1, closed)
    }

    @Test
    fun screen_attached_after_resolution_is_closed_at_once() {
        val p = pending()
        p.detach()
        p.resolve(Selection.TimedOut)
        assertEquals(0, closed)
        p.attach { closed++ }
        assertEquals(1, closed)
    }

    @Test
    fun a_new_pending_replaces_the_previous_one_and_answers_it_unmodified() {
        val first = pending()
        PendingSelections.set(first)
        val second = pending()
        PendingSelections.set(second)
        assertTrue(first.done)
        assertEquals(listOf<Selection>(Selection.Replaced), results)
        assertTrue(!second.done)
        assertTrue(PendingSelections.current === second)
        PendingSelections.clear(second)
        assertNull(PendingSelections.current)
    }

    @Test
    fun hold_time_is_the_full_hold_for_a_warm_process() {
        assertEquals(HOLD_MS - 20, holdTimeMs(usedMs = 20, processAgeMs = null))
    }

    @Test
    fun hold_time_is_shortened_right_after_the_process_started() {
        // 起動から 2 秒: Telecom の残りは 4500 - 2000 - 30
        assertEquals(2_470L, holdTimeMs(usedMs = 30, processAgeMs = 2_000))
    }

    @Test
    fun no_dialog_when_the_process_start_left_too_little_time() {
        assertEquals(0L, holdTimeMs(usedMs = 30, processAgeMs = 3_800))
        assertEquals(0L, holdTimeMs(usedMs = 0, processAgeMs = 4_400))
        assertEquals(0L, holdTimeMs(usedMs = HOLD_MS, processAgeMs = null))
    }

    @Test
    fun a_timeout_closes_only_a_pending_that_is_near_its_own_deadline() {
        // 前の発信の時間切れが来ても、新しい保留（期限まで遠い）は閉じない。
        assertTrue(!isOwnTimeout(3_000))
        assertTrue(isOwnTimeout(1_000))
        assertTrue(isOwnTimeout(-200))
    }

    @Test
    fun remaining_time_counts_down_to_the_deadline() {
        val p = PendingSelection(listOf(option), "*", 3_500, 10_000, timer) {}
        assertEquals(2_500L, p.remainingMs(nowMs = 7_500))
    }

    @Test
    fun remembers_only_the_first_time_it_was_shown() {
        val p = pending()
        assertEquals(null, p.shownAtMs)
        p.markShown(1_200)
        p.markShown(2_000)
        assertEquals(1_200L, p.shownAtMs)
    }

    @Test
    fun brings_the_picker_to_the_front_while_it_is_not_visible() {
        val p = pending()
        var brought = 0
        p.keepInFront { brought++ }
        assertEquals(FRONT_CHECK_MS, timer.delayMs)
        // 一度も作られていない画面も、見えていないので出し直す。
        timer.fire()
        timer.fire()
        assertEquals(2, brought)
        p.visible = true
        timer.fire()
        assertEquals(2, brought)
        // 見えたあとに隠れたら、また出し直す。
        p.visible = false
        timer.fire()
        assertEquals(3, brought)
    }

    @Test
    fun stops_bringing_to_the_front_after_resolution() {
        val p = pending()
        var brought = 0
        p.keepInFront { brought++ }
        p.resolve(Selection.NoPrefix)
        timer.fire()
        assertEquals(0, brought)
    }

    @Test
    fun does_not_start_checking_after_abandon() {
        val p = pending()
        p.abandon()
        p.keepInFront { error("呼ばれない") }
        timer.fire()
    }
}
