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

    @Test
    fun countsSemolinaAsFlourAndEggsInPieces() {
        val eggs = DoughEggs(EggSize.L, whole = 3, yolks = 1)
        val dough = DoughPortion(flourGrams = 100.0, waterGrams = 0.0, saltGrams = 0.0, yeastGrams = 0.0, semolinaGrams = 300.0, eggs = eggs)
        assertEquals(
            listOf(DoughIngredientKeys.FLOUR to 25.0, DoughIngredientKeys.SEMOLINA to 75.0, "ingredient_eggs_l" to 45.0, "ingredient_yolks_l" to 5.0),
            dough.toIngredients().map { it.nameKey to it.bakersPercentage },
        )
        assertEquals(600.0, dough.totalGrams)
        assertEquals(listOf(null, null, 3.0, 1.0), dough.toIngredients().map { item -> gramsPerPiece(item.nameKey)?.let { item.amountGrams / it } })
        assertEquals(0.0, DoughBreakdown(dough.copy(flourGrams = 0.0), null, dough).effectiveHydrationPercent)
    }

    @Test
    fun countsSpeltAsFlourButNotSeeds() {
        val dough = DoughPortion(
            flourGrams = 300.0, waterGrams = 300.0, saltGrams = 0.0, yeastGrams = 0.0,
            speltGrams = 100.0, sunflowerSeedGrams = 20.0, pumpkinSeedGrams = 40.0,
        )
        assertEquals(
            listOf(
                DoughIngredientKeys.FLOUR to 75.0, DoughIngredientKeys.SPELT to 25.0, DoughIngredientKeys.WATER to 75.0,
                DoughIngredientKeys.SUNFLOWER_SEEDS to 5.0, DoughIngredientKeys.PUMPKIN_SEEDS to 10.0,
            ),
            dough.toIngredients().map { it.nameKey to it.bakersPercentage },
        )
        assertEquals(760.0, dough.totalGrams)
    }
}
