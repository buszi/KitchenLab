package io.buszi.kitchenlab.core.pasta

import io.buszi.kitchenlab.core.math.pan.Pan
import io.buszi.kitchenlab.core.math.pan.RectangularPan
import kotlinx.serialization.Serializable

/**
 * Sheets of fresh pasta for one or more dishes.
 *
 * @property layers how many times the sheets cover each dish.
 * @property thicknessMm of a rolled sheet, before it is cooked.
 */
@Serializable
data class LasagnaInput(
    val dishes: List<Pan> = listOf(RectangularPan(lengthCm = 30.0, widthCm = 20.0)),
    val layers: Int = 5,
    val thicknessMm: Double = 1.0,
) {
    init {
        require(dishes.size in 1..Pan.MAX_COUNT) { "There must be 1 to ${Pan.MAX_COUNT} dishes, was ${dishes.size}" }
        require(layers in LAYERS) { "Layers must be in $LAYERS, was $layers" }
        require(thicknessMm in THICKNESS_MM) { "Thickness must be in $THICKNESS_MM mm, was $thicknessMm" }
    }

    /** The fresh dough for all dishes. Whole eggs can make it a little more or less, see [PastaDough.totalGrams]. */
    val doughGrams: Double get() = dishes.sumOf { it.areaCm2 } * layers * thicknessMm / 10 * DOUGH_GRAMS_PER_CM3

    companion object {
        val LAYERS = 1..10
        val THICKNESS_MM = 0.5..2.0

        /** Calculated from what is in the dough: about 1.0 for water, and 1.5 for the solids of flour and eggs. */
        private const val DOUGH_GRAMS_PER_CM3 = 1.25
    }
}
