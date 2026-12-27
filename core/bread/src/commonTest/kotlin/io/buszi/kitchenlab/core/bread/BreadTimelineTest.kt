package io.buszi.kitchenlab.core.bread

import io.buszi.kitchenlab.core.math.dough.DoughStepKeys
import io.buszi.kitchenlab.core.math.yeast.FermentationProfile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class BreadTimelineTest {

    private val bakeAt = Instant.parse("2026-12-26T17:30:00Z")

    private fun steps(input: BreadInput) = BreadConfig(input).timeline(bakeAt).run {
        steps.map { it.titleKey to startOf(it).toString().substring(11, 16) }
    }

    @Test
    fun usualDayStartsAtEight() {
        assertEquals(
            listOf(
                DoughStepKeys.MIX_DOUGH to "08:00",
                BreadStepKeys.REST to "08:20",
                BreadStepKeys.FIRST_FOLD_WITH_OIL to "08:45",
                BreadStepKeys.SECOND_FOLD to "09:15",
                BreadStepKeys.THIRD_FOLD to "09:45",
                BreadStepKeys.SHAPE to "10:20",
                DoughStepKeys.COLD_FERMENT to "10:30",
                BreadStepKeys.HEAT_OVEN to "16:45",
                DoughStepKeys.BAKE to "17:30",
            ),
            steps(BreadInput()),
        )
    }

    @Test
    fun firstFoldSaysWhatToAdd() {
        fun firstFold(oilPercent: Double, seeds: BreadSeeds) = steps(BreadInput(oilPercent = oilPercent, seeds = seeds))[2].first

        assertEquals(BreadStepKeys.FIRST_FOLD, firstFold(0.0, BreadSeeds.NONE))
        assertEquals(BreadStepKeys.FIRST_FOLD_WITH_SEEDS, firstFold(0.0, BreadSeeds.PUMPKIN))
        assertEquals(BreadStepKeys.FIRST_FOLD_WITH_OIL_AND_SEEDS, firstFold(3.0, BreadSeeds.BOTH))
    }

    @Test
    fun shortestDayStillHasEveryStep() {
        val steps = steps(BreadInput(fermentation = FermentationProfile(totalHours = 3.0, firstRiseHours = 2.0, finalRiseHours = 0.0)))
        assertEquals(9, steps.size)
        assertEquals(listOf("14:30", "16:15", "16:20", "16:30", "16:45", "17:30"), listOf(steps.first().second) + steps.drop(4).map { it.second })
    }
}
