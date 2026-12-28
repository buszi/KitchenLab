package io.buszi.kitchenlab.core.watch

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** How phone and watch talk to each other over the Data Layer. The paths are part of the contract. */
object WatchFormat {
    /** A data item with the whole [WatchSummary], replaced at each change. */
    const val SUMMARY_PATH = "/kitchenlab/v1/summary"

    /** A request with a [WatchPress], answered with a [WatchPressResult]. */
    const val PRESS_PATH = "/kitchenlab/v1/press"

    /** A data item with the [WatchAppInfo] of the installed watch app. */
    const val APP_PATH = "/kitchenlab/v1/app"

    /** Defaults are written too, so that changing one can't change what an older watch shows. */
    @PublishedApi
    internal val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        encodeDefaults = true
    }

    inline fun <reified T> encode(message: T): ByteArray = json.encodeToString(message).encodeToByteArray()

    /** Null if it can't be read. */
    inline fun <reified T : Any> decode(bytes: ByteArray): T? = try {
        json.decodeFromString<T>(bytes.decodeToString())
    } catch (_: SerializationException) {
        null
    }
}
