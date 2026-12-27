package io.buszi.kitchenlab.core.database.repository

import androidx.room3.withWriteTransaction
import io.buszi.kitchenlab.core.database.AppDatabase
import io.buszi.kitchenlab.core.database.dao.PantryDao
import io.buszi.kitchenlab.core.database.entity.PantryItemEntity
import io.buszi.kitchenlab.core.model.ingredient.Pantry
import io.buszi.kitchenlab.core.model.ingredient.PantryItem
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

@Single(binds = [PantryRepository::class])
internal class RoomPantryRepository(private val database: AppDatabase, private val dao: PantryDao) : PantryRepository {

    override fun observePantry(): Flow<Pantry> = dao.observeAtHome().map { items -> Pantry(items.map { it.toItem() }) }

    /** All that match change together, since one may match by its key and another by its name. */
    override suspend fun setAtHome(nameKey: String, name: String, isAtHome: Boolean) = database.withWriteTransaction {
        val same = dao.items().filter { it.toItem().isSameAs(nameKey, name) }.map { it.copy(isAtHome = isAtHome) }
        val isNew = isAtHome && same.none { it.nameKey == nameKey }
        dao.upsert(if (isNew) same + PantryItemEntity(Uuid.random().toString(), nameKey, name.trim(), isAtHome = true) else same)
    }

    private fun PantryItemEntity.toItem() = PantryItem(nameKey, name)
}
