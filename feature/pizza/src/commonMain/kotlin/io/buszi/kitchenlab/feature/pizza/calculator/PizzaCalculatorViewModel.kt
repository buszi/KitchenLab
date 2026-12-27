package io.buszi.kitchenlab.feature.pizza.calculator

import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.pizza.config.PizzaConfig
import io.buszi.kitchenlab.core.pizza.config.PizzaStyle
import io.buszi.kitchenlab.core.planner.calculator.EditedPlan
import io.buszi.kitchenlab.core.planner.calculator.YeastCalculatorViewModel
import io.buszi.respawn.respawnMutableStateFlow
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.InjectedParam

@KoinViewModel
class PizzaCalculatorViewModel(
    @InjectedParam plannerId: String,
    @InjectedParam editedPlan: EditedPlan?,
    savedStateHandle: SavedStateHandle,
    planRepository: PlanRepository,
) : YeastCalculatorViewModel<PizzaConfig>(
    mutableConfig = savedStateHandle.respawnMutableStateFlow(init = { editedPlan?.let { PizzaConfig.fromJson(it.configJson) } ?: PizzaConfig(startingStyle(plannerId)) }),
    planRepository = planRepository,
    editedPlan = editedPlan,
    readConfig = PizzaConfig::fromJson,
)

private fun startingStyle(plannerId: String): PizzaStyle =
    PizzaStyle.entries.find { it.plannerId == plannerId } ?: PizzaStyle.NAPOLETANA
