package io.buszi.kitchenlab.core.ui.home

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Shape
import io.buszi.kitchenlab.core.ui.theme.CategoryColors
import org.jetbrains.compose.resources.DrawableResource

/** Gives a [HomeItemUi] the same icon and colours on Home as in its own section. */
@Immutable
interface HomeItemLook {
    /** Null if it is unknown what the item is. */
    val icon: DrawableResource?

    fun colorsIn(scheme: ColorScheme): CategoryColors

    /** Behind the [icon]. */
    val shape: Shape
        @Composable get
}

val HomeItemLook.colors: CategoryColors
    @Composable get() = colorsIn(MaterialTheme.colorScheme)
