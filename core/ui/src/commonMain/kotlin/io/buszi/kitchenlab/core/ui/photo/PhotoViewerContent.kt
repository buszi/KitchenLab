package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.photo.CroppedPhoto
import io.buszi.kitchenlab.core.model.photo.PhotoDish
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.crop_title
import io.buszi.kitchenlab.core.ui.resources.ic_close
import io.buszi.kitchenlab.core.ui.resources.ic_crop
import io.buszi.kitchenlab.core.ui.resources.ic_delete
import io.buszi.kitchenlab.core.ui.resources.ic_grid
import io.buszi.kitchenlab.core.ui.resources.photo_all
import io.buszi.kitchenlab.core.ui.resources.photo_close
import io.buszi.kitchenlab.core.ui.resources.photo_delete
import io.buszi.kitchenlab.core.ui.resources.photo_number
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * An open photo with what belongs to it.
 *
 * @param photo with what is shown below it if it is in a gallery.
 * @param onOpenGrid null if there are no other photos to see at once.
 * @param visibility how much of everything but the photo is there, from 0 to 1.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PhotoViewerContent(
    index: Int,
    count: Int,
    photo: ViewedPhoto,
    onOpenGrid: (() -> Unit)?,
    onCrop: (() -> Unit)?,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
    visibility: () -> Float,
    modifier: Modifier = Modifier,
    actions: (@Composable () -> Unit)? = null,
    pages: @Composable (Modifier) -> Unit,
) {
    // Everything but the photo comes and goes with it.
    val fading = Modifier.graphicsLayer { alpha = visibility() }
    Column(modifier.fillMaxSize().drawBehind { drawRect(Color.Black, alpha = visibility()) }.safeDrawingPadding()) {
        Row(fading.fillMaxWidth().heightIn(min = 56.dp).padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            val colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)
            IconButton(onDismiss, IconButtonDefaults.shapes(), Modifier.testTag("btn_close_photo"), colors = colors) {
                Icon(painterResource(Res.drawable.ic_close), stringResource(Res.string.photo_close))
            }
            // Keeps the number in the middle.
            if (onCrop != null) Spacer(Modifier.size(Spacing.minTouchTarget))
            Text(
                text = if (count > 1) stringResource(Res.string.photo_number, index + 1, count) else "",
                modifier = Modifier.weight(1f).testTag("photo_number"),
                color = Color.White,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium.tabular(),
            )
            if (onCrop != null) {
                IconButton(onCrop, IconButtonDefaults.shapes(), Modifier.testTag("btn_crop_photo"), colors = colors) {
                    Icon(painterResource(Res.drawable.ic_crop), stringResource(Res.string.crop_title))
                }
            }
            if (onDelete != null) {
                IconButton(onDelete, IconButtonDefaults.shapes(), Modifier.testTag("btn_delete_photo"), colors = colors) {
                    Icon(painterResource(Res.drawable.ic_delete), stringResource(Res.string.photo_delete))
                }
            } else if (onOpenGrid != null) {
                IconButton(onOpenGrid, IconButtonDefaults.shapes(), Modifier.testTag("btn_all_photos"), colors = colors) {
                    Icon(painterResource(Res.drawable.ic_grid), stringResource(Res.string.photo_all))
                }
            } else {
                Spacer(Modifier.size(Spacing.minTouchTarget))
            }
        }
        pages(Modifier.weight(1f).fillMaxWidth())
        if (photo.group != null) PhotoDishRow(photo, fading.fillMaxWidth().padding(start = 16.dp, top = 12.dp, end = 16.dp), Arrangement.Center)
        if (actions != null) {
            FlowRow(
                modifier = fading.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                actions()
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun PhotoViewerPreview() {
    PreviewSurface { PhotoViewerContent(1, 3, ViewedPhoto("1", CroppedPhoto("")), onOpenGrid = null, onCrop = {}, onDelete = {}, onDismiss = {}, visibility = { 1f }) { Box(it.background(Color.DarkGray)) } }
}

@PreviewLightDark
@Composable
private fun GalleryPhotoPreview() {
    PreviewSurface { PhotoViewerContent(0, 3, ViewedPhoto("1", CroppedPhoto(""), PhotoDish("1", Instant.parse("2026-12-26T18:00:00Z"), 4)), onOpenGrid = {}, onCrop = {}, onDelete = null, onDismiss = {}, visibility = { 1f }) { Box(it.background(Color.DarkGray)) } }
}
