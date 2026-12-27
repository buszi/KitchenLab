package io.buszi.kitchenlab.core.planner.plan.model

import kotlin.time.Instant

/**
 * How a running bake would go on after its next step is moved.
 *
 * @property titleKey of the step being moved.
 * @property startAt when that step would start.
 * @property bakeTitleKey of the last step.
 * @property canStartSooner false once the step would start right now.
 * @property hasFridge whether the fridge is still ahead, so that the user can choose to keep the time of baking.
 * @property isFridgeTooShort whether baking moves although the user wants to keep its time.
 */
data class TimesChangeUi(
    val titleKey: String,
    val startAt: Instant,
    val bakeTitleKey: String,
    val bakeAt: Instant,
    val canStartSooner: Boolean,
    val hasFridge: Boolean,
    val keepsBakeTime: Boolean,
    val isFridgeTooShort: Boolean,
)
