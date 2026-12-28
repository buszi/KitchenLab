package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.photo.CroppedPhoto
import io.buszi.kitchenlab.core.model.photo.PhotoDish
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_close
import io.buszi.kitchenlab.core.ui.resources.photo_all
import io.buszi.kitchenlab.core.ui.resources.photo_close
import io.buszi.kitchenlab.core.ui.resources.photo_open
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * All photos at once on black, below the date and rating of the dish they show.
 *
 * @param state remembers where each photo lies, to open from there.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PhotoGrid(
    photos: List<ViewedPhoto>,
    state: PhotoViewerState,
    list: LazyGridState,
    onOpen: (photoId: String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().background(Color.Black).safeDrawingPadding()) {
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onDismiss, IconButtonDefaults.shapes(), Modifier.testTag("btn_close_photos"), colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)) {
                Icon(painterResource(Res.drawable.ic_close), stringResource(Res.string.photo_close))
            }
            Text(
                text = stringResource(Res.string.photo_all),
                modifier = Modifier.padding(start = 8.dp).semantics { heading() },
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
            )
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(104.dp),
            modifier = Modifier.weight(1f).testTag("photo_grid"),
            state = list,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            photos.forEachIndexed { index, photo ->
                val dish = photo.dish
                if (dish != null && photos.startsDish(index)) {
                    item(key = "dish_${dish.id}", span = { GridItemSpan(maxLineSpan) }) { PhotoDishRow(dish, Modifier.padding(top = 12.dp)) }
                }
                item(key = photo.id) {
                    PhotoImage(
                        photo = photo.photo,
                        contentDescription = stringResource(Res.string.photo_open, index + 1),
                        modifier = Modifier.aspectRatio(1f).opensPhoto(state, photo.id, MaterialTheme.shapes.large, onOpen).testTag("grid_photo_${index + 1}"),
                    )
                }
            }
        }
    }
}

/** Where a photo is among the items of the grid, which also has a row for each dish. */
internal fun gridIndexOf(photos: List<ViewedPhoto>, photoIndex: Int): Int = photoIndex + (0..photoIndex).count(photos::startsDish)

private fun List<ViewedPhoto>.startsDish(index: Int): Boolean {
    val dish = getOrNull(index)?.dish ?: return false
    return dish.id != getOrNull(index - 1)?.dish?.id
}

@PreviewLightDark
@Composable
private fun PhotoGridPreview() {
    val dishes = listOf(PhotoDish("1", Instant.parse("2026-12-26T18:00:00Z"), 4), PhotoDish("2", Instant.parse("2026-11-08T18:00:00Z"), null))
    val photos = List(6) { ViewedPhoto("$it", CroppedPhoto(""), dishes[it / 4]) }
    PreviewSurface { PhotoGrid(photos, rememberPhotoViewerState(), rememberLazyGridState(), {}, {}) }
}
