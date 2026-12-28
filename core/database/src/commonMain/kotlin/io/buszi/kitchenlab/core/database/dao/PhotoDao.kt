package io.buszi.kitchenlab.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import io.buszi.kitchenlab.core.database.entity.PhotoEntity
import io.buszi.kitchenlab.core.database.entity.PhotoOfDish
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoDao {
    /** Also those of the plans themselves. */
    @Query(
        """
        SELECT photo.*, saved_plan.id AS itemId, CASE WHEN saved_plan.targetBakeEpochMillis IS NULL THEN saved_plan.id ELSE saved_plan.sourcePlanId END AS sourceId,
            COALESCE(saved_plan.targetBakeEpochMillis, 0) AS plannedForEpochMillis, saved_plan.finishedAtEpochMillis AS finishedAtEpochMillis,
            saved_plan.rating AS rating, saved_plan.targetBakeEpochMillis IS NULL AS isOfSource
        FROM photo JOIN saved_plan ON saved_plan.id = photo.bakeId
        ORDER BY photo.sortOrder
        """,
    )
    fun observeOfBakes(): Flow<List<PhotoOfDish>>

    /** Also those of the recipes themselves. */
    @Query(
        """
        SELECT photo.*, planned_recipe.id AS itemId, planned_recipe.recipeId AS sourceId,
            planned_recipe.plannedForEpochMillis AS plannedForEpochMillis, planned_recipe.finishedAtEpochMillis AS finishedAtEpochMillis,
            planned_recipe.rating AS rating, 0 AS isOfSource
        FROM photo JOIN planned_recipe ON planned_recipe.id = photo.plannedRecipeId
        UNION ALL
        SELECT photo.*, recipe.id AS itemId, recipe.id AS sourceId, 0 AS plannedForEpochMillis, NULL AS finishedAtEpochMillis, NULL AS rating, 1 AS isOfSource
        FROM photo JOIN recipe ON recipe.id = photo.recipeId
        ORDER BY sortOrder
        """,
    )
    fun observeOfPlannedRecipes(): Flow<List<PhotoOfDish>>

    @Transaction
    suspend fun addToBake(bakeId: String, photoIds: List<String>) = photoIds.forEach { addToBake(bakeId, it) }

    @Transaction
    suspend fun addToPlannedRecipe(plannedRecipeId: String, photoIds: List<String>) = photoIds.forEach { addToPlannedRecipe(plannedRecipeId, it) }

    @Transaction
    suspend fun addToPlan(planId: String, photoIds: List<String>) = photoIds.forEach { addToPlan(planId, it) }

    @Transaction
    suspend fun addToRecipe(recipeId: String, photoIds: List<String>) = photoIds.forEach { addToRecipe(recipeId, it) }

    /** After the others. Does nothing if there is no such bake, or if it has been added before, as after a double tap. */
    @Query(
        """
        INSERT OR IGNORE INTO photo (id, bakeId, plannedRecipeId, sortOrder, isMain, isPicture)
        SELECT :photoId, id, NULL, (SELECT COALESCE(MAX(sortOrder) + 1, 0) FROM photo WHERE bakeId = :bakeId), 0, 0
        FROM saved_plan WHERE id = :bakeId AND targetBakeEpochMillis IS NOT NULL
        """,
    )
    suspend fun addToBake(bakeId: String, photoId: String)

    /** Like [addToBake]. */
    @Query(
        """
        INSERT OR IGNORE INTO photo (id, bakeId, plannedRecipeId, sortOrder, isMain, isPicture)
        SELECT :photoId, NULL, id, (SELECT COALESCE(MAX(sortOrder) + 1, 0) FROM photo WHERE plannedRecipeId = :plannedRecipeId), 0, 0
        FROM planned_recipe WHERE id = :plannedRecipeId
        """,
    )
    suspend fun addToPlannedRecipe(plannedRecipeId: String, photoId: String)

    /** Like [addToBake], for a saved plan that isn't a bake. */
    @Query(
        """
        INSERT OR IGNORE INTO photo (id, bakeId, plannedRecipeId, sortOrder, isMain, isPicture)
        SELECT :photoId, id, NULL, (SELECT COALESCE(MAX(sortOrder) + 1, 0) FROM photo WHERE bakeId = :planId), 0, 0
        FROM saved_plan WHERE id = :planId AND targetBakeEpochMillis IS NULL
        """,
    )
    suspend fun addToPlan(planId: String, photoId: String)

    /** Like [addToBake]. */
    @Query(
        """
        INSERT OR IGNORE INTO photo (id, recipeId, sortOrder, isMain, isPicture)
        SELECT :photoId, id, (SELECT COALESCE(MAX(sortOrder) + 1, 0) FROM photo WHERE recipeId = :recipeId), 0, 0
        FROM recipe WHERE id = :recipeId
        """,
    )
    suspend fun addToRecipe(recipeId: String, photoId: String)

    /** Instead of any other photo of the same item. */
    @Query(
        """
        UPDATE photo SET isMain = (id = :photoId)
        WHERE bakeId = (SELECT bakeId FROM photo WHERE id = :photoId)
            OR plannedRecipeId = (SELECT plannedRecipeId FROM photo WHERE id = :photoId)
        """,
    )
    suspend fun setMain(photoId: String)

    /** Instead of any other photo of the same plan or recipe and of what was made from it. Does nothing if a bake doesn't know its plan. */
    @Query(
        """
        UPDATE photo SET isPicture = (id = :photoId)
        WHERE bakeId IN (
            SELECT id FROM saved_plan WHERE CASE WHEN saved_plan.targetBakeEpochMillis IS NULL THEN saved_plan.id ELSE saved_plan.sourcePlanId END = (
                SELECT CASE WHEN saved_plan.targetBakeEpochMillis IS NULL THEN saved_plan.id ELSE saved_plan.sourcePlanId END
                FROM saved_plan WHERE id = (SELECT bakeId FROM photo WHERE id = :photoId)
            )
        ) OR COALESCE(recipeId, (SELECT planned_recipe.recipeId FROM planned_recipe WHERE planned_recipe.id = photo.plannedRecipeId)) = (
            SELECT COALESCE(chosen.recipeId, planned_recipe.recipeId)
            FROM photo AS chosen LEFT JOIN planned_recipe ON planned_recipe.id = chosen.plannedRecipeId WHERE chosen.id = :photoId
        )
        """,
    )
    suspend fun setPicture(photoId: String)

    @Query("UPDATE photo SET cropJson = :cropJson WHERE id = :photoId AND cropJson IS NOT :cropJson")
    suspend fun setCrop(photoId: String, cropJson: String?)

    @Query("SELECT id FROM photo")
    suspend fun ids(): List<String>

    /** @param itemId of whatever has photos. */
    @Query("SELECT id FROM photo WHERE bakeId = :itemId OR plannedRecipeId = :itemId OR recipeId = :itemId")
    suspend fun idsOf(itemId: String): List<String>

    @Query("DELETE FROM photo WHERE id = :photoId")
    suspend fun delete(photoId: String)

    /** Unless the server knows it: the deletion would be sent there, though only the file is missing. */
    @Query("DELETE FROM photo WHERE id = :photoId AND id NOT IN (SELECT itemId FROM sync_state WHERE kind = 'photo')")
    suspend fun deleteIfNotSynced(photoId: String)

    /** Does nothing if what it belongs to isn't there. */
    @Transaction
    suspend fun saveIfOwned(photo: PhotoEntity) {
        if (hasOwner(photo.bakeId, photo.plannedRecipeId, photo.recipeId)) upsert(photo)
    }

    @Query(
        """
        SELECT EXISTS (SELECT 1 FROM saved_plan WHERE id = :bakeId) OR EXISTS (SELECT 1 FROM planned_recipe WHERE id = :plannedRecipeId)
            OR EXISTS (SELECT 1 FROM recipe WHERE id = :recipeId)
        """,
    )
    suspend fun hasOwner(bakeId: String?, plannedRecipeId: String?, recipeId: String?): Boolean

    @Upsert
    suspend fun upsert(photo: PhotoEntity)
}
