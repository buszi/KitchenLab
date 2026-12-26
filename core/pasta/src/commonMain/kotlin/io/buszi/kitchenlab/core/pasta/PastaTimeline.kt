package io.buszi.kitchenlab.core.pasta

import io.buszi.kitchenlab.core.math.timeline.PrepTimeline
import io.buszi.kitchenlab.core.math.timeline.PrepTimelineGenerator
import io.buszi.kitchenlab.core.math.timeline.TimelineStage
import kotlin.time.Instant

/** Knead, rest, roll and cut, and cook at once. The same with eggs or water. */
object PastaTimeline {
    private const val KNEAD_MINUTES = 15
    private const val REST_MINUTES = 30
    private const val ROLL_AND_CUT_MINUTES = 30

    fun generate(cookAt: Instant): PrepTimeline = PrepTimelineGenerator.generate(
        stages = listOf(
            TimelineStage(PastaStepKeys.KNEAD, KNEAD_MINUTES),
            TimelineStage(PastaStepKeys.REST, REST_MINUTES),
            TimelineStage(PastaStepKeys.ROLL_AND_CUT, ROLL_AND_CUT_MINUTES),
        ),
        bakeTitleKey = PastaStepKeys.COOK,
        bakeAt = cookAt,
    )
}
