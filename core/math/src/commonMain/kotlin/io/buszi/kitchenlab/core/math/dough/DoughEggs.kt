package io.buszi.kitchenlab.core.math.dough

/**
 * Eggs in a dough, always in whole pieces.
 *
 * @property yolks taken from eggs of their own, besides the [whole] ones.
 */
data class DoughEggs(val size: EggSize, val whole: Int, val yolks: Int) {
    val wholeGrams: Double get() = whole * size.wholeGrams
    val yolkGrams: Double get() = yolks * size.yolkGrams
    val totalGrams: Double get() = wholeGrams + yolkGrams
}
