package io.buszi.kitchenlab.core.model.ingredient

/**
 * Something the user always has at home.
 *
 * @property nameKey localization key, or the name typed by the user.
 * @property name as the user saw it when they chose it.
 */
data class PantryItem(val nameKey: String, val name: String) {
    /** By key in any language, and by name, so that an ingredient of a dough is the same as one typed in a recipe. */
    fun isSameAs(nameKey: String, name: String): Boolean = this.nameKey == nameKey || comparable(this.name) == comparable(name)

    private fun comparable(name: String) = name.trim().lowercase().replace(spaces, " ")

    private companion object {
        val spaces = Regex("\\s+")
    }
}
