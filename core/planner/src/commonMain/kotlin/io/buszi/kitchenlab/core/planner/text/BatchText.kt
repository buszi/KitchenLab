package io.buszi.kitchenlab.core.planner.text

import androidx.compose.runtime.Composable
import io.buszi.kitchenlab.core.math.dough.DoughBatch
import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.ball_count_and_weight
import io.buszi.kitchenlab.core.planner.resources.ball_count_short
import io.buszi.kitchenlab.core.planner.resources.dish_count
import io.buszi.kitchenlab.core.planner.resources.dry_pasta
import io.buszi.kitchenlab.core.planner.resources.layer_count
import io.buszi.kitchenlab.core.planner.resources.loaf_count_and_weight
import io.buszi.kitchenlab.core.planner.resources.loaf_count_short
import io.buszi.kitchenlab.core.planner.resources.pan_count
import io.buszi.kitchenlab.core.planner.resources.serving_count_and_dry_weight
import io.buszi.kitchenlab.core.ui.format.gramsText
import io.buszi.kitchenlab.core.ui.format.loadGramsText
import io.buszi.kitchenlab.core.ui.format.loadPercentText
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** "4 balls × 260 g", "1 loaf × 1624 g", "2 pans", "4 servings · 412 g of dry pasta" or "1 dish · 5 layers · 280 g of dry pasta" */
@Composable
internal fun batchText(batch: DoughBatch): String = when (batch) {
    is DoughBatch.Balls -> pluralStringResource(Res.plurals.ball_count_and_weight, batch.count, batch.count, gramsText(batch.gramsPerBall))
    is DoughBatch.Loaves -> pluralStringResource(Res.plurals.loaf_count_and_weight, batch.count, batch.count, gramsText(batch.gramsPerLoaf.roundToInt().toDouble()))
    is DoughBatch.Pans -> batch.gramsPerPan.size.let { pluralStringResource(Res.plurals.pan_count, it, it) }
    is DoughBatch.Servings -> pluralStringResource(Res.plurals.serving_count_and_dry_weight, batch.count, batch.count, gramsText(batch.dryGrams.roundToInt().toDouble()))
    is DoughBatch.Dishes -> listOf(
        batch.gramsPerDish.size.let { pluralStringResource(Res.plurals.dish_count, it, it) },
        pluralStringResource(Res.plurals.layer_count, batch.layers, batch.layers),
        stringResource(Res.string.dry_pasta, gramsText(batch.dryGrams.roundToInt().toDouble())),
    ).joinToString(" · ")
}

/** "4 balls · 65%" or "4 servings · 412 g of dry pasta", for lists of plans. */
suspend fun loadPlanDescription(config: DoughConfig): String {
    val batch = when (val batch = config.batch) {
        is DoughBatch.Balls -> getPluralString(Res.plurals.ball_count_short, batch.count, batch.count)
        is DoughBatch.Loaves -> getPluralString(Res.plurals.loaf_count_short, batch.count, batch.count)
        is DoughBatch.Pans -> batch.gramsPerPan.size.let { getPluralString(Res.plurals.pan_count, it, it) }
        is DoughBatch.Servings -> getPluralString(Res.plurals.serving_count_and_dry_weight, batch.count, batch.count, loadGramsText(batch.dryGrams.roundToInt().toDouble()))
        is DoughBatch.Dishes -> listOf(
            batch.gramsPerDish.size.let { getPluralString(Res.plurals.dish_count, it, it) },
            getPluralString(Res.plurals.layer_count, batch.layers, batch.layers),
            getString(Res.string.dry_pasta, loadGramsText(batch.dryGrams.roundToInt().toDouble())),
        ).joinToString(" · ")
    }
    return listOfNotNull(batch, config.hydrationPercent?.let { loadPercentText(it) }).joinToString(" · ")
}
