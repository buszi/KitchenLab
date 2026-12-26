package io.buszi.kitchenlab.core.math.dough

/** What one dough is divided into. */
sealed interface DoughBatch {
    data class Balls(val count: Int, val gramsPerBall: Double) : DoughBatch

    /** @property gramsPerPan the dough for each pan, in the order the user gave them. */
    data class Pans(val gramsPerPan: List<Double>) : DoughBatch

    /** @property dryGrams the dry pasta that all of the dough stands for. */
    data class Servings(val count: Int, val dryGrams: Double) : DoughBatch
}
