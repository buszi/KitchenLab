package io.buszi.kitchenlab.core.watch

import kotlin.time.Instant
import kotlinx.serialization.Serializable

/**
 * A timer, a bake, a planned recipe, or whatever else the phone wants to show.
 *
 * @property id stays the same as long as it is the same thing.
 * @property places where it is shown, chronological. Empty means always, after everything else.
 * @property subtitle a line below the title. While a step is active, its name is shown instead.
 * @property detail more about it, only on its own screen.
 * @property color `#RRGGBB`, on black.
 * @property onColor `#RRGGBB`, on [color].
 * @property icon a key of [WatchSummary.icons].
 * @property steps chronological. Each lasts until the next one starts, which the watch counts down to.
 * @property link opens it on the phone.
 */
@Serializable
data class WatchItem(
    val id: String,
    val title: String = "",
    val places: List<WatchPlace> = emptyList(),
    val subtitle: String = "",
    val detail: String = "",
    val color: String? = null,
    val onColor: String? = null,
    val icon: String? = null,
    val steps: List<WatchStep> = emptyList(),
    val countdown: WatchCountdown? = null,
    val link: String? = null,
    val buttons: List<WatchButton> = emptyList(),
) {
    /** The id of its section, or null if it isn't shown. */
    fun sectionAt(now: Instant): String? = if (places.isEmpty()) "" else places.findLast { it.from <= now }?.sectionId

    /** Null before the first one starts. */
    fun stepAt(now: Instant): WatchStep? = steps.findLast { it.startsAt <= now }

    fun nextStepAt(now: Instant): WatchStep? = steps.find { it.startsAt > now }

    /** What is counted down to: the end of a timer, or else the next step once the first one has started. */
    fun countsDownTo(now: Instant): Instant? = countdown?.endsAt ?: nextStepAt(now)?.startsAt.takeIf { stepAt(now) != null }

    internal fun changes(): List<Instant> = places.map { it.from } + steps.map { it.startsAt } + listOfNotNull(countdown?.endsAt)
}
