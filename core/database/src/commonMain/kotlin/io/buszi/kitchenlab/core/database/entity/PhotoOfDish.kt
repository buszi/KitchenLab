package io.buszi.kitchenlab.core.database.entity

import androidx.room3.Embedded

/**
 * A photo with what is needed to choose between photos.
 *
 * @property itemId of the bake or planned recipe, or of the plan or recipe if the photo is of that itself.
 * @property sourceId of the plan or recipe it was made from, or null if a bake doesn't know it. That of the plan or recipe itself is its own.
 * @property finishedAtEpochMillis null while the item isn't finished, and for a plan or recipe.
 * @property isOfSource whether it is a photo of the plan or recipe itself.
 */
data class PhotoOfDish(
    @Embedded val photo: PhotoEntity,
    val itemId: String,
    val sourceId: String?,
    val plannedForEpochMillis: Long,
    val finishedAtEpochMillis: Long?,
    val rating: Int?,
    val isOfSource: Boolean,
)
