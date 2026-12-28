package io.buszi.kitchenlab.core.watch

/** The items of a section at some time. Only the watch uses it, so it isn't part of the contract. */
data class WatchSectionContent(val title: String, val items: List<WatchItem>)
