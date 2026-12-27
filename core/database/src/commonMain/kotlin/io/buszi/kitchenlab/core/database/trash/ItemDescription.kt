package io.buszi.kitchenlab.core.database.trash

import io.buszi.kitchenlab.core.database.sync.SyncKind
import io.buszi.kitchenlab.core.database.sync.document.PhotoDocument
import io.buszi.kitchenlab.core.database.sync.document.PlanDocument
import io.buszi.kitchenlab.core.database.sync.document.PlannedRecipeDocument
import io.buszi.kitchenlab.core.database.sync.document.RecipeDocument
import io.buszi.kitchenlab.core.database.sync.document.TagDocument
import io.buszi.kitchenlab.core.database.sync.document.ToppingSetDocument
import io.buszi.kitchenlab.core.database.sync.documentJson
import io.buszi.kitchenlab.core.model.planner.PlannerCategory

/**
 * @property title null for a photo, which has none. That of a topping set may be a localization key.
 * @property category of the dough a topping set is for.
 * @property plannerId of a plan or bake.
 */
data class ItemDescription(val type: ItemType, val title: String?, val category: PlannerCategory? = null, val plannerId: String? = null)

/** Null if the document can't be read, as one from a newer version of the app. */
fun DeletedItem.describe(): ItemDescription? = try {
    when (kind) {
        SyncKind.TAG -> ItemDescription(ItemType.TAG, read<TagDocument>().name)
        SyncKind.TOPPING_SET -> read<ToppingSetDocument>().let { set ->
            ItemDescription(ItemType.TOPPING_SET, set.name, PlannerCategory.entries.find { it.name == set.category })
        }
        // Never deleted.
        SyncKind.PANTRY_ITEM -> null
        SyncKind.PLAN -> read<PlanDocument>().let { ItemDescription(if (it.targetBakeEpochMillis == null) ItemType.PLAN else ItemType.BAKE, it.title, plannerId = it.plannerId) }
        SyncKind.RECIPE -> ItemDescription(ItemType.RECIPE, read<RecipeDocument>().title)
        SyncKind.PLANNED_RECIPE -> ItemDescription(ItemType.PLANNED_RECIPE, read<PlannedRecipeDocument>().title)
        SyncKind.PHOTO -> read<PhotoDocument>().let { ItemDescription(ItemType.PHOTO, title = null) }
    }
} catch (_: IllegalArgumentException) {
    null
}

private inline fun <reified T> DeletedItem.read(): T = documentJson.decodeFromString(content)
