package io.buszi.kitchenlab.core.planner.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.math.dough.DoughConfig
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Doughs that rise use [YeastCalculatorViewModel].
 *
 * @param mutableConfig the inputs. Comes from Respawn, so that they survive process death.
 */
abstract class CalculatorViewModel<C : DoughConfig>(
    private val mutableConfig: MutableStateFlow<C>,
    private val planRepository: PlanRepository,
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(calculatorUiState(mutableConfig.value))
    val uiState: StateFlow<CalculatorUiState<C>> = mutableUiState.asStateFlow()

    private val savedPlans = Channel<String>(Channel.BUFFERED)

    /** Ids of plans as they are saved, each delivered once. */
    val savedPlanIds: Flow<String> = savedPlans.receiveAsFlow()

    private var isSaving = false

    fun update(change: (C) -> C) {
        mutableConfig.value = change(mutableConfig.value)
        mutableUiState.value = calculatorUiState(mutableConfig.value)
    }

    fun savePlan(title: String) {
        if (isSaving) return
        isSaving = true
        val draft = mutableConfig.value.toDraft(title)
        viewModelScope.launch {
            try {
                savedPlans.send(planRepository.createPlan(draft))
            } finally {
                isSaving = false
            }
        }
    }
}
