package io.buszi.kitchenlab.feature.recipes.component

import io.buszi.kitchenlab.core.model.ingredient.Pantry
import io.buszi.kitchenlab.core.recipe.model.Recipe
import io.buszi.kitchenlab.core.recipe.model.RecipeIngredient

/** Whether it is never to buy. */
internal operator fun Pantry.contains(ingredient: RecipeIngredient): Boolean = has(ingredient.name, ingredient.name)

/** What may have to be bought, so everything except what the user always has. */
internal fun Recipe.ingredientsToBuy(pantry: Pantry): List<RecipeIngredient> = ingredients.filterNot { it in pantry }
