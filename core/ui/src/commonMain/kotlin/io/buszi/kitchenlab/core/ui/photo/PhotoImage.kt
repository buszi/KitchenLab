package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import coil3.compose.LocalPlatformContext
import coil3.compose.rememberConstraintsSizeResolver
import coil3.decode.DataSource
import coil3.request.ImageRequest
import coil3.size.Dimension
import coil3.size.SizeResolver
import io.buszi.kitchenlab.core.model.photo.CroppedPhoto
import io.buszi.kitchenlab.core.model.photo.PhotoCrop
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import kotlin.math.ceil
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * What a crop leaves of a photo from a file, loaded in the background in the size of [modifier], which must not depend on the
 * photo. It fades in, unless it was loaded before. If its file comes from the server only later, it appears then.
 *
 * @param background shown until then, and if the file can't be read.
 */
@Composable
fun PhotoImage(
    photo: CroppedPhoto,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    background: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
) {
    val (path, crop) = photo
    val fade = remember(path) { Animatable(0f) }
    var isCached by remember(path) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val spec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    Box(modifier.background(background)) {
        // Loads again only as a new image.
        key(isReceived(path), crop) {
            val space = rememberConstraintsSizeResolver()
            AsyncImage(
                model = if (crop == null) path else rememberCroppedRequest(path, crop, space),
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize().graphicsLayer { alpha = if (isCached) 1f else fade.value }.then(space),
                transform = rememberCropping(crop),
                onState = { state ->
                    if (state !is AsyncImagePainter.State.Success) return@AsyncImage
                    if (state.result.dataSource == DataSource.MEMORY_CACHE) isCached = true else scope.launch { fade.animateTo(1f, spec) }
                },
                contentScale = contentScale,
            )
        }
    }
}

/**
 * All that a crop leaves of a photo, in its full size, so that it stays sharp when it is zoomed. It doesn't fade in.
 *
 * @param onLoad is given the size of what is shown of the photo, or null if its file can't be read.
 */
@Composable
internal fun WholePhotoImage(photo: CroppedPhoto, contentDescription: String?, onLoad: (Size?) -> Unit, modifier: Modifier = Modifier) {
    val (path, crop) = photo
    val context = LocalPlatformContext.current
    val request = remember(path) { ImageRequest.Builder(context).data(path).size(coil3.size.Size.ORIGINAL).build() }
    key(isReceived(path), crop) {
        AsyncImage(
            model = request,
            contentDescription = contentDescription,
            modifier = modifier,
            transform = rememberCropping(crop),
            onState = { state ->
                if (state is AsyncImagePainter.State.Success) {
                    onLoad((crop ?: PhotoCrop()).shownSize(Size(state.result.image.width.toFloat(), state.result.image.height.toFloat())))
                }
                if (state is AsyncImagePainter.State.Error) onLoad(null)
            },
            contentScale = ContentScale.Fit,
        )
    }
}

/** Loads more pixels than the place has, because only a part of them is shown there. */
@Composable
private fun rememberCroppedRequest(path: String, crop: PhotoCrop, space: SizeResolver): ImageRequest {
    val context = LocalPlatformContext.current
    return remember(context, path, crop, space) {
        val size = SizeResolver {
            val (width, height) = space.size()
            if (width !is Dimension.Pixels || height !is Dimension.Pixels) return@SizeResolver coil3.size.Size.ORIGINAL
            val toLoad = crop.sizeToLoad(Size(width.px.toFloat(), height.px.toFloat()))
            coil3.size.Size(ceil(toLoad.width).toInt(), ceil(toLoad.height).toInt())
        }
        ImageRequest.Builder(context).data(path).size(size).build()
    }
}

@Composable
private fun rememberCropping(crop: PhotoCrop?): (AsyncImagePainter.State) -> AsyncImagePainter.State = remember(crop) {
    { state -> if (crop != null && state is AsyncImagePainter.State.Success) state.copy(painter = CroppedPainter(state.painter, crop)) else state }
}

/** Whether the photo came from the server since the app was started. */
@Composable
private fun isReceived(path: String): Boolean {
    val receivedPaths = LocalPhotoFiles.current?.receivedPaths ?: return false
    val isReceived = remember(receivedPaths, path) { receivedPaths.map { path in it }.distinctUntilChanged() }
    return isReceived.collectAsState(path in receivedPaths.value).value
}

/** Previews can't read files, so this shows the background. */
@PreviewLightDark
@Composable
private fun PhotoImagePreview() {
    PreviewSurface { PhotoImage(CroppedPhoto(""), null, Modifier.size(120.dp).clip(MaterialTheme.shapes.large)) }
}
