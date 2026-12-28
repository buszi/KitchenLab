package io.buszi.kitchenlab.core.model.photo

/**
 * One of the photos chosen for something in a sheet, before they are saved.
 *
 * @property id of the copy in `PhotoFiles`.
 * @property crop null to show all of it.
 */
data class PhotoCopy(val id: String, val crop: PhotoCrop? = null)
