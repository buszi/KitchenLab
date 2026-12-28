package io.buszi.kitchenlab.wear.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class ItemRoute(val id: String) : NavKey
