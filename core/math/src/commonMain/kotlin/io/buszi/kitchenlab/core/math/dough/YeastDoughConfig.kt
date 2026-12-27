package io.buszi.kitchenlab.core.math.dough

import io.buszi.kitchenlab.core.math.yeast.FermentationProfile

/** A dough that rises, with the changes its calculator offers. [C] is the implementing class. */
interface YeastDoughConfig<C : YeastDoughConfig<C>> : DoughConfig {
    val usesBiga: Boolean
    val fermentation: FermentationProfile

    /** Fresh yeast set by hand, or null to estimate it. */
    val yeastPercentOverride: Double?

    /** The least time for the first rise, so that everything done during it fits. */
    val minFirstRiseHours: Double get() = FermentationProfile.MIN_RISE_HOURS

    /** The least time in the fridge. */
    val minColdHours: Double get() = 0.0

    fun withFermentation(fermentation: FermentationProfile): C

    /** @param percent null to estimate the yeast again. */
    fun withYeastPercent(percent: Double?): C
}
