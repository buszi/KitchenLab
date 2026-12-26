package io.buszi.kitchenlab.core.pasta

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class PastaTimelineTest {

    @Test
    fun isReadyToCookOnTheSameDay() {
        val timeline = PastaTimeline.generate(cookAt = Instant.parse("2026-12-26T18:00:00Z"))
        assertEquals(
            listOf(
                PastaStepKeys.KNEAD to "2026-12-26T16:45:00Z",
                PastaStepKeys.REST to "2026-12-26T17:00:00Z",
                PastaStepKeys.ROLL_AND_CUT to "2026-12-26T17:30:00Z",
                PastaStepKeys.COOK to "2026-12-26T18:00:00Z",
            ),
            timeline.steps.map { it.titleKey to timeline.startOf(it).toString() },
        )
    }
}
