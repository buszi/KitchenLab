package io.buszi.kitchenlab.core.pasta

import io.buszi.kitchenlab.core.math.dough.EggSize
import io.buszi.kitchenlab.core.math.pan.Pan
import io.buszi.kitchenlab.core.math.pan.RectangularPan
import io.buszi.kitchenlab.core.math.pan.RoundPan
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class LasagnaTest {

    private fun input(vararg dishes: Pan, layers: Int = 5, thicknessMm: Double = 1.0, mode: PastaMode = PastaMode.EGGS, eggSize: EggSize = EggSize.M) =
        PastaInput(mode, eggSize = eggSize, measure = PastaMeasure.LASAGNA, lasagna = LasagnaInput(dishes.toList(), layers, thicknessMm))

    private fun PastaDough.pieces() = eggs?.run { whole to yolks }

    @Test
    fun sheetsMatchRecipes() {
        // Five layers in a dish of 35 x 25 cm from 500 g of dough.
        assertEquals(500.0, input(RectangularPan(35.0, 25.0), thicknessMm = 0.9).lasagna.doughGrams, 15.0)
        // The Clever Carrot: 300 g of flour and 185 g of eggs make 10 to 12 sheets of 5 x 12 inches, 0.6 to 1 mm thick.
        val sheets = List(10) { RectangularPan(lengthCm = 30.5, widthCm = 12.7) }
        val gramsPerMm = LasagnaInput(sheets, layers = 1, thicknessMm = 1.0).doughGrams
        listOf(1.0, 1.1, 1.2).forEach { assertTrue(485 / (gramsPerMm * it) in 0.6..1.01, "${gramsPerMm * it} g for 1 mm") }
    }

    @Test
    fun doughFollowsAreaLayersAndThickness() {
        assertEquals(375.0, input(RectangularPan(30.0, 20.0)).lasagna.doughGrams, 0.001)
        assertEquals(150.0, input(RectangularPan(30.0, 20.0), layers = 2).lasagna.doughGrams, 0.001)
        assertEquals(187.5, input(RectangularPan(30.0, 20.0), thicknessMm = 0.5).lasagna.doughGrams, 0.001)
        assertEquals(282.7, input(RoundPan(24.0)).lasagna.doughGrams, 0.1)
        assertEquals(657.7, input(RectangularPan(30.0, 20.0), RoundPan(24.0)).lasagna.doughGrams, 0.1)
    }

    @Test
    fun waterDoughWeighsWhatTheSheetsNeed() {
        val dough = PastaCalculator.calculate(input(RectangularPan(30.0, 20.0), mode = PastaMode.WATER))
        assertEquals(250.0 to 125.0, dough.semolinaGrams to dough.waterGrams)
        assertEquals(246, dough.dryGrams.roundToInt())
    }

    @Test
    fun eggDoughComesCloseInWholePieces() {
        val medium = PastaCalculator.calculate(input(RectangularPan(30.0, 20.0)))
        assertEquals(2 to 2, medium.pieces())
        assertEquals(373 to 280, medium.totalGrams.roundToInt() to medium.dryGrams.roundToInt())
        val large = PastaCalculator.calculate(input(RectangularPan(30.0, 20.0), eggSize = EggSize.L))
        assertEquals(2 to 1, large.pieces())
        assertEquals(389, large.totalGrams.roundToInt())
    }

    /** The widest gap is between two yolks and one more whole egg of size L: 169 - 102 g, so up to half of it. */
    @Test
    fun staysCloseForEveryDish() {
        val dishes = listOf(RectangularPan(20.0, 20.0), RectangularPan(40.0, 30.0), RoundPan(20.0), RoundPan(32.0), RectangularPan(100.0, 100.0))
        for (dish in dishes) for (layers in 3..10) for (size in EggSize.entries) {
            val input = input(dish, layers = layers, eggSize = size)
            val dough = PastaCalculator.calculate(input)
            assertTrue(abs(dough.totalGrams - input.lasagna.doughGrams) <= 34, "$input gives ${dough.totalGrams} g")
        }
    }

    @Test
    fun smallestDishStillGetsAYolk() {
        assertEquals(0 to 1, PastaCalculator.calculate(input(RectangularPan(10.0, 10.0), layers = 1, thicknessMm = 0.5)).pieces())
    }

    @Test
    fun totalMatchesTheIngredients() {
        PastaMode.entries.forEach {
            val dough = PastaCalculator.calculate(input(RoundPan(24.0), mode = it))
            assertEquals(dough.toBreakdown().total.totalGrams, dough.totalGrams, 0.001)
        }
    }

    @Test
    fun rejectsValuesOutOfRange() {
        assertFailsWith<IllegalArgumentException> { LasagnaInput(dishes = emptyList()) }
        assertFailsWith<IllegalArgumentException> { LasagnaInput(layers = 11) }
        assertFailsWith<IllegalArgumentException> { LasagnaInput(thicknessMm = 0.4) }
        assertFailsWith<IllegalArgumentException> { LasagnaInput(thicknessMm = Double.NaN) }
    }
}
