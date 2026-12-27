package io.buszi.kitchenlab.core.planner.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.math.dough.withDough
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Doughs that rise use [YeastCalculatorViewModel].
 *
 * @param mutableConfig the inputs. Comes from Respawn, so that they survive process death.
 * @param editedPlan the saved plan to change, or null to make a new one. [mutableConfig] starts with its dough.
 * @param readConfig reads the dough of a saved plan.
 */
abstract class CalculatorViewModel<C : DoughConfig>(
    private val mutableConfig: MutableStateFlow<C>,
    private val planRepository: PlanRepository,
    private val editedPlan: EditedPlan?,
    private val readConfig: (configJson: String) -> DoughConfig?,
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(calculatorUiState(mutableConfig.value, editedPlan?.title))
    val uiState: StateFlow<CalculatorUiState<C>> = mutableUiState.asStateFlow()

    private val savedPlans = Channel<String>(Channel.BUFFERED)

    /** Ids of plans as they are saved, each delivered once. */
    val savedPlanIds: Flow<String> = savedPlans.receiveAsFlow()

    private var isSaving = false

    fun update(change: (C) -> C) {
        mutableConfig.value = change(mutableConfig.value)
        mutableUiState.value = calculatorUiState(mutableConfig.value, editedPlan?.title)
    }

    fun savePlan(title: String) {
        if (isSaving) return
        isSaving = true
        val config = mutableConfig.value
        viewModelScope.launch {
            try {
                savedPlans.send(save(config, title))
            } finally {
                isSaving = false
            }
        }
    }

    /** @return the id of the plan. */
    private suspend fun save(config: C, title: String): String {
        // Read again, because its toppings may have changed since. If it was deleted meanwhile, it is saved as a new one.
        val plan = editedPlan?.let { planRepository.observePlan(it.id).first() } ?: return planRepository.createPlan(config.toDraft(title))
        planRepository.updatePlan(plan.withDough(config, before = readConfig(plan.configJson), title))
        return plan.id
    }
}
