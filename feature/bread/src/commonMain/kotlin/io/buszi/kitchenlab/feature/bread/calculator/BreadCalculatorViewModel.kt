package io.buszi.kitchenlab.feature.bread.calculator

import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.bread.BreadConfig
import io.buszi.kitchenlab.core.planner.calculator.YeastCalculatorViewModel
import io.buszi.respawn.respawnMutableStateFlow
import org.koin.android.annotation.KoinViewModel

@KoinViewModel
class BreadCalculatorViewModel(
    savedStateHandle: SavedStateHandle,
    planRepository: PlanRepository,
) : YeastCalculatorViewModel<BreadConfig>(
    mutableConfig = savedStateHandle.respawnMutableStateFlow(init = { BreadConfig() }),
    planRepository = planRepository,
)
