package io.buszi.kitchenlab.core.ai.model

import io.buszi.kitchenlab.core.math.dough.DoughBatch
import io.buszi.kitchenlab.core.math.dough.DoughConfig
import kotlinx.serialization.Serializable

/**
 * @property total everything to weigh out.
 * @property biga what to mix first, or null for a direct dough. Already part of [total].
 * @property finalDough what to add to the biga, or the same as [total] when there is none.
 * @property hydrationPercent null for pasta, whose eggs can't be compared with water.
 * @property doughPerPanGrams how much dough each pan or dish gets, in the order they were given. Empty for others.
 * @property doughPerLoafGrams the same for each loaf of bread.
 */
@Serializable
data class DoughCalculation(
    val plannerId: String,
    val totalDoughGrams: Double,
    val hydrationPercent: Double?,
    val total: DoughAmounts,
    val biga: DoughAmounts?,
    val finalDough: DoughAmounts,
    val doughPerPanGrams: List<Double>,
    val doughPerLoafGrams: List<Double> = emptyList(),
)

internal fun DoughConfig.toCalculation(): DoughCalculation {
    val dough = calculate()
    return DoughCalculation(
        plannerId = plannerId,
        totalDoughGrams = dough.total.totalGrams.rounded(),
        hydrationPercent = hydrationPercent?.let { dough.effectiveHydrationPercent.rounded() },
        total = dough.total.toAmounts(),
        biga = dough.biga?.toAmounts(),
        finalDough = dough.finalDough.toAmounts(),
        doughPerPanGrams = when (val batch = batch) {
            is DoughBatch.Pans -> batch.gramsPerPan
            is DoughBatch.Dishes -> batch.gramsPerDish
            is DoughBatch.Balls, is DoughBatch.Loaves, is DoughBatch.Servings -> emptyList()
        }.map { it.rounded() },
        doughPerLoafGrams = (batch as? DoughBatch.Loaves)?.run { List(count) { gramsPerLoaf.rounded() } }.orEmpty(),
    )
}
