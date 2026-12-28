package io.buszi.kitchenlab.core.watch

import kotlinx.serialization.Serializable

/** @property isDone false if there was nothing to do any more, such as for a timer that has been stopped. */
@Serializable
data class WatchPressResult(val isDone: Boolean = false)
