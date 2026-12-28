package io.buszi.kitchenlab.core.model.photo

/** What the user can do with one photo of something in the archive. */
sealed interface PhotoChange {
    val photoId: String

    /** Makes it the main photo of what was made. */
    data class MakeMain(override val photoId: String) : PhotoChange

    /** Makes it the picture of the recipe or plan. */
    data class MakePicture(override val photoId: String) : PhotoChange

    /** @property crop null to show all of it again. */
    data class Crop(override val photoId: String, val crop: PhotoCrop?) : PhotoChange

    data class Delete(override val photoId: String) : PhotoChange
}
