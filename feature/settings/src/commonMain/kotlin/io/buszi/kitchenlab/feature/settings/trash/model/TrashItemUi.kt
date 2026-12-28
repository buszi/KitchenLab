package io.buszi.kitchenlab.feature.settings.trash.model

import io.buszi.kitchenlab.core.database.trash.ItemType
import io.buszi.kitchenlab.core.model.photo.CroppedPhoto
import kotlin.time.Instant

/**
 * @property id also tells apart items of different kinds.
 * @property name null for a photo of a dish that isn't known any longer.
 * @property isCooked whether a bake is of something that is cooked instead.
 * @property photos those that are on the phone.
 */
internal data class TrashItemUi(
    val id: String,
    val type: ItemType,
    val name: String?,
    val deletedAt: Instant,
    val photoCount: Int = 0,
    val photos: List<CroppedPhoto> = emptyList(),
    val isCooked: Boolean = false,
)
