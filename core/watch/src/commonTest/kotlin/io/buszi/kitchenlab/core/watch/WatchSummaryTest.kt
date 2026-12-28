package io.buszi.kitchenlab.core.watch

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant

class WatchSummaryTest {

    private val summary = checkNotNull(WatchFormat.decode<WatchSummary>(SampleV1.SUMMARY.encodeToByteArray()))
    private val timer = summary.items.first()
    private val bake = summary.items.last()

    private fun at(millis: Long) = Instant.fromEpochMilliseconds(millis)

    private fun titlesAt(millis: Long) = summary.contentAt(at(millis)).map { it.title }

    @Test
    fun anItemMovesByItself() {
        assertEquals(listOf("Timers", "Planned"), titlesAt(999))
        assertEquals(listOf("Timers", "In progress"), titlesAt(1_000))
        assertEquals(listOf("Timers"), titlesAt(9_000))
    }

    @Test
    fun theStepAndTheCountdownFollowTheClock() {
        assertNull(bake.stepAt(at(999)))
        assertNull(bake.countsDownTo(at(999)))
        assertEquals("Knead" to "Bake", bake.stepAt(at(1_000))?.title to bake.nextStepAt(at(1_000))?.title)
        assertEquals(at(5_000), bake.countsDownTo(at(4_999)))
        assertEquals("Bake", bake.stepAt(at(5_000))?.title)
        assertNull(bake.countsDownTo(at(5_000)))
        assertEquals(at(1_200_000), timer.countsDownTo(at(0)))
    }

    @Test
    fun knowsWhenToDrawAgain() {
        assertEquals(listOf(1_000L, 5_000L, 9_000L, 1_200_000L), generateSequence(at(0)) { summary.nextChangeAfter(it) }.drop(1).map { it.toEpochMilliseconds() }.toList())
    }
}
