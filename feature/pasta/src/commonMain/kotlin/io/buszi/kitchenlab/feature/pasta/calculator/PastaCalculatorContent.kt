package io.buszi.kitchenlab.feature.pasta.calculator

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.pasta.PastaConfig
import io.buszi.kitchenlab.core.pasta.PastaInput
import io.buszi.kitchenlab.core.pasta.PastaMeasure
import io.buszi.kitchenlab.core.planner.calculator.CalculatorScaffold
import io.buszi.kitchenlab.core.planner.calculator.CalculatorUiState
import io.buszi.kitchenlab.core.planner.preview.previewState
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.feature.pasta.calculator.component.PastaInputs
import io.buszi.kitchenlab.feature.pasta.resources.Res
import io.buszi.kitchenlab.feature.pasta.resources.calculator_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PastaCalculatorContent(
    uiState: CalculatorUiState<PastaConfig>,
    onChange: ((PastaConfig) -> PastaConfig) -> Unit,
    onSave: (title: String) -> Unit,
    onBack: () -> Unit,
) {
    CalculatorScaffold(
        title = stringResource(Res.string.calculator_title),
        uiState = uiState,
        onSave = onSave,
        onBack = onBack,
    ) {
        PastaInputs(uiState.config, onChange = { change -> onChange { it.copy(input = change(it.input)) } })
    }
}

@PreviewLightDark
@Composable
private fun PastaCalculatorPreview() {
    PreviewSurface { PastaCalculatorContent(previewState(PastaConfig()), {}, {}, {}) }
}

@PreviewLightDark
@Composable
private fun LasagnaCalculatorPreview() {
    PreviewSurface { PastaCalculatorContent(previewState(PastaConfig(PastaInput(measure = PastaMeasure.LASAGNA))), {}, {}, {}) }
}
