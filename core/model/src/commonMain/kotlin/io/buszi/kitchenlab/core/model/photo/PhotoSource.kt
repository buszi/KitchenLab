package io.buszi.kitchenlab.core.model.photo

/** What dishes with photos were made from. */
sealed interface PhotoSource {
    val id: String

    data class Plan(override val id: String) : PhotoSource

    data class Recipe(override val id: String) : PhotoSource
}
