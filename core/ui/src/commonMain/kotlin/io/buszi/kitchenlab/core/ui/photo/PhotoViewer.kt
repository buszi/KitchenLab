package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.model.photo.PhotoCrop
import io.buszi.kitchenlab.core.ui.component.FullScreenDialog
import io.buszi.kitchenlab.core.ui.component.KitchenLabDialog
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_delete
import io.buszi.kitchenlab.core.ui.resources.photo_delete
import io.buszi.kitchenlab.core.ui.resources.photo_delete_confirm
import io.buszi.kitchenlab.core.ui.resources.photo_delete_message
import io.buszi.kitchenlab.core.ui.resources.photo_delete_title
import io.buszi.kitchenlab.core.ui.resources.photo_number
import io.buszi.kitchenlab.core.ui.testing.exposeTestTags
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Whole photos on black, over the whole screen, which can be zoomed. The photo grows out of its place on the screen, which
 * is marked with [opensPhoto], and goes back there with the close button, back or a swipe down. Shows nothing while
 * [state] has no open photo.
 *
 * Photos of several dishes can also be seen all at once in a [PhotoGrid]. It lies below the photo, which then grows out of
 * its place there instead.
 *
 * @param onCrop takes null to show all of the photo again. Null if photos can't be cropped here.
 * @param onDelete null if photos can't be deleted here.
 * @param canDelete asked for each photo of a gallery, where the button is below the photo.
 * @param onAdd the button in the grid that adds photos, or null.
 * @param actions buttons below the photo with the given id.
 */
@Composable
fun PhotoViewer(
    state: PhotoViewerState,
    photos: List<ViewedPhoto>,
    onCrop: ((photoId: String, PhotoCrop?) -> Unit)? = null,
    onDelete: ((photoId: String) -> Unit)? = null,
    canDelete: (photoId: String) -> Boolean = { true },
    onAdd: (() -> Unit)? = null,
    actions: (@Composable (photoId: String) -> Unit)? = null,
) {
    val openId = state.openId
    if (openId != null && photos.isNotEmpty()) OpenPhotoViewer(state, openId, photos, onCrop, onDelete, canDelete, onAdd, actions)
}

@Composable
private fun OpenPhotoViewer(
    state: PhotoViewerState,
    openId: String,
    photos: List<ViewedPhoto>,
    onCrop: ((photoId: String, PhotoCrop?) -> Unit)?,
    onDelete: ((photoId: String) -> Unit)?,
    canDelete: (photoId: String) -> Boolean,
    onAdd: (() -> Unit)?,
    actions: (@Composable (photoId: String) -> Unit)?,
) {
    var isCropping by rememberSaveable { mutableStateOf(false) }
    var isDeleting by rememberSaveable { mutableStateOf(false) }
    // It grows only once, not again after the phone was turned.
    var hasGrown by rememberSaveable { mutableStateOf(false) }
    var isClosing by remember { mutableStateOf(false) }
    // The grid stays once it was opened, and a photo goes back to it.
    var hasGrid by rememberSaveable { mutableStateOf(false) }
    var isPhotoOpen by rememberSaveable { mutableStateOf(true) }
    val grid = remember { PhotoViewerState(null) }
    val gridList = rememberLazyGridState()
    val gridVisibility = remember { Animatable(1f) }
    val places = if (hasGrid) grid else state
    val pages = rememberPagerState(photos.indexOfFirst { it.id == openId }.coerceAtLeast(0)) { photos.size }
    // One less for a moment after the last one was deleted.
    val index = pages.currentPage.coerceIn(photos.indices)
    val current = photos[index]
    val isGallery = current.group != null
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val motion = MaterialTheme.motionScheme
    val spatial = motion.defaultSpatialSpec<Float>()
    val back = motion.defaultSpatialSpec<Offset>()
    val fading = motion.defaultEffectsSpec<Float>()
    val progress = remember { Animatable(if (hasGrown && isPhotoOpen) 1f else 0f) }
    val pull = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    // The sizes of the photos whose files were read, or null if one can't be.
    val loaded = remember { mutableStateMapOf<String, Size?>() }

    val isLoaded = current.id in loaded
    LaunchedEffect(isPhotoOpen, isLoaded) {
        if (!isPhotoOpen || !isLoaded || isClosing) return@LaunchedEffect
        hasGrown = true
        progress.animateTo(1f, spatial)
    }
    LaunchedEffect(current.id, hasGrown, isPhotoOpen, places) { if (hasGrown && isPhotoOpen) places.awayId = current.id }
    DisposableEffect(state) { onDispose { state.awayId = null } }

    /** Back to where the photo came from: the screen below, or the grid. */
    fun closePhoto() {
        if (isClosing) return
        isClosing = true
        scope.launch {
            if (hasGrid) {
                // The grid may have just been opened, or another photo swiped to whose place isn't on the screen yet.
                withFrameNanos {}
                gridList.scrollToItem(gridIndexOf(photos, pages.currentPage))
                withFrameNanos {}
            }
            progress.animateTo(0f, spatial)
            // The photo must be back in its place before this one goes, or there would be neither for a moment.
            (if (hasGrid) grid else state).awayId = null
            withFrameNanos {}
            if (hasGrid) {
                isPhotoOpen = false
                pull.snapTo(Offset.Zero)
                isClosing = false
            } else {
                state.openId = null
            }
        }
    }

    fun openGrid() {
        if (isClosing) return
        hasGrid = true
        state.awayId = null
        closePhoto()
    }

    fun openFromGrid(photoId: String) {
        if (isPhotoOpen || isClosing) return
        scope.launch {
            pages.scrollToPage(photos.indexOfFirst { it.id == photoId }.coerceAtLeast(0))
            // It grows once it can be drawn again.
            loaded.remove(photoId)
            isPhotoOpen = true
        }
    }

    fun closeGrid() {
        if (isClosing) return
        isClosing = true
        scope.launch {
            gridVisibility.animateTo(0f, fading)
            state.openId = null
        }
    }

    fun endPull(speed: Velocity) = with(density) {
        if (pull.value.y > CLOSING_PULL.toPx() || speed.y > CLOSING_SPEED.toPx()) closePhoto() else scope.launch { pull.animateTo(Offset.Zero, back) }
    }

    FullScreenDialog(onDismissRequest = { if (isPhotoOpen) closePhoto() else closeGrid() }, isOverlay = true) {
        Box(Modifier.exposeTestTags()) {
            if (hasGrid) {
                PhotoGrid(
                    photos = photos,
                    state = grid,
                    list = gridList,
                    onOpen = ::openFromGrid,
                    onAdd = onAdd,
                    onDismiss = ::closeGrid,
                    // What the photo covers isn't there for screen readers and tests.
                    modifier = Modifier.graphicsLayer { alpha = gridVisibility.value }.then(if (isPhotoOpen) Modifier.clearAndSetSemantics {} else Modifier),
                )
            }
            if (isPhotoOpen) {
                PhotoViewerContent(
                    index = index,
                    count = photos.size,
                    photo = current,
                    onOpenGrid = if (photos.size > 1 && isGallery) ::openGrid else null,
                    onCrop = if (onCrop != null) ({ isCropping = true }) else null,
                    onDelete = if (onDelete != null && !isGallery) ({ isDeleting = true }) else null,
                    onDismiss = ::closePhoto,
                    visibility = { progress.value.coerceIn(0f, 1f) * (1 - pull.value.y / with(density) { CLEARING_PULL.toPx() }).coerceIn(0f, 1f) },
                    // Keeps touches from the grid.
                    modifier = Modifier.pointerInput(Unit) {},
                    actions = actions?.let {
                        {
                            it(current.id)
                            if (isGallery && onDelete != null && canDelete(current.id)) PhotoButton(stringResource(Res.string.photo_delete), { isDeleting = true }, "btn_delete_photo")
                        }
                    },
                ) { modifier ->
                    HorizontalPager(
                        state = pages,
                        modifier = modifier
                            .growing(places, { current.id }, { loaded[current.id] }, { progress.value }, { pull.value })
                            .testTag("photo_pages"),
                        // The next one is there as soon as it is swiped to.
                        beyondViewportPageCount = 1,
                        key = { photos.getOrNull(it)?.id ?: it },
                    ) { page ->
                        val photo = photos.getOrNull(page) ?: return@HorizontalPager
                        val zoom = remember(photo) { PhotoZoomState(scope, spatial) }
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
                            WholePhotoImage(photo.photo, stringResource(Res.string.photo_number, page + 1, photos.size), { loaded[photo.id] = it }, Modifier.fillMaxSize().zoomed(zoom))
                        }
                    }
                }
            }
        }
    }
    if (isCropping && onCrop != null) {
        CropEditor(
            photo = current.photo,
            onSave = {
                isCropping = false
                if (it != current.photo.crop) onCrop(current.id, it)
            },
            onDismiss = { isCropping = false },
        )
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

/** Pulled down by this much, a photo closes when it is let go. */
private val CLOSING_PULL = 120.dp

/** In a second. */
private val CLOSING_SPEED = 800.dp

/** The screen below shows completely after this much. */
private val CLEARING_PULL = 480.dp
