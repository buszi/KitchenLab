package io.buszi.kitchenlab.wear.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme

/** The dark colours of the phone app (DESIGN.md section 2) on the black that watches need. Items bring their own. */
private val WatchColors = ColorScheme(
    primary = Color(0xFFE07A54),
    onPrimary = Color(0xFF3B1305),
    primaryContainer = Color(0xFF542413),
    onPrimaryContainer = Color(0xFFFBEAE3),
    surfaceContainerLow = Color(0xFF211D1A),
    surfaceContainer = Color(0xFF2A2521),
    surfaceContainerHigh = Color(0xFF342E29),
    onSurface = Color(0xFFF5EFE8),
    onSurfaceVariant = Color(0xFFB8AEA4),
    background = Color.Black,
    onBackground = Color(0xFFF5EFE8),
)

@Composable
fun WatchTheme(content: @Composable () -> Unit) = MaterialTheme(colorScheme = WatchColors, content = content)
