package io.buszi.kitchenlab.feature.dough.overview

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.ui.home.HomeItemLook
import io.buszi.kitchenlab.core.ui.theme.CategoryColors
import io.buszi.kitchenlab.core.ui.theme.colorsIn
import io.buszi.kitchenlab.core.ui.theme.shape
import org.jetbrains.compose.resources.DrawableResource

internal data class BakeLook(val category: PlannerCategory, override val icon: DrawableResource?) : HomeItemLook {
    override fun colorsIn(scheme: ColorScheme): CategoryColors = category.colorsIn(scheme)
    override val shape: Shape
        @Composable get() = category.shape
}
