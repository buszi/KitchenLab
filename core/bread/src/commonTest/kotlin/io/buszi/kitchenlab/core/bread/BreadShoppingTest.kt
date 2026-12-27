package io.buszi.kitchenlab.core.bread

import io.buszi.kitchenlab.core.math.topping.isAddedByHand
import io.buszi.kitchenlab.core.math.topping.isAtHome
import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.ingredient.IngredientRole
import io.buszi.kitchenlab.core.model.ingredient.Pantry
import io.buszi.kitchenlab.core.model.ingredient.PantryItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BreadShoppingTest {
    @Test
    fun onlyWhatTheDoughNeedsCanBeAlwaysAtHome() {
        val config = BreadConfig(BreadInput(seeds = BreadSeeds.BOTH))
        assertEquals(3, config.shopping.size)
        val butter = IngredientItem("", "Butter", amountGrams = 0.0, role = IngredientRole.OTHER)
        val pantry = Pantry((config.shopping + butter).map { PantryItem(it.nameKey, it.nameKey) })

        assertTrue(config.shopping.none { it.isAddedByHand(config) })
        assertTrue(config.shopping.all { it.isAtHome(pantry, it.nameKey, config) })
        assertTrue(butter.isAddedByHand(config))
        assertFalse(butter.isAtHome(pantry, "Butter", config))
    }
}
