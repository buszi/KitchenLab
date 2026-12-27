package io.buszi.kitchenlab.feature.bread.planner

import io.buszi.kitchenlab.core.bread.BreadConfig
import io.buszi.kitchenlab.core.bread.BreadStepKeys
import io.buszi.kitchenlab.core.math.dough.DoughIngredientKeys
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.planner.PlannerDescriptor
import io.buszi.kitchenlab.core.planner.DoughPlannerDescriptor
import io.buszi.kitchenlab.core.planner.resources.ic_bake
import io.buszi.kitchenlab.core.planner.text.loadDoughText
import io.buszi.kitchenlab.core.planner.text.loadShortStepTitle
import io.buszi.kitchenlab.core.ui.resources.ic_schedule
import io.buszi.kitchenlab.feature.bread.BreadCalculatorRoute
import io.buszi.kitchenlab.feature.bread.BreadPlanRoute
import io.buszi.kitchenlab.feature.bread.resources.Res
import io.buszi.kitchenlab.feature.bread.resources.ic_fold
import io.buszi.kitchenlab.feature.bread.resources.ic_loaf
import io.buszi.kitchenlab.feature.bread.resources.planner_bread_subtitle
import io.buszi.kitchenlab.feature.bread.resources.planner_bread_tags
import io.buszi.kitchenlab.feature.bread.resources.planner_bread_title
import io.buszi.kitchenlab.feature.bread.resources.step_first_fold
import io.buszi.kitchenlab.feature.bread.resources.step_first_fold_short
import io.buszi.kitchenlab.feature.bread.resources.step_first_fold_with_oil
import io.buszi.kitchenlab.feature.bread.resources.step_first_fold_with_oil_and_seeds
import io.buszi.kitchenlab.feature.bread.resources.step_first_fold_with_seeds
import io.buszi.kitchenlab.feature.bread.resources.step_heat_oven
import io.buszi.kitchenlab.feature.bread.resources.step_heat_oven_short
import io.buszi.kitchenlab.feature.bread.resources.step_rest
import io.buszi.kitchenlab.feature.bread.resources.step_rest_short
import io.buszi.kitchenlab.feature.bread.resources.step_second_fold
import io.buszi.kitchenlab.feature.bread.resources.step_second_fold_short
import io.buszi.kitchenlab.feature.bread.resources.step_shape
import io.buszi.kitchenlab.feature.bread.resources.step_shape_short
import io.buszi.kitchenlab.feature.bread.resources.step_third_fold
import io.buszi.kitchenlab.feature.bread.resources.step_third_fold_short
import io.buszi.kitchenlab.feature.bread.resources.wheat_flour
import org.jetbrains.compose.resources.getString
import org.koin.core.annotation.Single
import io.buszi.kitchenlab.core.planner.resources.Res as PlannerRes
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** There are two flours in the dough, so the usual one needs a clearer name. */
private val ingredientNames = mapOf(DoughIngredientKeys.FLOUR to Res.string.wheat_flour)

private val stepTitles = mapOf(
    BreadStepKeys.REST to Res.string.step_rest,
    BreadStepKeys.FIRST_FOLD to Res.string.step_first_fold,
    BreadStepKeys.FIRST_FOLD_WITH_OIL to Res.string.step_first_fold_with_oil,
    BreadStepKeys.FIRST_FOLD_WITH_SEEDS to Res.string.step_first_fold_with_seeds,
    BreadStepKeys.FIRST_FOLD_WITH_OIL_AND_SEEDS to Res.string.step_first_fold_with_oil_and_seeds,
    BreadStepKeys.SECOND_FOLD to Res.string.step_second_fold,
    BreadStepKeys.THIRD_FOLD to Res.string.step_third_fold,
    BreadStepKeys.SHAPE to Res.string.step_shape,
    BreadStepKeys.HEAT_OVEN to Res.string.step_heat_oven,
)

private val shortStepTitles = mapOf(
    BreadStepKeys.REST to Res.string.step_rest_short,
    BreadStepKeys.FIRST_FOLD to Res.string.step_first_fold_short,
    BreadStepKeys.FIRST_FOLD_WITH_OIL to Res.string.step_first_fold_short,
    BreadStepKeys.FIRST_FOLD_WITH_SEEDS to Res.string.step_first_fold_short,
    BreadStepKeys.FIRST_FOLD_WITH_OIL_AND_SEEDS to Res.string.step_first_fold_short,
    BreadStepKeys.SECOND_FOLD to Res.string.step_second_fold_short,
    BreadStepKeys.THIRD_FOLD to Res.string.step_third_fold_short,
    BreadStepKeys.SHAPE to Res.string.step_shape_short,
    BreadStepKeys.HEAT_OVEN to Res.string.step_heat_oven_short,
)

private val stepIcons = mapOf(
    BreadStepKeys.REST to CoreRes.drawable.ic_schedule,
    BreadStepKeys.FIRST_FOLD to Res.drawable.ic_fold,
    BreadStepKeys.FIRST_FOLD_WITH_OIL to Res.drawable.ic_fold,
    BreadStepKeys.FIRST_FOLD_WITH_SEEDS to Res.drawable.ic_fold,
    BreadStepKeys.FIRST_FOLD_WITH_OIL_AND_SEEDS to Res.drawable.ic_fold,
    BreadStepKeys.SECOND_FOLD to Res.drawable.ic_fold,
    BreadStepKeys.THIRD_FOLD to Res.drawable.ic_fold,
    BreadStepKeys.SHAPE to Res.drawable.ic_loaf,
    BreadStepKeys.HEAT_OVEN to PlannerRes.drawable.ic_bake,
)

@Single(binds = [PlannerDescriptor::class])
internal class BreadPlannerDescriptor : DoughPlannerDescriptor(toppingNames = ingredientNames, toppingIcons = emptyMap()) {
    override val id = BreadConfig.PLANNER_ID
    override val category = PlannerCategory.BREAD
    override val titleRes = Res.string.planner_bread_title
    override val subtitleRes = Res.string.planner_bread_subtitle
    override val iconRes = Res.drawable.ic_loaf
    override val searchTagsRes = listOf(Res.string.planner_bread_tags)
    override val route = BreadCalculatorRoute

    override fun planRoute(planId: String, showTimeline: Boolean) = BreadPlanRoute(planId, showTimeline)

    override fun readConfig(configJson: String) = BreadConfig.fromJson(configJson)

    override suspend fun stepTitle(titleKey: String) = loadDoughText(titleKey, stepTitles)

    override suspend fun stepShortTitle(titleKey: String) =
        shortStepTitles[titleKey]?.let { getString(it) } ?: loadShortStepTitle(titleKey)

    override fun stepIcon(titleKey: String) = stepIcons[titleKey] ?: super.stepIcon(titleKey)
}
