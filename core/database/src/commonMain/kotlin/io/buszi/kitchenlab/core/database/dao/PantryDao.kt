package io.buszi.kitchenlab.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import io.buszi.kitchenlab.core.database.entity.PantryItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PantryDao {
    @Query("SELECT * FROM pantry_item WHERE isAtHome = 1 ORDER BY id")
    fun observeAtHome(): Flow<List<PantryItemEntity>>

    @Query("SELECT * FROM pantry_item ORDER BY id")
    suspend fun items(): List<PantryItemEntity>

    @Upsert
    suspend fun upsert(items: List<PantryItemEntity>)

    @Query("DELETE FROM pantry_item WHERE id = :id")
    suspend fun delete(id: String)
}
