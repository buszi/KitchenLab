package io.buszi.kitchenlab.core.bread

/** Localization keys of prep steps. Stored with saved plans, so never rename them. */
object BreadStepKeys {
    const val REST = "step_rest_bread"
    const val FIRST_FOLD = "step_first_fold_bread"
    const val FIRST_FOLD_WITH_OIL = "step_first_fold_with_oil_bread"
    const val FIRST_FOLD_WITH_SEEDS = "step_first_fold_with_seeds_bread"
    const val FIRST_FOLD_WITH_OIL_AND_SEEDS = "step_first_fold_with_oil_and_seeds_bread"
    const val SECOND_FOLD = "step_second_fold_bread"
    const val THIRD_FOLD = "step_third_fold_bread"
    const val SHAPE = "step_shape_bread"

    /** The loaf stays in the fridge meanwhile. */
    const val HEAT_OVEN = "step_heat_oven_bread"
}
