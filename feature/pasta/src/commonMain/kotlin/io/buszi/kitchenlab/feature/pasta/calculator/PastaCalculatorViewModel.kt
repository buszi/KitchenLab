package io.buszi.kitchenlab.feature.pasta.calculator

import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.pasta.PastaConfig
import io.buszi.kitchenlab.core.planner.calculator.CalculatorViewModel
import io.buszi.respawn.respawnMutableStateFlow
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class PastaCalculatorViewModel(
    savedStateHandle: SavedStateHandle,
    planRepository: PlanRepository,
) : CalculatorViewModel<PastaConfig>(
    mutableConfig = savedStateHandle.respawnMutableStateFlow(init = { PastaConfig() }),
    planRepository = planRepository,
)
