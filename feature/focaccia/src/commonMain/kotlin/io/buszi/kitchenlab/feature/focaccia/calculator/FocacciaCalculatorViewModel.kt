package io.buszi.kitchenlab.feature.focaccia.calculator

import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.focaccia.FocacciaConfig
import io.buszi.kitchenlab.core.planner.calculator.EditedPlan
import io.buszi.kitchenlab.core.planner.calculator.YeastCalculatorViewModel
import io.buszi.respawn.respawnMutableStateFlow
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam

@KoinViewModel
class FocacciaCalculatorViewModel(
    @InjectedParam editedPlan: EditedPlan?,
    savedStateHandle: SavedStateHandle,
    planRepository: PlanRepository,
) : YeastCalculatorViewModel<FocacciaConfig>(
    mutableConfig = savedStateHandle.respawnMutableStateFlow(init = { editedPlan?.let { FocacciaConfig.fromJson(it.configJson) } ?: FocacciaConfig() }),
    planRepository = planRepository,
    editedPlan = editedPlan,
    readConfig = FocacciaConfig::fromJson,
)
