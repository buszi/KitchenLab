package io.buszi.kitchenlab.watch

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.ui.home.HomeItemLook
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_flour
import io.buszi.kitchenlab.core.ui.theme.colorsIn

internal object FakeLook : HomeItemLook {
    override val icon = Res.drawable.ic_flour
    override fun colorsIn(scheme: ColorScheme) = PlannerCategory.PIZZA.colorsIn(scheme)
    override val shape: Shape
        @Composable get() = error("Not used")
}
