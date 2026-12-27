package io.buszi.kitchenlab.core.planner.plan.model

import kotlinx.serialization.Serializable

/**
 * A step of a running bake that the user is moving.
 *
 * @property minutes how much later it should start, or sooner if negative.
 * @property keepsBakeTime whether the time in the fridge should make up for it.
 */
@Serializable
data class MovedStepDraft(val titleKey: String, val minutes: Int = 0, val keepsBakeTime: Boolean = true)
