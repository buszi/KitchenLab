package io.buszi.kitchenlab.wear.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import androidx.core.graphics.PathParser
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withScale
import io.buszi.kitchenlab.core.watch.WatchIcon

private const val SIZE = 64

/** @return null if the phone sent something that can't be drawn. */
fun WatchIcon.toBitmap(color: Int): Bitmap? = try {
    val drawing = paths.map { path ->
        PathParser.createPathFromPathData(path.data).apply { fillType = if (path.isEvenOdd) Path.FillType.EVEN_ODD else Path.FillType.WINDING }
    }
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).also { it.color = color }
    createBitmap(SIZE, SIZE).also { bitmap ->
        Canvas(bitmap).withScale(SIZE / size, SIZE / size) { drawing.forEach { drawPath(it, paint) } }
    }
} catch (_: RuntimeException) {
    null
}
