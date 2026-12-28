package io.buszi.kitchenlab.core.watch

import kotlin.time.Instant
import kotlinx.serialization.Serializable

/**
 * Where an item is shown from some time on, so that it moves even if the phone can't be reached then.
 *
 * @property sectionId null hides it.
 * @property fromMillis since the epoch.
 */
@Serializable
data class WatchPlace(val sectionId: String? = null, val fromMillis: Long = 0) {
    val from: Instant get() = Instant.fromEpochMilliseconds(fromMillis)
}
