package io.buszi.kitchenlab.core.ui.component

import androidx.compose.runtime.Composable

/**
 * Covers the whole screen, behind the system bars too, and closes only with back. The [content] has to handle all
 * insets, the keyboard's included.
 *
 * @param isOverlay whether the content is dark in both themes and comes and goes over the screen below by itself. Then the icons
 *   in the system bars are white, and the screen below is neither darkened nor covered.
 */
@Composable
expect fun FullScreenDialog(onDismissRequest: () -> Unit, isOverlay: Boolean = false, content: @Composable () -> Unit)
