package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.model.ingredient.Pantry
import kotlinx.coroutines.flow.Flow

/** What the user always has at home, for all doughs and recipes. */
interface PantryRepository {
    fun observePantry(): Flow<Pantry>

    /**
     * @param nameKey localization key, or the name typed by the user.
     * @param name as the user sees it.
     */
    suspend fun setAtHome(nameKey: String, name: String, isAtHome: Boolean)
}
