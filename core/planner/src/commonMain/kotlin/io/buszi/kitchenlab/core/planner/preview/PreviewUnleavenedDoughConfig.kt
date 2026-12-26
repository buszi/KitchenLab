package io.buszi.kitchenlab.core.planner.preview

import io.buszi.kitchenlab.core.math.dough.DoughBatch
import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.math.dough.DoughFormula
import io.buszi.kitchenlab.core.math.dough.DoughStepKeys
import io.buszi.kitchenlab.core.math.timeline.PrepTimelineGenerator
import io.buszi.kitchenlab.core.math.timeline.TimelineStage
import kotlin.time.Instant

/** A dough without yeast, salt and toppings, for this module's previews and tests. */
internal data object PreviewUnleavenedDoughConfig : DoughConfig {
    override val plannerId = "preview"
    override val batch = DoughBatch.Balls(count = 4, gramsPerBall = 150.0)
    override val hydrationPercent = 50.0

    override fun calculate() = DoughFormula(hydrationPercent, saltPercent = 0.0, yeastPercent = 0.0, bigaFlourPercent = null)
        .breakdown(totalWeightGrams = batch.count * batch.gramsPerBall)

    override fun timeline(bakeAt: Instant) = PrepTimelineGenerator.generate(
        stages = listOf(TimelineStage(DoughStepKeys.MIX_DOUGH, 20), TimelineStage(DoughStepKeys.SHAPE_BALLS, 40)),
        bakeTitleKey = DoughStepKeys.BAKE,
        bakeAt = bakeAt,
    )

    override fun toJson() = "unleavened"
}
