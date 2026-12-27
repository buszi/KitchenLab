package io.buszi.kitchenlab.core.bread

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BreadCalculatorTest {

    private fun total(input: BreadInput) = BreadCalculator.calculate(input).total

    /** 700 g of wheat, 200 g of spelt, 650 to 700 g of water, 30 g of salt, 5 g of yeast and 100 g of seeds. */
    @Test
    fun matchesTheBreadTheUserBakes() {
        val total = total(
            BreadInput(
                speltPercent = 200 / 9.0,
                saltPercent = 30 / 9.0,
                seeds = BreadSeeds.SUNFLOWER,
                seedsPercent = 100 / 9.0,
                yeastPercentOverride = 5 / 9.0,
            ),
        )
        assertEquals(700.0, total.flourGrams, 0.01)
        assertEquals(200.0, total.speltGrams, 0.01)
        assertEquals(675.0, total.waterGrams, 0.01)
        assertEquals(30.0, total.saltGrams, 0.01)
        assertEquals(27.0, total.oilGrams, 0.01)
        assertEquals(5.0, total.yeastGrams, 0.01)
        assertEquals(100.0, total.sunflowerSeedGrams, 0.01)
        assertEquals(1737.0, total.totalGrams, 0.01)
    }

    /** 2.5 h + 7 h / 10 = 3.2 h, as in the other doughs. */
    @Test
    fun estimatesTheYeastOfTheUsualDay() {
        assertEquals(3.53, total(BreadInput()).yeastGrams, 0.01)
    }

    @Test
    fun sharesTheFlourBetweenWheatAndSpelt() {
        for ((percent, wheat, spelt) in listOf(Triple(0.0, 900.0, 0.0), Triple(50.0, 450.0, 450.0), Triple(100.0, 0.0, 900.0))) {
            val total = total(BreadInput(speltPercent = percent))
            assertEquals(wheat to spelt, total.flourGrams to total.speltGrams)
            assertEquals(900.0, total.allFlourGrams)
            assertEquals(675.0, total.waterGrams)
        }
    }

    @Test
    fun addsSeedsToTheRestOfTheDough() {
        fun seeds(seeds: BreadSeeds) =
            total(BreadInput(seeds = seeds, seedsPercent = 10.0)).run { sunflowerSeedGrams to pumpkinSeedGrams }

        assertEquals(0.0 to 0.0, seeds(BreadSeeds.NONE))
        assertEquals(90.0 to 0.0, seeds(BreadSeeds.SUNFLOWER))
        assertEquals(0.0 to 90.0, seeds(BreadSeeds.PUMPKIN))
        assertEquals(45.0 to 45.0, seeds(BreadSeeds.BOTH))

        val plain = total(BreadInput())
        val seeded = total(BreadInput(seeds = BreadSeeds.BOTH, seedsPercent = 10.0))
        assertEquals(plain.totalGrams + 90, seeded.totalGrams, 0.001)
        assertEquals(plain.yeastGrams, seeded.yeastGrams)
    }

    @Test
    fun calculatesTheSmallestAndLargestBread() {
        val smallest = BreadInput(
            flourGrams = 300.0, speltPercent = 0.0, hydrationPercent = 60.0, saltPercent = 1.5, oilPercent = 0.0, yeastPercentOverride = 0.01,
        )
        assertEquals(300 + 180 + 4.5 + 0.03, total(smallest).totalGrams, 0.001)

        val largest = BreadInput(
            flourGrams = 3000.0, loaves = 4, speltPercent = 100.0, hydrationPercent = 85.0, saltPercent = 3.5, oilPercent = 8.0,
            seeds = BreadSeeds.BOTH, seedsPercent = 25.0, yeastPercentOverride = 3.0,
        )
        assertEquals(3000 * 2.245, total(largest).totalGrams, 0.001)
    }

    @Test
    fun rejectsValuesOutOfRange() {
        val usual = BreadInput().fermentation
        assertFailsWith<IllegalArgumentException> { BreadInput(flourGrams = 200.0) }
        assertFailsWith<IllegalArgumentException> { BreadInput(loaves = 0) }
        assertFailsWith<IllegalArgumentException> { BreadInput(speltPercent = 101.0) }
        assertFailsWith<IllegalArgumentException> { BreadInput(seedsPercent = 30.0) }
        assertFailsWith<IllegalArgumentException> { BreadInput(fermentation = usual.copy(finalRiseHours = 1.0)) }
        assertFailsWith<IllegalArgumentException> { BreadInput(fermentation = usual.copy(firstRiseHours = 1.5)) }
        assertFailsWith<IllegalArgumentException> { BreadInput(fermentation = usual.copy(totalHours = 3.0)) }
    }
}
