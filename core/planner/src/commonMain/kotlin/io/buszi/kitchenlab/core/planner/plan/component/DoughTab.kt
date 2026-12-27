package io.buszi.kitchenlab.core.planner.plan.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.math.dough.DoughBatch
import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.math.dough.gramsPerPiece
import io.buszi.kitchenlab.core.planner.plan.model.PlanDetailUiState
import io.buszi.kitchenlab.core.planner.plan.previewPlan
import io.buszi.kitchenlab.core.planner.preview.PreviewDoughConfig
import io.buszi.kitchenlab.core.planner.preview.PreviewEggDoughConfig
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.plan_biga_portion
import io.buszi.kitchenlab.core.ui.component.IngredientRow
import io.buszi.kitchenlab.core.ui.component.ListSegment
import io.buszi.kitchenlab.core.ui.component.SegmentedList
import io.buszi.kitchenlab.core.ui.format.gramsOrPiecesText
import io.buszi.kitchenlab.core.ui.format.gramsText
import io.buszi.kitchenlab.core.ui.format.percentText
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.stringResource

/** What to weigh out for the dough. */
@Composable
internal fun DoughTab(plan: PlanDetailUiState.Ready, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        plan.config?.let { portionsText(it) }?.let { text ->
            Text(
                text = text,
                modifier = Modifier.testTag("dough_portions"),
                style = MaterialTheme.typography.bodyMedium.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        SegmentedList {
            plan.dough.forEachIndexed { index, item ->
                key(item.id) {
                    ListSegment(index, plan.dough.size) {
                        val gramsPerPiece = gramsPerPiece(item.nameKey)
                        IngredientRow(
                            name = plan.nameOf(item.nameKey),
                            amount = gramsOrPiecesText(item.amountGrams, gramsPerPiece),
                            checked = false,
                            onCheckedChange = null,
                            modifier = Modifier.testTag(item.nameKey),
                            supportingText = if (gramsPerPiece == null) null else gramsText(item.amountGrams),
                            bakersPercentage = item.bakersPercentage?.takeIf { gramsPerPiece == null }?.let { percentText(it, decimals = if (it < 1) 2 else 1) },
                            icon = plan.look.iconOf(item.nameKey),
                            contentPadding = PaddingValues(horizontal = Spacing.cardPadding, vertical = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

/** The list holds totals, so this says how to split them: into the biga, or between the pans. */
@Composable
private fun portionsText(config: DoughConfig): String? {
    config.calculate().biga?.let { biga ->
        return stringResource(
            Res.string.plan_biga_portion,
            gramsText(biga.flourGrams),
            gramsText(biga.waterGrams),
            gramsText(biga.yeastGrams),
        )
    }
    val batch = config.batch
    val portions = when (batch) {
        is DoughBatch.Pans -> batch.gramsPerPan
        is DoughBatch.Dishes -> batch.gramsPerDish
        is DoughBatch.Balls, is DoughBatch.Loaves, is DoughBatch.Servings -> emptyList()
    }
    if (portions.size < 2) return null
    return portions.mapIndexed { index, grams -> "${portionText(batch, index)}: ${gramsText(grams)}" }.joinToString(" · ")
}

@PreviewLightDark
@Composable
private fun DoughTabPreview() {
    PreviewSurface { DoughTab(previewPlan(PreviewDoughConfig.twoPans), Modifier.padding(16.dp)) }
}

@PreviewLightDark
@Composable
private fun EggDoughTabPreview() {
    PreviewSurface { DoughTab(previewPlan(PreviewEggDoughConfig), Modifier.padding(16.dp)) }
}
