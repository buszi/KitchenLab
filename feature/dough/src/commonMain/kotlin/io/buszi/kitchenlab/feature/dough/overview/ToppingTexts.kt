package io.buszi.kitchenlab.feature.dough.overview

import androidx.compose.runtime.Composable
import io.buszi.kitchenlab.core.ui.format.gramsOrPiecesText
import io.buszi.kitchenlab.core.ui.home.HomeIngredientTexts

/**
 * @property grams 0 when there is no amount.
 * @property gramsPerPiece set for what is counted, such as eggs.
 */
internal data class ToppingTexts(val grams: Double, val gramsPerPiece: Double? = null) : HomeIngredientTexts {
    override val amount: String
        @Composable get() = gramsOrPiecesText(grams, gramsPerPiece)
    override val note: String
        @Composable get() = ""
}
