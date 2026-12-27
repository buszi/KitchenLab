package io.buszi.kitchenlab.core.math.timeline

import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.math.dough.DoughStepKeys
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/** The dough still needs some time in the fridge, or it wasn't worth putting there. */
private const val MIN_FRIDGE_MINUTES = 60

/** @param changes see [withChanges]. */
fun DoughConfig.timeline(bakeAt: Instant, changes: Map<String, Int>): PrepTimeline = timeline(bakeAt).withChanges(changes)

/**
 * The same steps up to the same end, with some of them longer or shorter.
 *
 * @param changes minutes to add to a step, by its title key. Negative makes it shorter.
 */
fun PrepTimeline.withChanges(changes: Map<String, Int>): PrepTimeline {
    if (changes.isEmpty()) return this
    var offset = 0
    val changed = steps.map { step ->
        val duration = step.durationMinutes?.let { (it + (changes[step.titleKey] ?: 0)).coerceAtLeast(0) }
        step.copy(offsetMinutesFromStart = offset, durationMinutes = duration).also { offset += duration ?: 0 }
    }
    return PrepTimeline(startAt = bakeAt - offset.minutes, steps = changed)
}

/** Whether the dough goes into the fridge at the step or after it, so that the fridge can make up for a change. */
fun PrepTimeline.hasFridgeFrom(titleKey: String): Boolean = fridgeFrom(titleKey) != null

/**
 * Moves a step together with the ones after it. The step before it gets longer or shorter.
 *
 * @receiver the steps as they are now, so with [changes].
 * @param minutes negative to start sooner.
 * @param keepsBakeTime the time in the fridge makes up for the change. Baking moves anyway if the fridge isn't ahead,
 * or too little time would be left in it.
 * @param changes what was changed before.
 */
fun PrepTimeline.moveStep(titleKey: String, minutes: Int, keepsBakeTime: Boolean, changes: Map<String, Int>): MovedSteps {
    val index = steps.indexOfFirst { it.titleKey == titleKey }
    require(index >= 0) { "There is no step $titleKey" }
    val fridge = fridgeFrom(titleKey)?.takeIf { keepsBakeTime && (it.durationMinutes ?: 0) - minutes >= MIN_FRIDGE_MINUTES }
    val moved = changes.toMutableMap()
    fun lengthen(key: String, by: Int) {
        moved[key] = (moved[key] ?: 0) + by
    }
    // Nothing comes before the first step, so then the whole preparation just starts later.
    steps.getOrNull(index - 1)?.let { lengthen(it.titleKey, minutes) }
    if (fridge != null) lengthen(fridge.titleKey, -minutes)
    return MovedSteps(moved.filterValues { it != 0 }, bakeAt = if (fridge != null) bakeAt else bakeAt + minutes.minutes)
}

private fun PrepTimeline.fridgeFrom(titleKey: String) =
    steps.dropWhile { it.titleKey != titleKey }.find { it.titleKey == DoughStepKeys.COLD_FERMENT }
