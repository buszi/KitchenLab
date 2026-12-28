package io.buszi.kitchenlab.core.model.photo

import kotlin.time.Instant

/**
 * What a photo shows: something in the archive.
 *
 * @property id of the bake or planned recipe.
 * @property rating null if the user gave none.
 */
data class PhotoDish(val id: String, val cookedAt: Instant, val rating: Int?)
