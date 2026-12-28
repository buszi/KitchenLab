package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.painter.Painter
import io.buszi.kitchenlab.core.model.photo.PhotoCrop

/** Draws only what [crop] leaves of [photo], as if that were all of it. */
internal class CroppedPainter(private val photo: Painter, private val crop: PhotoCrop) : Painter() {
    override val intrinsicSize: Size
        get() = photo.intrinsicSize.let { if (it.isSpecified) crop.shownSize(it) else it }

    override fun DrawScope.onDraw() {
        val turned = Size(size.width / crop.width, size.height / crop.height)
        val upright = crop.turnedSize(turned)
        val offset = turned.center - Offset(crop.left * turned.width, crop.top * turned.height) - upright.center
        clipRect {
            withTransform({
                translate(offset.x, offset.y)
                rotate(crop.quarterTurns * 90f, upright.center)
            }) {
                with(photo) { draw(upright) }
            }
        }
    }
}
