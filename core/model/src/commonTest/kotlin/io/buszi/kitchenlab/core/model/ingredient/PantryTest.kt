package io.buszi.kitchenlab.core.model.ingredient

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PantryTest {
    private val pantry = Pantry(listOf(PantryItem("ingredient_spelt", "Spelt flour"), PantryItem("Olive oil", "Olive oil")))

    @Test
    fun knowsAnIngredientInAnyLanguage() = assertTrue(pantry.has("ingredient_spelt", "Mąka orkiszowa"))

    @Test
    fun knowsTheSameNameFromElsewhere() {
        assertTrue(pantry.has(" spelt  FLOUR ", " spelt  FLOUR "))
        assertTrue(pantry.has("ingredient_topping_oil", "Olive oil"))
    }

    @Test
    fun aPartOfANameIsSomethingElse() {
        assertFalse(pantry.has("Oil", "Oil"))
        assertFalse(Pantry().has("Oil", "Oil"))
    }
}
