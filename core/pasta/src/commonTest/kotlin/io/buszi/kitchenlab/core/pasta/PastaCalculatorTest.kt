package io.buszi.kitchenlab.core.pasta

import io.buszi.kitchenlab.core.math.dough.EggSize
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PastaCalculatorTest {

    private val water = PastaInput(mode = PastaMode.WATER)

    private fun eggs(servings: Int, grams: Double = 100.0, size: EggSize = EggSize.M) =
        PastaCalculator.calculate(PastaInput(servings = servings, dryGramsPerServing = grams, eggSize = size))

    private fun PastaDough.pieces() = eggs?.run { whole to yolks }

    /** Every size the calculator allows, in steps of 5 g for a serving. */
    private val allSizes = EggSize.entries.flatMap { size ->
        PastaInput.SERVINGS.flatMap { servings ->
            (50..150 step 5).map { PastaInput(servings = servings, dryGramsPerServing = it.toDouble(), eggSize = size) }
        }
    }

    @Test
    fun waterDoughMatchesARecipe() {
        // Pasta Grammar: 400 g of semolina and 200 g of water.
        val dough = PastaCalculator.calculate(water)
        assertEquals(407.0, dough.semolinaGrams, 0.5)
        assertEquals(203.5, dough.waterGrams, 0.5)
        assertEquals(0.0, dough.flourGrams)
        assertNull(dough.eggs)
        assertEquals(400.0, dough.dryGrams, 0.001)
    }

    @Test
    fun waterDoughIgnoresTheSettingsForEggs() {
        assertEquals(PastaCalculator.calculate(water), PastaCalculator.calculate(water.copy(semolinaPercent = 30.0, eggSize = EggSize.L)))
    }

    @Test
    fun eggDoughIsCloseToOneEggForEachServing() {
        // The classic rule is one egg and 100 g of flour for each person. By weight, recipes use 50-60 g of egg for it.
        val dough = eggs(servings = 4)
        assertEquals(4 to 0, dough.pieces())
        assertEquals(363.6, dough.flourGrams, 0.1)
        assertEquals(412.0, dough.dryGrams, 0.5)
    }

    @Test
    fun freshDoughWeighsAboutOneAndAHalfTimesTheDryPasta() {
        // Cook's Illustrated: 24 oz of fresh pasta for 16 oz of dry. Nigella Lawson: 1.25 to 1.5 times as much.
        EggSize.entries.map { eggs(servings = 4, size = it) }.forEach {
            assertTrue(it.toBreakdown().total.totalGrams / it.dryGrams in 1.25..1.5, "$it")
        }
        val withWater = PastaCalculator.calculate(water)
        assertEquals(1.5, withWater.toBreakdown().total.totalGrams / withWater.dryGrams, 0.03)
    }

    @Test
    fun yolksFillWhatWholeEggsLeave() {
        assertEquals(1 to 1, eggs(servings = 1, grams = 140.0).pieces())
        assertEquals(3 to 2, eggs(servings = 3, grams = 127.0).pieces())
        // One more whole egg is closer than two yolks.
        assertEquals(2 to 0, eggs(servings = 2, grams = 98.0).pieces())
    }

    @Test
    fun largerEggsNeedMoreFlour() {
        val large = eggs(servings = 4, size = EggSize.L)
        assertEquals(3 to 1, large.pieces())
        assertEquals(358.0, large.flourGrams, 0.5)
        assertEquals(412.0, large.dryGrams, 0.5)
    }

    @Test
    fun yolkDoughMatchesRecipes() {
        // Tajarin have 30 to 40 yolks for a kilogram of flour. Vitamix uses 150 g of yolks for 225 g.
        val dough = eggs(servings = 1, grams = 50.0)
        assertEquals(0 to 1, dough.pieces())
        assertTrue(1000 / dough.flourGrams in 30.0..40.0, "$dough")
        assertEquals(150.0 / 225, dough.eggs!!.yolkGrams / dough.flourGrams, 0.03)
    }

    @Test
    fun semolinaReplacesFlourWithoutChangingTheRest() {
        val plain = eggs(servings = 4)
        listOf(0.0, 30.0, 100.0).forEach { percent ->
            val dough = PastaCalculator.calculate(PastaInput(semolinaPercent = percent))
            assertEquals(plain.flourGrams * percent / 100, dough.semolinaGrams, 0.001)
            assertEquals(plain.flourGrams, dough.flourGrams + dough.semolinaGrams, 0.001)
            assertEquals(plain.pieces(), dough.pieces())
            assertEquals(plain.dryGrams, dough.dryGrams, 0.001)
        }
    }

    @Test
    fun staysCloseToTheChosenAmount() {
        allSizes.forEach { input ->
            val dough = PastaCalculator.calculate(input)
            assertTrue(abs(dough.dryGrams - input.dryGrams) <= 21, "$input gives ${dough.dryGrams} g")
            assertTrue(dough.eggs!!.run { whole + yolks > 0 && yolks <= 2 }, "$input gives $dough")
        }
    }

    @Test
    fun askingForMoreNeverGivesLess() {
        allSizes.groupBy { it.eggSize }.values.forEach { inputs ->
            val dry = inputs.sortedBy { it.dryGrams }.map { PastaCalculator.calculate(it).dryGrams }
            dry.zipWithNext().forEach { (less, more) -> assertTrue(more >= less - 0.001, "$more after $less") }
        }
    }

    @Test
    fun calculatesTheLargestAmount() {
        assertEquals(1800.0, PastaCalculator.calculate(water.copy(servings = 12, dryGramsPerServing = 150.0)).dryGrams, 0.001)
        assertEquals(17 to 1, eggs(servings = 12, grams = 150.0).pieces())
    }

    @Test
    fun rejectsValuesOutOfRange() {
        assertFailsWith<IllegalArgumentException> { PastaInput(servings = 0) }
        assertFailsWith<IllegalArgumentException> { PastaInput(dryGramsPerServing = 160.0) }
        assertFailsWith<IllegalArgumentException> { PastaInput(semolinaPercent = 101.0) }
        assertFailsWith<IllegalArgumentException> { PastaInput(semolinaPercent = Double.NaN) }
    }
}
