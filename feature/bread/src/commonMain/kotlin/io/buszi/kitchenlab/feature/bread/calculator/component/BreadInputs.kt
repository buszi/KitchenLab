package io.buszi.kitchenlab.feature.bread.calculator.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.bread.BreadConfig
import io.buszi.kitchenlab.core.bread.BreadInput
import io.buszi.kitchenlab.core.bread.BreadSeeds
import io.buszi.kitchenlab.core.planner.calculator.CalculatorEvent
import io.buszi.kitchenlab.core.planner.calculator.CalculatorUiState
import io.buszi.kitchenlab.core.planner.calculator.component.InputGroup
import io.buszi.kitchenlab.core.planner.calculator.component.SaltAndYeast
import io.buszi.kitchenlab.core.planner.calculator.step
import io.buszi.kitchenlab.core.planner.preview.previewState
import io.buszi.kitchenlab.core.planner.resources.group_size
import io.buszi.kitchenlab.core.planner.resources.hydration
import io.buszi.kitchenlab.core.planner.resources.olive_oil
import io.buszi.kitchenlab.core.planner.resources.seeds
import io.buszi.kitchenlab.core.planner.resources.tab_dough
import io.buszi.kitchenlab.core.ui.component.SegmentedControl
import io.buszi.kitchenlab.core.ui.component.SegmentedOption
import io.buszi.kitchenlab.core.ui.component.SliderCard
import io.buszi.kitchenlab.core.ui.component.TactileStepperCard
import io.buszi.kitchenlab.core.ui.component.Unfold
import io.buszi.kitchenlab.core.ui.format.gramsText
import io.buszi.kitchenlab.core.ui.format.percentText
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_flour
import io.buszi.kitchenlab.core.ui.resources.ic_oil
import io.buszi.kitchenlab.core.ui.resources.ic_seeds
import io.buszi.kitchenlab.core.ui.resources.ic_water
import io.buszi.kitchenlab.feature.bread.resources.Res
import io.buszi.kitchenlab.feature.bread.resources.flour_total
import io.buszi.kitchenlab.feature.bread.resources.ic_loaf
import io.buszi.kitchenlab.feature.bread.resources.loaves
import io.buszi.kitchenlab.feature.bread.resources.seeds_amount
import io.buszi.kitchenlab.feature.bread.resources.seeds_both
import io.buszi.kitchenlab.feature.bread.resources.seeds_none
import io.buszi.kitchenlab.feature.bread.resources.seeds_pumpkin
import io.buszi.kitchenlab.feature.bread.resources.seeds_sunflower
import io.buszi.kitchenlab.feature.bread.resources.spelt_share
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.planner.resources.Res as PlannerRes
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

@Composable
internal fun BreadInputs(
    uiState: CalculatorUiState<BreadConfig>,
    onEvent: (CalculatorEvent) -> Unit,
    onChange: ((BreadInput) -> BreadInput) -> Unit,
    modifier: Modifier = Modifier,
) {
    val input = uiState.config.input
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        InputGroup(stringResource(PlannerRes.string.group_size)) {
            SliderCard(
                label = stringResource(Res.string.flour_total),
                value = input.flourGrams,
                valueText = { gramsText(it) },
                range = BreadInput.FLOUR_GRAMS,
                step = 50.0,
                onValueChange = { grams -> onChange { it.copy(flourGrams = grams) } },
                testTag = "bread_flour",
                icon = CoreRes.drawable.ic_flour,
                presets = listOf(500.0, 700.0, 900.0, 1200.0),
            )
            TactileStepperCard(
                label = stringResource(Res.string.loaves),
                value = input.loaves.toString(),
                onDecrease = { onChange { it.copy(loaves = it.loaves.step(-1, BreadInput.LOAVES)) } },
                onIncrease = { onChange { it.copy(loaves = it.loaves.step(1, BreadInput.LOAVES)) } },
                testTag = "stepper_loaves",
                icon = Res.drawable.ic_loaf,
                decreaseEnabled = input.loaves > BreadInput.LOAVES.first,
                increaseEnabled = input.loaves < BreadInput.LOAVES.last,
            )
        }
        InputGroup(stringResource(PlannerRes.string.tab_dough)) {
            SliderCard(
                label = stringResource(Res.string.spelt_share),
                value = input.speltPercent,
                valueText = { percentText(it) },
                range = BreadInput.SPELT_PERCENT,
                step = 1.0,
                onValueChange = { percent -> onChange { it.copy(speltPercent = percent) } },
                testTag = "spelt",
                icon = CoreRes.drawable.ic_flour,
                presets = listOf(0.0, 22.0, 50.0, 100.0),
            )
            SliderCard(
                label = stringResource(PlannerRes.string.hydration),
                value = input.hydrationPercent,
                valueText = { percentText(it) },
                range = BreadInput.HYDRATION_PERCENT,
                step = 1.0,
                onValueChange = { percent -> onChange { it.copy(hydrationPercent = percent) } },
                testTag = "hydration",
                icon = CoreRes.drawable.ic_water,
                presets = listOf(70.0, 75.0, 80.0),
            )
            TactileStepperCard(
                label = stringResource(PlannerRes.string.olive_oil),
                value = percentText(input.oilPercent),
                onDecrease = { onChange { it.copy(oilPercent = it.oilPercent.step(-0.5, BreadInput.OIL_PERCENT)) } },
                onIncrease = { onChange { it.copy(oilPercent = it.oilPercent.step(0.5, BreadInput.OIL_PERCENT)) } },
                testTag = "stepper_oil",
                icon = CoreRes.drawable.ic_oil,
                decreaseEnabled = input.oilPercent > BreadInput.OIL_PERCENT.start,
                increaseEnabled = input.oilPercent < BreadInput.OIL_PERCENT.endInclusive,
            )
            SaltAndYeast(
                uiState = uiState,
                saltPercent = input.saltPercent,
                saltRange = BreadInput.SALT_PERCENT,
                onSaltStep = { by -> onChange { it.copy(saltPercent = it.saltPercent.step(by, BreadInput.SALT_PERCENT)) } },
                onEvent = onEvent,
            )
        }
        InputGroup(stringResource(PlannerRes.string.seeds)) { SeedInputs(input, onChange) }
    }
}

@Composable
private fun SeedInputs(input: BreadInput, onChange: ((BreadInput) -> BreadInput) -> Unit) {
    Column {
        SegmentedControl(
            options = listOf(
                SegmentedOption(BreadSeeds.NONE, stringResource(Res.string.seeds_none), "seeds_none"),
                SegmentedOption(BreadSeeds.SUNFLOWER, stringResource(Res.string.seeds_sunflower), "seeds_sunflower"),
                SegmentedOption(BreadSeeds.PUMPKIN, stringResource(Res.string.seeds_pumpkin), "seeds_pumpkin"),
                SegmentedOption(BreadSeeds.BOTH, stringResource(Res.string.seeds_both), "seeds_both"),
            ),
            selected = input.seeds,
            onSelect = { seeds -> onChange { it.copy(seeds = seeds) } },
        )
        Unfold(input.seeds != BreadSeeds.NONE) {
            SliderCard(
                label = stringResource(Res.string.seeds_amount),
                value = input.seedsPercent,
                valueText = { percentText(it) },
                range = BreadInput.SEEDS_PERCENT,
                step = 1.0,
                onValueChange = { percent -> onChange { it.copy(seedsPercent = percent) } },
                testTag = "seeds",
                icon = CoreRes.drawable.ic_seeds,
                modifier = Modifier.padding(top = 8.dp),
                presets = listOf(5.0, 11.0, 20.0),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun BreadInputsPreview() {
    PreviewSurface {
        BreadInputs(previewState(BreadConfig(BreadInput(seeds = BreadSeeds.BOTH))), {}, {}, Modifier.padding(16.dp))
    }
}
