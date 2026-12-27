package io.buszi.kitchenlab.core.planner.calculator

import kotlinx.serialization.Serializable

/** A saved plan opened in its calculator, as it was then. Part of a route, so that the calculator is filled in right away. */
@Serializable
data class EditedPlan(val id: String, val title: String, val configJson: String)
