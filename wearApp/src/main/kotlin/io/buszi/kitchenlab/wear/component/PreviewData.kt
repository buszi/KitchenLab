package io.buszi.kitchenlab.wear.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.wear.compose.material3.AppScaffold
import io.buszi.kitchenlab.core.watch.WatchButton
import io.buszi.kitchenlab.core.watch.WatchCountdown
import io.buszi.kitchenlab.core.watch.WatchIcon
import io.buszi.kitchenlab.core.watch.WatchItem
import io.buszi.kitchenlab.core.watch.WatchPath
import io.buszi.kitchenlab.core.watch.WatchPlace
import io.buszi.kitchenlab.core.watch.WatchSection
import io.buszi.kitchenlab.core.watch.WatchStep
import io.buszi.kitchenlab.core.watch.WatchSummary
import io.buszi.kitchenlab.wear.theme.WatchTheme
import io.buszi.kitchenlab.wear.time.LocalNow
import io.buszi.kitchenlab.wear.time.Now
import kotlin.time.Instant

internal object PreviewData {
    private const val MINUTE = 60_000L
    val now: Instant = Instant.parse("2026-12-26T16:00:00Z")
    private val start = now.toEpochMilliseconds()

    val timer = WatchItem(
        id = "timer/1",
        title = "Pearl barley",
        places = listOf(WatchPlace("timers")),
        subtitle = "Mushroom soup",
        icon = "clock",
        countdown = WatchCountdown(start + 12 * MINUTE, "Time’s up"),
        link = "link",
        buttons = listOf(WatchButton("add", "+1 min"), WatchButton("stop", "Stop")),
    )
    val bake = WatchItem(
        id = "bake",
        title = "Pizza Napoletana",
        places = listOf(WatchPlace("active")),
        detail = "4 balls of 250 g",
        color = "#E9A23B",
        onColor = "#2B1B00",
        icon = "clock",
        steps = listOf(
            WatchStep("Bulk fermentation", "22°C", start - 60 * MINUTE),
            WatchStep("Shape the balls", "", start + 95 * MINUTE),
            WatchStep("Bake", "450°C", start + 24 * 60 * MINUTE),
        ),
        link = "link",
    )
    val summary = WatchSummary(
        sections = listOf(WatchSection("timers", "Timers"), WatchSection("active", "In progress")),
        items = listOf(timer, bake),
        icons = mapOf("clock" to WatchIcon(24f, listOf(WatchPath("M12,2a10,10 0 1,0 0.01,0zM11,6h2v7h-2z", isEvenOdd = true)))),
    )
}

@Composable
internal fun WatchPreview(content: @Composable () -> Unit) = WatchTheme {
    CompositionLocalProvider(LocalNow provides Now(PreviewData.now)) {
        AppScaffold { content() }
    }
}
