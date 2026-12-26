package io.buszi.kitchenlab.core.pasta

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Sizes of eggs in the EU, M with 53–63 g and L with 63–73 g in the shell, which is about an eighth of that.
 * The serial names are saved with plans, so never change them.
 *
 * @property wholeGrams an average egg without its shell.
 * @property yolkGrams its yolk, which is a smaller part of a larger egg.
 */
@Serializable
enum class EggSize(val wholeGrams: Double, val yolkGrams: Double) {
    @SerialName("m")
    M(wholeGrams = 50.0, yolkGrams = 18.0),

    @SerialName("l")
    L(wholeGrams = 60.0, yolkGrams = 20.0),
}
