package io.buszi.kitchenlab.feature.bread.calculator

import androidx.lifecycle.SavedStateHandle
import io.buszi.kitchenlab.core.bread.BreadConfig
import io.buszi.kitchenlab.core.bread.BreadSeeds
import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.ingredient.IngredientRole
import io.buszi.kitchenlab.core.planner.calculator.CalculatorEvent
import io.buszi.kitchenlab.core.planner.calculator.EditedPlan
import io.buszi.kitchenlab.feature.bread.FakePlanRepository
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
class BreadCalculatorViewModelTest {

    private val repository = FakePlanRepository()
    private val viewModel = viewModel(editedPlan = null)

    private fun viewModel(editedPlan: EditedPlan?) = BreadCalculatorViewModel(editedPlan, SavedStateHandle(), repository)

    @Test
    fun savesTheShownPlan() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            viewModel.update { it.copy(input = it.input.copy(seeds = BreadSeeds.BOTH)) }
            viewModel.onEvent(CalculatorEvent.UpdateFermentation { it.copy(totalHours = 24.0) })
            viewModel.savePlan("Friday")
            viewModel.savedPlanIds.first()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            val plan = repository.plans.value.single()
            assertEquals("bread", plan.plannerId)
            assertNull(plan.targetBakeAt)
            assertEquals(state.config, BreadConfig.fromJson(plan.configJson))
            assertEquals(listOf("ingredient_spelt", "ingredient_sunflower_seeds", "ingredient_pumpkin_seeds"), plan.ingredients.map { it.nameKey })
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun changesASavedPlanAndKeepsWhatTheUserAdded() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val before = BreadConfig().run { copy(input = input.copy(seeds = BreadSeeds.BOTH)) }
            val id = repository.createPlan(before.toDraft("Friday"))
            repository.addIngredient(id, IngredientItem("", "Butter", amountGrams = 200.0, role = IngredientRole.OTHER))

            val editor = viewModel(EditedPlan(id, "Friday", before.toJson()))
            assertEquals(before, editor.uiState.value.config)
            assertEquals("Friday", editor.uiState.value.editedTitle)
            editor.update { it.copy(input = it.input.copy(seeds = BreadSeeds.NONE, loaves = 2)) }
            editor.savePlan(" Sunday ")
            assertEquals(id, editor.savedPlanIds.first())

            val plan = repository.plans.value.single()
            assertEquals("Sunday", plan.title)
            assertEquals(editor.uiState.value.config, BreadConfig.fromJson(plan.configJson))
            assertEquals(listOf("ingredient_spelt", "Butter"), plan.ingredients.map { it.nameKey })
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun fermentationKeepsTimeForTheFoldsAndTheOven() {
        viewModel.onEvent(CalculatorEvent.UpdateFermentation { it.copy(totalHours = 2.5) })
        assertEquals(3.5, viewModel.uiState.value.config.fermentation.totalHours)
    }
}
