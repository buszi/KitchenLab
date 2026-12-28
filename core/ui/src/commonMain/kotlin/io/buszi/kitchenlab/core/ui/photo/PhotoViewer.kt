package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.component.FullScreenDialog
import io.buszi.kitchenlab.core.ui.component.KitchenLabDialog
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_close
import io.buszi.kitchenlab.core.ui.resources.ic_delete
import io.buszi.kitchenlab.core.ui.resources.photo_close
import io.buszi.kitchenlab.core.ui.resources.photo_delete
import io.buszi.kitchenlab.core.ui.resources.photo_delete_confirm
import io.buszi.kitchenlab.core.ui.resources.photo_delete_message
import io.buszi.kitchenlab.core.ui.resources.photo_delete_title
import io.buszi.kitchenlab.core.ui.resources.photo_number
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Whole photos on black, over the whole screen, which can be zoomed. The photo grows out of its place on the screen, which
 * is marked with [opensPhoto], and goes back there with the close button, back or a swipe down. Shows nothing while
 * [state] has no open photo.
 *
 * @param onDelete null if photos can't be deleted here.
 * @param actions buttons below the photo with the given id.
 */
@Composable
fun PhotoViewer(
    state: PhotoViewerState,
    photos: List<ViewedPhoto>,
    onDelete: ((photoId: String) -> Unit)? = null,
    actions: (@Composable (photoId: String) -> Unit)? = null,
) {
    val openId = state.openId
    if (openId != null && photos.isNotEmpty()) OpenPhotoViewer(state, openId, photos, onDelete, actions)
}

@Composable
private fun OpenPhotoViewer(
    state: PhotoViewerState,
    openId: String,
    photos: List<ViewedPhoto>,
    onDelete: ((photoId: String) -> Unit)?,
    actions: (@Composable (photoId: String) -> Unit)?,
) {
    var isDeleting by rememberSaveable { mutableStateOf(false) }
    // It grows only once, not again after the phone was turned.
    var hasGrown by rememberSaveable { mutableStateOf(false) }
    var isClosing by remember { mutableStateOf(false) }
    val pages = rememberPagerState(photos.indexOfFirst { it.id == openId }.coerceAtLeast(0)) { photos.size }
    // One less for a moment after the last one was deleted.
    val index = pages.currentPage.coerceIn(photos.indices)
    val current = photos[index]
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val motion = MaterialTheme.motionScheme
    val spatial = motion.defaultSpatialSpec<Float>()
    val back = motion.defaultSpatialSpec<Offset>()
    val progress = remember { Animatable(if (hasGrown) 1f else 0f) }
    val pull = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    // The sizes of the photos whose files were read, or null if one can't be.
    val loaded = remember { mutableStateMapOf<String, Size?>() }

    val isLoaded = current.id in loaded
    LaunchedEffect(isLoaded) {
        if (!isLoaded || isClosing) return@LaunchedEffect
        hasGrown = true
        progress.animateTo(1f, spatial)
    }
    LaunchedEffect(current.id, hasGrown) { if (hasGrown) state.awayId = current.id }
    DisposableEffect(state) { onDispose { state.awayId = null } }

    fun close() {
        if (isClosing) return
        isClosing = true
        scope.launch {
            progress.animateTo(0f, spatial)
            // The photo must be back in its place before this one goes, or there would be neither for a moment.
            state.awayId = null
            withFrameNanos {}
            state.openId = null
        }
    }

    fun endPull(speed: Velocity) = with(density) {
        if (pull.value.y > CLOSING_PULL.toPx() || speed.y > CLOSING_SPEED.toPx()) close() else scope.launch { pull.animateTo(Offset.Zero, back) }
    }

    FullScreenDialog(::close, isOverlay = true) {
        PhotoViewerContent(
            index = index,
            count = photos.size,
            onDelete = if (onDelete != null) ({ isDeleting = true }) else null,
            onDismiss = ::close,
            visibility = { progress.value.coerceIn(0f, 1f) * (1 - pull.value.y / with(density) { CLEARING_PULL.toPx() }).coerceIn(0f, 1f) },
            modifier = Modifier.exposeTestTags(),
            actions = actions?.let { { it(current.id) } },
        ) { modifier ->
            HorizontalPager(
                state = pages,
                modifier = modifier
                    .growing(state, { current.id }, { loaded[current.id] }, { progress.value }, { pull.value })
                    .testTag("photo_pages"),
                // The next one is there as soon as it is swiped to.
                beyondViewportPageCount = 1,
                key = { photos.getOrNull(it)?.id ?: it },
            ) { page ->
                val photo = photos.getOrNull(page) ?: return@HorizontalPager
                val zoom = remember(photo.id) { PhotoZoomState(scope, spatial) }
                if (page != index || isClosing) LaunchedEffect(Unit) { zoom.animateTo(PhotoZoom()) }
                Box(
                    // A zoomed photo mustn't cover the buttons.
                    Modifier.fillMaxSize().clipToBounds().photoGestures(
                        state = zoom,
                        wholeSize = { space -> wholePhotoIn(space, loaded[photo.id]).size },
                        onPull = { if (!isClosing) scope.launch { pull.snapTo(pull.value + it) } },
                        onPullEnd = { endPull(it) },
                    ),
                ) {
                    WholePhotoImage(photo.path, stringResource(Res.string.photo_number, page + 1, photos.size), { loaded[photo.id] = it }, Modifier.fillMaxSize().zoomed(zoom))
                }
            }
        }
    }
    if (isDeleting && onDelete != null) {
        KitchenLabDialog(
            icon = painterResource(Res.drawable.ic_delete),
            title = stringResource(Res.string.photo_delete_title),
            confirmText = stringResource(Res.string.photo_delete_confirm),
            confirmTag = "btn_confirm_delete_photo",
            onConfirm = {
                isDeleting = false
                onDelete(current.id)
            },
            onDismiss = { isDeleting = false },
            isDestructive = true,
        ) {
            Text(stringResource(Res.string.photo_delete_message))
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PhotoViewerContent(
    index: Int,
    count: Int,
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
            Text(
                text = if (count > 1) stringResource(Res.string.photo_number, index + 1, count) else "",
                modifier = Modifier.weight(1f).testTag("photo_number"),
                color = Color.White,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium.tabular(),
            )
            if (onDelete != null) {
                IconButton(onDelete, IconButtonDefaults.shapes(), Modifier.testTag("btn_delete_photo"), colors = colors) {
                    Icon(painterResource(Res.drawable.ic_delete), stringResource(Res.string.photo_delete))
                }
            } else {
                // Keeps the number in the middle.
                Spacer(Modifier.size(Spacing.minTouchTarget))
            }
        }
        pages(Modifier.weight(1f).fillMaxWidth())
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

/** Pulled down by this much, a photo closes when it is let go. */
private val CLOSING_PULL = 120.dp

/** In a second. */
private val CLOSING_SPEED = 800.dp

/** The screen below shows completely after this much. */
private val CLEARING_PULL = 480.dp

@PreviewLightDark
@Composable
private fun PhotoViewerPreview() {
    PreviewSurface { PhotoViewerContent(1, 3, onDelete = {}, onDismiss = {}, visibility = { 1f }) { Box(it.background(Color.DarkGray)) } }
}

@PreviewLightDark
@Composable
private fun SinglePhotoPreview() {
    PreviewSurface { PhotoViewerContent(0, 1, onDelete = null, onDismiss = {}, visibility = { 1f }) { Box(it.background(Color.DarkGray)) } }
}
