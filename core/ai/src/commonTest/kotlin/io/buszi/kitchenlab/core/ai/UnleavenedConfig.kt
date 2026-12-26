package io.buszi.kitchenlab.core.ai

import io.buszi.kitchenlab.core.math.dough.DoughBatch
import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.math.dough.DoughFormula
import io.buszi.kitchenlab.core.math.dough.DoughStepKeys
import io.buszi.kitchenlab.core.math.timeline.PrepTimelineGenerator
import io.buszi.kitchenlab.core.math.timeline.TimelineStage
import kotlin.time.Instant

/** A dough without yeast, salt and toppings. */
object UnleavenedConfig : DoughConfig {
    override val plannerId = "unleavened"
    override val batch = DoughBatch.Balls(count = 4, gramsPerBall = 150.0)
    override val hydrationPercent = 50.0

    override fun calculate() = DoughFormula(hydrationPercent, saltPercent = 0.0, yeastPercent = 0.0, bigaFlourPercent = null).breakdown(600.0)

    override fun timeline(bakeAt: Instant) =
        PrepTimelineGenerator.generate(listOf(TimelineStage(DoughStepKeys.MIX_DOUGH, 20)), DoughStepKeys.BAKE, bakeAt)

    override fun toJson() = plannerId
}
