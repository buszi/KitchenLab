package io.buszi.kitchenlab.core.planner.calculator

import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.math.dough.YeastDoughConfig
import io.buszi.kitchenlab.core.math.yeast.YeastEstimator
import kotlinx.coroutines.flow.MutableStateFlow

/** The calculator of a dough that rises. */
abstract class YeastCalculatorViewModel<C : YeastDoughConfig<C>>(
    mutableConfig: MutableStateFlow<C>,
    planRepository: PlanRepository,
    editedPlan: EditedPlan?,
    readConfig: (configJson: String) -> DoughConfig?,
) : CalculatorViewModel<C>(mutableConfig, planRepository, editedPlan, readConfig) {

    fun onEvent(event: CalculatorEvent) {
        val yeastPercent = uiState.value.yeastPercent
        update { config ->
            when (event) {
                is CalculatorEvent.UpdateFermentation -> config.withFermentation(event.change(config.fermentation))
                CalculatorEvent.IncreaseYeast -> config.withYeastPercent(yeastPercent.stepYeast(1))
                CalculatorEvent.DecreaseYeast -> config.withYeastPercent(yeastPercent.stepYeast(-1))
                CalculatorEvent.ResetYeast -> config.withYeastPercent(null)
            }
        }
    }

    /** Long fermentations need tiny doses, where a coarse step would skip most of the choices. */
    private fun Double.stepYeast(sign: Int): Double =
        step(sign * if (this < 0.2) 0.01 else 0.05, YeastEstimator.FRESH_PERCENT)
}
