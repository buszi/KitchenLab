package io.buszi.kitchenlab.core.watch

import kotlinx.serialization.Serializable

/** @property data as in the `d` attribute of an SVG path. */
@Serializable
data class WatchPath(val data: String, val isEvenOdd: Boolean = false)
