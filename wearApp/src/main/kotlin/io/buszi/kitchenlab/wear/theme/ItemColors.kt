package io.buszi.kitchenlab.wear.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt
import androidx.wear.compose.material3.MaterialTheme
import io.buszi.kitchenlab.core.watch.WatchItem

val WatchItem.accent: Color
    @Composable get() = color?.let(::parseColor) ?: MaterialTheme.colorScheme.primary

val WatchItem.onAccent: Color
    @Composable get() = onColor?.let(::parseColor) ?: MaterialTheme.colorScheme.onPrimary

/** Null if it isn't a colour. */
fun parseColor(hex: String): Color? = try {
    Color(hex.toColorInt())
} catch (_: IllegalArgumentException) {
    null
}
