package io.buszi.kitchenlab.feature.pasta.planner

import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.planner.PlannerDescriptor
import io.buszi.kitchenlab.core.pasta.PastaConfig
import io.buszi.kitchenlab.core.pasta.PastaStepKeys
import io.buszi.kitchenlab.core.planner.DoughPlannerDescriptor
import io.buszi.kitchenlab.core.planner.resources.ic_mix
import io.buszi.kitchenlab.core.planner.text.loadDoughText
import io.buszi.kitchenlab.core.ui.resources.ic_noodles
import io.buszi.kitchenlab.core.ui.resources.ic_pasta
import io.buszi.kitchenlab.core.ui.resources.ic_pot
import io.buszi.kitchenlab.core.ui.resources.ic_schedule
import io.buszi.kitchenlab.feature.pasta.PastaCalculatorRoute
import io.buszi.kitchenlab.feature.pasta.PastaPlanRoute
import io.buszi.kitchenlab.feature.pasta.resources.Res
import io.buszi.kitchenlab.feature.pasta.resources.planner_pasta_subtitle
import io.buszi.kitchenlab.feature.pasta.resources.planner_pasta_tags
import io.buszi.kitchenlab.feature.pasta.resources.planner_pasta_title
import io.buszi.kitchenlab.feature.pasta.resources.step_cook
import io.buszi.kitchenlab.feature.pasta.resources.step_cook_short
import io.buszi.kitchenlab.feature.pasta.resources.step_knead
import io.buszi.kitchenlab.feature.pasta.resources.step_knead_short
import io.buszi.kitchenlab.feature.pasta.resources.step_rest
import io.buszi.kitchenlab.feature.pasta.resources.step_rest_short
import io.buszi.kitchenlab.feature.pasta.resources.step_roll_and_cut
import io.buszi.kitchenlab.feature.pasta.resources.step_roll_and_cut_short
import org.koin.core.annotation.Single
import io.buszi.kitchenlab.core.planner.resources.Res as PlannerRes
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

private val stepTitles = mapOf(
    PastaStepKeys.KNEAD to Res.string.step_knead,
    PastaStepKeys.REST to Res.string.step_rest,
    PastaStepKeys.ROLL_AND_CUT to Res.string.step_roll_and_cut,
    PastaStepKeys.COOK to Res.string.step_cook,
)

private val shortStepTitles = mapOf(
    PastaStepKeys.KNEAD to Res.string.step_knead_short,
    PastaStepKeys.REST to Res.string.step_rest_short,
    PastaStepKeys.ROLL_AND_CUT to Res.string.step_roll_and_cut_short,
    PastaStepKeys.COOK to Res.string.step_cook_short,
)

private val stepIcons = mapOf(
    PastaStepKeys.KNEAD to PlannerRes.drawable.ic_mix,
    PastaStepKeys.REST to CoreRes.drawable.ic_schedule,
    PastaStepKeys.ROLL_AND_CUT to CoreRes.drawable.ic_noodles,
    PastaStepKeys.COOK to CoreRes.drawable.ic_pot,
)

@Single(binds = [PlannerDescriptor::class])
internal class PastaPlannerDescriptor : DoughPlannerDescriptor(toppingNames = emptyMap(), toppingIcons = emptyMap()) {
    override val id = PastaConfig.PLANNER_ID
    override val category = PlannerCategory.PASTA
    override val titleRes = Res.string.planner_pasta_title
    override val subtitleRes = Res.string.planner_pasta_subtitle
    override val iconRes = CoreRes.drawable.ic_pasta
    override val searchTagsRes = listOf(Res.string.planner_pasta_tags)
    override val route = PastaCalculatorRoute

    override fun planRoute(planId: String, showTimeline: Boolean) = PastaPlanRoute(planId, showTimeline)

    override fun readConfig(configJson: String) = PastaConfig.fromJson(configJson)

    override suspend fun stepTitle(titleKey: String) = loadDoughText(titleKey, stepTitles)

    override suspend fun stepShortTitle(titleKey: String) = loadDoughText(titleKey, shortStepTitles)

    override fun stepIcon(titleKey: String) = stepIcons[titleKey]
}
