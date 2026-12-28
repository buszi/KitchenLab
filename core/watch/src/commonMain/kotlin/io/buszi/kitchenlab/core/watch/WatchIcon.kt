package io.buszi.kitchenlab.core.watch

import kotlinx.serialization.Serializable

/** A drawing in one colour, in a square from 0 to [size]. */
@Serializable
data class WatchIcon(val size: Float = 24f, val paths: List<WatchPath> = emptyList())
