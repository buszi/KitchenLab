package io.buszi.kitchenlab.wear.widget

import androidx.compose.remote.creation.compose.state.RemoteInt
import androidx.compose.remote.creation.compose.state.RemoteString
import androidx.compose.remote.creation.compose.state.RemoteTimeVariables
import androidx.compose.remote.creation.compose.state.ri
import androidx.compose.remote.creation.compose.state.rs
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/**
 * `12:05` or `1:12:05`, counted down by the watch itself, so the widget isn't drawn again each second.
 *
 * The clock of a widget has only the parts of the local time, and Wear OS 7 doesn't know the day yet. So it counts what
 * has passed since the widget was drawn, which works for a day: it must be drawn again before that, as it is after each
 * midnight.
 */
fun remoteCountdown(end: Instant, now: Instant): RemoteString {
    val left = (end - now).inWholeSeconds.toInt()
    // Whole days are added so that the remainder is never taken of a negative number, whatever the time zone.
    val passed = (remoteSecondOfDay() + (3 * DAY_SECONDS - utcSecondOfDay(now)).ri) % DAY_SECONDS
    val seconds = passed.isLessThan(left.ri).select(left.ri - passed, 0.ri)
    val minutes = seconds / 60
    val minutesAndSeconds = ":".rs + (seconds % 60).twoDigits()
    return if (end - now <= 1.hours) minutes.toRemoteString() + minutesAndSeconds
    else (minutes / 60).toRemoteString() + ":".rs + (minutes % 60).twoDigits() + minutesAndSeconds
}

private const val DAY_SECONDS = 86_400

/** In UTC, so that it goes on correctly when the clocks change. It may be a day off. */
private fun remoteSecondOfDay(): RemoteInt = with(RemoteTimeVariables) { hourOfDay * 3600 + secondOfHour - utcOffsetSeconds }

private fun utcSecondOfDay(now: Instant): Int = now.epochSeconds.mod(DAY_SECONDS)

private fun RemoteInt.twoDigits(): RemoteString = (this / 10).toRemoteString() + (this % 10).toRemoteString()
