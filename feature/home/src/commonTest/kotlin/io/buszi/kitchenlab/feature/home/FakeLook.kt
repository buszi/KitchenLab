package io.buszi.kitchenlab.feature.home

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import io.buszi.kitchenlab.core.ui.home.HomeItemLook
import io.buszi.kitchenlab.core.ui.theme.CategoryColors

internal object FakeLook : HomeItemLook {
    override val icon = null
    override fun colorsIn(scheme: ColorScheme): CategoryColors = error("Not used")
    override val shape: Shape
        @Composable get() = error("Not used")
}
