package io.buszi.kitchenlab.wear.phone

import io.buszi.kitchenlab.core.watch.WatchSummary
import kotlinx.coroutines.flow.Flow

interface PhoneConnection {
    /** What the phone sent last, also if it can't be reached now. Null if it has never sent anything. */
    val summary: Flow<WatchSummary?>

    /** @return false if the phone couldn't be reached. */
    suspend fun press(buttonId: String): Boolean

    /** @return false if the phone couldn't be reached. */
    suspend fun open(link: String): Boolean
}
