package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import io.buszi.kitchenlab.core.model.photo.PhotoCrop
import kotlin.math.abs

/** The size of a photo after it was turned, before anything is cut off. */
internal fun PhotoCrop.turnedSize(photo: Size): Size = if (quarterTurns % 2 == 0) photo else Size(photo.height, photo.width)

/** The size of what is shown of a photo. */
internal fun PhotoCrop.shownSize(photo: Size): Size = turnedSize(photo).let { Size(it.width * width, it.height * height) }

/** How large the whole photo must be loaded so that what is shown of it fills [space] sharply. */
internal fun PhotoCrop.sizeToLoad(space: Size): Size = turnedSize(Size(space.width / width, space.height / height))

/** Where the frame lies if the whole turned photo lies in [photo]. */
internal fun PhotoCrop.frameIn(photo: Rect): Rect =
    Rect(photo.left + left * photo.width, photo.top + top * photo.height, photo.left + right * photo.width, photo.top + bottom * photo.height)

/** Turns the photo clockwise, together with the frame. */
internal fun PhotoCrop.turned(): PhotoCrop = PhotoCrop(left = 1 - bottom, top = left, right = 1 - top, bottom = right, quarterTurns = (quarterTurns + 1) % 4)

/**
 * The largest frame of a shape, as close as possible to where this one is.
 *
 * @param ratio of its width to its height, both as fractions of the photo. The same goes for [dragged].
 */
internal fun PhotoCrop.shapedTo(ratio: Float): PhotoCrop {
    val newWidth = minOf(1f, ratio)
    val newHeight = minOf(1f, 1 / ratio)
    val newLeft = ((left + right - newWidth) / 2).coerceIn(0f, 1 - newWidth)
    val newTop = ((top + bottom - newHeight) / 2).coerceIn(0f, 1 - newHeight)
    return copy(left = newLeft, top = newTop, right = (newLeft + newWidth).coerceAtMost(1f), bottom = (newTop + newHeight).coerceAtMost(1f))
}

/**
 * Moves what a finger holds, but never out of the photo.
 *
 * @param by fractions of the photo.
 * @param smallest frame allowed, also in fractions.
 * @param ratio null for any shape. Otherwise only corners and the middle can be held.
 */
internal fun PhotoCrop.dragged(handle: CropHandle, by: Offset, smallest: Size, ratio: Float?): PhotoCrop = when {
    handle == CropHandle.MIDDLE -> {
        val x = by.x.coerceIn(-left, 1 - right)
        val y = by.y.coerceIn(-top, 1 - bottom)
        copy(left = left + x, top = top + y, right = (right + x).coerceAtMost(1f), bottom = (bottom + y).coerceAtMost(1f))
    }
    ratio == null -> copy(
        left = if (handle.x < 0) (left + by.x).coerceIn(0f, (right - smallest.width).coerceAtLeast(0f)) else left,
        top = if (handle.y < 0) (top + by.y).coerceIn(0f, (bottom - smallest.height).coerceAtLeast(0f)) else top,
        right = if (handle.x > 0) (right + by.x).coerceIn((left + smallest.width).coerceAtMost(1f), 1f) else right,
        bottom = if (handle.y > 0) (bottom + by.y).coerceIn((top + smallest.height).coerceAtMost(1f), 1f) else bottom,
    )
    handle.isCorner -> {
        // The opposite corner stays, and the finger decides with the side it pulls further.
        val room = minOf(if (handle.x < 0) right else 1 - left, (if (handle.y < 0) bottom else 1 - top) * ratio)
        val least = maxOf(smallest.width, smallest.height * ratio).coerceAtMost(room)
        val newWidth = maxOf(width + handle.x * by.x, (height + handle.y * by.y) * ratio).coerceIn(least, room)
        val newHeight = newWidth / ratio
        copy(
            left = if (handle.x < 0) (right - newWidth).coerceAtLeast(0f) else left,
            top = if (handle.y < 0) (bottom - newHeight).coerceAtLeast(0f) else top,
            right = if (handle.x > 0) (left + newWidth).coerceAtMost(1f) else right,
            bottom = if (handle.y > 0) (top + newHeight).coerceAtMost(1f) else bottom,
        )
    }
    else -> this
}

/**
 * What a finger at [position] holds of a frame, or null if it is too far away. Corners go before edges.
 *
 * @param reach how far from an edge it still holds it.
 */
internal fun cropHandleAt(position: Offset, frame: Rect, hasEdges: Boolean, reach: Float): CropHandle? {
    if (!frame.inflate(reach).contains(position)) return null
    fun side(start: Float, end: Float, at: Float): Int {
        val toStart = abs(at - start)
        val toEnd = abs(at - end)
        return if (minOf(toStart, toEnd) > reach) 0 else if (toStart < toEnd) -1 else 1
    }
    val x = side(frame.left, frame.right, position.x)
    val y = side(frame.top, frame.bottom, position.y)
    val handle = CropHandle.entries.first { it.x == x && it.y == y }
    return when {
        hasEdges || handle.isCorner || handle == CropHandle.MIDDLE -> handle
        frame.contains(position) -> CropHandle.MIDDLE
        else -> null
    }
}
