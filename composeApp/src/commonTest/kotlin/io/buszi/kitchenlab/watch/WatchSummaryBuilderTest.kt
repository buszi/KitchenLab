package io.buszi.kitchenlab.watch

import io.buszi.kitchenlab.core.model.timer.KitchenTimer
import io.buszi.kitchenlab.core.ui.format.DateFormat
import io.buszi.kitchenlab.core.ui.home.HomeItemUi
import io.buszi.kitchenlab.core.ui.home.HomeStepUi
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_timer
import io.buszi.kitchenlab.core.watch.WatchButton
import io.buszi.kitchenlab.core.watch.WatchFormat
import io.buszi.kitchenlab.core.watch.WatchIcon
import io.buszi.kitchenlab.core.watch.WatchPath
import io.buszi.kitchenlab.core.watch.WatchSummary
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone

class WatchSummaryBuilderTest {

    private val now = Instant.parse("2026-12-26T18:00:00Z")
    private val texts = WatchTexts(
        timers = "Timers",
        active = "In progress",
        planned = "Planned",
        stop = "Stop",
        addMinute = "+1 min",
        timeUp = "Time’s up",
        dates = DateFormat(List(7) { "Day" }, List(12) { "Month" }, TimeZone.UTC),
    )
    private val drawing = WatchIcon(24f, listOf(WatchPath("M0,0h24v24z")))

    private val bake = item("bake", at = now + 24.hours, HomeStepUi("Knead", now + 1.hours, temperatureCelsius = 24.0), HomeStepUi("Bake", now + 24.hours))
    private val recipe = item("recipe", at = now + 2.hours)
    private val timer = KitchenTimer(3, plannedRecipeId = "recipe", title = "Barley", duration = 20.minutes, endsAt = now + 20.minutes)

    private fun item(id: String, at: Instant, vararg steps: HomeStepUi) =
        HomeItemUi(id, title = "Title of $id", summary = "Summary", at = at, steps = steps.toList(), checkedCount = 0, ingredientCount = 0, route = null, look = FakeLook)

    private suspend fun build(items: List<HomeItemUi>, timers: List<KitchenTimer> = emptyList(), icon: WatchIcon? = drawing) =
        WatchSummaryBuilder(texts, WatchLinks("app"), Res.drawable.ic_timer) { icon }.build(items, timers)

    private fun WatchSummary.at(time: Instant) = contentAt(time).associate { section -> section.title to section.items.map { it.id } }

    @Test
    fun itemsMoveThroughTheSectionsAsOnHome() = runTest {
        val summary = build(listOf(bake, recipe), listOf(timer))
        assertEquals(mapOf("Timers" to listOf("timer/3"), "Planned" to listOf("bake", "recipe")), summary.at(now))
        assertEquals(listOf("bake"), summary.at(now + 1.hours)["In progress"])
        assertEquals(listOf("bake", "recipe"), summary.at(now + 2.hours)["In progress"])
        assertEquals(listOf("bake"), summary.at(now + 3.hours)["In progress"])
        assertNull(summary.at(now + 25.hours)["In progress"])
    }

    @Test
    fun aBakeWithATimerIsWithTheTimersUntilItEnds() = runTest {
        val summary = build(listOf(bake.copy(isTimerRunning = true)))
        assertEquals(mapOf("Timers" to listOf("bake")), summary.at(now))
        assertEquals(mapOf("In progress" to listOf("bake")), summary.at(now + 24.hours))
        assertEquals(listOf(WatchButton("stop_session/bake", "Stop")), summary.items.single().buttons)
        assertEquals(emptyList(), build(listOf(bake)).items.single().buttons)
    }

    @Test
    fun everythingIsReadyToBeDrawn() = runTest {
        val (cooking, baking) = build(listOf(bake), listOf(timer)).items
        assertEquals("Barley", cooking.title)
        assertEquals("Time’s up", cooking.countdown?.endedText)
        assertEquals("app://cooking/recipe", cooking.link)
        assertEquals(listOf("add_minute/3" to "+1 min", "stop_timer/3" to "Stop"), cooking.buttons.map { it.id to it.label })

        assertEquals("Day 26 Month, 19:00", baking.subtitle)
        assertEquals("Summary", baking.detail)
        assertEquals("app://item/bake", baking.link)
        assertEquals(listOf("Knead" to "24°C", "Bake" to ""), baking.steps.map { it.title to it.note })
        assertTrue(Regex("#[0-9A-F]{6}").matches(baking.color.orEmpty()) && baking.color != baking.onColor)
    }

    @Test
    fun anIconIsSentOnceAndMayBeMissing() = runTest {
        val summary = build(listOf(bake, recipe), listOf(timer))
        assertEquals(2, summary.icons.size)
        assertTrue(summary.items.all { it.icon in summary.icons })
        assertTrue(build(listOf(bake), icon = null).run { icons.isEmpty() && items.single().icon == null })
    }

    @Test
    fun aLotOfPlansStillFitsInAMessage() = runTest {
        val steps = Array(12) { HomeStepUi("A step with quite a long name, number $it", now + it.hours, temperatureCelsius = 24.0) }
        val summary = build(List(200) { item("$it", now + (it + 12).hours, *steps) }, icon = WatchIcon(24f, listOf(WatchPath("M0,0h24v24z".repeat(200)))))
        assertTrue(WatchFormat.encode(summary).size < 100_000)
        assertEquals("0", summary.items.first().id)
    }
}
