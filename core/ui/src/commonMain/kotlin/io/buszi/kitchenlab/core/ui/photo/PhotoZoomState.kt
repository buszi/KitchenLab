package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.toSize
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** The zoom of one photo, changed by fingers and animations. */
@Stable
internal class PhotoZoomState(private val scope: CoroutineScope, private val spec: AnimationSpec<Float>) {
    var zoom by mutableStateOf(PhotoZoom())
        private set

    private var animation: Job? = null

    fun change(newZoom: PhotoZoom) {
        animation?.cancel()
        zoom = newZoom
    }

    fun animateTo(newZoom: PhotoZoom) {
        animation?.cancel()
        val start = zoom
        animation = scope.launch { animate(0f, 1f, animationSpec = spec) { fraction, _ -> zoom = lerp(start, newZoom, fraction) } }
    }

    fun stop() {
        animation?.cancel()
    }
}

private enum class PhotoGesture { UNDECIDED, ZOOM, PULL, NOT_OURS }

/**
 * Two fingers zoom, one moves a zoomed photo, and a double tap does either. A photo that isn't zoomed can be pulled down.
 * What is left, such as swiping sideways at the edge of the photo, goes to the pager around it.
 *
 * @param wholeSize the size of the photo when all of it is shown in a space of the given size.
 * @param onPullEnd takes the speed of the finger.
 */
internal fun Modifier.photoGestures(
    state: PhotoZoomState,
    wholeSize: (space: Size) -> Size,
    onPull: (Offset) -> Unit,
    onPullEnd: (Velocity) -> Unit,
): Modifier = this
    .pointerInput(state) {
        detectTapGestures(onDoubleTap = { state.animateTo(state.zoom.toggled(size.toSize(), wholeSize(size.toSize()), it)) })
    }
    .pointerInput(state) {
        awaitEachGesture {
            val speed = VelocityTracker()
            var gesture = PhotoGesture.UNDECIDED
            var moved = Offset.Zero
            awaitFirstDown(requireUnconsumed = false)
            state.stop()
            do {
                val event = awaitPointerEvent()
                val space = size.toSize()
                val pan = event.calculatePan()
                val fingers = event.changes.count { it.pressed }
                moved += pan
                if (gesture == PhotoGesture.UNDECIDED) {
                    gesture = when {
                        fingers > 1 -> PhotoGesture.ZOOM
                        moved.getDistance() < viewConfiguration.touchSlop -> PhotoGesture.UNDECIDED
                        state.zoom.isZoomed && (moved.isVertical || state.zoom.canMoveSideways(space, wholeSize(space), moved.x)) -> PhotoGesture.ZOOM
                        !state.zoom.isZoomed && moved.isVertical && moved.y > 0 -> PhotoGesture.PULL
                        else -> PhotoGesture.NOT_OURS
                    }
                }
                if (gesture == PhotoGesture.ZOOM && fingers > 0) {
                    val middle = event.calculateCentroid()
                    state.change(state.zoom.changed(space, wholeSize(space), middle, pan, event.calculateZoom()))
                }
                if (gesture == PhotoGesture.PULL) {
                    // Only the first finger pulls, or the photo would jump when another one is added.
                    event.changes.first().let { speed.addPosition(it.uptimeMillis, it.position) }
                    onPull(event.changes.first().positionChange())
                }
                if (gesture == PhotoGesture.ZOOM || gesture == PhotoGesture.PULL) event.changes.forEach { it.consume() }
            } while (event.changes.any { it.pressed })
            if (gesture == PhotoGesture.PULL) onPullEnd(speed.calculateVelocity())
        }
    }

internal fun Modifier.zoomed(state: PhotoZoomState): Modifier = graphicsLayer {
    scaleX = state.zoom.scale
    scaleY = state.zoom.scale
    translationX = state.zoom.offset.x
    translationY = state.zoom.offset.y
}
