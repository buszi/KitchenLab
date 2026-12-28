package io.buszi.kitchenlab.core.ui.home

import androidx.compose.runtime.Immutable
import io.buszi.kitchenlab.core.model.photo.CroppedPhoto
import kotlin.time.Instant

/**
 * What to buy or prepare for a [HomeItemUi].
 *
 * @property itemId the id of that item.
 * @property at when to bake or eat it.
 * @property ingredients all of them, ticked or not.
 * @property photo the picture of its recipe or plan, shown in place of the icon, or null.
 */
@Immutable
data class HomeShoppingUi(
    val itemId: String,
    val title: String,
    val at: Instant,
    val look: HomeItemLook,
    val ingredients: List<HomeIngredientUi>,
    val photo: CroppedPhoto? = null,
)
