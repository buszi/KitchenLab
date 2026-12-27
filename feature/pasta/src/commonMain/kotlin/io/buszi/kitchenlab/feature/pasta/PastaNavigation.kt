package io.buszi.kitchenlab.feature.pasta

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.core.planner.calculator.EditedPlan
import io.buszi.kitchenlab.core.planner.plan.PlanDetailScreen
import io.buszi.kitchenlab.core.planner.plan.model.PlanTab
import io.buszi.kitchenlab.core.ui.navigation.ContinuedRoute
import io.buszi.kitchenlab.feature.pasta.calculator.PastaCalculatorScreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

@Serializable
data object PastaCalculatorRoute : NavKey

/** A saved plan in its calculator. */
@Serializable
data class PastaEditRoute(val plan: EditedPlan) : NavKey

/**
 * One saved plan, or one bake.
 *
 * @property showTimeline opens the timeline instead of the shopping list.
 * @property startedFrom the plan whose screen turned into this bake.
 */
@Serializable
data class PastaPlanRoute(
    val planId: String,
    val showTimeline: Boolean = false,
    val startedFrom: String? = null,
) : NavKey, ContinuedRoute {
    override val cardRoute get() = copy(startedFrom = null)
}

/** Lets the back stack be saved and restored. Every route of this feature must be listed. */
val pastaRoutes = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(PastaCalculatorRoute::class)
        subclass(PastaEditRoute::class)
        subclass(PastaPlanRoute::class)
    }
}

/** @param onReplace receives the route that should take the current one's place: a plan just saved, or a bake just started. */
fun EntryProviderScope<NavKey>.pastaEntries(onOpen: (route: NavKey) -> Unit, onBack: () -> Unit, onReplace: (route: NavKey) -> Unit) {
    entry<PastaCalculatorRoute> {
        PastaCalculatorScreen(
            editedPlan = null,
            onBack = onBack,
            onPlanSaved = { planId -> onReplace(PastaPlanRoute(planId)) },
        )
    }
    entry<PastaEditRoute> { route ->
        PastaCalculatorScreen(
            editedPlan = route.plan,
            onBack = onBack,
            onPlanSaved = { onBack() },
        )
    }
    entry<PastaPlanRoute>(clazzContentKey = { it.startedFrom ?: it.planId }) { route ->
        PlanDetailScreen(
            planId = route.planId,
            initialTab = if (route.showTimeline) PlanTab.TIMELINE else PlanTab.TOPPINGS,
            onBack = onBack,
            onOpenPlan = { planId -> onOpen(PastaPlanRoute(planId)) },
            onEditPlan = { plan -> onOpen(PastaEditRoute(plan)) },
            onBakeStarted = { bakeId -> onReplace(PastaPlanRoute(bakeId, showTimeline = true, startedFrom = route.planId)) },
        )
    }
}
