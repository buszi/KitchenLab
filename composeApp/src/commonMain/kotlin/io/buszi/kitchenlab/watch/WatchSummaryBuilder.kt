package io.buszi.kitchenlab.watch

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import io.buszi.kitchenlab.core.model.timer.KitchenTimer
import io.buszi.kitchenlab.core.ui.home.HomeItemUi
import io.buszi.kitchenlab.core.ui.home.HomeStepUi
import io.buszi.kitchenlab.core.ui.theme.DarkColors
import io.buszi.kitchenlab.core.watch.WatchButton
import io.buszi.kitchenlab.core.watch.WatchCountdown
import io.buszi.kitchenlab.core.watch.WatchIcon
import io.buszi.kitchenlab.core.watch.WatchItem
import io.buszi.kitchenlab.core.watch.WatchPlace
import io.buszi.kitchenlab.core.watch.WatchSection
import io.buszi.kitchenlab.core.watch.WatchStep
import io.buszi.kitchenlab.core.watch.WatchSummary
import io.buszi.kitchenlab.feature.home.overAt
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.DrawableResource

/**
 * Decides everything the watch shows. It doesn't depend on the current time, because the watch may show it much later:
 * where an item belongs from when on is part of it.
 *
 * @param links makes the link that opens something in this app.
 * @param timerIcon for cooking timers.
 */
internal class WatchSummaryBuilder(
    private val texts: WatchTexts,
    private val links: WatchLinks,
    private val timerIcon: DrawableResource,
    private val loadIcon: suspend (DrawableResource) -> WatchIcon?,
) {
    private val icons = mutableMapOf<String, WatchIcon>()

    suspend fun build(items: List<HomeItemUi>, timers: List<KitchenTimer>): WatchSummary {
        val titles = items.associate { it.id to it.title }
        val watchItems = timers.sortedBy { it.endsAt }.map { it.toItem(recipe = titles[it.plannedRecipeId].orEmpty()) } +
            items.sortedBy { it.startsAt }.take(MAX_ITEMS).map { it.toItem() }
        return WatchSummary(
            sections = listOf(WatchSection(TIMERS, texts.timers), WatchSection(ACTIVE, texts.active), WatchSection(PLANNED, texts.planned)),
            items = watchItems,
            icons = icons.toMap(),
        )
    }

    private suspend fun KitchenTimer.toItem(recipe: String) = WatchItem(
        id = "timer/$id",
        title = title,
        places = listOf(WatchPlace(TIMERS)),
        subtitle = recipe,
        color = DarkColors.primary.toHex(),
        onColor = DarkColors.onPrimary.toHex(),
        icon = iconKey(timerIcon),
        countdown = WatchCountdown(endsAt.toEpochMilliseconds(), texts.timeUp),
        link = links.toCooking(plannedRecipeId),
        buttons = listOf(
            WatchButton(WatchPressHandler.addMinuteTo(id), texts.addMinute),
            WatchButton(WatchPressHandler.stopTimer(id), texts.stop),
        ),
    )

    private suspend fun HomeItemUi.toItem(): WatchItem {
        val colors = look.colorsIn(DarkColors)
        return WatchItem(
            id = id,
            title = title,
            places = places(),
            subtitle = "${texts.dates.day(startsAt)}, ${texts.dates.time(startsAt)}",
            detail = summary,
            color = colors.accent.toHex(),
            onColor = colors.onAccent.toHex(),
            icon = look.icon?.let { iconKey(it) },
            steps = steps.map { it.toStep() },
            link = links.toItem(id),
            buttons = if (isTimerRunning) listOf(WatchButton(WatchPressHandler.stopSession(id), texts.stop)) else emptyList(),
        )
    }

    /** As on Home: active from its first step on, and over some time after it should be done. */
    private fun HomeItemUi.places(): List<WatchPlace> = buildList {
        if (isTimerRunning) {
            add(WatchPlace(TIMERS))
            // The timer ends with the last step.
            add(WatchPlace(ACTIVE, at.toEpochMilliseconds()))
        } else {
            add(WatchPlace(PLANNED))
            add(WatchPlace(ACTIVE, startsAt.toEpochMilliseconds()))
        }
        add(WatchPlace(sectionId = null, at.overAt().toEpochMilliseconds()))
    }

    private fun HomeStepUi.toStep() = WatchStep(title, temperatureCelsius?.let { "${it.roundToInt()}°C" }.orEmpty(), startAt.toEpochMilliseconds())

    /** Null if it can't be drawn on the watch. The item is then shown without an icon. */
    private suspend fun iconKey(icon: DrawableResource): String? {
        val key = icon.toString()
        if (key !in icons) icons[key] = loadIcon(icon) ?: return null
        return key
    }

    private fun Color.toHex(): String = "#" + (toArgb() and 0xFFFFFF).toString(16).padStart(6, '0').uppercase()

    private companion object {
        const val TIMERS = "timers"
        const val ACTIVE = "active"
        const val PLANNED = "planned"

        /** The Data Layer takes at most 100 KB, and a quick look needs no more. */
        const val MAX_ITEMS = 30
    }
}
