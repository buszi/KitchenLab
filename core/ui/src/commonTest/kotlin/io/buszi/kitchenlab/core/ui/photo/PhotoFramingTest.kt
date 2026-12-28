package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import io.buszi.kitchenlab.core.model.photo.PhotoCopy
import io.buszi.kitchenlab.core.model.photo.PhotoCrop
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PhotoFramingTest {

    private val photo = Size(1200f, 1600f)
    private val smallest = Size(0.2f, 0.1f)
    private val crop = PhotoCrop(0.2f, 0.2f, 0.6f, 0.5f)

    private fun assertClose(expected: PhotoCrop, actual: PhotoCrop) {
        val pairs = listOf(expected.left to actual.left, expected.top to actual.top, expected.right to actual.right, expected.bottom to actual.bottom)
        for ((a, b) in pairs) assertEquals(a, b, 0.0001f, "$expected != $actual")
        assertEquals(expected.quarterTurns, actual.quarterTurns)
        assertTrue(actual.isValid)
    }

    @Test
    fun sizesFollowTheTurnAndTheFrame() {
        assertEquals(photo, PhotoCrop().shownSize(photo))
        assertEquals(Size(1600f, 1200f), PhotoCrop(quarterTurns = 1).shownSize(photo))
        assertEquals(Size(800f, 1200f), PhotoCrop(right = 0.5f, quarterTurns = 3).shownSize(photo))
        // Half of it on each side fills the space, so all of it must be twice as large.
        assertEquals(Size(200f, 400f), PhotoCrop(right = 0.5f, bottom = 0.25f).sizeToLoad(Size(100f, 100f)))
        assertEquals(Size(400f, 200f), PhotoCrop(right = 0.5f, bottom = 0.25f, quarterTurns = 1).sizeToLoad(Size(100f, 100f)))
        assertEquals(Rect(120f, 40f, 160f, 70f), crop.frameIn(Rect(100f, 20f, 200f, 120f)))
    }

    @Test
    fun turningKeepsWhatIsInTheFrame() {
        // The top left corner of the photo goes to the top right.
        assertClose(PhotoCrop(0.7f, 0f, 1f, 0.4f, 1), PhotoCrop(0f, 0f, 0.4f, 0.3f).turned())
        assertClose(crop, crop.turned().turned().turned().turned())
        assertTrue((1..4).fold(PhotoCrop()) { whole, _ -> whole.turned() }.isWhole)
    }

    @Test
    fun aShapeIsAsLargeAsItCanBeWhereTheFrameWas() {
        assertClose(PhotoCrop(0f, 0.1f, 1f, 0.6f), crop.shapedTo(2f))
        assertClose(PhotoCrop(0.15f, 0f, 0.65f, 1f), crop.shapedTo(0.5f))
        assertClose(PhotoCrop(0f, 0f, 1f, 0.5f), PhotoCrop(0f, 0f, 0.2f, 0.2f).shapedTo(2f))
        assertEquals(PhotoCrop(), crop.shapedTo(1f))
    }

    @Test
    fun aFrameMovesButNeverLeavesThePhoto() {
        assertClose(PhotoCrop(0.3f, 0.1f, 0.7f, 0.4f), crop.dragged(CropHandle.MIDDLE, Offset(0.1f, -0.1f), smallest, null))
        assertClose(PhotoCrop(0.6f, 0f, 1f, 0.3f), crop.dragged(CropHandle.MIDDLE, Offset(5f, -5f), smallest, 1f))
    }

    @Test
    fun edgesAndCornersStopAtThePhotoAndTheSmallestFrame() {
        assertClose(PhotoCrop(0.1f, 0.2f, 0.6f, 0.5f), crop.dragged(CropHandle.LEFT, Offset(-0.1f, 0.3f), smallest, null))
        assertClose(PhotoCrop(0.4f, 0.2f, 0.6f, 0.5f), crop.dragged(CropHandle.LEFT, Offset(3f, 0f), smallest, null))
        assertClose(PhotoCrop(0.2f, 0.2f, 1f, 1f), crop.dragged(CropHandle.BOTTOM_RIGHT, Offset(3f, 3f), smallest, null))
        assertClose(PhotoCrop(0.2f, 0.4f, 0.4f, 0.5f), crop.dragged(CropHandle.TOP_RIGHT, Offset(-3f, 3f), smallest, null))
        // A photo too narrow for the smallest frame.
        assertClose(PhotoCrop(0f, 0.5f, 1f, 1f), PhotoCrop().dragged(CropHandle.TOP_LEFT, Offset(0.5f, 0.5f), Size(1f, 0.1f), null))
    }

    @Test
    fun aShapeIsKeptWhileACornerIsPulled() {
        val square = PhotoCrop(0.2f, 0.2f, 0.6f, 0.6f)
        assertClose(PhotoCrop(0.2f, 0.2f, 0.8f, 0.8f), square.dragged(CropHandle.BOTTOM_RIGHT, Offset(0.1f, 0.2f), smallest, 1f))
        assertClose(PhotoCrop(0f, 0f, 0.6f, 0.6f), square.dragged(CropHandle.TOP_LEFT, Offset(-3f, 0f), smallest, 1f))
        assertClose(PhotoCrop(0.4f, 0.2f, 0.6f, 0.4f), square.dragged(CropHandle.BOTTOM_LEFT, Offset(3f, -3f), smallest, 1f))
        assertEquals(square, square.dragged(CropHandle.LEFT, Offset(0.1f, 0f), smallest, 1f))
    }

    @Test
    fun aFingerHoldsWhatIsClosest() {
        val frame = Rect(100f, 100f, 500f, 300f)
        fun handle(x: Float, y: Float, hasEdges: Boolean = true) = cropHandleAt(Offset(x, y), frame, hasEdges, reach = 40f)

        assertEquals(CropHandle.TOP_LEFT, handle(80f, 130f))
        assertEquals(CropHandle.BOTTOM_RIGHT, handle(500f, 300f, hasEdges = false))
        assertEquals(CropHandle.RIGHT, handle(520f, 200f))
        assertEquals(CropHandle.MIDDLE, handle(300f, 200f))
        assertEquals(CropHandle.MIDDLE, handle(480f, 200f, hasEdges = false))
        assertNull(handle(520f, 200f, hasEdges = false))
        assertNull(handle(300f, 350f))
    }

    @Test
    fun aDraftSurvivesBeingSaved() {
        val photos = listOf(PhotoCopy("a", null), PhotoCopy("b", crop.turned()))
        val saved = with(PhotoCopiesSaver) { SaverScope { true }.save(photos) }
        assertEquals(photos, PhotoCopiesSaver.restore(checkNotNull(saved)))
    }
}
