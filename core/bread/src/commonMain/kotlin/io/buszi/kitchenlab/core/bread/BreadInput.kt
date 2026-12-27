package io.buszi.kitchenlab.core.bread

import io.buszi.kitchenlab.core.math.yeast.FermentationProfile
import io.buszi.kitchenlab.core.math.yeast.YeastEstimator
import kotlinx.serialization.Serializable

/**
 * A bread of wheat flour type 750 with whole grain spelt type 1850, baked in a cast iron pot. All percentages are
 * relative to [flourGrams].
 *
 * @property flourGrams both flours of all loaves together.
 * @property speltPercent how much of the flour is spelt.
 * @property seedsPercent all seeds together. Kept while [seeds] are off.
 * @property fermentation has no final rise, because the shaped loaf goes from the fridge straight into the oven.
 * @property yeastPercentOverride fresh yeast, or null to estimate it from [fermentation].
 */
@Serializable
data class BreadInput(
    val flourGrams: Double = 900.0,
    val loaves: Int = 1,
    val speltPercent: Double = 22.0,
    val hydrationPercent: Double = 75.0,
    val saltPercent: Double = 2.0,
    val oilPercent: Double = 3.0,
    val seeds: BreadSeeds = BreadSeeds.NONE,
    val seedsPercent: Double = 11.0,
    val fermentation: FermentationProfile = FermentationProfile(totalHours = 9.5, firstRiseHours = 2.5, finalRiseHours = 0.0),
    val yeastPercentOverride: Double? = null,
) {
    init {
        require(flourGrams in FLOUR_GRAMS) { "Flour must be in $FLOUR_GRAMS g, was $flourGrams" }
        require(loaves in LOAVES) { "Loaf count must be in $LOAVES, was $loaves" }
        require(speltPercent in SPELT_PERCENT) { "Spelt must be in $SPELT_PERCENT %, was $speltPercent" }
        require(hydrationPercent in HYDRATION_PERCENT) { "Hydration must be in $HYDRATION_PERCENT %, was $hydrationPercent" }
        require(saltPercent in SALT_PERCENT) { "Salt must be in $SALT_PERCENT %, was $saltPercent" }
        require(oilPercent in OIL_PERCENT) { "Olive oil must be in $OIL_PERCENT %, was $oilPercent" }
        require(seedsPercent in SEEDS_PERCENT) { "Seeds must be in $SEEDS_PERCENT %, was $seedsPercent" }
        require(!fermentation.hasFinalRise) { "Bread is baked straight from the fridge" }
        require(fermentation.firstRiseHours >= MIN_FIRST_RISE_HOURS) {
            "First rise must last at least $MIN_FIRST_RISE_HOURS h, was ${fermentation.firstRiseHours}"
        }
        require(fermentation.coldHours >= MIN_FRIDGE_HOURS) {
            "The fridge must have at least $MIN_FRIDGE_HOURS h, had ${fermentation.coldHours}"
        }
        require(yeastPercentOverride == null || yeastPercentOverride in YeastEstimator.FRESH_PERCENT) {
            "Yeast must be in ${YeastEstimator.FRESH_PERCENT} %, was $yeastPercentOverride"
        }
    }

    companion object {
        val FLOUR_GRAMS = 300.0..3000.0
        val LOAVES = 1..4
        val SPELT_PERCENT = 0.0..100.0
        val HYDRATION_PERCENT = 60.0..85.0
        val SALT_PERCENT = 1.5..3.5
        val OIL_PERCENT = 0.0..8.0
        val SEEDS_PERCENT = 5.0..25.0

        /** Kneading, three folds and shaping take almost two hours. */
        const val MIN_FIRST_RISE_HOURS = 2.0

        /** The oven heats up while the loaf is still in the fridge. */
        const val MIN_FRIDGE_HOURS = 1.0
    }
}
