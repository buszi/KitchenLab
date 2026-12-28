package io.buszi.kitchenlab.core.ui.photo

import io.buszi.kitchenlab.core.model.photo.CroppedPhoto
import io.buszi.kitchenlab.core.model.photo.PhotoDish

/**
 * A photo that [PhotoViewer] can show.
 *
 * @property dish shown below the photo, or null if that is known anyway. Photos of the same dish follow each other.
 */
data class ViewedPhoto(val id: String, val photo: CroppedPhoto, val dish: PhotoDish? = null)
