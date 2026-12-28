package io.buszi.kitchenlab.core.ui.archive

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.model.photo.DishPhoto
import io.buszi.kitchenlab.core.model.photo.PhotoChange
import io.buszi.kitchenlab.core.ui.archive.model.ArchivePhotosUi
import io.buszi.kitchenlab.core.ui.photo.PhotoChoiceButton
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.photo_main
import org.jetbrains.compose.resources.stringResource

/**
 * What the open photo can stand for.
 *
 * @param pictureText the button that makes it the picture of the recipe or plan.
 */
@Composable
internal fun PhotoChoices(photos: ArchivePhotosUi, photoId: String, pictureText: String, onChange: (PhotoChange) -> Unit) {
    val photo = photos.all.find { it.id == photoId } ?: return
    if (photos.all.size > 1) PhotoChoiceButton(stringResource(Res.string.photo_main), photo.isMain, { onChange(PhotoChange.MakeMain(photoId)) }, "btn_main_photo")
    if (photos.hasSource) PhotoChoiceButton(pictureText, photo.isPicture, { onChange(PhotoChange.MakePicture(photoId)) }, "btn_use_photo")
}

@PreviewLightDark
@Composable
private fun PhotoChoicesPreview() {
    val photos = List(2) { DishPhoto("$it", "", isMain = it == 1, isPicture = it == 0) }
    PreviewSurface { Column(Modifier.background(Color.Black)) { PhotoChoices(ArchivePhotosUi(photos, hasSource = true), "0", "Recipe photo", {}) } }
}
