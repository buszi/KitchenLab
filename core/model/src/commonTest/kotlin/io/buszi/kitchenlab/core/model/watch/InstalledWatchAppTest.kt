package io.buszi.kitchenlab.core.model.watch

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class InstalledWatchAppTest {

    private fun newer(installed: String, latest: String) = InstalledWatchApp.of(installed, latest).newerVersionName

    @Test
    fun onlyANewerVersionIsOffered() {
        assertEquals("1.0.1", newer("1.0.0", "1.0.1"))
        assertEquals("1.10.0", newer("1.9.3", "1.10.0"))
        assertNull(newer("1.0.0", "1.0.0"))
        assertNull(newer("2.0.0", "1.9.9"))
    }

    @Test
    fun theTestAppIsComparedByItsNumbers() {
        assertNull(newer("1.0.0-trial", "1.0.0"))
        assertEquals("1.1.0", newer("1.0.0-trial", "1.1.0"))
    }

    @Test
    fun anUnreadableVersionIsOld() = assertEquals("1.0.0", newer("", "1.0.0"))
}
