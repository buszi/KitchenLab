package io.buszi.kitchenlab.feature.recipes.overview

import io.buszi.kitchenlab.core.database.repository.PantryRepository
import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.buszi.kitchenlab.core.database.repository.PlannedRecipe
import io.buszi.kitchenlab.core.database.repository.PlannedRecipeRepository
import io.buszi.kitchenlab.core.database.repository.RecipeRepository
import io.buszi.kitchenlab.core.model.ingredient.Pantry
import io.buszi.kitchenlab.core.model.photo.CroppedPhoto
import io.buszi.kitchenlab.core.ui.home.HomeIngredientUi
import io.buszi.kitchenlab.core.ui.home.HomeItemSource
import io.buszi.kitchenlab.core.ui.home.HomeItemUi
import io.buszi.kitchenlab.core.ui.home.HomeShoppingUi
import io.buszi.kitchenlab.feature.recipes.PlannedRecipeRoute
import io.buszi.kitchenlab.feature.recipes.component.contains
import io.buszi.kitchenlab.feature.recipes.component.ingredientsToBuy
import io.buszi.kitchenlab.feature.recipes.look.look
import io.buszi.kitchenlab.feature.recipes.scaling.inSize
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import org.koin.core.annotation.Single

/** Planned recipes. They have no schedule, only the time to eat. */
@Single(binds = [HomeItemSource::class])
internal class PlannedRecipeHomeItemSource(
    private val plannedRecipeRepository: PlannedRecipeRepository,
    private val recipeRepository: RecipeRepository,
    private val photoRepository: PhotoRepository,
    private val pantryRepository: PantryRepository,
) : HomeItemSource {

    override fun observeItems(): Flow<List<HomeItemUi>> = observeWithLooks { planned, pantry, look, photo ->
        val toBuy = planned.recipe?.ingredientsToBuy(pantry).orEmpty()
        HomeItemUi(
            id = planned.id,
            title = planned.title,
            summary = "",
            at = planned.plannedFor,
            steps = emptyList(),
            checkedCount = toBuy.count { it.id in planned.checkedIngredientIds },
            ingredientCount = toBuy.size,
            route = PlannedRecipeRoute(planned.id),
            look = look,
            photo = photo,
            hasIngredientsAtHome = toBuy.size < planned.recipe?.ingredients.orEmpty().size,
        )
    }

    override fun observeShopping(): Flow<List<HomeShoppingUi>> = observeWithLooks { planned, pantry, look, photo ->
        planned.recipe?.inSize(planned.size)?.let { scaled ->
            HomeShoppingUi(
                itemId = planned.id,
                title = planned.title,
                at = planned.plannedFor,
                look = look,
                ingredients = scaled.recipe.ingredients.map {
                    HomeIngredientUi(it.id, it.name, isChecked = it.id in planned.checkedIngredientIds, RecipeIngredientTexts(scaled, it), isAtHome = it in pantry)
                },
                photo = photo,
            )
        }
    }

    override suspend fun setIngredientChecked(itemId: String, ingredientId: String, isChecked: Boolean) =
        plannedRecipeRepository.setIngredientChecked(itemId, ingredientId, isChecked)

    override suspend fun setAtHome(itemId: String, ingredientId: String, isAtHome: Boolean) {
        val planned = plannedRecipeRepository.observePlannedRecipe(itemId).first()
        val name = planned?.recipe?.ingredients.orEmpty().find { it.id == ingredientId }?.name ?: return
        pantryRepository.setAtHome(name, name, isAtHome)
    }

    /** Tags and the picture belong to the recipe and not to its copy. */
    private fun <T : Any> observeWithLooks(transform: (planned: PlannedRecipe, pantry: Pantry, look: PlannedRecipeLook, photo: CroppedPhoto?) -> T?): Flow<List<T>> = combine(
        plannedRecipeRepository.observePlannedRecipes(),
        recipeRepository.observeRecipes(),
        photoRepository.observeRecipePictures(),
        pantryRepository.observePantry(),
    ) { planned, recipes, pictures, pantry ->
        val tags = recipes.associate { it.id to it.tags }
        planned.mapNotNull { transform(it, pantry, PlannedRecipeLook(tags[it.recipeId].orEmpty().look()), pictures.ofSources[it.recipeId]) }
    }
}
