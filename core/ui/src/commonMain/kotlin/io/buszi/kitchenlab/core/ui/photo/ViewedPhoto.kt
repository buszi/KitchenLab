package io.buszi.kitchenlab.core.ui.photo

import io.buszi.kitchenlab.core.model.photo.CroppedPhoto
import io.buszi.kitchenlab.core.model.photo.PhotoDish

/**
 * A photo that [PhotoViewer] can show.
 *
 * @property dish shown below the photo, or null if it shows none or that is known anyway. Photos of the same dish follow
 * each other.
 * @property caption shown in place of [dish] in a gallery, where every photo has one of the two.
 */
data class ViewedPhoto(val id: String, val photo: CroppedPhoto, val dish: PhotoDish? = null, val caption: String? = null) {
    /** The same for photos that belong together in a gallery, and null outside of one. */
    internal val group: String? get() = dish?.id ?: caption
}
