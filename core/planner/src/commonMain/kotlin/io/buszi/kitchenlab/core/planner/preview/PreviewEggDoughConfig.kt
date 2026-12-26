package io.buszi.kitchenlab.core.planner.preview

import io.buszi.kitchenlab.core.math.dough.DoughBatch
import io.buszi.kitchenlab.core.math.dough.DoughBreakdown
import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.math.dough.DoughEggs
import io.buszi.kitchenlab.core.math.dough.DoughPortion
import io.buszi.kitchenlab.core.math.dough.EggSize
import io.buszi.kitchenlab.core.math.dough.toIngredients

/** A dough with eggs that is cooked, for this module's previews and tests. */
internal data object PreviewEggDoughConfig : DoughConfig by PreviewUnleavenedDoughConfig {
    override val batch = DoughBatch.Servings(count = 4, dryGrams = 412.0)
    override val hydrationPercent = null

    override fun calculate(): DoughBreakdown {
        val total = DoughPortion(250.0, 0.0, 0.0, 0.0, semolinaGrams = 108.0, eggs = DoughEggs(EggSize.L, whole = 3, yolks = 1))
        return DoughBreakdown(total, biga = null, finalDough = total)
    }

    override val shopping = calculate().total.toIngredients().map { it.copy(id = "", bakersPercentage = null) }

    override fun toDraft(title: String) = super<DoughConfig>.toDraft(title)
}
