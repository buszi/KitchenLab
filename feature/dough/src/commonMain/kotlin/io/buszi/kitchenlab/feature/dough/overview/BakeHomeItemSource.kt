package io.buszi.kitchenlab.feature.dough.overview

import io.buszi.kitchenlab.core.database.repository.PantryRepository
import io.buszi.kitchenlab.core.database.repository.PhotoRepository
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.math.dough.DoughPlanner
import io.buszi.kitchenlab.core.math.timeline.timeline
import io.buszi.kitchenlab.core.math.dough.gramsPerPiece
import io.buszi.kitchenlab.core.math.topping.isAddedByHand
import io.buszi.kitchenlab.core.model.photo.CroppedPhoto
import io.buszi.kitchenlab.core.model.plan.SavedPlanSummary
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.planner.PlannerDescriptor
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import io.buszi.kitchenlab.core.model.session.FermentationSessionTracker
import io.buszi.kitchenlab.core.ui.home.HomeIngredientUi
import io.buszi.kitchenlab.core.ui.home.HomeItemSource
import io.buszi.kitchenlab.core.ui.home.HomeItemUi
import io.buszi.kitchenlab.core.ui.home.HomeShoppingUi
import io.buszi.kitchenlab.core.ui.home.HomeStepUi
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_basket
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Provided
import org.koin.core.annotation.Single

/** Active bakes of every category. */
@Single(binds = [HomeItemSource::class])
internal class BakeHomeItemSource(
    private val planRepository: PlanRepository,
    private val photoRepository: PhotoRepository,
    private val pantryRepository: PantryRepository,
    private val plannerRegistry: PlannerRegistry,
    private val bakesToShopFor: BakesToShopFor,
    @Provided private val sessionTracker: FermentationSessionTracker,
) : HomeItemSource {

    override fun observeItems(): Flow<List<HomeItemUi>> = combine(
        planRepository.observePlans(),
        sessionTracker.activeSessions.map { sessions -> sessions.map { it.planId } }.distinctUntilChanged(),
        photoRepository.observeBakePictures(),
        bakesToShopFor.observe(),
    ) { plans, timedIds, pictures, toShopFor ->
        plans.mapNotNull { plan ->
            val shopping = toShopFor.find { it.bake.id == plan.id }
            plan.targetBakeAt?.let { plan.toItem(bakeAt = it, isTimerRunning = plan.id in timedIds, pictures.ofSources[plan.sourcePlanId], shopping) }
        }
    }

    override fun observeShopping(): Flow<List<HomeShoppingUi>> =
        combine(bakesToShopFor.observe(), photoRepository.observeBakePictures()) { bakes, pictures ->
            bakes.mapNotNull { it.toUi(pictures.ofSources[it.bake.sourcePlanId]) }
        }

    /** The ids of a bake's ingredients are its own, so they are enough to find one. */
    override suspend fun setIngredientChecked(itemId: String, ingredientId: String, isChecked: Boolean) =
        planRepository.setIngredientChecked(ingredientId, isChecked)

    override suspend fun setAtHome(itemId: String, ingredientId: String, isAtHome: Boolean) {
        val bake = planRepository.observePlan(itemId).first() ?: return
        val nameKey = bake.ingredients.find { it.id == ingredientId }?.nameKey ?: return
        pantryRepository.setAtHome(nameKey, plannerRegistry.planners.find { it.id == bake.plannerId }?.ingredientName(nameKey) ?: nameKey, isAtHome)
    }

    private suspend fun BakeShopping.toUi(photo: CroppedPhoto?): HomeShoppingUi? {
        val planner = plannerRegistry.planners.find { it.id == bake.plannerId }
        return HomeShoppingUi(
            itemId = bake.id,
            title = bake.title,
            at = bake.targetBakeAt ?: return null,
            look = BakeLook(planner?.category ?: PlannerCategory.OTHER, planner?.iconRes),
            ingredients = (toBuy + atHome).map {
                HomeIngredientUi(
                    id = it.id,
                    name = planner?.ingredientName(it.nameKey) ?: it.nameKey,
                    isChecked = it.isChecked,
                    texts = ToppingTexts(it.amountGrams, gramsPerPiece(it.nameKey)),
                    icon = planner?.ingredientIcon(it.nameKey) ?: Res.drawable.ic_basket,
                    isAtHome = it in atHome,
                    canBeAtHome = !it.isAddedByHand(config),
                )
            },
            photo = photo,
        )
    }

    private suspend fun SavedPlanSummary.toItem(bakeAt: Instant, isTimerRunning: Boolean, photo: CroppedPhoto?, shopping: BakeShopping?): HomeItemUi {
        val planner = plannerRegistry.planners.find { it.id == plannerId }
        return HomeItemUi(
            id = id,
            title = title,
            summary = planner?.describePlan(configJson).orEmpty(),
            at = bakeAt,
            steps = planner?.steps(configJson, bakeAt, stepChanges).orEmpty(),
            checkedCount = shopping?.toBuy?.count { it.isChecked } ?: checkedCount,
            ingredientCount = shopping?.toBuy?.size ?: ingredientCount,
            route = planner?.planRoute(id, showTimeline = true),
            look = BakeLook(planner?.category ?: PlannerCategory.OTHER, planner?.iconRes),
            isTimerRunning = isTimerRunning,
            photo = photo,
            hasIngredientsAtHome = shopping?.atHome.orEmpty().isNotEmpty(),
        )
    }

    private suspend fun PlannerDescriptor.steps(configJson: String, bakeAt: Instant, stepChanges: Map<String, Int>): List<HomeStepUi>? {
        val timeline = (this as? DoughPlanner)?.readConfig(configJson)?.timeline(bakeAt, stepChanges) ?: return null
        return timeline.steps.map { HomeStepUi(stepTitle(it.titleKey), timeline.startOf(it), it.temperatureCelsius) }
    }
}
