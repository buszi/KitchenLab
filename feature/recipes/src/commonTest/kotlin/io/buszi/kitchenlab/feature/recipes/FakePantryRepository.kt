package io.buszi.kitchenlab.feature.recipes

import io.buszi.kitchenlab.core.database.repository.PantryRepository
import io.buszi.kitchenlab.core.model.ingredient.Pantry
import io.buszi.kitchenlab.core.model.ingredient.PantryItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakePantryRepository : PantryRepository {
    private val pantry = MutableStateFlow(Pantry())

    override fun observePantry() = pantry

    override suspend fun setAtHome(nameKey: String, name: String, isAtHome: Boolean) = pantry.update { before ->
        val others = before.items.filterNot { it.isSameAs(nameKey, name) }
        Pantry(if (isAtHome) others + PantryItem(nameKey, name) else others)
    }
}
