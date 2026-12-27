package io.buszi.kitchenlab.core.database.repository

import kotlinx.serialization.json.Json

/** Minutes by the title keys of steps. Sorted, because the same changes must always give the same text for syncing. */
internal object StepChangesJson {
    fun encode(changes: Map<String, Int>): String =
        if (changes.isEmpty()) "" else Json.encodeToString(changes.entries.sortedBy { it.key }.associate { it.key to it.value })

    /** Damaged text counts as no changes. */
    fun decode(text: String): Map<String, Int> = try {
        if (text.isEmpty()) emptyMap() else Json.decodeFromString(text)
    } catch (_: IllegalArgumentException) {
        emptyMap()
    }
}
