package io.buszi.kitchenlab.wear.widget

import io.buszi.kitchenlab.core.watch.WatchCountdown
import io.buszi.kitchenlab.core.watch.WatchItem
import io.buszi.kitchenlab.core.watch.WatchPlace
import io.buszi.kitchenlab.core.watch.WatchSection
import io.buszi.kitchenlab.core.watch.WatchStep
import io.buszi.kitchenlab.core.watch.WatchSummary
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class WidgetContentTest {
    private val now = Instant.parse("2026-12-26T10:00:00Z")
    private fun at(time: Instant) = time.toEpochMilliseconds()
    private fun timer(id: String, end: Instant) = WatchItem(id, places = listOf(WatchPlace("timers")), subtitle = "Soup", countdown = WatchCountdown(at(end), "Time's up"))
    private val bake = WatchItem(
        "bake",
        places = listOf(WatchPlace("planned"), WatchPlace("active", at(now + 2.hours)), WatchPlace(null, at(now + 6.hours))),
        subtitle = "Saturday",
        steps = listOf(WatchStep("Knead", "24°C", at(now + 2.hours)), WatchStep("Bake", "", at(now + 5.hours))),
    )
    private val dinner = WatchItem("dinner", places = listOf(WatchPlace("planned")), subtitle = "Sunday")
    private val sections = listOf("timers", "active", "planned").map { WatchSection(it) }
    private fun content(vararg items: WatchItem, time: Instant = now, zone: ZoneId = ZoneOffset.UTC) =
        WatchSummary(sections, items.toList()).widgetContentAt(time, zone)

    @Test
    fun theNearestTimerComesFirst() {
        val shown = content(dinner, timer("long", now + 40.minutes), timer("short", now + 5.minutes))!!
        assertEquals("short", shown.item.id)
        assertEquals(now + 5.minutes, shown.endsAt)
        assertEquals(now + 5.minutes, shown.validUntil)
    }

    @Test
    fun aTimerThatEndedSaysSo() {
        val shown = content(timer("soup", now - 1.minutes), timer("rice", now + 1.minutes))!!
        assertEquals("soup", shown.item.id)
        assertEquals("Time's up", shown.endedText)
        assertNull(shown.endsAt)
    }

    @Test
    fun aBakeGoesFromPlannedToItsStepsAndDisappears() {
        val planned = content(dinner, bake)!!
        assertEquals("dinner", planned.item.id, "The order of the phone")
        assertEquals(now + 2.hours, planned.validUntil)

        val active = content(dinner, bake, time = now + 2.hours)!!
        assertEquals("Knead · 24°C", active.text)
        assertEquals(now + 5.hours, active.endsAt)
        assertEquals("Bake", active.nextStep?.title)
        assertEquals(now + 4.hours, active.validUntil, "The countdown changes its form in the last hour")

        assertEquals("Bake", content(bake, time = now + 5.hours)!!.text)
        assertNull(content(bake, time = now + 6.hours))
    }

    @Test
    fun itIsDrawnAgainAtMidnight() {
        assertEquals(Instant.parse("2026-12-26T23:00:00Z"), content(dinner, zone = ZoneId.of("Europe/Warsaw"))!!.validUntil)
    }
}
