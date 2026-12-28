package io.buszi.kitchenlab.core.watch

import kotlin.time.Instant
import kotlinx.serialization.Serializable

/**
 * @property note something short about it, such as a temperature.
 * @property startsAtMillis since the epoch.
 */
@Serializable
data class WatchStep(val title: String = "", val note: String = "", val startsAtMillis: Long = 0) {
    val startsAt: Instant get() = Instant.fromEpochMilliseconds(startsAtMillis)
}
