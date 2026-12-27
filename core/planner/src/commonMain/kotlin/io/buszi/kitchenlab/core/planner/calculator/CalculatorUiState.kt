package io.buszi.kitchenlab.core.planner.calculator

import io.buszi.kitchenlab.core.math.dough.Biga
import io.buszi.kitchenlab.core.math.dough.DoughBreakdown
import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.math.dough.YeastDoughConfig

/** @property editedTitle the name of the saved plan being edited, or null for a new one. */
data class CalculatorUiState<out C : DoughConfig>(
    val config: C,
    val breakdown: DoughBreakdown,
    val editedTitle: String? = null,
)

/** What the yeast stepper shows: relative to the biga's flour when there is a biga, otherwise to all the flour. */
val CalculatorUiState<YeastDoughConfig<*>>.yeastPercent: Double
    get() = config.yeastPercentOverride ?: if (config.usesBiga) Biga.FRESH_YEAST_PERCENT else breakdown.yeastPercent

internal fun <C : DoughConfig> calculatorUiState(config: C, editedTitle: String? = null) =
    CalculatorUiState(config, config.calculate(), editedTitle)
