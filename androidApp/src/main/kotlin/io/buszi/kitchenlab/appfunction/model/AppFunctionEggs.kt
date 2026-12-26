package io.buszi.kitchenlab.appfunction.model

import androidx.appfunctions.AppFunctionSerializable
import io.buszi.kitchenlab.core.ai.model.EggAmounts

/** The eggs in a pasta dough, in whole pieces. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class AppFunctionEggs(
    /** The size of the eggs, "M" or "L". */
    val size: String,
    /** How many whole eggs go into the dough. */
    val whole: Int,
    /** How many yolks go into the dough besides the whole eggs. Each comes from an egg of its own. */
    val yolks: Int,
)

internal fun EggAmounts.toAppFunction() = AppFunctionEggs(size, whole, yolks)
