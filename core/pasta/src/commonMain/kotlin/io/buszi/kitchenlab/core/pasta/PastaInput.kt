package io.buszi.kitchenlab.core.pasta

import io.buszi.kitchenlab.core.math.dough.EggSize
import kotlinx.serialization.Serializable

/**
 * Fresh pasta, measured by the dry pasta it stands for or by the dishes of a lasagna.
 *
 * @property servings only for [PastaMeasure.DRY_WEIGHT], like [dryGramsPerServing].
 * @property semolinaPercent how much of the flour is semolina. Only for [PastaMode.EGGS], since the dough with
 * water has nothing else.
 * @property eggSize only for [PastaMode.EGGS].
 * @property lasagna only for [PastaMeasure.LASAGNA].
 */
@Serializable
data class PastaInput(
    val mode: PastaMode = PastaMode.EGGS,
    val servings: Int = 4,
    val dryGramsPerServing: Double = 100.0,
    val semolinaPercent: Double = 0.0,
    val eggSize: EggSize = EggSize.M,
    val measure: PastaMeasure = PastaMeasure.DRY_WEIGHT,
    val lasagna: LasagnaInput = LasagnaInput(),
) {
    init {
        require(servings in SERVINGS) { "Servings must be in $SERVINGS, was $servings" }
        require(dryGramsPerServing in DRY_GRAMS_PER_SERVING) {
            "Dry pasta for a serving must be in $DRY_GRAMS_PER_SERVING g, was $dryGramsPerServing"
        }
        require(semolinaPercent in SEMOLINA_PERCENT) { "Semolina must be in $SEMOLINA_PERCENT %, was $semolinaPercent" }
    }

    /** What the user asked for in [PastaMeasure.DRY_WEIGHT]. Whole eggs can make it a little more or less, see [PastaDough.dryGrams]. */
    val dryGrams: Double get() = servings * dryGramsPerServing

    companion object {
        val SERVINGS = 1..12
        val DRY_GRAMS_PER_SERVING = 50.0..150.0
        val SEMOLINA_PERCENT = 0.0..100.0
    }
}
