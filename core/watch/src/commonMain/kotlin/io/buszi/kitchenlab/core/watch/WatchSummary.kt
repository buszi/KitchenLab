package io.buszi.kitchenlab.core.watch

import kotlin.time.Instant
import kotlinx.serialization.Serializable

/**
 * Everything the watch shows. The phone makes all texts, and the watch only draws them.
 *
 * This and the classes in it are a contract with watch apps that may be much older than the phone app. Only ever add
 * fields, with a default. Never rename or remove one, or give it another meaning.
 *
 * @property sections in the order they are shown.
 * @property items in the order they are shown in their section.
 * @property icons by the name that [WatchItem.icon] uses.
 */
@Serializable
data class WatchSummary(
    val sections: List<WatchSection> = emptyList(),
    val items: List<WatchItem> = emptyList(),
    val icons: Map<String, WatchIcon> = emptyMap(),
) {
    /** What to show at the given time. Items of a section this doesn't list come last, without a title. */
    fun contentAt(now: Instant): List<WatchSectionContent> {
        val shown = items.mapNotNull { item -> item.sectionAt(now)?.let { it to item } }.groupBy({ it.first }, { it.second })
        val known = sections.distinctBy { it.id }
        val others = (shown - known.map { it.id }.toSet()).values.flatten()
        return known.mapNotNull { section -> shown[section.id]?.let { WatchSectionContent(section.title, it) } } +
            listOfNotNull(others.takeIf { it.isNotEmpty() }?.let { WatchSectionContent("", it) })
    }

    /** When something changes by itself for the next time, or null if nothing will. */
    fun nextChangeAfter(now: Instant): Instant? = items.flatMap { it.changes() }.filter { it > now }.minOrNull()
}
