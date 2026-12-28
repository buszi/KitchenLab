package io.buszi.kitchenlab.core.ui.photo

import io.buszi.kitchenlab.core.model.photo.CroppedPhoto
import io.buszi.kitchenlab.core.model.photo.PhotoDish
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class PhotoGridTest {

    @Test
    fun aRowForEachDishComesBeforeItsPhotos() {
        val photos = listOf("a", "a", "b", "c").mapIndexed { index, dish -> ViewedPhoto("$index", CroppedPhoto(""), PhotoDish(dish, Instant.fromEpochSeconds(0), null)) }

        assertEquals(listOf(1, 2, 4, 6), photos.indices.map { gridIndexOf(photos, it) })
    }

    @Test
    fun photosWithoutADishHaveNoRows() {
        assertEquals(1, gridIndexOf(List(2) { ViewedPhoto("$it", CroppedPhoto("")) }, 1))
    }
}
