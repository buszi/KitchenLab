package io.buszi.kitchenlab.feature.bread.calculator

import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.bread.BreadConfig
import io.buszi.kitchenlab.core.planner.calculator.EditedPlan
import io.buszi.kitchenlab.core.planner.calculator.YeastCalculatorViewModel
import io.buszi.respawn.respawnMutableStateFlow
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam

@KoinViewModel
class BreadCalculatorViewModel(
    @InjectedParam editedPlan: EditedPlan?,
    savedStateHandle: SavedStateHandle,
    planRepository: PlanRepository,
) : YeastCalculatorViewModel<BreadConfig>(
    mutableConfig = savedStateHandle.respawnMutableStateFlow(init = { editedPlan?.let { BreadConfig.fromJson(it.configJson) } ?: BreadConfig() }),
    planRepository = planRepository,
    editedPlan = editedPlan,
    readConfig = BreadConfig::fromJson,
)
