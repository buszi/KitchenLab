package io.buszi.kitchenlab.core.bread

import io.buszi.kitchenlab.core.math.dough.DoughStepKeys
import io.buszi.kitchenlab.core.math.timeline.PrepTimeline
import io.buszi.kitchenlab.core.math.timeline.PrepTimelineGenerator
import io.buszi.kitchenlab.core.math.timeline.TimelineStage
import kotlin.math.roundToInt
import kotlin.time.Instant

/**
 * Knead, fold three times, shape, fridge, and bake straight from it. A fold takes a few minutes, and its step lasts
 * until the next one, because the dough rests in between.
 */
object BreadTimeline {
    private const val KNEAD_MINUTES = 20
    private const val REST_MINUTES = 25
    private const val FOLD_MINUTES = 30
    private const val SHAPE_MINUTES = 10
    private const val HEAT_OVEN_MINUTES = 45

    /** Recipes for bread in a cast iron pot heat it to between 220 and 245 °C. */
    private const val OVEN_CELSIUS = 240.0

    fun generate(input: BreadInput, bakeAt: Instant): PrepTimeline = with(input.fermentation) {
        val beforeThirdFold = KNEAD_MINUTES + REST_MINUTES + 2 * FOLD_MINUTES
        PrepTimelineGenerator.generate(
            stages = listOf(
                TimelineStage(DoughStepKeys.MIX_DOUGH, KNEAD_MINUTES),
                TimelineStage(BreadStepKeys.REST, REST_MINUTES, roomCelsius),
                TimelineStage(firstFoldKey(input), FOLD_MINUTES, roomCelsius),
                TimelineStage(BreadStepKeys.SECOND_FOLD, FOLD_MINUTES, roomCelsius),
                TimelineStage(BreadStepKeys.THIRD_FOLD, minutes(firstRiseHours) - beforeThirdFold - SHAPE_MINUTES, roomCelsius),
                TimelineStage(BreadStepKeys.SHAPE, SHAPE_MINUTES),
                TimelineStage(DoughStepKeys.COLD_FERMENT, minutes(coldHours) - HEAT_OVEN_MINUTES, coldCelsius),
                TimelineStage(BreadStepKeys.HEAT_OVEN, HEAT_OVEN_MINUTES, OVEN_CELSIUS),
            ),
            bakeTitleKey = DoughStepKeys.BAKE,
            bakeAt = bakeAt,
        )
    }

    /** Oil and seeds go in with the first fold. */
    private fun firstFoldKey(input: BreadInput): String {
        val hasOil = input.oilPercent > 0
        val hasSeeds = input.seeds != BreadSeeds.NONE
        return when {
            hasOil && hasSeeds -> BreadStepKeys.FIRST_FOLD_WITH_OIL_AND_SEEDS
            hasOil -> BreadStepKeys.FIRST_FOLD_WITH_OIL
            hasSeeds -> BreadStepKeys.FIRST_FOLD_WITH_SEEDS
            else -> BreadStepKeys.FIRST_FOLD
        }
    }

    private fun minutes(hours: Double): Int = (hours * 60).roundToInt()
}
