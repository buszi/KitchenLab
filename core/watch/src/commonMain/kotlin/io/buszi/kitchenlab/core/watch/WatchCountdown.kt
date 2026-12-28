package io.buszi.kitchenlab.core.watch

import kotlin.time.Instant
import kotlinx.serialization.Serializable

/**
 * @property endsAtMillis since the epoch.
 * @property endedText shown from then on in place of the time.
 */
@Serializable
data class WatchCountdown(val endsAtMillis: Long = 0, val endedText: String = "") {
    val endsAt: Instant get() = Instant.fromEpochMilliseconds(endsAtMillis)
}
