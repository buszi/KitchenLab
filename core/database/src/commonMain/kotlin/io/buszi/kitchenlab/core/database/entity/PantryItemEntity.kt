package io.buszi.kitchenlab.core.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * An ingredient the user has once marked as always at home.
 *
 * @property nameKey localization key, or the name typed by the user.
 * @property isAtHome false once it is back on the shopping lists. The row stays, so that it isn't something deleted.
 */
@Entity(tableName = "pantry_item")
data class PantryItemEntity(
    @PrimaryKey val id: String,
    val nameKey: String,
    val name: String,
    val isAtHome: Boolean,
)
