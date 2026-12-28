package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.photo_open_picture
import org.jetbrains.compose.resources.stringResource

/** The picture of a recipe or plan on top of its header card, as wide as the card, whose corners are `extraLarge`. A tap opens it full screen. */
@Composable
fun HeaderPhoto(path: String, modifier: Modifier = Modifier) {
    val viewer = rememberPhotoViewerState()
    val shape = MaterialTheme.shapes.extraLarge.copy(bottomStart = ZeroCornerSize, bottomEnd = ZeroCornerSize)
    PhotoImage(path, stringResource(Res.string.photo_open_picture), modifier.fillMaxWidth().aspectRatio(16f / 9).opensPhoto(viewer, path, shape).testTag("header_photo"))
    PhotoViewer(viewer, listOf(ViewedPhoto(path, path)))
}

@PreviewLightDark
@Composable
private fun HeaderPhotoPreview() {
    PreviewSurface {
        Surface(Modifier.padding(16.dp), MaterialTheme.shapes.extraLarge, MaterialTheme.colorScheme.primaryContainer) {
            Column {
                HeaderPhoto("")
                Text("Barley with squash", Modifier.padding(20.dp), style = MaterialTheme.typography.headlineMedium)
            }
        }
    }
}
