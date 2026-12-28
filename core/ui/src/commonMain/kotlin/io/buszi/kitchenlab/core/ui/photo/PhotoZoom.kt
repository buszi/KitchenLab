package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.util.lerp
import kotlin.math.abs

/**
 * How far a whole photo is zoomed in.
 *
 * @property scale 1 shows all of it.
 * @property offset of its middle from the middle of the space it is shown in.
 */
internal data class PhotoZoom(val scale: Float = 1f, val offset: Offset = Offset.Zero) {

    val isZoomed: Boolean get() = scale > 1f

    /**
     * Moves by [pan] and zooms by [factor], so that what is at [position] stays there. The photo never leaves more of the
     * space empty than it has to.
     *
     * @param photo its size when all of it is shown.
     */
    fun changed(space: Size, photo: Size, position: Offset, pan: Offset = Offset.Zero, factor: Float = 1f): PhotoZoom {
        val newScale = (scale * factor).coerceIn(1f, MAX_SCALE)
        val fromCenter = position - space.center
        val newOffset = (offset - fromCenter) * (newScale / scale) + fromCenter + pan
        val limit = limit(space, photo, newScale)
        // Adding 0 turns -0 into 0, which isn't equal to it.
        return PhotoZoom(newScale, Offset(newOffset.x.coerceIn(-limit.x, limit.x) + 0f, newOffset.y.coerceIn(-limit.y, limit.y) + 0f))
    }

    /** Whether more of the photo is hidden on the side that moving it by [x] would show. */
    fun canMoveSideways(space: Size, photo: Size, x: Float): Boolean {
        val limit = limit(space, photo, scale).x
        return if (x > 0) offset.x < limit - 1 else offset.x > 1 - limit
    }

    /** Close to [position], or all of the photo if it is zoomed in already. */
    fun toggled(space: Size, photo: Size, position: Offset): PhotoZoom =
        if (isZoomed) PhotoZoom() else changed(space, photo, position, factor = DOUBLE_TAP_SCALE)

    private fun limit(space: Size, photo: Size, scale: Float) =
        Offset(((photo.width * scale - space.width) / 2).coerceAtLeast(0f), ((photo.height * scale - space.height) / 2).coerceAtLeast(0f))

    companion object {
        const val MAX_SCALE = 5f
        const val DOUBLE_TAP_SCALE = 2.5f
    }
}

internal fun lerp(start: PhotoZoom, stop: PhotoZoom, fraction: Float) =
    PhotoZoom(lerp(start.scale, stop.scale, fraction).coerceAtLeast(1f), lerp(start.offset, stop.offset, fraction))

/** Whether a finger that moved by this is going up or down rather than sideways. */
internal val Offset.isVertical: Boolean get() = abs(y) > abs(x)
