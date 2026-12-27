package io.buszi.kitchenlab.feature.bread.calculator

import androidx.compose.runtime.Composable
import io.buszi.kitchenlab.core.planner.calculator.CalculatorScreen
import io.buszi.kitchenlab.core.planner.calculator.EditedPlan
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** @param editedPlan the saved plan to change, or null to make a new one. */
@Composable
internal fun BreadCalculatorScreen(
    editedPlan: EditedPlan?,
    onBack: () -> Unit,
    onPlanSaved: (planId: String) -> Unit,
    viewModel: BreadCalculatorViewModel = koinViewModel { parametersOf(editedPlan) },
) {
    CalculatorScreen(viewModel, onPlanSaved) { uiState ->
        BreadCalculatorContent(uiState, viewModel::onEvent, viewModel::update, viewModel::savePlan, onBack)
    }
}
