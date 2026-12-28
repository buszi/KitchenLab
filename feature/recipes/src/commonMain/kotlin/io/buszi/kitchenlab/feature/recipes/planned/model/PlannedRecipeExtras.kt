package io.buszi.kitchenlab.feature.recipes.planned.model

import io.buszi.kitchenlab.core.model.ingredient.Pantry
import io.buszi.kitchenlab.core.model.photo.DishPhoto
import io.buszi.kitchenlab.core.model.photo.GalleryPhoto
import io.buszi.kitchenlab.feature.recipes.planning.model.NewPlanDraft

/**
 * What the screen shows besides the planned recipe itself.
 *
 * @property photos its own.
 * @property pictures of all recipes.
 */
internal data class PlannedRecipeExtras(
    val photos: List<DishPhoto>,
    val gallery: List<GalleryPhoto>,
    val draft: NewPlanDraft,
    val pantry: Pantry,
)
