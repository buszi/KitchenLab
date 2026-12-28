package io.buszi.kitchenlab.watch

import io.buszi.kitchenlab.navigation.OpenRequest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WatchLinksTest {

    private val links = WatchLinks("io.buszi.kitchenlab")

    @Test
    fun readsItsOwnLinks() {
        assertEquals("io.buszi.kitchenlab://item/1", links.toItem("1"))
        assertEquals(OpenRequest.HomeItem("1"), links.read("io.buszi.kitchenlab://item/1"))
        assertEquals(OpenRequest.Cooking("1"), links.read("io.buszi.kitchenlab://cooking/1"))
    }

    @Test
    fun refusesOthers() {
        listOf("", "io.buszi.kitchenlab://item/", "io.buszi.kitchenlab://item", "io.buszi.kitchenlab://delete/1", "io.buszi.kitchenlab://item/1/2", "io.buszi.kitchenlab.trial://item/1")
            .forEach { assertNull(links.read(it), it) }
    }
}
