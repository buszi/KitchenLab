package io.buszi.kitchenlab.feature.pasta.calculator.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.math.dough.EggSize
import io.buszi.kitchenlab.core.pasta.PastaConfig
import io.buszi.kitchenlab.core.pasta.PastaInput
import io.buszi.kitchenlab.core.pasta.PastaMeasure
import io.buszi.kitchenlab.core.pasta.PastaMode
import io.buszi.kitchenlab.core.planner.calculator.component.InputGroup
import io.buszi.kitchenlab.core.planner.calculator.component.SlidingInputs
import io.buszi.kitchenlab.core.planner.calculator.step
import io.buszi.kitchenlab.core.planner.resources.eggs
import io.buszi.kitchenlab.core.planner.resources.eggs_l
import io.buszi.kitchenlab.core.planner.resources.eggs_m
import io.buszi.kitchenlab.core.planner.resources.group_size
import io.buszi.kitchenlab.core.planner.resources.tab_dough
import io.buszi.kitchenlab.core.planner.resources.water
import io.buszi.kitchenlab.core.ui.component.SegmentedControl
import io.buszi.kitchenlab.core.ui.component.SegmentedOption
import io.buszi.kitchenlab.core.ui.component.SliderCard
import io.buszi.kitchenlab.core.ui.component.TactileStepperCard
import io.buszi.kitchenlab.core.ui.component.Unfold
import io.buszi.kitchenlab.core.ui.format.gramsText
import io.buszi.kitchenlab.core.ui.format.percentText
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_flour
import io.buszi.kitchenlab.core.ui.resources.ic_pasta
import io.buszi.kitchenlab.core.ui.resources.ic_weight
import io.buszi.kitchenlab.feature.pasta.resources.Res
import io.buszi.kitchenlab.feature.pasta.resources.dry_grams
import io.buszi.kitchenlab.feature.pasta.resources.measure_dry
import io.buszi.kitchenlab.feature.pasta.resources.measure_lasagna
import io.buszi.kitchenlab.feature.pasta.resources.semolina_share
import io.buszi.kitchenlab.feature.pasta.resources.servings
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.planner.resources.Res as PlannerRes
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

private const val DRY_GRAMS_STEP = 10.0

@Composable
internal fun PastaInputs(config: PastaConfig, onChange: ((PastaInput) -> PastaInput) -> Unit, modifier: Modifier = Modifier) {
    val input = config.input
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        InputGroup(stringResource(PlannerRes.string.group_size)) {
            SegmentedControl(
                options = listOf(
                    SegmentedOption(PastaMeasure.DRY_WEIGHT, stringResource(Res.string.measure_dry), "pasta_by_dry_weight"),
                    SegmentedOption(PastaMeasure.LASAGNA, stringResource(Res.string.measure_lasagna), "pasta_for_lasagna"),
                ),
                selected = input.measure,
                onSelect = { measure -> onChange { it.copy(measure = measure) } },
            )
            SlidingInputs(config, choiceOf = { it.input.measure }) { shown ->
                when (shown.input.measure) {
                    PastaMeasure.DRY_WEIGHT -> ServingInputs(shown.input, onChange)
                    PastaMeasure.LASAGNA -> LasagnaInputs(
                        input = shown.input.lasagna,
                        gramsPerDish = shown.gramsPerDish,
                        onChange = { change -> onChange { it.copy(lasagna = change(it.lasagna)) } },
                    )
                }
            }
        }
        InputGroup(stringResource(PlannerRes.string.tab_dough)) {
            Column {
                SegmentedControl(
                    options = listOf(
                        SegmentedOption(PastaMode.EGGS, stringResource(PlannerRes.string.eggs), "pasta_eggs"),
                        SegmentedOption(PastaMode.WATER, stringResource(PlannerRes.string.water), "pasta_water"),
                    ),
                    selected = input.mode,
                    onSelect = { mode -> onChange { it.copy(mode = mode) } },
                )
                Unfold(input.mode == PastaMode.EGGS) { EggInputs(input, onChange, Modifier.padding(top = 8.dp)) }
            }
        }
    }
}

@Composable
private fun ServingInputs(input: PastaInput, onChange: ((PastaInput) -> PastaInput) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TactileStepperCard(
            label = stringResource(Res.string.servings),
            value = input.servings.toString(),
            onDecrease = { onChange { it.copy(servings = it.servings.step(-1, PastaInput.SERVINGS)) } },
            onIncrease = { onChange { it.copy(servings = it.servings.step(1, PastaInput.SERVINGS)) } },
            testTag = "stepper_servings",
            icon = CoreRes.drawable.ic_pasta,
            modifier = Modifier.weight(1f),
            decreaseEnabled = input.servings > PastaInput.SERVINGS.first,
            increaseEnabled = input.servings < PastaInput.SERVINGS.last,
        )
        TactileStepperCard(
            label = stringResource(Res.string.dry_grams),
            value = gramsText(input.dryGramsPerServing),
            onDecrease = { onChange { it.stepDryGrams(-DRY_GRAMS_STEP) } },
            onIncrease = { onChange { it.stepDryGrams(DRY_GRAMS_STEP) } },
            testTag = "stepper_dry_grams",
            icon = CoreRes.drawable.ic_weight,
            modifier = Modifier.weight(1f),
            decreaseEnabled = input.dryGramsPerServing > PastaInput.DRY_GRAMS_PER_SERVING.start,
            increaseEnabled = input.dryGramsPerServing < PastaInput.DRY_GRAMS_PER_SERVING.endInclusive,
        )
    }
}

@Composable
private fun EggInputs(input: PastaInput, onChange: ((PastaInput) -> PastaInput) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SegmentedControl(
            options = listOf(
                SegmentedOption(EggSize.M, stringResource(PlannerRes.string.eggs_m), "egg_size_m"),
                SegmentedOption(EggSize.L, stringResource(PlannerRes.string.eggs_l), "egg_size_l"),
            ),
            selected = input.eggSize,
            onSelect = { size -> onChange { it.copy(eggSize = size) } },
        )
        SliderCard(
            label = stringResource(Res.string.semolina_share),
            value = input.semolinaPercent,
            valueText = { percentText(it) },
            range = PastaInput.SEMOLINA_PERCENT,
            step = 5.0,
            onValueChange = { percent -> onChange { it.copy(semolinaPercent = percent) } },
            testTag = "semolina",
            icon = CoreRes.drawable.ic_flour,
            presets = listOf(0.0, 30.0, 50.0, 100.0),
        )
    }
}

private fun PastaInput.stepDryGrams(by: Double) = copy(dryGramsPerServing = dryGramsPerServing.step(by, PastaInput.DRY_GRAMS_PER_SERVING))

@PreviewLightDark
@Composable
private fun PastaInputsPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(32.dp)) {
            PastaInputs(PastaConfig(PastaInput(semolinaPercent = 30.0)), {})
            PastaInputs(PastaConfig(PastaInput(PastaMode.WATER, measure = PastaMeasure.LASAGNA)), {})
        }
    }
}
