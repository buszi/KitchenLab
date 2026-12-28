package io.buszi.kitchenlab.core.model.photo

/**
 * A photo as it is shown.
 *
 * @property path of the file.
 * @property crop null to show all of it.
 */
data class CroppedPhoto(val path: String, val crop: PhotoCrop? = null)
