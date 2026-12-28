package io.buszi.kitchenlab.wear.time

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import io.buszi.kitchenlab.core.watch.WatchItem
import io.buszi.kitchenlab.wear.R
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Instant
import kotlin.time.toJavaInstant

/** How long it is until the timer ends or the next step starts, or null if there is nothing to count down to. */
@Composable
fun WatchItem.remainingText(): String? {
    val now = LocalNow.current
    val end = countsDownTo(now.time) ?: return null
    val remaining = end - now.time
    if (!remaining.isPositive()) return countdown?.endedText
    if (!now.isDimmed) return remaining.asClock()
    val minutes = remaining.inFullMinutes()
    return if (minutes < 60) stringResource(R.string.remaining_minutes, minutes) else stringResource(R.string.remaining_hours, minutes / 60, minutes % 60)
}

/** The step being done now, or what the phone wrote about it. */
@Composable
fun WatchItem.currentText(): String {
    val step = stepAt(LocalNow.current.time) ?: return subtitle
    return withNote(step.title, step.note)
}

fun withNote(title: String, note: String): String = listOf(title, note).filter { it.isNotEmpty() }.joinToString(" · ")

@Composable
fun clockText(time: Instant): String = clockText(time, LocalNow.current.time, ZoneId.systemDefault(), LocalConfiguration.current.locales[0])

/** `19:30`, with the weekday if it isn't today. Always with 24 hours, like the texts from the phone. */
fun clockText(time: Instant, now: Instant, zone: ZoneId, locale: Locale): String {
    val at = time.toJavaInstant().atZone(zone)
    val isToday = at.toLocalDate() == now.toJavaInstant().atZone(zone).toLocalDate()
    return DateTimeFormatter.ofPattern(if (isToday) "HH:mm" else "EEE HH:mm", locale).format(at)
}

/** All digits have the same width, so that the text doesn't move while counting down. */
fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")
