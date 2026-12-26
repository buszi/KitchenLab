package io.buszi.kitchenlab.core.pasta

import io.buszi.kitchenlab.core.math.dough.DoughBatch
import io.buszi.kitchenlab.core.math.dough.DoughBreakdown
import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.math.dough.DoughConfigJson
import io.buszi.kitchenlab.core.math.dough.DoughIngredientKeys
import io.buszi.kitchenlab.core.math.dough.toIngredients
import io.buszi.kitchenlab.core.math.timeline.PrepTimeline
import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.ingredient.IngredientRole
import kotlin.time.Instant
import kotlinx.serialization.Serializable

/** Everything the user can set in the pasta calculator, as saved with a plan. */
@Serializable
data class PastaConfig(val input: PastaInput = PastaInput()) : DoughConfig {
    private val dough: PastaDough get() = PastaCalculator.calculate(input)

    override val plannerId: String get() = PLANNER_ID
    override val batch: DoughBatch
        get() = when (input.measure) {
            PastaMeasure.DRY_WEIGHT -> DoughBatch.Servings(input.servings, dough.dryGrams)
            PastaMeasure.LASAGNA -> DoughBatch.Dishes(gramsPerDish, input.lasagna.layers, dough.dryGrams)
        }

    /** The dough that really comes out, divided by the area of the dishes. The same for any [PastaInput.measure]. */
    val gramsPerDish: List<Double>
        get() {
            val total = PastaCalculator.calculate(input.copy(measure = PastaMeasure.LASAGNA)).totalGrams
            val allDishes = input.lasagna.dishes.sumOf { it.areaCm2 }
            return input.lasagna.dishes.map { total * it.areaCm2 / allDishes }
        }

    /** The one with water always has the same, and that of eggs can't be compared. */
    override val hydrationPercent: Double? get() = null

    /** Yolks come from whole eggs too. */
    override val shopping: List<IngredientItem>
        get() {
            val total = calculate().total
            val flour = total.toIngredients().filter { it.nameKey == DoughIngredientKeys.FLOUR || it.nameKey == DoughIngredientKeys.SEMOLINA }
            val eggs = total.eggs?.run {
                IngredientItem(id = "", nameKey = size.wholeKey, amountGrams = (whole + yolks) * size.wholeGrams, role = IngredientRole.EGG)
            }
            return flour.map { it.copy(id = "", bakersPercentage = null) } + listOfNotNull(eggs)
        }

    override fun calculate(): DoughBreakdown = dough.toBreakdown()

    override fun timeline(bakeAt: Instant): PrepTimeline = PastaTimeline.generate(cookAt = bakeAt)

    override fun toJson(): String = DoughConfigJson.encode(serializer(), this)

    companion object {
        /** Saved with plans, so never change it. */
        const val PLANNER_ID = "pasta"

        /** Null if [text] is damaged or holds values that are no longer allowed. */
        fun fromJson(text: String): PastaConfig? = DoughConfigJson.decode(serializer(), text)
    }
}
