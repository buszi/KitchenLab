package io.buszi.kitchenlab.core.watch

import kotlinx.serialization.Serializable

/** What the watch sends when a button is pressed. A phone app may be newer or older than the watch that sent it. */
@Serializable
data class WatchPress(val buttonId: String)
