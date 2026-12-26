package io.buszi.kitchenlab.core.ai.model

import io.buszi.kitchenlab.core.math.dough.DoughEggs
import kotlinx.serialization.Serializable

/**
 * Eggs in a dough, in whole pieces and without their shells.
 *
 * @property size "M" or "L".
 * @property yolks from eggs of their own, besides the [whole] ones.
 */
@Serializable
data class EggAmounts(val size: String, val whole: Int, val wholeGrams: Double, val yolks: Int, val yolkGrams: Double)

internal fun DoughEggs.toAmounts() = EggAmounts(size.name, whole, wholeGrams.rounded(), yolks, yolkGrams.rounded())
