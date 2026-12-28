package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.toSize

/** Which photo is open full screen, and where the photos lie that [PhotoViewer] can open, so that each grows from its place. */
@Stable
class PhotoViewerState internal constructor(openId: String?) {
    /** The photo the viewer was opened with, or null while it is closed. */
    internal var openId by mutableStateOf(openId)

    /** The photo that left its place for the viewer. */
    internal var awayId by mutableStateOf<String?>(null)

    internal val places = mutableMapOf<String, PhotoPlace>()

    /** Without an animation, when another screen opens. */
    internal fun close() {
        openId = null
    }
}

@Composable
fun rememberPhotoViewerState(): PhotoViewerState =
    rememberSaveable(saver = Saver({ it.openId.orEmpty() }, { PhotoViewerState(it.ifEmpty { null }) })) { PhotoViewerState(null) }

/**
 * Clips a photo to [shape] and opens it full screen with a tap.
 *
 * @param onOpen what the tap does.
 */
@Composable
fun Modifier.opensPhoto(state: PhotoViewerState, photoId: String, shape: CornerBasedShape, onOpen: (photoId: String) -> Unit = { state.openId = it }): Modifier {
    val density = LocalDensity.current
    DisposableEffect(state, photoId) { onDispose { state.places -= photoId } }
    return onGloballyPositioned { place ->
        val size = place.size.toSize()
        state.places[photoId] = PhotoPlace(Rect(place.positionOnScreen(), size), shape.topStart.toPx(size, density), shape.bottomStart.toPx(size, density))
    }
        .graphicsLayer { alpha = if (state.awayId == photoId) 0f else 1f }
        .clip(shape)
        .clickable { onOpen(photoId) }
}
