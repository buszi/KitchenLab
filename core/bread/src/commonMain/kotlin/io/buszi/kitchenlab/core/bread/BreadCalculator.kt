package io.buszi.kitchenlab.core.bread

import io.buszi.kitchenlab.core.math.dough.DoughBreakdown
import io.buszi.kitchenlab.core.math.dough.DoughPortion
import io.buszi.kitchenlab.core.math.yeast.YeastEstimator

object BreadCalculator {
    fun calculate(input: BreadInput): DoughBreakdown {
        fun grams(percent: Double) = input.flourGrams * percent / 100

        val spelt = grams(input.speltPercent)
        val seeds = grams(input.seedsPercent)
        val total = DoughPortion(
            flourGrams = input.flourGrams - spelt,
            waterGrams = grams(input.hydrationPercent),
            saltGrams = grams(input.saltPercent),
            yeastGrams = grams(input.yeastPercentOverride ?: estimatedYeastPercent(input)),
            oilGrams = grams(input.oilPercent),
            speltGrams = spelt,
            sunflowerSeedGrams = when (input.seeds) {
                BreadSeeds.SUNFLOWER -> seeds
                BreadSeeds.BOTH -> seeds / 2
                BreadSeeds.NONE, BreadSeeds.PUMPKIN -> 0.0
            },
            pumpkinSeedGrams = when (input.seeds) {
                BreadSeeds.PUMPKIN -> seeds
                BreadSeeds.BOTH -> seeds / 2
                BreadSeeds.NONE, BreadSeeds.SUNFLOWER -> 0.0
            },
        )
        return DoughBreakdown(total, biga = null, finalDough = total)
    }

    private fun estimatedYeastPercent(input: BreadInput): Double = YeastEstimator.freshYeastPercent(
        fermentation = input.fermentation,
        hydrationPercent = input.hydrationPercent,
        saltPercent = input.saltPercent,
        oilPercent = input.oilPercent,
    )
}
