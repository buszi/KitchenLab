package io.buszi.kitchenlab.feature.pasta.calculator

import androidx.compose.runtime.Composable
import io.buszi.kitchenlab.core.planner.calculator.CalculatorScreen
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun PastaCalculatorScreen(
    onBack: () -> Unit,
    onPlanSaved: (planId: String) -> Unit,
    viewModel: PastaCalculatorViewModel = koinViewModel(),
) {
    CalculatorScreen(viewModel, onPlanSaved) { uiState ->
        PastaCalculatorContent(uiState, viewModel::update, viewModel::savePlan, onBack)
    }
}
