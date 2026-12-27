package io.buszi.kitchenlab.feature.pasta.calculator

import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.pasta.PastaConfig
import io.buszi.kitchenlab.core.planner.calculator.CalculatorViewModel
import io.buszi.kitchenlab.core.planner.calculator.EditedPlan
import io.buszi.respawn.respawnMutableStateFlow
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam

@KoinViewModel
class PastaCalculatorViewModel(
    @InjectedParam editedPlan: EditedPlan?,
    savedStateHandle: SavedStateHandle,
    planRepository: PlanRepository,
) : CalculatorViewModel<PastaConfig>(
    mutableConfig = savedStateHandle.respawnMutableStateFlow(init = { editedPlan?.let { PastaConfig.fromJson(it.configJson) } ?: PastaConfig() }),
    planRepository = planRepository,
    editedPlan = editedPlan,
    readConfig = PastaConfig::fromJson,
)
