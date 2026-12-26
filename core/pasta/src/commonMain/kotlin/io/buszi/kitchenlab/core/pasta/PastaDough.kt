package io.buszi.kitchenlab.core.pasta

/**
 * What goes into a pasta dough.
 *
 * @property flourGrams wheat flour, without the semolina.
 * @property yolks taken from eggs of their own, besides the [wholeEggs].
 */
data class PastaDough(
    val flourGrams: Double,
    val semolinaGrams: Double,
    val waterGrams: Double = 0.0,
    val wholeEggs: Int = 0,
    val yolks: Int = 0,
    val eggSize: EggSize = EggSize.M,
) {
    val wholeEggGrams: Double get() = wholeEggs * eggSize.wholeGrams
    val yolkGrams: Double get() = yolks * eggSize.yolkGrams

    val totalGrams: Double get() = flourGrams + semolinaGrams + waterGrams + wholeEggGrams + yolkGrams

    /** The dry pasta with as much flour and egg solids. */
    val dryGrams: Double get() = DryPasta.gramsFrom(flourGrams + semolinaGrams, wholeEggGrams, yolkGrams)
}
