package io.buszi.kitchenlab.core.watch

import kotlinx.serialization.Serializable

/** @property id sent back to the phone when it is pressed. Means nothing to the watch. */
@Serializable
data class WatchButton(val id: String, val label: String = "")
