package io.buszi.kitchenlab.feature.dough.overview

import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.plan.SavedPlan

/**
 * @property config of the bake, or null if it can't be read.
 * @property atHome what isn't [toBuy] because the user always has it.
 */
data class BakeShopping(val bake: SavedPlan, val config: DoughConfig?, val toBuy: List<IngredientItem>, val atHome: List<IngredientItem>)
