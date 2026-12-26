package io.buszi.kitchenlab.core.pasta

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** What binds the flour. The serial names are saved with plans, so never change them. */
@Serializable
enum class PastaMode {
    /** Flour, semolina or a mix of both, with whole eggs and yolks. */
    @SerialName("eggs")
    EGGS,

    /** Only semolina and water. */
    @SerialName("water")
    WATER,
}
