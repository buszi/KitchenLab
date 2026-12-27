package io.buszi.kitchenlab.feature.bread.calculator

import androidx.compose.runtime.Composable
import io.buszi.kitchenlab.core.planner.calculator.CalculatorScreen
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun BreadCalculatorScreen(
    onBack: () -> Unit,
    onPlanSaved: (planId: String) -> Unit,
    viewModel: BreadCalculatorViewModel = koinViewModel(),
) {
    CalculatorScreen(viewModel, onPlanSaved) { uiState ->
        BreadCalculatorContent(uiState, viewModel::onEvent, viewModel::update, viewModel::savePlan, onBack)
    }
}
