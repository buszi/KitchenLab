package io.buszi.kitchenlab.core.planner.plan.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.planner.plan.PlanDetailEvent
import io.buszi.kitchenlab.core.planner.plan.model.TimesChangeUi
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.dialog_save
import io.buszi.kitchenlab.core.planner.resources.times_change
import io.buszi.kitchenlab.core.planner.resources.times_change_hint
import io.buszi.kitchenlab.core.planner.resources.times_fridge_too_short
import io.buszi.kitchenlab.core.planner.resources.times_hour
import io.buszi.kitchenlab.core.planner.resources.times_keep
import io.buszi.kitchenlab.core.planner.resources.times_keep_hint
import io.buszi.kitchenlab.core.planner.resources.times_minutes
import io.buszi.kitchenlab.core.planner.resources.times_now
import io.buszi.kitchenlab.core.planner.resources.times_step
import io.buszi.kitchenlab.core.ui.component.KitchenLabSheet
import io.buszi.kitchenlab.core.ui.component.RollingText
import io.buszi.kitchenlab.core.ui.component.SheetButton
import io.buszi.kitchenlab.core.ui.component.SheetContent
import io.buszi.kitchenlab.core.ui.component.TactileStepperCard
import io.buszi.kitchenlab.core.ui.component.Unfold
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_schedule
import io.buszi.kitchenlab.core.ui.theme.Spacing
import io.buszi.kitchenlab.core.ui.theme.tabular
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** Moves the next step of a running bake. @param change null closes it. */
@Composable
internal fun ChangeTimesSheet(change: TimesChangeUi?, nameOf: (titleKey: String) -> String, onEvent: (PlanDetailEvent) -> Unit) {
    KitchenLabSheet(change, onDismiss = { onEvent(PlanDetailEvent.DismissTimes) }) {
        ChangeTimesSheetContent(it, nameOf, onEvent)
    }
}

@Composable
private fun ChangeTimesSheetContent(change: TimesChangeUi, nameOf: (titleKey: String) -> String, onEvent: (PlanDetailEvent) -> Unit) {
    val dates = rememberDateFormat()
    val time = dates.time(change.startAt)
    SheetContent(
        icon = painterResource(CoreRes.drawable.ic_schedule),
        title = stringResource(Res.string.times_change),
        message = stringResource(Res.string.times_change_hint),
    ) {
        RollingText(
            text = stringResource(Res.string.times_step, nameOf(change.titleKey), dates.weekdayAndTime(change.startAt)),
            modifier = Modifier.semantics { heading() }.testTag("moved_step"),
            style = MaterialTheme.typography.titleMedium.tabular(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TactileStepperCard(
                label = stringResource(Res.string.times_hour),
                value = time.substringBefore(':'),
                onDecrease = { onEvent(PlanDetailEvent.MoveStep(-60)) },
                onIncrease = { onEvent(PlanDetailEvent.MoveStep(60)) },
                testTag = "stepper_step_hour",
                modifier = Modifier.weight(1f),
                decreaseEnabled = change.canStartSooner,
            )
            TactileStepperCard(
                label = stringResource(Res.string.times_minutes),
                value = time.substringAfter(':'),
                onDecrease = { onEvent(PlanDetailEvent.MoveStep(-5)) },
                onIncrease = { onEvent(PlanDetailEvent.MoveStep(5)) },
                testTag = "stepper_step_minutes",
                modifier = Modifier.weight(1f),
                decreaseEnabled = change.canStartSooner,
            )
        }
        FilledTonalButton(
            onClick = { onEvent(PlanDetailEvent.MoveStepToNow) },
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier.fillMaxWidth().heightIn(min = Spacing.minTouchTarget).testTag("btn_step_now"),
            enabled = change.canStartSooner,
        ) {
            Text(stringResource(Res.string.times_now))
        }
        if (change.hasFridge) KeepSwitch(change.keepsBakeTime, onChange = { onEvent(PlanDetailEvent.KeepBakeTime(it)) })
        Unfold(change.isFridgeTooShort) {
            Text(
                text = stringResource(Res.string.times_fridge_too_short),
                modifier = Modifier.testTag("fridge_too_short"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        if (change.titleKey != change.bakeTitleKey) {
            RollingText(
                text = stringResource(Res.string.times_step, nameOf(change.bakeTitleKey), dates.weekdayAndTime(change.bakeAt)),
                modifier = Modifier.testTag("moved_bake"),
                style = MaterialTheme.typography.titleMedium.tabular(),
            )
        }
        SheetButton(stringResource(Res.string.dialog_save), onClick = { onEvent(PlanDetailEvent.SaveTimes) }, testTag = "btn_save_times")
    }
}

@Composable
private fun KeepSwitch(isKept: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Spacing.minTouchTarget)
            .toggleable(isKept, role = Role.Switch, onValueChange = onChange)
            .testTag("switch_keep_bake_time"),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(Res.string.times_keep), style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(Res.string.times_keep_hint), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = isKept, onCheckedChange = null)
    }
}

private val previewChange = Instant.parse("2026-12-26T18:00:00Z").let { bakeAt ->
    TimesChangeUi("Third fold", bakeAt - 9.hours, "Bake", bakeAt, canStartSooner = true, hasFridge = true, keepsBakeTime = true, isFridgeTooShort = false)
}

@PreviewLightDark
@Composable
private fun ChangeTimesSheetPreview() {
    PreviewSurface { ChangeTimesSheetContent(previewChange, { it }, {}) }
}

@PreviewLightDark
@Composable
private fun FridgeTooShortPreview() {
    PreviewSurface { ChangeTimesSheetContent(previewChange.copy(canStartSooner = false, isFridgeTooShort = true), { it }, {}) }
}

@PreviewLightDark
@Composable
private fun BakeMovedPreview() {
    PreviewSurface { ChangeTimesSheetContent(previewChange.copy(titleKey = "Bake", startAt = previewChange.bakeAt, hasFridge = false), { it }, {}) }
}
