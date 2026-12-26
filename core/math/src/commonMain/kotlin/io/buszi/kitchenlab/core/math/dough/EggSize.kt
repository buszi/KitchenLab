package io.buszi.kitchenlab.core.math.dough

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Sizes of eggs in the EU, M with 53–63 g and L with 63–73 g in the shell, which is about an eighth of that.
 * The serial names and keys are saved with plans, so never change them.
 *
 * @property wholeGrams an average egg without its shell.
 * @property yolkGrams its yolk, which is a smaller part of a larger egg.
 * @property wholeKey localization key of whole eggs.
 * @property yolkKey localization key of yolks.
 */
@Serializable
enum class EggSize(val wholeGrams: Double, val yolkGrams: Double, val wholeKey: String, val yolkKey: String) {
    @SerialName("m")
    M(wholeGrams = 50.0, yolkGrams = 18.0, wholeKey = "ingredient_eggs_m", yolkKey = "ingredient_yolks_m"),

    @SerialName("l")
    L(wholeGrams = 60.0, yolkGrams = 20.0, wholeKey = "ingredient_eggs_l", yolkKey = "ingredient_yolks_l"),
}

/** The weight of one piece of an ingredient that is counted rather than weighed, or null for all others. */
fun gramsPerPiece(ingredientKey: String): Double? = EggSize.entries.firstNotNullOfOrNull { size ->
    when (ingredientKey) {
        size.wholeKey -> size.wholeGrams
        size.yolkKey -> size.yolkGrams
        else -> null
    }
}
