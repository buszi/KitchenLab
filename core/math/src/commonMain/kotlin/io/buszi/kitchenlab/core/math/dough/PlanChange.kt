package io.buszi.kitchenlab.core.math.dough

import io.buszi.kitchenlab.core.math.topping.isAddedByHand
import io.buszi.kitchenlab.core.math.topping.withToppings
import io.buszi.kitchenlab.core.model.ingredient.IngredientRole
import io.buszi.kitchenlab.core.model.plan.SavedPlan

/**
 * The plan made with another dough. Its toppings and what the user added to the shopping list stay.
 *
 * @param before the dough so far, or null if it can't be read.
 */
fun SavedPlan.withDough(config: DoughConfig, before: DoughConfig?, title: String): SavedPlan {
    // Toppings for a ball don't fit a pan of another style.
    val toppings = config.toppingsFrom(if (config.plannerId == plannerId) toppings else emptyList())
    val kept = ingredients.filter { it.role == IngredientRole.TOPPING || it.isAddedByHand(before) }
    return copy(
        plannerId = config.plannerId,
        title = title.trim(),
        configJson = config.toJson(),
        toppings = toppings,
        ingredients = config.shopping + kept.withToppings(toppings, config.toppingScales),
    )
}
