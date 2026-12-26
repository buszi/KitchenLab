package io.buszi.kitchenlab.core.pasta

import io.buszi.kitchenlab.core.math.dough.DoughEggs
import kotlin.math.abs
import kotlin.math.roundToInt

object PastaCalculator {
    /** Half as much water as semolina, as in most recipes from southern Italy. */
    private const val WATER_PERCENT = 50.0

    /** Relative to all the flour. Recipes range from about 50 to 60%. */
    private const val WHOLE_EGG_PERCENT = 55.0

    /** Doughs with only yolks need more of them, about 55 to 70%, because yolks have less water. */
    private const val YOLK_PERCENT = 65.0

    /** Three yolks bind about as much flour as one whole egg, so a whole one is taken instead. */
    private const val MAX_YOLKS = 2

    fun calculate(input: PastaInput): PastaDough = when (input.mode) {
        PastaMode.EGGS -> withEggs(input)
        PastaMode.WATER -> withWater(input)
    }

    private fun withWater(input: PastaInput): PastaDough {
        val semolina = when (input.measure) {
            PastaMeasure.DRY_WEIGHT -> DryPasta.flourFor(input.dryGrams)
            PastaMeasure.LASAGNA -> input.lasagna.doughGrams / (1 + WATER_PERCENT / 100)
        }
        return PastaDough(flourGrams = 0.0, semolinaGrams = semolina, waterGrams = semolina * WATER_PERCENT / 100)
    }

    /**
     * Eggs can't be divided, so the flour follows them. Of the whole eggs that fit and up to [MAX_YOLKS], or one
     * more whole egg, it takes what comes closest to the amount asked for.
     */
    private fun withEggs(input: PastaInput): PastaDough {
        val asked = when (input.measure) {
            PastaMeasure.DRY_WEIGHT -> input.dryGrams
            PastaMeasure.LASAGNA -> input.lasagna.doughGrams
        }
        val perWholeEgg = eggDough(input, wholeEggs = 1, yolks = 0).gramsBy(input.measure)
        val perYolk = eggDough(input, wholeEggs = 0, yolks = 1).gramsBy(input.measure)

        val fitting = (asked / perWholeEgg).toInt()
        val fewestYolks = if (fitting == 0) 1 else 0
        val yolks = ((asked - fitting * perWholeEgg) / perYolk).roundToInt().coerceIn(fewestYolks, MAX_YOLKS)

        return listOf(eggDough(input, fitting + 1, yolks = 0), eggDough(input, fitting, yolks))
            .minBy { abs(it.gramsBy(input.measure) - asked) }
    }

    private fun PastaDough.gramsBy(measure: PastaMeasure) = when (measure) {
        PastaMeasure.DRY_WEIGHT -> dryGrams
        PastaMeasure.LASAGNA -> totalGrams
    }

    private fun eggDough(input: PastaInput, wholeEggs: Int, yolks: Int): PastaDough {
        val allFlour = wholeEggs * input.eggSize.wholeGrams / WHOLE_EGG_PERCENT * 100 +
            yolks * input.eggSize.yolkGrams / YOLK_PERCENT * 100
        val semolina = allFlour * input.semolinaPercent / 100
        return PastaDough(
            flourGrams = allFlour - semolina,
            semolinaGrams = semolina,
            eggs = DoughEggs(input.eggSize, whole = wholeEggs, yolks = yolks),
        )
    }
}
