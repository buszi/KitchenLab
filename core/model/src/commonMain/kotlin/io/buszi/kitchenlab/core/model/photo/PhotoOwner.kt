package io.buszi.kitchenlab.core.model.photo

/** What has photos: something that was made, or a plan or recipe itself. */
sealed interface PhotoOwner {
    val id: String

    data class Bake(override val id: String) : PhotoOwner

    data class PlannedRecipe(override val id: String) : PhotoOwner

    data class Plan(override val id: String) : PhotoOwner

    data class Recipe(override val id: String) : PhotoOwner
}
