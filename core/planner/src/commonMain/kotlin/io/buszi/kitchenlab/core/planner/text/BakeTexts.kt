package io.buszi.kitchenlab.core.planner.text

import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.bake_again
import io.buszi.kitchenlab.core.planner.resources.bake_archived_delete_message
import io.buszi.kitchenlab.core.planner.resources.bake_delete
import io.buszi.kitchenlab.core.planner.resources.bake_delete_message
import io.buszi.kitchenlab.core.planner.resources.bake_delete_title
import io.buszi.kitchenlab.core.planner.resources.bake_finish_title
import io.buszi.kitchenlab.core.planner.resources.bake_schedule_hint
import io.buszi.kitchenlab.core.planner.resources.bake_start
import io.buszi.kitchenlab.core.planner.resources.bake_time
import io.buszi.kitchenlab.core.planner.resources.cook_again
import io.buszi.kitchenlab.core.planner.resources.cook_archived_delete_message
import io.buszi.kitchenlab.core.planner.resources.cook_delete
import io.buszi.kitchenlab.core.planner.resources.cook_delete_message
import io.buszi.kitchenlab.core.planner.resources.cook_delete_title
import io.buszi.kitchenlab.core.planner.resources.cook_finish_title
import io.buszi.kitchenlab.core.planner.resources.cook_plan_duration
import io.buszi.kitchenlab.core.planner.resources.cook_schedule_hint
import io.buszi.kitchenlab.core.planner.resources.cook_start
import io.buszi.kitchenlab.core.planner.resources.cook_time
import io.buszi.kitchenlab.core.planner.resources.ic_bake
import io.buszi.kitchenlab.core.planner.resources.plan_duration
import io.buszi.kitchenlab.core.planner.resources.schedule_bake_in_past
import io.buszi.kitchenlab.core.planner.resources.schedule_cook_in_past
import io.buszi.kitchenlab.core.planner.resources.schedule_start_and_bake
import io.buszi.kitchenlab.core.planner.resources.schedule_start_and_cook
import io.buszi.kitchenlab.core.ui.resources.ic_pot
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** The words for making a plan, which depend on whether it is baked or cooked. */
internal class BakeTexts(
    val icon: DrawableResource,
    val start: StringResource,
    val again: StringResource,
    val time: StringResource,
    val timeInPast: StringResource,
    val startAndTime: StringResource,
    val scheduleHint: StringResource,
    val duration: StringResource,
    val finishTitle: StringResource,
    val delete: StringResource,
    val deleteTitle: StringResource,
    val deleteMessage: StringResource,
    val archivedDeleteMessage: StringResource,
)

private val baked = BakeTexts(
    icon = Res.drawable.ic_bake,
    start = Res.string.bake_start,
    again = Res.string.bake_again,
    time = Res.string.bake_time,
    timeInPast = Res.string.schedule_bake_in_past,
    startAndTime = Res.string.schedule_start_and_bake,
    scheduleHint = Res.string.bake_schedule_hint,
    duration = Res.string.plan_duration,
    finishTitle = Res.string.bake_finish_title,
    delete = Res.string.bake_delete,
    deleteTitle = Res.string.bake_delete_title,
    deleteMessage = Res.string.bake_delete_message,
    archivedDeleteMessage = Res.string.bake_archived_delete_message,
)

private val cooked = BakeTexts(
    icon = CoreRes.drawable.ic_pot,
    start = Res.string.cook_start,
    again = Res.string.cook_again,
    time = Res.string.cook_time,
    timeInPast = Res.string.schedule_cook_in_past,
    startAndTime = Res.string.schedule_start_and_cook,
    scheduleHint = Res.string.cook_schedule_hint,
    duration = Res.string.cook_plan_duration,
    finishTitle = Res.string.cook_finish_title,
    delete = Res.string.cook_delete,
    deleteTitle = Res.string.cook_delete_title,
    deleteMessage = Res.string.cook_delete_message,
    archivedDeleteMessage = Res.string.cook_archived_delete_message,
)

internal val PlannerCategory.bakeTexts: BakeTexts get() = if (isCooked) cooked else baked
