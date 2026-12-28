package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import kotlin.test.Test
import kotlin.test.assertEquals

class PhotoGrowthTest {

    private val space = Size(1000f, 2000f)
    private val whole = Rect(0f, 625f, 1000f, 1375f)

    @Test
    fun aWholePhotoLiesInTheMiddle() {
        assertEquals(whole, wholePhotoIn(space, Size(400f, 300f)))
        assertEquals(Rect(250f, 0f, 750f, 2000f), wholePhotoIn(space, Size(100f, 400f)))
        assertEquals(Rect(Offset.Zero, space), wholePhotoIn(space, null))
    }

    @Test
    fun aPhotoGrowsFromItsPlaceIntoAWholeOne() {
        val place = Rect(100f, 100f, 300f, 300f)

        assertEquals(place, grownPhoto(place, whole, 0f))
        assertEquals(whole, grownPhoto(place, whole, 1f))
        assertEquals(1f, coveringScale(whole, whole))
        // Cropped to a square of 200, it is as high as that.
        assertEquals(200f / 750, coveringScale(whole, place))
    }

    @Test
    fun aPulledPhotoGetsSmallerOnlyOnTheWayDown() {
        assertEquals(whole, whole.pulledBy(Offset.Zero, space))
        assertEquals(800f, whole.pulledBy(Offset(0f, 1000f), space).width)
        assertEquals(whole.translate(0f, -100f), whole.pulledBy(Offset(0f, -100f), space))
        assertEquals(0.5f, pullFraction(Offset(300f, 1000f), space))
    }
}
