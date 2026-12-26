package io.buszi.kitchenlab.core.pasta

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** What says how much dough to make. The serial names are saved with plans, so never change them. */
@Serializable
enum class PastaMeasure {
    /** Servings of dry pasta. */
    @SerialName("dry_weight")
    DRY_WEIGHT,

    /** The dishes that sheets have to cover, see [LasagnaInput]. */
    @SerialName("lasagna")
    LASAGNA,
}
