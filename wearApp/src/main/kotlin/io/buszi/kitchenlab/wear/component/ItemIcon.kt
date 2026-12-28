package io.buszi.kitchenlab.wear.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Icon
import io.buszi.kitchenlab.core.watch.WatchIcon

/** Nothing if the phone sent something that can't be drawn. */
@Composable
fun ItemIcon(icon: WatchIcon?, tint: Color, modifier: Modifier = Modifier) {
    val vector = remember(icon) { icon?.toImageVector() } ?: return
    Icon(vector, contentDescription = null, modifier = modifier, tint = tint)
}

private fun WatchIcon.toImageVector(): ImageVector? = try {
    val builder = ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = size, viewportHeight = size)
    paths.forEach { path ->
        builder.addPath(
            pathData = PathParser().parsePathString(path.data).toNodes(),
            pathFillType = if (path.isEvenOdd) PathFillType.EvenOdd else PathFillType.NonZero,
            fill = SolidColor(Color.Black),
        )
    }
    builder.build()
} catch (_: IllegalArgumentException) {
    null
}
