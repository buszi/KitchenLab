package io.buszi.kitchenlab.core.math.dough

import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.ingredient.IngredientRole

/** What to weigh out for the dough, without what it has none of. Eggs are in grams too, see [gramsPerPiece]. */
fun DoughPortion.toIngredients(): List<IngredientItem> {
    fun item(key: String, grams: Double, role: IngredientRole) =
        IngredientItem(id = key, nameKey = key, amountGrams = grams, bakersPercentage = grams / allFlourGrams * 100, role = role)

    return listOfNotNull(
        item(DoughIngredientKeys.FLOUR, flourGrams, IngredientRole.FLOUR),
        item(DoughIngredientKeys.SEMOLINA, semolinaGrams, IngredientRole.FLOUR),
        item(DoughIngredientKeys.SPELT, speltGrams, IngredientRole.FLOUR),
        eggs?.let { item(it.size.wholeKey, it.wholeGrams, IngredientRole.EGG) },
        eggs?.let { item(it.size.yolkKey, it.yolkGrams, IngredientRole.EGG) },
        item(DoughIngredientKeys.WATER, waterGrams, IngredientRole.WATER),
        item(DoughIngredientKeys.SALT, saltGrams, IngredientRole.SALT),
        item(DoughIngredientKeys.YEAST, yeastGrams, IngredientRole.YEAST),
        item(DoughIngredientKeys.DOUGH_OIL, oilGrams, IngredientRole.FAT),
        item(DoughIngredientKeys.SUNFLOWER_SEEDS, sunflowerSeedGrams, IngredientRole.OTHER),
        item(DoughIngredientKeys.PUMPKIN_SEEDS, pumpkinSeedGrams, IngredientRole.OTHER),
    ).filter { it.amountGrams > 0 }
}
