package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.photo.CroppedPhoto
import io.buszi.kitchenlab.core.model.photo.PhotoCopy
import io.buszi.kitchenlab.core.ui.component.ButtonIcon
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.crop_number
import io.buszi.kitchenlab.core.ui.resources.ic_camera
import io.buszi.kitchenlab.core.ui.resources.ic_close
import io.buszi.kitchenlab.core.ui.resources.ic_crop
import io.buszi.kitchenlab.core.ui.resources.ic_image
import io.buszi.kitchenlab.core.ui.resources.photo_choose
import io.buszi.kitchenlab.core.ui.resources.photo_failed
import io.buszi.kitchenlab.core.ui.resources.photo_no_camera
import io.buszi.kitchenlab.core.ui.resources.photo_open
import io.buszi.kitchenlab.core.ui.resources.photo_remove
import io.buszi.kitchenlab.core.ui.resources.photo_take
import io.buszi.kitchenlab.core.ui.theme.Spacing
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Two ways of adding photos, and those added so far. */
@Composable
internal fun PhotoInput(draft: PhotoDraft, pathOf: (photoId: String) -> String, modifier: Modifier = Modifier) {
    val viewer = rememberPhotoViewerState()
    var croppedId by rememberSaveable { mutableStateOf<String?>(null) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Large text needs the whole width for each button.
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            maxItemsInEachRow = if (LocalDensity.current.fontScale > 1.3f) 1 else 2,
        ) {
            AddButton(stringResource(Res.string.photo_take), Res.drawable.ic_camera, draft.onTake, Modifier.weight(1f).testTag("btn_take_photo"))
            AddButton(stringResource(Res.string.photo_choose), Res.drawable.ic_image, draft.onChoose, Modifier.weight(1f).testTag("btn_choose_photo"))
        }
        if (draft.photos.isNotEmpty() || draft.loadingCount > 0) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                draft.photos.forEachIndexed { index, photo ->
                    key(photo.id) {
                        AddedPhoto(photo.id, CroppedPhoto(pathOf(photo.id), photo.crop), index + 1, viewer, onCrop = { croppedId = photo.id }, onRemove = { draft.onRemove(photo.id) })
                    }
                }
                repeat(draft.loadingCount) { LoadingPhoto() }
            }
        }
        draft.problem?.let { problem ->
            Text(
                text = stringResource(if (problem == PhotoProblem.NO_CAMERA) Res.string.photo_no_camera else Res.string.photo_failed),
                modifier = Modifier.testTag("photo_problem"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
    PhotoViewer(viewer, draft.photos.map { ViewedPhoto(it.id, CroppedPhoto(pathOf(it.id), it.crop)) }, onCrop = draft.onCrop)
    draft.photos.find { it.id == croppedId }?.let { photo ->
        CropEditor(
            photo = CroppedPhoto(pathOf(photo.id), photo.crop),
            onSave = {
                croppedId = null
                draft.onCrop(photo.id, it)
            },
            onDismiss = { croppedId = null },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AddButton(text: String, icon: DrawableResource, onClick: () -> Unit, modifier: Modifier) {
    FilledTonalButton(onClick, ButtonDefaults.shapes(), modifier.heightIn(min = 56.dp), contentPadding = ButtonDefaults.SmallContentPadding) {
        ButtonIcon(icon)
        Text(text)
    }
}

/** @param number counted from 1. */
@Composable
private fun AddedPhoto(id: String, photo: CroppedPhoto, number: Int, viewer: PhotoViewerState, onCrop: () -> Unit, onRemove: () -> Unit) {
    Box(Modifier.testTag("added_photo_$number")) {
        PhotoImage(photo, stringResource(Res.string.photo_open, number), Modifier.size(PHOTO_SIZE).opensPhoto(viewer, id, MaterialTheme.shapes.large).testTag("btn_open_added_photo_$number"))
        CornerButton(Res.drawable.ic_close, stringResource(Res.string.photo_remove, number), onRemove, Alignment.TopEnd, Modifier.testTag("btn_remove_photo_$number"))
        CornerButton(Res.drawable.ic_crop, stringResource(Res.string.crop_number, number), onCrop, Alignment.BottomEnd, Modifier.testTag("btn_crop_photo_$number"))
    }
}

/** Larger than it looks, to be easy to hit. */
@Composable
private fun BoxScope.CornerButton(icon: DrawableResource, text: String, onClick: () -> Unit, corner: Alignment, modifier: Modifier) {
    Box(
        modifier = modifier
            .align(corner)
            .size(Spacing.minTouchTarget)
            .clip(MaterialTheme.shapes.large)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = corner,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = text,
            modifier = Modifier.padding(6.dp).background(MaterialTheme.colorScheme.surfaceContainerLowest, CircleShape).padding(3.dp).size(18.dp),
            tint = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LoadingPhoto() {
    Box(
        modifier = Modifier.size(PHOTO_SIZE).background(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.shapes.large),
        contentAlignment = Alignment.Center,
    ) {
        LoadingIndicator()
    }
}

/** Large enough that the buttons in the corners leave the middle free to open the photo. */
private val PHOTO_SIZE = 112.dp

@PreviewLightDark
@Composable
private fun PhotoInputPreview() {
    PreviewSurface {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            PhotoInput(PhotoDraft(emptyList(), 0, null, {}, {}, {}, { _, _ -> }), pathOf = { "" })
            PhotoInput(PhotoDraft(listOf(PhotoCopy("1"), PhotoCopy("2")), 1, null, {}, {}, {}, { _, _ -> }), pathOf = { "" })
            PhotoInput(PhotoDraft(emptyList(), 0, PhotoProblem.NOT_ADDED, {}, {}, {}, { _, _ -> }), pathOf = { "" })
        }
    }
}
