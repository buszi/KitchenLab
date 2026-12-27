package io.buszi.kitchenlab.feature.bread

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.core.planner.calculator.EditedPlan
import io.buszi.kitchenlab.core.planner.plan.PlanDetailScreen
import io.buszi.kitchenlab.core.planner.plan.model.PlanTab
import io.buszi.kitchenlab.core.ui.navigation.ContinuedRoute
import io.buszi.kitchenlab.feature.bread.calculator.BreadCalculatorScreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

@Serializable
data object BreadCalculatorRoute : NavKey

/** A saved plan in its calculator. */
@Serializable
data class BreadEditRoute(val plan: EditedPlan) : NavKey

/**
 * One saved plan, or one bake.
 *
 * @property showTimeline opens the timeline instead of the toppings.
 * @property startedFrom the plan whose screen turned into this bake.
 */
@Serializable
data class BreadPlanRoute(
    val planId: String,
    val showTimeline: Boolean = false,
    val startedFrom: String? = null,
) : NavKey, ContinuedRoute {
    override val cardRoute get() = copy(startedFrom = null)
}

/** Lets the back stack be saved and restored. Every route of this feature must be listed. */
val breadRoutes = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(BreadCalculatorRoute::class)
        subclass(BreadEditRoute::class)
        subclass(BreadPlanRoute::class)
    }
}

/** @param onReplace receives the route that should take the current one's place: a plan just saved, or a bake just started. */
fun EntryProviderScope<NavKey>.breadEntries(onOpen: (route: NavKey) -> Unit, onBack: () -> Unit, onReplace: (route: NavKey) -> Unit) {
    entry<BreadCalculatorRoute> {
        BreadCalculatorScreen(
            editedPlan = null,
            onBack = onBack,
            onPlanSaved = { planId -> onReplace(BreadPlanRoute(planId)) },
        )
    }
    entry<BreadEditRoute> { route ->
        BreadCalculatorScreen(
            editedPlan = route.plan,
            onBack = onBack,
            onPlanSaved = { onBack() },
        )
    }
    entry<BreadPlanRoute>(clazzContentKey = { it.startedFrom ?: it.planId }) { route ->
        PlanDetailScreen(
            planId = route.planId,
            initialTab = if (route.showTimeline) PlanTab.TIMELINE else PlanTab.TOPPINGS,
            onBack = onBack,
            onOpenPlan = { planId -> onOpen(BreadPlanRoute(planId)) },
            onEditPlan = { plan -> onOpen(BreadEditRoute(plan)) },
            onBakeStarted = { bakeId -> onReplace(BreadPlanRoute(bakeId, showTimeline = true, startedFrom = route.planId)) },
        )
    }
}
