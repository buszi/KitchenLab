package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.ui.geometry.Rect

/** Where a photo lies on the whole screen, and how round its corners are in pixels. */
internal data class PhotoPlace(val bounds: Rect, val topRadius: Float, val bottomRadius: Float)
