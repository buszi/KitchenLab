package io.buszi.kitchenlab.wear.time

import kotlin.math.ceil
import kotlin.time.Duration
import kotlin.time.DurationUnit

/** `9:05` or `1:09:05`. Seconds are rounded up, so that a timer of 20 minutes starts with 20:00 and ends with 0:01. */
fun Duration.asClock(): String {
    val seconds = ceil(toDouble(DurationUnit.SECONDS)).toLong().coerceAtLeast(0)
    val minutesAndSeconds = "%02d".format(seconds % 60)
    val minutes = seconds / 60
    return if (minutes < 60) "$minutes:$minutesAndSeconds" else "${minutes / 60}:${"%02d".format(minutes % 60)}:$minutesAndSeconds"
}

/** For the dimmed screen, which is drawn only once a minute. */
fun Duration.inFullMinutes(): Long = ceil(toDouble(DurationUnit.MINUTES)).toLong().coerceAtLeast(0)
