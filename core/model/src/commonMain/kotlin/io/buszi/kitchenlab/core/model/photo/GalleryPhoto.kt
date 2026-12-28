package io.buszi.kitchenlab.core.model.photo

/**
 * One of the photos of everything made from a recipe or plan.
 *
 * @property path of the file.
 * @property isPicture whether it stands for the recipe or plan, picked by the user or not. One photo of a gallery does.
 * @property crop null to show all of it.
 */
data class GalleryPhoto(val id: String, val path: String, val isPicture: Boolean, val dish: PhotoDish, val crop: PhotoCrop? = null) {
    val cropped: CroppedPhoto get() = CroppedPhoto(path, crop)
}
