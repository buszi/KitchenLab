package io.buszi.kitchenlab.core.bread

import io.buszi.kitchenlab.core.math.dough.DoughBatch
import io.buszi.kitchenlab.core.math.dough.DoughBreakdown
import io.buszi.kitchenlab.core.math.dough.DoughConfigJson
import io.buszi.kitchenlab.core.math.dough.DoughIngredientKeys
import io.buszi.kitchenlab.core.math.dough.YeastDoughConfig
import io.buszi.kitchenlab.core.math.dough.toIngredients
import io.buszi.kitchenlab.core.math.timeline.PrepTimeline
import io.buszi.kitchenlab.core.math.yeast.FermentationProfile
import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import kotlin.time.Instant
import kotlinx.datetime.LocalTime
import kotlinx.serialization.Serializable

/** Everything the user can set in the bread calculator, as saved with a plan. */
@Serializable
data class BreadConfig(val input: BreadInput = BreadInput()) : YeastDoughConfig<BreadConfig> {
    override val plannerId: String get() = PLANNER_ID
    override val batch: DoughBatch get() = DoughBatch.Loaves(input.loaves, calculate().total.totalGrams / input.loaves)
    override val hydrationPercent: Double get() = input.hydrationPercent
    override val usesBiga: Boolean get() = false
    override val fermentation: FermentationProfile get() = input.fermentation
    override val yeastPercentOverride: Double? get() = input.yeastPercentOverride

    override val minFirstRiseHours: Double get() = BreadInput.MIN_FIRST_RISE_HOURS
    override val minColdHours: Double get() = BreadInput.MIN_FRIDGE_HOURS

    /** Kneaded in the morning and baked in the afternoon. */
    override val usualBakeTime: LocalTime get() = LocalTime(17, 30)

    /** Wheat flour, like the rest of the dough, is always at home. */
    override val shopping: List<IngredientItem>
        get() = calculate().total.toIngredients()
            .filter { it.nameKey in BOUGHT_KEYS }
            .map { it.copy(id = "", bakersPercentage = null) }

    override fun calculate(): DoughBreakdown = BreadCalculator.calculate(input)

    override fun timeline(bakeAt: Instant): PrepTimeline = BreadTimeline.generate(input, bakeAt)

    /** Keeps enough time for the folds and for heating the oven. */
    override fun withFermentation(fermentation: FermentationProfile): BreadConfig {
        val firstRise = fermentation.firstRiseHours
            .coerceIn(BreadInput.MIN_FIRST_RISE_HOURS, FermentationProfile.TOTAL_HOURS.endInclusive - BreadInput.MIN_FRIDGE_HOURS)
        val total = fermentation.totalHours.coerceAtLeast(firstRise + BreadInput.MIN_FRIDGE_HOURS)
        return copy(input = input.copy(fermentation = fermentation.copy(totalHours = total, firstRiseHours = firstRise, finalRiseHours = 0.0)))
    }

    override fun withYeastPercent(percent: Double?): BreadConfig = copy(input = input.copy(yeastPercentOverride = percent))

    override fun toJson(): String = DoughConfigJson.encode(serializer(), this)

    companion object {
        /** Saved with plans, so never change it. */
        const val PLANNER_ID = "bread"

        private val BOUGHT_KEYS =
            setOf(DoughIngredientKeys.SPELT, DoughIngredientKeys.SUNFLOWER_SEEDS, DoughIngredientKeys.PUMPKIN_SEEDS)

        /** Null if [text] is damaged or holds values that are no longer allowed. */
        fun fromJson(text: String): BreadConfig? = DoughConfigJson.decode(serializer(), text)
    }
}
