package io.buszi.kitchenlab.watch

import io.buszi.kitchenlab.core.watch.WatchIcon
import io.buszi.kitchenlab.core.watch.WatchPath
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WatchIconLoaderTest {

    @Test
    fun readsThePathsOfAVectorDrawable() {
        val xml = """<vector android:width="24dp" android:viewportWidth="960" android:viewportHeight="960">
            <path android:fillColor="#000" android:pathData="M1,2z" />
            <path
                android:fillColor="#000"
                android:fillType="evenOdd"
                android:pathData="M3,4z" /></vector>"""
        assertEquals(WatchIcon(960f, listOf(WatchPath("M1,2z"), WatchPath("M3,4z", isEvenOdd = true))), readVectorDrawable(xml))
    }

    @Test
    fun aPictureIsNoIcon() = assertNull(readVectorDrawable("PNG"))
}
