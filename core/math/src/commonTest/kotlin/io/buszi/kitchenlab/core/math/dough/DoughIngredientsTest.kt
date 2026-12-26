package io.buszi.kitchenlab.core.math.dough

import kotlin.test.Test
import kotlin.test.assertEquals

class DoughIngredientsTest {

    @Test
    fun listsOnlyWhatIsInTheDough() {
        val plain = DoughPortion(flourGrams = 400.0, waterGrams = 200.0, saltGrams = 0.0, yeastGrams = 0.0)
        assertEquals(listOf(DoughIngredientKeys.FLOUR to 100.0, DoughIngredientKeys.WATER to 50.0), plain.toIngredients().map { it.nameKey to it.bakersPercentage })

        val full = plain.copy(saltGrams = 10.0, yeastGrams = 0.4, oilGrams = 20.0)
        assertEquals(
            listOf(DoughIngredientKeys.FLOUR, DoughIngredientKeys.WATER, DoughIngredientKeys.SALT, DoughIngredientKeys.YEAST, DoughIngredientKeys.DOUGH_OIL),
            full.toIngredients().map { it.nameKey },
        )
    }
}
