package io.buszi.kitchenlab.core.ui.archive

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.photo.DishPhoto
import io.buszi.kitchenlab.core.model.photo.PhotoChange
import io.buszi.kitchenlab.core.ui.archive.model.ArchivePhotosUi
import io.buszi.kitchenlab.core.ui.component.ButtonIcon
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_check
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
    if (photos.all.size > 1) ChoiceButton(stringResource(Res.string.photo_main), photo.isMain, { onChange(PhotoChange.MakeMain(photoId)) }, "btn_main_photo")
    if (photos.hasSource) ChoiceButton(pictureText, photo.isPicture, { onChange(PhotoChange.MakePicture(photoId)) }, "btn_use_photo")
}

/** Another photo is chosen by going to it, so tapping a chosen one doesn't take the choice away. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ChoiceButton(text: String, isChosen: Boolean, onChoose: () -> Unit, testTag: String) {
    ToggleButton(
        checked = isChosen,
        onCheckedChange = { onChoose() },
        modifier = Modifier.heightIn(min = 56.dp).testTag(testTag),
        // The same in both themes, since the background is.
        colors = ToggleButtonDefaults.colors(
            containerColor = Color.Black,
            contentColor = Color.White,
            checkedContainerColor = Color.White,
            checkedContentColor = Color.Black,
        ),
        border = BorderStroke(1.dp, Color.White),
    ) {
        if (isChosen) ButtonIcon(Res.drawable.ic_check)
        Text(text)
    }
}

@PreviewLightDark
@Composable
private fun PhotoChoicesPreview() {
    val photos = List(2) { DishPhoto("$it", "", isMain = it == 1, isPicture = it == 0) }
    PreviewSurface { Column(Modifier.background(Color.Black)) { PhotoChoices(ArchivePhotosUi(photos, hasSource = true), "0", "Recipe photo", {}) } }
}
