package io.buszi.kitchenlab.core.math.dough

/**
 * Ingredients to weigh out, in grams.
 *
 * @property flourGrams without the semolina.
 * @property eggs null for a dough without them.
 */
data class DoughPortion(
    val flourGrams: Double,
    val waterGrams: Double,
    val saltGrams: Double,
    val yeastGrams: Double,
    val oilGrams: Double = 0.0,
    val semolinaGrams: Double = 0.0,
    val eggs: DoughEggs? = null,
) {
    /** What percentages are relative to. */
    val allFlourGrams: Double get() = flourGrams + semolinaGrams

    val totalGrams: Double get() = allFlourGrams + waterGrams + saltGrams + yeastGrams + oilGrams + (eggs?.totalGrams ?: 0.0)
}
