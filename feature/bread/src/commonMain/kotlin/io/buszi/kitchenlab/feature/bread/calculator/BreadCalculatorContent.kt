package io.buszi.kitchenlab.feature.bread.calculator

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.bread.BreadConfig
import io.buszi.kitchenlab.core.planner.calculator.CalculatorEvent
import io.buszi.kitchenlab.core.planner.calculator.CalculatorScaffold
import io.buszi.kitchenlab.core.planner.calculator.CalculatorUiState
import io.buszi.kitchenlab.core.planner.preview.previewState
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.feature.bread.calculator.component.BreadInputs
import io.buszi.kitchenlab.feature.bread.resources.Res
import io.buszi.kitchenlab.feature.bread.resources.calculator_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun BreadCalculatorContent(
    uiState: CalculatorUiState<BreadConfig>,
    onEvent: (CalculatorEvent) -> Unit,
    onChange: ((BreadConfig) -> BreadConfig) -> Unit,
    onSave: (title: String) -> Unit,
    onBack: () -> Unit,
) {
    CalculatorScaffold(
        title = stringResource(Res.string.calculator_title),
        uiState = uiState,
        onEvent = onEvent,
        onSave = onSave,
        onBack = onBack,
        totalHoursPresets = listOf(6.0, 9.5, 12.0, 24.0),
    ) {
        BreadInputs(uiState, onEvent, onChange = { change -> onChange { it.copy(input = change(it.input)) } })
    }
}

@PreviewLightDark
@Composable
private fun BreadCalculatorPreview() {
    PreviewSurface { BreadCalculatorContent(previewState(BreadConfig()), {}, {}, {}, {}) }
}
