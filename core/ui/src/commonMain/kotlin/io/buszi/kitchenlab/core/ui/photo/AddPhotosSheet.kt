package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.model.photo.PhotoCopy
import io.buszi.kitchenlab.core.ui.component.KitchenLabSheet
import io.buszi.kitchenlab.core.ui.component.SheetButton
import io.buszi.kitchenlab.core.ui.component.SheetContent
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_add_photo
import io.buszi.kitchenlab.core.ui.resources.photo_add
import io.buszi.kitchenlab.core.ui.resources.photo_add_confirm
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Adds photos to a recipe or plan itself. Keep it in the composition while it is closed: it takes what the camera returns,
 * and remembers the photos after a stray swipe.
 *
 * @param message what they are added to.
 */
@Composable
fun AddPhotosSheet(isOpen: Boolean, message: String, onAdd: (List<PhotoCopy>) -> Unit, onDismiss: () -> Unit) {
    var round by rememberSaveable { mutableIntStateOf(0) }
    var isAdded by rememberSaveable { mutableStateOf(false) }
    // Starts empty after photos were added, but only once it opens again, so that nothing jumps while it slides away.
    LaunchedEffect(isOpen) {
        if (isOpen && isAdded) {
            round++
            isAdded = false
        }
    }
    val draft = key(round) { rememberPhotoDraft(emptyList()) } ?: return
    val files = LocalPhotoFiles.current ?: return
    KitchenLabSheet(isOpen, onDismiss) {
        AddPhotosContent(message, draft, files::pathOf) {
            isAdded = true
            onAdd(draft.photos)
        }
    }
}

@Composable
private fun AddPhotosContent(message: String, draft: PhotoDraft, pathOf: (photoId: String) -> String, onAdd: () -> Unit) {
    SheetContent(painterResource(Res.drawable.ic_add_photo), stringResource(Res.string.photo_add), message = message) {
        PhotoInput(draft, pathOf)
        // A photo still being copied would be left behind.
        SheetButton(stringResource(Res.string.photo_add_confirm), onAdd, "btn_confirm_add_photos", enabled = draft.photos.isNotEmpty() && draft.loadingCount == 0)
    }
}

@PreviewLightDark
@Composable
private fun AddPhotosPreview() {
    val draft = PhotoDraft(listOf(PhotoCopy("1")), 0, null, {}, {}, {}, { _, _ -> })
    PreviewSurface { AddPhotosContent("For the recipe itself, even if you haven’t cooked it yet.", draft, { "" }, {}) }
}
