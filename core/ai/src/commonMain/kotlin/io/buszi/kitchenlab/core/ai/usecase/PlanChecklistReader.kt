package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.ai.model.ChecklistItem
import io.buszi.kitchenlab.core.ai.model.PlanChecklist
import io.buszi.kitchenlab.core.ai.model.rounded
import io.buszi.kitchenlab.core.database.repository.PantryRepository
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.math.dough.DoughPlanner
import io.buszi.kitchenlab.core.math.dough.gramsPerPiece
import io.buszi.kitchenlab.core.math.topping.isAtHome
import io.buszi.kitchenlab.core.model.ingredient.IngredientItem
import io.buszi.kitchenlab.core.model.plan.SavedPlan
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.first

/** Reads saved plans with the ingredient names the user sees in the app. */
internal class PlanChecklistReader(
    private val planRepository: PlanRepository,
    private val pantryRepository: PantryRepository,
    private val registry: PlannerRegistry,
) {
    /** @throws NoSuchElementException if there is no such plan. */
    suspend fun plan(planId: String): SavedPlan =
        planRepository.observePlan(planId).first() ?: throw NoSuchElementException("No saved plan has the id $planId")

    /** @see GetSavedPlanChecklistUseCase.invoke */
    suspend fun find(planTitleOrId: String): SavedPlan {
        val plans = planRepository.observePlans().first()
        val summary = plans.find { it.id == planTitleOrId }
            ?: plans.matching(planTitleOrId) { it.title }.firstOrNull()
            ?: throw NoSuchElementException("No saved plan is called \"$planTitleOrId\"")
        return plan(summary.id)
    }

    /** What is on the plan's shopping list, each with its name. What the user always has at home isn't. */
    suspend fun namedIngredients(plan: SavedPlan): List<Pair<String, IngredientItem>> {
        val planner = registry.planners.find { it.id == plan.plannerId }
        val config = (planner as? DoughPlanner)?.readConfig(plan.configJson)
        val pantry = pantryRepository.observePantry().first()
        return plan.ingredients
            .map { (planner?.ingredientName(it.nameKey) ?: it.nameKey) to it }
            .filterNot { (name, item) -> item.isAtHome(pantry, name, config) }
    }

    suspend fun checklist(plan: SavedPlan) = PlanChecklist(
        planId = plan.id,
        planTitle = plan.title,
        items = namedIngredients(plan).map { (name, item) ->
            ChecklistItem(
                name = name,
                amountGrams = item.amountGrams.rounded(),
                isChecked = item.isChecked,
                pieces = gramsPerPiece(item.nameKey)?.let { (item.amountGrams / it).roundToInt() },
            )
        },
    )

    fun isCooked(plan: SavedPlan): Boolean = registry.planners.find { it.id == plan.plannerId }?.category?.isCooked == true
}
