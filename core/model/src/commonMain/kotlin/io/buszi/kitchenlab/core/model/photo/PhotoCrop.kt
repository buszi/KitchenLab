package io.buszi.kitchenlab.core.model.photo

import kotlinx.serialization.Serializable

/**
 * The part of a photo that is shown. The file always keeps all of it.
 *
 * The edges are fractions of the photo after it was turned. Saved with photos and on the server: never rename a property, and
 * give new ones a default.
 *
 * @property quarterTurns clockwise, from 0 to 3.
 */
@Serializable
data class PhotoCrop(
    val left: Float = 0f,
    val top: Float = 0f,
    val right: Float = 1f,
    val bottom: Float = 1f,
    val quarterTurns: Int = 0,
) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top

    /** Whether the photo is shown just as it is. */
    val isWhole: Boolean get() = this == PhotoCrop()

    /** Whether there is anything left to show, which damaged data may not have. */
    val isValid: Boolean get() = left >= 0 && top >= 0 && right <= 1 && bottom <= 1 && width > 0 && height > 0 && quarterTurns in 0..3
}
