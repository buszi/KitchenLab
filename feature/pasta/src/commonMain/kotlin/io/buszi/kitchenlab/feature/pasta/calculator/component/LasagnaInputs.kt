package io.buszi.kitchenlab.feature.pasta.calculator.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.pasta.LasagnaInput
import io.buszi.kitchenlab.core.planner.calculator.component.PanWords
import io.buszi.kitchenlab.core.planner.calculator.component.PansInput
import io.buszi.kitchenlab.core.planner.calculator.step
import io.buszi.kitchenlab.core.planner.resources.ic_height
import io.buszi.kitchenlab.core.ui.component.SliderCard
import io.buszi.kitchenlab.core.ui.component.TactileStepperCard
import io.buszi.kitchenlab.core.ui.format.millimetersText
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.feature.pasta.resources.Res
import io.buszi.kitchenlab.feature.pasta.resources.ic_layers
import io.buszi.kitchenlab.feature.pasta.resources.layers
import io.buszi.kitchenlab.feature.pasta.resources.sheet_thickness
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.planner.resources.Res as PlannerRes

/** @param gramsPerDish the dough for each dish. */
@Composable
internal fun LasagnaInputs(
    input: LasagnaInput,
    gramsPerDish: List<Double>,
    onChange: ((LasagnaInput) -> LasagnaInput) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PansInput(
            pans = input.dishes,
            gramsPerPan = gramsPerDish,
            onChange = { change -> onChange { it.copy(dishes = change(it.dishes)) } },
            words = PanWords.DISH,
        )
        TactileStepperCard(
            label = stringResource(Res.string.layers),
            value = input.layers.toString(),
            onDecrease = { onChange { it.copy(layers = it.layers.step(-1, LasagnaInput.LAYERS)) } },
            onIncrease = { onChange { it.copy(layers = it.layers.step(1, LasagnaInput.LAYERS)) } },
            testTag = "stepper_layers",
            icon = Res.drawable.ic_layers,
            decreaseEnabled = input.layers > LasagnaInput.LAYERS.first,
            increaseEnabled = input.layers < LasagnaInput.LAYERS.last,
        )
        SliderCard(
            label = stringResource(Res.string.sheet_thickness),
            value = input.thicknessMm,
            valueText = { millimetersText(it) },
            range = LasagnaInput.THICKNESS_MM,
            step = 0.1,
            onValueChange = { millimeters -> onChange { it.copy(thicknessMm = millimeters) } },
            testTag = "sheet_thickness",
            icon = PlannerRes.drawable.ic_height,
            presets = listOf(0.6, 0.8, 1.0, 1.5),
        )
    }
}

@PreviewLightDark
@Composable
private fun LasagnaInputsPreview() {
    PreviewSurface { LasagnaInputs(LasagnaInput(), listOf(373.0), {}, Modifier.padding(16.dp)) }
}
