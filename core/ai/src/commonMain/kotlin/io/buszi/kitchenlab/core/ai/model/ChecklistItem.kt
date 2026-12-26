package io.buszi.kitchenlab.core.ai.model

import kotlinx.serialization.Serializable

/**
 * @property amountGrams 0 when the user gave no amount.
 * @property pieces how many to buy of something that is counted, such as eggs, or null.
 */
@Serializable
data class ChecklistItem(val name: String, val amountGrams: Double, val isChecked: Boolean, val pieces: Int? = null)
