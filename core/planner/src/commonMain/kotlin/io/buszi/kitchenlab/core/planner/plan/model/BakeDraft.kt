package io.buszi.kitchenlab.core.planner.plan.model

import kotlin.time.Instant
import kotlinx.serialization.Serializable

/**
 * @property bakeAt the time picked so far for a new bake, or null if the user isn't starting one.
 * @property movedStep the change of a running bake, or null if the user isn't changing its times.
 */
@Serializable
data class BakeDraft(val bakeAt: Instant? = null, val movedStep: MovedStepDraft? = null)
