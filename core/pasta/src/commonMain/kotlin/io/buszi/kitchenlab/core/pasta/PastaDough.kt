package io.buszi.kitchenlab.core.pasta

import io.buszi.kitchenlab.core.math.dough.DoughBreakdown
import io.buszi.kitchenlab.core.math.dough.DoughEggs
import io.buszi.kitchenlab.core.math.dough.DoughPortion

/**
 * What goes into a pasta dough.
 *
 * @property flourGrams wheat flour, without the semolina.
 * @property eggs null for a dough with water.
 */
data class PastaDough(
    val flourGrams: Double,
    val semolinaGrams: Double,
    val waterGrams: Double = 0.0,
    val eggs: DoughEggs? = null,
) {
    /** The dry pasta with as much flour and egg solids. */
    val dryGrams: Double get() = DryPasta.gramsFrom(flourGrams + semolinaGrams, eggs?.wholeGrams ?: 0.0, eggs?.yolkGrams ?: 0.0)

    /** The fresh dough. */
    val totalGrams: Double get() = flourGrams + semolinaGrams + waterGrams + (eggs?.wholeGrams ?: 0.0) + (eggs?.yolkGrams ?: 0.0)

    fun toBreakdown(): DoughBreakdown {
        val total = DoughPortion(flourGrams, waterGrams, saltGrams = 0.0, yeastGrams = 0.0, semolinaGrams = semolinaGrams, eggs = eggs)
        return DoughBreakdown(total, biga = null, finalDough = total)
    }
}
