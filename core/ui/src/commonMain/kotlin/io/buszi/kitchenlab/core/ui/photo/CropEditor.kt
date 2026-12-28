package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.safeGestures
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImagePainter
import coil3.compose.LocalPlatformContext
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import io.buszi.kitchenlab.core.model.photo.CroppedPhoto
import io.buszi.kitchenlab.core.model.photo.PhotoCrop
import io.buszi.kitchenlab.core.ui.component.FullScreenDialog
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.crop_classic
import io.buszi.kitchenlab.core.ui.resources.crop_frame
import io.buszi.kitchenlab.core.ui.resources.crop_free
import io.buszi.kitchenlab.core.ui.resources.crop_header
import io.buszi.kitchenlab.core.ui.resources.crop_icon
import io.buszi.kitchenlab.core.ui.resources.crop_square
import io.buszi.kitchenlab.core.ui.resources.crop_title
import io.buszi.kitchenlab.core.ui.resources.crop_turn
import io.buszi.kitchenlab.core.ui.resources.crop_whole
import io.buszi.kitchenlab.core.ui.resources.crop_wide
import io.buszi.kitchenlab.core.ui.resources.ic_close
import io.buszi.kitchenlab.core.ui.resources.ic_rotate_right
import io.buszi.kitchenlab.core.ui.resources.photo_close
import io.buszi.kitchenlab.core.ui.resources.result_save
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Chooses which part of a photo is shown, over the whole screen. Always starts with the whole photo and a frame around what
 * is shown now, since the file has all of it.
 *
 * @param onSave takes null if all of the photo is to be shown.
 */
@Composable
internal fun CropEditor(photo: CroppedPhoto, onSave: (PhotoCrop?) -> Unit, onDismiss: () -> Unit) {
    var crop by rememberSaveable(stateSaver = PhotoCropSaver) { mutableStateOf(photo.crop ?: PhotoCrop()) }
    var shape by rememberSaveable { mutableStateOf(CropShape.FREE) }
    val context = LocalPlatformContext.current
    val request = remember(photo.path) { ImageRequest.Builder(context).data(photo.path).size(coil3.size.Size.ORIGINAL).build() }
    val state by rememberAsyncImagePainter(request).state.collectAsState()
    val visibility = remember { Animatable(0f) }
    val spec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { visibility.animateTo(1f, spec) }

    fun close(onClosed: () -> Unit) {
        scope.launch {
            visibility.animateTo(0f, spec)
            onClosed()
        }
    }
    FullScreenDialog(onDismissRequest = { close(onDismiss) }, isOverlay = true) {
        CropEditorContent(
            photo = (state as? AsyncImagePainter.State.Success)?.painter,
            crop = crop,
            shape = shape,
            onChange = { newCrop, newShape ->
                crop = newCrop
                shape = newShape
            },
            onSave = { close { onSave(crop.orNull()) } },
            onDismiss = { close(onDismiss) },
            modifier = Modifier.exposeTestTags().graphicsLayer { alpha = visibility.value },
        )
    }
}

/** @param photo null while it is loading. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CropEditorContent(
    photo: Painter?,
    crop: PhotoCrop,
    shape: CropShape,
    onChange: (PhotoCrop, CropShape) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().background(Color.Black).safeDrawingPadding()) {
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onDismiss, IconButtonDefaults.shapes(), Modifier.testTag("btn_close_crop"), colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)) {
                Icon(painterResource(Res.drawable.ic_close), stringResource(Res.string.photo_close))
            }
            Text(
                text = stringResource(Res.string.crop_title),
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp).semantics { heading() },
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
            )
            TextButton(
                onClick = { onChange(PhotoCrop(), CropShape.FREE) },
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.heightIn(min = 48.dp).testTag("btn_whole_photo"),
                enabled = !crop.isWhole,
                colors = ButtonDefaults.textButtonColors(contentColor = Color.White, disabledContentColor = Color.White.copy(alpha = 0.38f)),
            ) {
                Text(stringResource(Res.string.crop_whole))
            }
        }
        BoxWithConstraints(Modifier.weight(1f)) {
            val frame: @Composable (Modifier) -> Unit = { place ->
                if (photo != null) CropFrame(photo, crop, shape, { onChange(it, shape) }, place)
            }
            val controls: @Composable (Modifier) -> Unit = { place -> CropControls(photo, crop, shape, onChange, onSave, place) }
            if (maxWidth > maxHeight) {
                Row(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f)) { frame(Modifier.fillMaxSize()) }
                    controls(Modifier.width(320.dp).verticalScroll(rememberScrollState()))
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f)) { frame(Modifier.fillMaxSize()) }
                    controls(Modifier.fillMaxWidth())
                }
            }
        }
    }
}

/** The whole photo, darker outside of the frame, which can be moved and pulled at its corners and edges. */
@Composable
private fun CropFrame(photo: Painter, crop: PhotoCrop, shape: CropShape, onChange: (PhotoCrop) -> Unit, modifier: Modifier) {
    val currentCrop by rememberUpdatedState(crop)
    val currentShape by rememberUpdatedState(shape)
    val change by rememberUpdatedState(onChange)
    val description = stringResource(Res.string.crop_frame)
    Box(
        modifier
            // Pulling an edge must not go back.
            .windowInsetsPadding(WindowInsets.safeGestures.only(WindowInsetsSides.Horizontal))
            // Also around the photo, since a finger rarely hits its edge exactly.
            .pointerInput(photo) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val margin = FRAME_MARGIN.toPx()
                    val start = currentCrop
                    val whole = wholePhotoIn(Size(size.width - 2 * margin, size.height - 2 * margin), start.turnedSize(photo.sizeOrSquare()))
                    val ratio = currentShape.ratioIn(start, photo)
                    val handle = cropHandleAt(down.position - Offset(margin, margin), start.frameIn(whole), hasEdges = ratio == null, reach = REACH.toPx()) ?: return@awaitEachGesture
                    down.consume()
                    val smallest = Size((SMALLEST_FRAME.toPx() / whole.width).coerceAtMost(1f), (SMALLEST_FRAME.toPx() / whole.height).coerceAtMost(1f))
                    drag(down.id) { finger ->
                        finger.consume()
                        val moved = finger.position - down.position
                        change(start.dragged(handle, Offset(moved.x / whole.width, moved.y / whole.height), smallest, ratio))
                    }
                }
            }
            .padding(FRAME_MARGIN)
            .semantics { contentDescription = description }
            .testTag("crop_photo")
            .drawBehind {
                val whole = wholePhotoIn(size, crop.turnedSize(photo.sizeOrSquare()))
                val frame = crop.frameIn(whole)
                translate(whole.left, whole.top) { with(CroppedPainter(photo, PhotoCrop(quarterTurns = crop.quarterTurns))) { draw(whole.size) } }
                clipRect(frame.left, frame.top, frame.right, frame.bottom, ClipOp.Difference) { drawRect(Color.Black.copy(alpha = 0.6f)) }
                drawFrame(frame, hasEdges = shape == CropShape.FREE)
            },
    )
}

private fun DrawScope.drawFrame(frame: Rect, hasEdges: Boolean) {
    val thin = 1.dp.toPx()
    for (third in 1..2) {
        val x = frame.left + frame.width * third / 3
        val y = frame.top + frame.height * third / 3
        drawLine(Color.White.copy(alpha = 0.5f), Offset(x, frame.top), Offset(x, frame.bottom), thin)
        drawLine(Color.White.copy(alpha = 0.5f), Offset(frame.left, y), Offset(frame.right, y), thin)
    }
    drawRect(Color.White, frame.topLeft, frame.size, style = Stroke(2.dp.toPx()))
    val radius = 8.dp.toPx()
    for (handle in CropHandle.entries) {
        if (handle == CropHandle.MIDDLE || !hasEdges && !handle.isCorner) continue
        drawCircle(Color.White, radius, frame.center + Offset(handle.x * frame.width / 2, handle.y * frame.height / 2))
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CropControls(photo: Painter?, crop: PhotoCrop, shape: CropShape, onChange: (PhotoCrop, CropShape) -> Unit, onSave: () -> Unit, modifier: Modifier) {
    Column(modifier.padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            val shown = remember(photo, crop) { photo?.let { CroppedPainter(it, crop) } }
            CropPreview(shown, stringResource(Res.string.crop_header), Modifier.height(64.dp).aspectRatio(16f / 9).clip(MaterialTheme.shapes.large).testTag("crop_preview_header"))
            CropPreview(shown, stringResource(Res.string.crop_icon), Modifier.size(64.dp).clip(MaterialShapes.Cookie9Sided.toShape()).testTag("crop_preview_icon"))
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    val turned = crop.turned()
                    val ratio = photo?.let { shape.ratioIn(turned, it) }
                    onChange(if (ratio == null) turned else turned.shapedTo(ratio), shape)
                },
                shapes = IconButtonDefaults.shapes(),
                modifier = Modifier.size(56.dp).testTag("btn_turn_photo"),
                enabled = photo != null,
                colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White),
            ) {
                Icon(painterResource(Res.drawable.ic_rotate_right), stringResource(Res.string.crop_turn))
            }
            for (option in CropShape.entries) {
                PhotoChoiceButton(
                    text = stringResource(option.text),
                    isChosen = option == shape,
                    onChoose = {
                        val ratio = photo?.let { option.ratioIn(crop, it) }
                        onChange(if (ratio == null || option == shape) crop else crop.shapedTo(ratio), option)
                    },
                    testTag = "btn_crop_${option.name.lowercase()}",
                )
            }
        }
        Button(
            onClick = onSave,
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).heightIn(min = 56.dp).testTag("btn_save_crop"),
            enabled = photo != null,
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
        ) {
            Text(stringResource(Res.string.result_save))
        }
    }
}

/** How the photo will look somewhere in the app. */
@Composable
private fun CropPreview(shown: Painter?, text: String, modifier: Modifier) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier.background(Color.DarkGray)) {
            if (shown != null) Image(shown, contentDescription = null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
        Text(text, color = Color.White, style = MaterialTheme.typography.labelMedium)
    }
}

private val CropShape.text
    get() = when (this) {
        CropShape.FREE -> Res.string.crop_free
        CropShape.WIDE -> Res.string.crop_wide
        CropShape.CLASSIC -> Res.string.crop_classic
        CropShape.SQUARE -> Res.string.crop_square
    }

/** The ratio in fractions of the turned photo, or null for any. */
private fun CropShape.ratioIn(crop: PhotoCrop, photo: Painter): Float? {
    val size = crop.turnedSize(photo.sizeOrSquare())
    return ratio?.let { it * size.height / size.width }
}

private fun Painter.sizeOrSquare(): Size = intrinsicSize.takeIf { it.isSpecified && !it.isEmpty() } ?: Size(1f, 1f)

/** How far from an edge a finger still holds it. */
private val REACH = 28.dp

private val SMALLEST_FRAME = 72.dp

/** Free space around the whole photo. */
private val FRAME_MARGIN = 16.dp

@PreviewLightDark
@Composable
private fun CropEditorPreview() {
    PreviewSurface { CropEditorContent(ColorPainter(Color(0xFFB5651D)), PhotoCrop(0.1f, 0.3f, 0.9f, 0.75f), CropShape.WIDE, { _, _ -> }, {}, {}) }
}
