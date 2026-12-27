package io.buszi.kitchenlab.core.ai.model

import io.buszi.kitchenlab.core.math.dough.DoughPortion
import kotlinx.serialization.Serializable

/**
 * Ingredients to weigh out, rounded to 0.01 g. The yeast is fresh.
 *
 * @property flourGrams without the semolina and spelt.
 * @property eggs null for a dough without them.
 */
@Serializable
data class DoughAmounts(
    val flourGrams: Double,
    val waterGrams: Double,
    val saltGrams: Double,
    val freshYeastGrams: Double,
    val oliveOilGrams: Double,
    val semolinaGrams: Double = 0.0,
    val eggs: EggAmounts? = null,
    val speltGrams: Double = 0.0,
    val sunflowerSeedGrams: Double = 0.0,
    val pumpkinSeedGrams: Double = 0.0,
)

internal fun DoughPortion.toAmounts() = DoughAmounts(
    flourGrams = flourGrams.rounded(),
    waterGrams = waterGrams.rounded(),
    saltGrams = saltGrams.rounded(),
    freshYeastGrams = yeastGrams.rounded(),
    oliveOilGrams = oilGrams.rounded(),
    semolinaGrams = semolinaGrams.rounded(),
    eggs = eggs?.toAmounts(),
    speltGrams = speltGrams.rounded(),
    sunflowerSeedGrams = sunflowerSeedGrams.rounded(),
    pumpkinSeedGrams = pumpkinSeedGrams.rounded(),
)
