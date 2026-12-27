package io.buszi.kitchenlab.core.math.timeline

import kotlin.time.Instant

/**
 * A bake after one of its steps was moved.
 *
 * @property changes minutes added to its steps, by title key.
 */
data class MovedSteps(val changes: Map<String, Int>, val bakeAt: Instant)
