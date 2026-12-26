package io.buszi.kitchenlab.core.planner.calculator.component

import io.buszi.kitchenlab.core.math.pan.RectangularPan
import io.buszi.kitchenlab.core.math.pan.RoundPan
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.dish_add
import io.buszi.kitchenlab.core.planner.resources.dish_number
import io.buszi.kitchenlab.core.planner.resources.dish_remove
import io.buszi.kitchenlab.core.planner.resources.dish_shape_rectangular
import io.buszi.kitchenlab.core.planner.resources.dish_shape_round
import io.buszi.kitchenlab.core.planner.resources.pan_add
import io.buszi.kitchenlab.core.planner.resources.pan_number
import io.buszi.kitchenlab.core.planner.resources.pan_remove
import io.buszi.kitchenlab.core.planner.resources.pan_shape_rectangular
import io.buszi.kitchenlab.core.planner.resources.pan_shape_round
import org.jetbrains.compose.resources.StringResource

/**
 * What [PansInput] calls the pans, and the usual size of each shape.
 *
 * @property rectangular what a round one turns into.
 * @property round what a rectangular one turns into.
 */
enum class PanWords(
    internal val number: StringResource,
    internal val add: StringResource,
    internal val remove: StringResource,
    internal val rectangularShape: StringResource,
    internal val roundShape: StringResource,
    internal val rectangular: RectangularPan,
    internal val round: RoundPan,
) {
    /** For baking a dough. */
    PAN(
        number = Res.string.pan_number,
        add = Res.string.pan_add,
        remove = Res.string.pan_remove,
        rectangularShape = Res.string.pan_shape_rectangular,
        roundShape = Res.string.pan_shape_round,
        rectangular = RectangularPan(lengthCm = 40.0, widthCm = 30.0),
        round = RoundPan(diameterCm = 32.0),
    ),

    /** For a lasagna. */
    DISH(
        number = Res.string.dish_number,
        add = Res.string.dish_add,
        remove = Res.string.dish_remove,
        rectangularShape = Res.string.dish_shape_rectangular,
        roundShape = Res.string.dish_shape_round,
        rectangular = RectangularPan(lengthCm = 30.0, widthCm = 20.0),
        round = RoundPan(diameterCm = 24.0),
    ),
}
