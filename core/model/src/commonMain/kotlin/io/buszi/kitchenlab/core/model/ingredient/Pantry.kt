package io.buszi.kitchenlab.core.model.ingredient

/** Everything the user always has at home, so it isn't on any shopping list. */
data class Pantry(val items: List<PantryItem> = emptyList()) {
    /** @param name of the ingredient as the user sees it. */
    fun has(nameKey: String, name: String): Boolean = items.any { it.isSameAs(nameKey, name) }
}
