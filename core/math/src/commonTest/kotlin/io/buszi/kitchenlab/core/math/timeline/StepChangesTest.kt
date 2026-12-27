package io.buszi.kitchenlab.core.math.timeline

import io.buszi.kitchenlab.core.math.dough.DoughStepKeys
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class StepChangesTest {

    private val bakeAt = Instant.parse("2026-12-26T18:00:00Z")
    private val timeline = PrepTimelineGenerator.generate(
        stages = listOf(TimelineStage("mix", 20), TimelineStage("fold", 30), TimelineStage(DoughStepKeys.COLD_FERMENT, 120), TimelineStage("heat", 45)),
        bakeTitleKey = "bake",
        bakeAt = bakeAt,
    )

    /** Minutes by which each step starts later than before. */
    private fun delays(moved: MovedSteps): List<Long> {
        val after = timeline.at(moved.bakeAt).withChanges(moved.changes)
        return timeline.steps.zip(after.steps) { old, new -> (after.startOf(new) - timeline.startOf(old)).inWholeMinutes }
    }

    private fun PrepTimeline.at(newBakeAt: Instant) = copy(startAt = startAt + (newBakeAt - this.bakeAt))

    @Test
    fun theFridgeMakesUpForADelay() {
        val moved = timeline.moveStep("fold", 15, keepsBakeTime = true, changes = emptyMap())
        assertEquals(bakeAt, moved.bakeAt)
        assertEquals(mapOf("mix" to 15, DoughStepKeys.COLD_FERMENT to -15), moved.changes)
        assertEquals(listOf(0L, 15L, 15L, 0L, 0L), delays(moved))
    }

    @Test
    fun bakingMovesIfItShould() {
        val moved = timeline.moveStep("fold", 15, keepsBakeTime = false, changes = emptyMap())
        assertEquals(listOf(0L, 15L, 15L, 15L, 15L), delays(moved))
    }

    @Test
    fun bakingMovesIfTheFridgeCannotMakeUpForIt() {
        assertEquals(bakeAt, timeline.moveStep("fold", 60, keepsBakeTime = true, changes = emptyMap()).bakeAt)
        assertEquals(bakeAt + 61.minutes, timeline.moveStep("fold", 61, keepsBakeTime = true, changes = emptyMap()).bakeAt)
        assertEquals(bakeAt + 5.minutes, timeline.moveStep("heat", 5, keepsBakeTime = true, changes = emptyMap()).bakeAt)
        assertTrue(timeline.hasFridgeFrom(DoughStepKeys.COLD_FERMENT))
        assertFalse(timeline.hasFridgeFrom("heat"))
    }

    @Test
    fun aStepCanStartSooner() {
        val moved = timeline.moveStep(DoughStepKeys.COLD_FERMENT, -10, keepsBakeTime = true, changes = emptyMap())
        assertEquals(listOf(0L, 0L, -10L, 0L, 0L), delays(moved))
    }

    @Test
    fun theFirstStepMovesEverythingOrShortensTheFridge() {
        assertEquals(List(5) { 30L }, delays(timeline.moveStep("mix", 30, keepsBakeTime = false, changes = emptyMap())))
        assertEquals(listOf(30L, 30L, 30L, 0L, 0L), delays(timeline.moveStep("mix", 30, keepsBakeTime = true, changes = emptyMap())))
    }

    @Test
    fun changesAddUpAndCancelOut() {
        val once = timeline.moveStep("fold", 15, keepsBakeTime = true, changes = emptyMap())
        val back = timeline.withChanges(once.changes).moveStep("fold", -15, keepsBakeTime = true, changes = once.changes)
        assertEquals(MovedSteps(emptyMap(), bakeAt), back)
        assertEquals(timeline, timeline.withChanges(emptyMap()))
    }
}
