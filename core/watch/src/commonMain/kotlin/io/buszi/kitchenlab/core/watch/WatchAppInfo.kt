package io.buszi.kitchenlab.core.watch

import kotlinx.serialization.Serializable

/**
 * What the watch tells the phone about itself.
 *
 * @property versionName such as `1.0.0`.
 */
@Serializable
data class WatchAppInfo(val versionName: String = "")
