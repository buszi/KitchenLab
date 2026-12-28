package io.buszi.kitchenlab.core.planner.plan.model

import io.buszi.kitchenlab.core.model.ingredient.Pantry
import io.buszi.kitchenlab.core.model.photo.DishPhoto
import io.buszi.kitchenlab.core.model.photo.GalleryPhoto
import io.buszi.kitchenlab.core.model.plan.SavedPlan
import io.buszi.kitchenlab.core.ui.archive.model.LastResultUi

/**
 * What a plan's screen shows besides the plan itself.
 *
 * @property photos of the bake that is open.
 * @property source the plan the bake was copied from, if it still exists.
 * @property gallery the photos of every bake of the plan.
 */
internal data class PlanExtras(
    val draft: BakeDraft,
    val toppingSets: List<ToppingSetUi>,
    val lastResult: LastResultUi?,
    val source: SavedPlan?,
    val photos: List<DishPhoto>,
    val gallery: List<GalleryPhoto>,
    val pantry: Pantry,
)
