package io.buszi.kitchenlab.feature.focaccia.calculator

import androidx.compose.runtime.Composable
import io.buszi.kitchenlab.core.planner.calculator.CalculatorScreen
import io.buszi.kitchenlab.core.planner.calculator.EditedPlan
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** @param editedPlan the saved plan to change, or null to make a new one. */
@Composable
internal fun FocacciaCalculatorScreen(
    editedPlan: EditedPlan?,
    onBack: () -> Unit,
    onPlanSaved: (planId: String) -> Unit,
    viewModel: FocacciaCalculatorViewModel = koinViewModel { parametersOf(editedPlan) },
) {
    CalculatorScreen(viewModel, onPlanSaved) { uiState ->
        FocacciaCalculatorContent(uiState, viewModel::onEvent, viewModel::update, viewModel::savePlan, onBack)
    }
}
