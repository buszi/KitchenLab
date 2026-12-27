package io.buszi.kitchenlab.feature.pasta.calculator

import androidx.compose.runtime.Composable
import io.buszi.kitchenlab.core.planner.calculator.CalculatorScreen
import io.buszi.kitchenlab.core.planner.calculator.EditedPlan
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** @param editedPlan the saved plan to change, or null to make a new one. */
@Composable
internal fun PastaCalculatorScreen(
    editedPlan: EditedPlan?,
    onBack: () -> Unit,
    onPlanSaved: (planId: String) -> Unit,
    viewModel: PastaCalculatorViewModel = koinViewModel { parametersOf(editedPlan) },
) {
    CalculatorScreen(viewModel, onPlanSaved) { uiState ->
        PastaCalculatorContent(uiState, viewModel::update, viewModel::savePlan, onBack)
    }
}
