package io.buszi.kitchenlab.core.ai.model

import io.buszi.kitchenlab.core.math.dough.DoughPortion
import kotlinx.serialization.Serializable

/**
 * Ingredients to weigh out, rounded to 0.01 g. The yeast is fresh.
 *
 * @property flourGrams without the semolina.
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
)

internal fun DoughPortion.toAmounts() = DoughAmounts(
    flourGrams = flourGrams.rounded(),
    waterGrams = waterGrams.rounded(),
    saltGrams = saltGrams.rounded(),
    freshYeastGrams = yeastGrams.rounded(),
    oliveOilGrams = oilGrams.rounded(),
    semolinaGrams = semolinaGrams.rounded(),
    eggs = eggs?.toAmounts(),
)
