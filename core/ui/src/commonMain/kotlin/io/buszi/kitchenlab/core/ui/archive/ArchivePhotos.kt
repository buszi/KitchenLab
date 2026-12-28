package io.buszi.kitchenlab.core.ui.archive

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.photo.DishPhoto
import io.buszi.kitchenlab.core.model.photo.PhotoChange
import io.buszi.kitchenlab.core.ui.archive.model.ArchivePhotosUi
import io.buszi.kitchenlab.core.ui.photo.PhotoImage
import io.buszi.kitchenlab.core.ui.photo.PhotoViewer
import io.buszi.kitchenlab.core.ui.photo.PhotoViewerState
import io.buszi.kitchenlab.core.ui.photo.ViewedPhoto
import io.buszi.kitchenlab.core.ui.photo.opensPhoto
import io.buszi.kitchenlab.core.ui.photo.rememberPhotoViewerState
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.photo_open
import org.jetbrains.compose.resources.stringResource

/**
 * The main photo, large, and the others below it. Tapping one opens it full screen, where it can be changed. Shows nothing
 * without photos.
 *
 * @param pictureText the button that makes a photo the picture of the recipe or plan.
 */
@Composable
fun ArchivePhotos(photos: ArchivePhotosUi, pictureText: String, onChange: (PhotoChange) -> Unit, modifier: Modifier = Modifier) {
    val main = photos.all.find { it.isMain } ?: return
    val viewer = rememberPhotoViewerState()
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OpenablePhoto(main, photos.all.indexOf(main) + 1, MaterialTheme.shapes.extraLarge, viewer, Modifier.fillMaxWidth().aspectRatio(4f / 3), "photo_main")
        if (photos.all.size > 1) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                photos.all.forEachIndexed { index, photo ->
                    if (photo != main) key(photo.id) { OpenablePhoto(photo, index + 1, MaterialTheme.shapes.large, viewer, Modifier.size(80.dp), "photo_${index + 1}") }
                }
            }
        }
    }
    PhotoViewer(
        state = viewer,
        photos = photos.all.map { ViewedPhoto(it.id, it.cropped) },
        onCrop = { id, crop -> onChange(PhotoChange.Crop(id, crop)) },
        onDelete = { onChange(PhotoChange.Delete(it)) },
        // A single photo is the main one anyway.
        actions = if (photos.all.size > 1 || photos.hasSource) ({ photoId -> PhotoChoices(photos, photoId, pictureText, onChange) }) else null,
    )
}

/** @param number counted from 1. */
@Composable
private fun OpenablePhoto(photo: DishPhoto, number: Int, shape: CornerBasedShape, viewer: PhotoViewerState, modifier: Modifier, testTag: String) {
    PhotoImage(photo.cropped, stringResource(Res.string.photo_open, number), modifier.opensPhoto(viewer, photo.id, shape).testTag(testTag))
}

@PreviewLightDark
@Composable
private fun ArchivePhotosPreview() {
    val photos = List(3) { DishPhoto("$it", "", isMain = it == 1, isPicture = it == 0) }
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            ArchivePhotos(ArchivePhotosUi(photos), "", {})
            ArchivePhotos(ArchivePhotosUi(photos.filter { it.isMain }), "", {})
        }
    }
}
