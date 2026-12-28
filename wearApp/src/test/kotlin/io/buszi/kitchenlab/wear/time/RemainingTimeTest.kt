package io.buszi.kitchenlab.wear.time

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class RemainingTimeTest {
    @Test
    fun roundsSecondsUp() {
        assertEquals("20:00", (20.minutes - 300.milliseconds).asClock())
        assertEquals("0:01", 1.milliseconds.asClock())
        assertEquals("0:00", (-5).seconds.asClock())
    }

    @Test
    fun hoursOnlyWhenNeeded() {
        assertEquals("59:59", (1.hours - 1.seconds).asClock())
        assertEquals("26:05:09", (26.hours + 5.minutes + 9.seconds).asClock())
    }

    @Test
    fun minutesOnTheDimmedScreenAreRoundedUp() = assertEquals(12, (11.minutes + 1.seconds).inFullMinutes())
}
