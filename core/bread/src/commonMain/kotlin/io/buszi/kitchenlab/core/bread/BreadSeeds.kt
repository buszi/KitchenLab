package io.buszi.kitchenlab.core.bread

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Roasted seeds in the dough. The serial names are saved with plans, so never change them. */
@Serializable
enum class BreadSeeds {
    @SerialName("none")
    NONE,

    @SerialName("sunflower")
    SUNFLOWER,

    @SerialName("pumpkin")
    PUMPKIN,

    /** Half of each. */
    @SerialName("both")
    BOTH,
}
