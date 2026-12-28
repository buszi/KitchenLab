package io.buszi.kitchenlab.wear.widget

import io.buszi.kitchenlab.core.watch.WatchItem
import io.buszi.kitchenlab.core.watch.WatchStep
import io.buszi.kitchenlab.core.watch.WatchSummary
import io.buszi.kitchenlab.wear.time.withNote
import java.time.ZoneId
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlin.time.toJavaInstant
import kotlin.time.toKotlinInstant

/**
 * What the widget shows about one item until [validUntil].
 *
 * @property text the current step, or what the phone wrote about it.
 * @property endsAt what it counts down to, or null if there is nothing.
 * @property endedText in place of the time, once a timer has ended.
 */
data class WidgetContent(
    val item: WatchItem,
    val text: String,
    val endsAt: Instant?,
    val endedText: String?,
    val nextStep: WatchStep?,
    val validUntil: Instant,
)

/** Of the first section that has something, what ends first. Null if there is nothing to show. */
fun WatchSummary.widgetContentAt(now: Instant, zone: ZoneId): WidgetContent? {
    val item = contentAt(now).firstOrNull()?.items?.let { items -> items.minByOrNull { it.countsDownTo(now) ?: Instant.DISTANT_FUTURE } } ?: return null
    val end = item.countsDownTo(now)
    val running = end?.takeIf { it > now }
    // The weekday is shown for times on another day, and the countdown changes its form in its last hour.
    val midnight = now.toJavaInstant().atZone(zone).toLocalDate().plusDays(1).atStartOfDay(zone).toInstant().toKotlinInstant()
    val lastHour = running?.minus(1.hours)?.takeIf { it > now }
    return WidgetContent(
        item = item,
        text = item.stepAt(now)?.let { withNote(it.title, it.note) } ?: item.subtitle,
        endsAt = running,
        endedText = item.countdown?.endedText?.takeIf { end != null && running == null },
        nextStep = item.nextStepAt(now),
        validUntil = listOfNotNull(nextChangeAfter(now), midnight, lastHour).min(),
    )
}
