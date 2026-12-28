package io.buszi.kitchenlab.wear

import io.buszi.kitchenlab.core.watch.WatchItem
import io.buszi.kitchenlab.core.watch.WatchSummary

/**
 * @property isLoading true until it is known whether the phone has sent something.
 * @property summary null if it hasn't.
 * @property pressedButtons those the phone hasn't answered yet.
 */
data class WatchUiState(
    val isLoading: Boolean = true,
    val summary: WatchSummary? = null,
    val pressedButtons: Set<String> = emptySet(),
    val isPhoneMissing: Boolean = false,
    val isOpenedOnPhone: Boolean = false,
) {
    fun item(id: String): WatchItem? = summary?.items?.find { it.id == id }
}
