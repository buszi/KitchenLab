package io.buszi.kitchenlab.feature.recipes.component

import androidx.compose.runtime.Composable
import io.buszi.kitchenlab.core.model.photo.GalleryPhoto
import io.buszi.kitchenlab.core.model.photo.PhotoChange
import io.buszi.kitchenlab.core.ui.photo.HeaderPhoto
import io.buszi.kitchenlab.feature.recipes.resources.Res
import io.buszi.kitchenlab.feature.recipes.resources.photo_of_recipe
import org.jetbrains.compose.resources.stringResource

/** The picture of a recipe for its [RecipeHeader], or null if it has none. */
internal fun recipePhoto(gallery: List<GalleryPhoto>, onChange: (PhotoChange) -> Unit, onOpenArchived: (plannedRecipeId: String) -> Unit): (@Composable () -> Unit)? {
    if (gallery.isEmpty()) return null
    return { HeaderPhoto(gallery, stringResource(Res.string.photo_of_recipe), onChange, onOpenArchived) }
}
