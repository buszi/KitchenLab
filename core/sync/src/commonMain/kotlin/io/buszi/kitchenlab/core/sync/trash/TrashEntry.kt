package io.buszi.kitchenlab.core.sync.trash

import io.buszi.kitchenlab.core.database.trash.DeletedItem
import io.buszi.kitchenlab.core.database.trash.ItemDescription
import io.buszi.kitchenlab.core.database.trash.ItemType
import io.buszi.kitchenlab.core.model.photo.CroppedPhoto

/**
 * One item of the trash, wherever it is kept.
 *
 * @property description its title is that of the bake or planned recipe for a photo, or null if that isn't known.
 * @property photos those of its photos that are on the phone. For a photo, its own.
 */
data class TrashEntry(val item: DeletedItem, val description: ItemDescription, val isOnPhone: Boolean, val photos: List<CroppedPhoto> = emptyList()) {
    val type: ItemType get() = description.type
}
