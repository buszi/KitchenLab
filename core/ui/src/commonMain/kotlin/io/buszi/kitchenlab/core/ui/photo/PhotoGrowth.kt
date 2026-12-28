package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.geometry.lerp

/** Where a photo of the size [photo] lies when all of it is shown in the middle of [space]. An unknown size fills it. */
internal fun wholePhotoIn(space: Size, photo: Size?): Rect {
    if (photo == null || photo.isEmpty()) return Rect(Offset.Zero, space)
    val scale = minOf(space.width / photo.width, space.height / photo.height)
    return around(space.center, photo * scale)
}

/** A whole photo pulled by a finger: it gets a little smaller on the way down. */
internal fun Rect.pulledBy(drag: Offset, space: Size): Rect = around(center + drag, size * (1 - pullFraction(drag, space) * 0.4f))

/** 0 if the photo is in its place, 1 if it was pulled down over the whole screen. */
internal fun pullFraction(drag: Offset, space: Size): Float = if (space.height > 0) (drag.y / space.height).coerceIn(0f, 1f) else 0f

/**
 * The part of the screen that shows the photo on its way from its [place] to [open]. The photo always covers it, which is
 * how a cropped photo turns into a whole one.
 *
 * @param place where the photo is on the screen below, or null if it isn't there. Then it grows only a little.
 */
internal fun grownPhoto(place: Rect?, open: Rect, progress: Float): Rect =
    lerp(place ?: around(open.center, open.size * 0.85f), open, progress)

/** How much a photo that lies in [whole] must be scaled to cover [shown]. */
internal fun coveringScale(whole: Rect, shown: Rect): Float = maxOf(shown.width / whole.width, shown.height / whole.height)

private fun around(center: Offset, size: Size) = Rect(center - Offset(size.width / 2, size.height / 2), size)
