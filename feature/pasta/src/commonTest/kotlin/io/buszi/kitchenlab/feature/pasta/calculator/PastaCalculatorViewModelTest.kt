package io.buszi.kitchenlab.feature.pasta.calculator

import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.math.dough.DoughBatch
import io.buszi.kitchenlab.core.pasta.PastaConfig
import io.buszi.kitchenlab.core.pasta.PastaMeasure
import io.buszi.kitchenlab.feature.pasta.FakePlanRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class PastaCalculatorViewModelTest {

    private val repository = FakePlanRepository()
    private val viewModel = PastaCalculatorViewModel(
        editedPlan = null,
        savedStateHandle = SavedStateHandle(),
        planRepository = repository,
    )

    @Test
    fun savesTheShownPlan() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            viewModel.update { it.copy(input = it.input.copy(semolinaPercent = 30.0)) }
            viewModel.savePlan("Friday")
            viewModel.savedPlanIds.first()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            val plan = repository.plans.value.single()
            assertEquals("pasta", plan.plannerId)
            assertNull(plan.targetBakeAt)
            assertEquals(state.config, PastaConfig.fromJson(plan.configJson))
            assertEquals(listOf("ingredient_flour", "ingredient_semolina", "ingredient_eggs_m"), plan.ingredients.map { it.nameKey })
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun eachWayToMeasureKeepsItsNumbers() {
        viewModel.update { it.copy(input = it.input.copy(servings = 6)) }
        viewModel.update { it.copy(input = it.input.copy(measure = PastaMeasure.LASAGNA, lasagna = it.input.lasagna.copy(layers = 4))) }
        assertEquals(4, (viewModel.uiState.value.config.batch as DoughBatch.Dishes).layers)
        viewModel.update { it.copy(input = it.input.copy(measure = PastaMeasure.DRY_WEIGHT)) }
        assertEquals(6, (viewModel.uiState.value.config.batch as DoughBatch.Servings).count)
    }
}
