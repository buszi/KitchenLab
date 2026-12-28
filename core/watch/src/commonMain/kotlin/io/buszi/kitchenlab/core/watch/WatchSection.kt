package io.buszi.kitchenlab.core.watch

import kotlinx.serialization.Serializable

@Serializable
data class WatchSection(val id: String, val title: String = "")
