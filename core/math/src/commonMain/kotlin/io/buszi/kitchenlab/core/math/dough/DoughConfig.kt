package io.buszi.kitchenlab.core.math.dough

import io.buszi.kitchenlab.core.math.timeline.PrepTimeline
import io.buszi.kitchenlab.core.math.topping.shoppingList
import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.plan.PlanDraft
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.model.topping.ToppingSet
import kotlin.time.Instant
import kotlinx.datetime.LocalTime

private val dinnerTime = LocalTime(19, 0)

/**
 * Everything the user can set in a dough calculator, and what follows from it. Each category saves its
 * own implementation with the plan, and [DoughPlanner.readConfig] reads it back. A dough that rises implements
 * [YeastDoughConfig].
 */
interface DoughConfig {
    val plannerId: String
    val batch: DoughBatch

    /** Null if it says little about the dough, such as one with eggs. */
    val hydrationPercent: Double?

    /** When this dough is usually baked, for [suggestedBakeAt]. */
    val usualBakeTime: LocalTime get() = dinnerTime

    fun calculate(): DoughBreakdown

    fun timeline(bakeAt: Instant): PrepTimeline

    /** The classic toppings of this category. New plans start with the first one. Needed if there are [toppingScales]. */
    val classicToppings: List<ToppingSet> get() = emptyList()

    /** How much of a [ToppingSet] each ball or pan needs, in the order of [batch]. Empty for a dough without toppings. */
    val toppingScales: List<Double> get() = emptyList()

    /**
     * What to buy for the dough itself. Empty if everything in it is always at home. Only for a dough without toppings,
     * whose shopping list would have nothing else.
     */
    val shopping: List<IngredientItem> get() = emptyList()

    val hasToppings: Boolean get() = toppingScales.isNotEmpty()

    fun toJson(): String

    /** The first [usualBakeTime] that leaves enough time to prepare. */
    fun suggestedBakeAt(timeCalculator: TimeCalculator): Instant {
        val now = timeCalculator.now()
        val preparation = now - timeline(bakeAt = now).startAt
        return timeCalculator.nextAt(usualBakeTime, notBefore = now + preparation)
    }

    /** One set for each ball or pan: the [chosen] ones, or the first classic where there is none. */
    fun toppingsFrom(chosen: List<ToppingSet>): List<ToppingSet> =
        List(toppingScales.size) { chosen.getOrNull(it) ?: classicToppings.first() }

    fun toDraft(title: String): PlanDraft {
        val toppings = toppingsFrom(emptyList())
        return PlanDraft(
            plannerId = plannerId,
            title = title.trim(),
            configJson = toJson(),
            toppings = toppings,
            ingredients = shoppingList(toppings, toppingScales) + shopping,
        )
    }
}
