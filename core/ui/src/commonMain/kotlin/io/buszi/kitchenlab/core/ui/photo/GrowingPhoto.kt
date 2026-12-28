package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.util.lerp

/**
 * Draws a whole photo on its way from its place on the screen, or where a finger pulled it. The layout stays as it is.
 *
 * @param photoSize null if it isn't known.
 * @param progress 0 in its place, 1 full screen.
 */
@Composable
internal fun Modifier.growing(state: PhotoViewerState, photoId: () -> String, photoSize: () -> Size?, progress: () -> Float, pull: () -> Offset): Modifier {
    var origin by remember { mutableStateOf(Offset.Zero) }
    return onGloballyPositioned { origin = it.positionOnScreen() }
        // Without a place to go back to, it fades.
        .graphicsLayer { alpha = if (photoId() in state.places) 1f else progress().coerceIn(0f, 1f) }
        .drawWithContent {
            if (progress() == 1f && pull() == Offset.Zero) {
                drawContent()
                return@drawWithContent
            }
            val place = state.places[photoId()]
            val whole = wholePhotoIn(size, photoSize())
            val shown = grownPhoto(place?.bounds?.translate(-origin), whole.pulledBy(pull(), size), progress())
            val top = CornerRadius(lerp(place?.topRadius ?: 0f, 0f, progress()).coerceAtLeast(0f))
            val bottom = CornerRadius(lerp(place?.bottomRadius ?: 0f, 0f, progress()).coerceAtLeast(0f))
            val scale = coveringScale(whole, shown)
            clipPath(Path().apply { addRoundRect(RoundRect(shown, top, top, bottom, bottom)) }) {
                withTransform({
                    translate(shown.center.x - whole.center.x, shown.center.y - whole.center.y)
                    scale(scale, scale, whole.center)
                }) {
                    this@drawWithContent.drawContent()
                }
            }
        }
}
