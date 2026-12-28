package io.buszi.kitchenlab.core.watch

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

/** Fails when a change would break watch apps that are already installed. Then change the code, never these tests. */
class WatchContractTest {

    private val expected = WatchSummary(
        sections = listOf(WatchSection("timers", "Timers"), WatchSection("active", "In progress"), WatchSection("planned", "Planned")),
        items = listOf(
            WatchItem(
                id = "timer/1",
                title = "Barley",
                places = listOf(WatchPlace("timers", 0)),
                subtitle = "Orzotto",
                color = "#E07A54",
                onColor = "#2A0F05",
                icon = "timer",
                countdown = WatchCountdown(1_200_000, "Time is up"),
                link = "app://item/1",
                buttons = listOf(WatchButton("timer/1/add", "+1 min"), WatchButton("timer/1/stop", "Stop")),
            ),
            WatchItem(
                id = "bake",
                title = "Bread",
                places = listOf(WatchPlace("planned", 0), WatchPlace("active", 1_000), WatchPlace(null, 9_000)),
                subtitle = "Sat 26 Dec, 19:00",
                detail = "1 loaf",
                color = "#E07A54",
                onColor = "#2A0F05",
                icon = "loaf",
                steps = listOf(WatchStep("Knead", "24°C", 1_000), WatchStep("Bake", "", 5_000)),
                link = "app://item/bake",
            ),
        ),
        icons = mapOf("loaf" to WatchIcon(24f, listOf(WatchPath("M0,0h24v24z", isEvenOdd = true)))),
    )

    @Test
    fun version1IsStillRead() {
        assertEquals(expected, WatchFormat.decode<WatchSummary>(SampleV1.SUMMARY.encodeToByteArray()))
        assertEquals(WatchPress("timer/1/stop"), WatchFormat.decode<WatchPress>(SampleV1.PRESS.encodeToByteArray()))
        assertEquals(WatchPressResult(isDone = true), WatchFormat.decode<WatchPressResult>(SampleV1.PRESS_RESULT.encodeToByteArray()))
        assertEquals(WatchAppInfo("1.0.0"), WatchFormat.decode<WatchAppInfo>(SampleV1.APP.encodeToByteArray()))
    }

    @Test
    fun everythingVersion1KnowsIsStillSent() {
        assertContains(SampleV1.SUMMARY, WatchFormat.encode(expected))
        assertContains(SampleV1.PRESS, WatchFormat.encode(WatchPress("timer/1/stop")))
        assertContains(SampleV1.PRESS_RESULT, WatchFormat.encode(WatchPressResult(isDone = true)))
        assertContains(SampleV1.APP, WatchFormat.encode(WatchAppInfo("1.0.0")))
    }

    @Test
    fun thePathsStayTheSame() {
        assertEquals("/kitchenlab/v1/summary", WatchFormat.SUMMARY_PATH)
        assertEquals("/kitchenlab/v1/press", WatchFormat.PRESS_PATH)
        assertEquals("/kitchenlab/v1/app", WatchFormat.APP_PATH)
    }

    @Test
    fun whatANewerPhoneSendsIsShownAsFarAsItIsKnown() {
        val message = """{"layout": {"columns": 2}, "sections": [{"id": "timers", "title": "Timers", "look": "wide"}], "items": [
            {"id": "new", "title": "Something new", "places": [{"sectionId": "unknown"}], "rating": 5, "color": null,
             "buttons": [{"id": "x", "label": "Do it", "icon": "star"}], "steps": null},
            {"id": "bare"}]}"""
        val summary = assertNotNull(WatchFormat.decode<WatchSummary>(message.encodeToByteArray()))
        val content = summary.contentAt(Instant.fromEpochMilliseconds(5))
        assertEquals(listOf("" to listOf("new", "bare")), content.map { section -> section.title to section.items.map { it.id } })
        assertEquals(listOf(WatchButton("x", "Do it")), summary.items.first().buttons)
    }

    @Test
    fun whatIsNoMessageIsRefused() {
        assertNull(WatchFormat.decode<WatchSummary>("not json".encodeToByteArray()))
        assertNull(WatchFormat.decode<WatchPress>("{}".encodeToByteArray()))
    }

    private fun assertContains(sample: String, sent: ByteArray) = assertContains(Json.parseToJsonElement(sample), Json.parseToJsonElement(sent.decodeToString()), "message")

    /** New fields are fine, but nothing of the sample may be missing or different. */
    private fun assertContains(sample: JsonElement, sent: JsonElement?, path: String): Unit = when (sample) {
        is JsonObject -> sample.forEach { (key, value) -> assertContains(value, assertNotNull((sent as? JsonObject)?.get(key), "$path.$key"), "$path.$key") }
        is JsonArray -> {
            val sentItems = (sent as? JsonArray).orEmpty()
            assertEquals(sample.size, sentItems.size, path)
            sample.forEachIndexed { index, value -> assertContains(value, sentItems[index], "$path[$index]") }
        }
        else -> assertEquals(sample, sent, path)
    }
}
