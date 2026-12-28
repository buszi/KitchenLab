package io.buszi.kitchenlab.core.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey

/**
 * A photo of a bake, saved plan, planned recipe or recipe, so only one of [bakeId], [plannedRecipeId] and [recipeId] isn't null.
 *
 * @property id also the name of its file.
 * @property bakeId of a bake, or of the saved plan itself. An app that knows only photos of bakes keeps those of plans too.
 * @property isMain whether the user picked it as the main photo of the item. At most one of its photos.
 * @property isPicture whether the user picked it as the picture of the plan or recipe the item was made from. At most one
 * of the photos of it and of everything made from it.
 * @property cropJson a `PhotoCrop`, or null to show all of the photo.
 */
@Entity(
    tableName = "photo",
    foreignKeys = [
        ForeignKey(SavedPlanEntity::class, parentColumns = ["id"], childColumns = ["bakeId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(PlannedRecipeEntity::class, parentColumns = ["id"], childColumns = ["plannedRecipeId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(RecipeEntity::class, parentColumns = ["id"], childColumns = ["recipeId"], onDelete = ForeignKey.CASCADE),
    ],
)
data class PhotoEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(index = true) val bakeId: String?,
    @ColumnInfo(index = true) val plannedRecipeId: String?,
    val sortOrder: Int,
    val isMain: Boolean,
    val isPicture: Boolean,
    val cropJson: String? = null,
    @ColumnInfo(index = true) val recipeId: String? = null,
)
