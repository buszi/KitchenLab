package io.buszi.kitchenlab.core.planner.plan.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.planner.plan.model.PlanLook
import io.buszi.kitchenlab.core.planner.plan.model.TimelineStepUi
import io.buszi.kitchenlab.core.planner.plan.previewPlan
import io.buszi.kitchenlab.core.planner.preview.PreviewDoughConfig
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.timeline_after
import io.buszi.kitchenlab.core.planner.resources.timeline_start
import io.buszi.kitchenlab.core.planner.resources.times_change
import io.buszi.kitchenlab.core.ui.component.PrepTimelineItem
import io.buszi.kitchenlab.core.ui.format.celsiusText
import io.buszi.kitchenlab.core.ui.format.durationText
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.ic_schedule
import io.buszi.kitchenlab.core.ui.theme.Spacing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import io.buszi.kitchenlab.core.ui.resources.Res as CoreRes

/** @param onChangeTimes null if nothing can be changed. */
@Composable
internal fun TimelineTab(
    steps: List<TimelineStepUi>,
    names: Map<String, String>,
    look: PlanLook,
    onChangeTimes: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val dates = rememberDateFormat()
    Column(modifier.testTag("timeline")) {
        if (onChangeTimes != null) {
            FilledTonalButton(
                onClick = onChangeTimes,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).heightIn(min = Spacing.minTouchTarget).testTag("btn_change_times"),
            ) {
                Icon(painterResource(CoreRes.drawable.ic_schedule), contentDescription = null, Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(Res.string.times_change))
            }
        }
        steps.forEachIndexed { index, step ->
            PrepTimelineItem(
                time = step.startAt?.let { dates.weekdayAndTime(it) } ?: offsetText(step.offsetMinutes),
                title = names[step.titleKey] ?: step.titleKey,
                status = step.status,
                icon = look.iconOf(step.titleKey),
                modifier = Modifier.testTag(step.titleKey),
                duration = step.durationMinutes?.let { durationText(it) },
                temperature = step.temperatureCelsius?.let { celsiusText(it) },
                progress = step.progress,
                isFirst = index == 0,
                isLast = index == steps.lastIndex,
            )
        }
    }
}

/** How far into the preparation a step begins, for plans without dates. */
@Composable
private fun offsetText(minutes: Int): String =
    if (minutes == 0) stringResource(Res.string.timeline_start) else stringResource(Res.string.timeline_after, durationText(minutes))

@PreviewLightDark
@Composable
private fun TimelineTabPreview() {
    val plan = previewPlan(PreviewDoughConfig())
    val savedPlan = previewPlan(PreviewDoughConfig(), isBaking = false)
    PreviewSurface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(32.dp)) {
            TimelineTab(plan.steps, plan.names, plan.look, onChangeTimes = {})
            TimelineTab(savedPlan.steps, savedPlan.names, savedPlan.look, onChangeTimes = null)
        }
    }
}
