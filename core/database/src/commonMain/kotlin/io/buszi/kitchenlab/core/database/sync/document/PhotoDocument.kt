package io.buszi.kitchenlab.core.database.sync.document

import io.buszi.kitchenlab.core.model.photo.PhotoCrop
import kotlinx.serialization.Serializable

/**
 * What a photo belongs to. Its file goes separately. Saved on the server: never rename a field, and give new ones a default.
 *
 * @property bakeId of a bake or a saved plan.
 * @property recipeId since format 2, which only photos with it have.
 */
@Serializable
data class PhotoDocument(
    val bakeId: String? = null,
    val plannedRecipeId: String? = null,
    val sortOrder: Int,
    val isMain: Boolean = false,
    val isPicture: Boolean = false,
    val crop: PhotoCrop? = null,
    val recipeId: String? = null,
)
