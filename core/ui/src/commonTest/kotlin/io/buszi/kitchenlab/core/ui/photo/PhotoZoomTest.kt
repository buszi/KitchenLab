package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PhotoZoomTest {

    private val space = Size(1000f, 2000f)

    /** As wide as the space, so there are 625 of empty space above and below it. */
    private val photo = Size(1000f, 750f)

    @Test
    fun whatIsBetweenTheFingersStaysThere() {
        val zoom = PhotoZoom().changed(space, photo, position = Offset(700f, 1000f), factor = 2f)

        assertEquals(PhotoZoom(2f, Offset(-200f, 0f)), zoom)
    }

    @Test
    fun aPhotoIsNotMovedPastItsEdges() {
        val zoom = PhotoZoom().changed(space, photo, position = Offset(500f, 1000f), factor = 4f)

        assertEquals(Offset(1500f, 500f), zoom.changed(space, photo, Offset.Zero, pan = Offset(9000f, 9000f)).offset)
        assertEquals(Offset(-1500f, -500f), zoom.changed(space, photo, Offset.Zero, pan = Offset(-9000f, -9000f)).offset)
    }

    @Test
    fun aPhotoThatFitsIsNotMovedAtAll() {
        val zoom = PhotoZoom(2f).changed(space, photo, Offset(500f, 1000f), pan = Offset(0f, 300f))

        assertEquals(0f, zoom.offset.y)
        assertEquals(PhotoZoom(), PhotoZoom().changed(space, photo, Offset(500f, 1000f), pan = Offset(300f, 300f)))
    }

    @Test
    fun zoomHasLimits() {
        assertEquals(PhotoZoom.MAX_SCALE, PhotoZoom().changed(space, photo, Offset.Zero, factor = 100f).scale)
        assertEquals(PhotoZoom(), PhotoZoom(2f, Offset(300f, 0f)).changed(space, photo, Offset.Zero, factor = 0.1f))
    }

    @Test
    fun onlyAHiddenSideCanBeMovedIn() {
        val atLeftEdge = PhotoZoom(2f, Offset(500f, 0f))

        assertFalse(atLeftEdge.canMoveSideways(space, photo, x = 10f))
        assertTrue(atLeftEdge.canMoveSideways(space, photo, x = -10f))
        assertFalse(PhotoZoom().canMoveSideways(space, photo, x = -10f))
    }

    @Test
    fun doubleTapZoomsInAndBackOut() {
        val close = PhotoZoom().toggled(space, photo, Offset(500f, 1000f))

        assertEquals(PhotoZoom(PhotoZoom.DOUBLE_TAP_SCALE), close)
        assertEquals(PhotoZoom(), close.toggled(space, photo, Offset(100f, 900f)))
    }
}
