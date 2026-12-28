package io.buszi.kitchenlab.core.model.photo

/**
 * A photo of a bake or recipe that was made.
 *
 * @property path of the file.
 * @property crop null to show all of it.
 * @property isMain whether it stands for the item in the archive, picked by the user or not. One photo of each item does.
 * @property isPicture whether it stands for the recipe or plan the item was made from, picked by the user or not.
 */
data class DishPhoto(val id: String, val path: String, val isMain: Boolean, val isPicture: Boolean, val crop: PhotoCrop? = null) {
    val cropped: CroppedPhoto get() = CroppedPhoto(path, crop)
}
