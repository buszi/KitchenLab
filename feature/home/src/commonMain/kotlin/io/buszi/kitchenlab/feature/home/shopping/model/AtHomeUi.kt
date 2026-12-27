package io.buszi.kitchenlab.feature.home.shopping.model

import io.buszi.kitchenlab.core.ui.home.HomeIngredientUi

/**
 * An ingredient that isn't to buy, because the user always has it.
 *
 * @property itemTitle the bake or recipe that needs it.
 */
data class AtHomeUi(val itemId: String, val itemTitle: String, val ingredient: HomeIngredientUi)
