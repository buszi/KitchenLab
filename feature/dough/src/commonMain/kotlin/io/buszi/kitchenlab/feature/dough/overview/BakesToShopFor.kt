package io.buszi.kitchenlab.feature.dough.overview

import io.buszi.kitchenlab.core.database.repository.PantryRepository
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.math.dough.DoughPlanner
import io.buszi.kitchenlab.core.math.topping.isAtHome
import io.buszi.kitchenlab.core.model.ingredient.Pantry
import io.buszi.kitchenlab.core.model.plan.SavedPlan
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Factory

/** The shopping lists of active bakes, without what the user always has at home. */
@Factory
class BakesToShopFor(
    private val planRepository: PlanRepository,
    private val pantryRepository: PantryRepository,
    private val plannerRegistry: PlannerRegistry,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    fun observe(): Flow<List<BakeShopping>> = planRepository.observePlans()
        .map { plans -> plans.filter { it.targetBakeAt != null }.map { it.id } }
        .distinctUntilChanged()
        .flatMapLatest { ids ->
            if (ids.isEmpty()) flowOf(emptyList()) else combine(ids.map { planRepository.observePlan(it) }) { it.filterNotNull() }
        }
        .combine(pantryRepository.observePantry()) { bakes, pantry -> bakes.map { it.toShopping(pantry) } }

    private suspend fun SavedPlan.toShopping(pantry: Pantry): BakeShopping {
        val planner = plannerRegistry.planners.find { it.id == plannerId }
        val config = (planner as? DoughPlanner)?.readConfig(configJson)
        val (atHome, toBuy) = ingredients.partition { it.isAtHome(pantry, planner?.ingredientName(it.nameKey) ?: it.nameKey, config) }
        return BakeShopping(this, config, toBuy, atHome)
    }
}
