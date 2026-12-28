package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.photo.GalleryPhoto
import io.buszi.kitchenlab.core.model.photo.PhotoChange
import io.buszi.kitchenlab.core.model.photo.PhotoDish
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.photo_open_dish
import io.buszi.kitchenlab.core.ui.resources.photo_open_picture
import kotlin.time.Instant
import org.jetbrains.compose.resources.stringResource

/**
 * The picture of a recipe or plan on top of its header card, as wide as the card, whose corners are `extraLarge`. A tap
 * opens it full screen, together with the photos of every time it was made and its own. Shows nothing without photos.
 *
 * @param ownText the caption of photos of the recipe or plan itself.
 * @param pictureText the button that makes another photo the picture.
 * @param onOpenDish opens what a photo shows in the archive.
 * @param onAdd adds photos to the recipe or plan itself, or null for what was copied from it. Its own can't be deleted there either.
 */
@Composable
fun HeaderPhoto(
    gallery: List<GalleryPhoto>,
    pictureText: String,
    ownText: String,
    onChange: (PhotoChange) -> Unit,
    onOpenDish: (dishId: String) -> Unit,
    modifier: Modifier = Modifier,
    onAdd: (() -> Unit)? = null,
) {
    val picture = gallery.find { it.isPicture } ?: return
    val viewer = rememberPhotoViewerState()
    val shape = MaterialTheme.shapes.extraLarge.copy(bottomStart = ZeroCornerSize, bottomEnd = ZeroCornerSize)
    // Another picture has another place to go back to.
    key(picture.id) {
        PhotoImage(
            photo = picture.cropped,
            contentDescription = stringResource(Res.string.photo_open_picture),
            modifier = modifier.fillMaxWidth().aspectRatio(16f / 9).opensPhoto(viewer, picture.id, shape).testTag("header_photo"),
        )
    }
    PhotoViewer(
        state = viewer,
        photos = gallery.map { ViewedPhoto(it.id, it.cropped, it.dish, caption = if (it.dish == null) ownText else null) },
        onCrop = { id, crop -> onChange(PhotoChange.Crop(id, crop)) },
        onDelete = { onChange(PhotoChange.Delete(it)) },
        canDelete = { id -> onAdd != null && gallery.any { it.id == id && it.dish == null } },
        onAdd = onAdd?.let {
            {
                viewer.close()
                it()
            }
        },
    ) { photoId ->
        val photo = gallery.find { it.id == photoId } ?: return@PhotoViewer
        // A single photo is the picture anyway.
        if (gallery.size > 1) PhotoChoiceButton(pictureText, photo.isPicture, { onChange(PhotoChange.MakePicture(photoId)) }, "btn_use_photo")
        photo.dish?.let { dish ->
            PhotoButton(
                text = stringResource(Res.string.photo_open_dish),
                onClick = {
                    viewer.close()
                    onOpenDish(dish.id)
                },
                testTag = "btn_open_dish",
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun HeaderPhotoPreview() {
    PreviewSurface {
        Surface(Modifier.padding(16.dp), MaterialTheme.shapes.extraLarge, MaterialTheme.colorScheme.primaryContainer) {
            Column {
                HeaderPhoto(listOf(GalleryPhoto("1", "", isPicture = true, PhotoDish("1", Instant.fromEpochSeconds(0), null))), "Recipe photo", "Added to the recipe", {}, {})
                Text("Barley with squash", Modifier.padding(20.dp), style = MaterialTheme.typography.headlineMedium)
            }
        }
    }
}
