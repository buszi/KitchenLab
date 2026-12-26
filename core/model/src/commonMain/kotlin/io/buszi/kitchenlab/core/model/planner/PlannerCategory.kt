package io.buszi.kitchenlab.core.model.planner

enum class PlannerCategory {
    PIZZA, BREAD, FOCACCIA, PASTA, OTHER;

    /** Whether it is cooked rather than baked, so that the app uses the right words. */
    val isCooked: Boolean get() = this == PASTA
}
