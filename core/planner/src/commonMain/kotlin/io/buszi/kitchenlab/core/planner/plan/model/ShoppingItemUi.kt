package io.buszi.kitchenlab.core.planner.plan.model

/**
 * @property grams 0 when there is no amount.
 * @property portionCount how many pizzas or pans need it, or 0 if the user added it by hand.
 * @property gramsPerPiece set for what is counted, such as eggs.
 */
data class ShoppingItemUi(
    val id: String,
    val nameKey: String,
    val grams: Double,
    val isChecked: Boolean,
    val portionCount: Int,
    val isAddedByHand: Boolean,
    val gramsPerPiece: Double? = null,
)
