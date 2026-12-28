package io.buszi.kitchenlab.wear.item

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.ButtonGroup
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ListHeaderDefaults
import androidx.wear.compose.material3.ListSubHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices
import androidx.wear.compose.ui.tooling.preview.WearPreviewFontScales
import io.buszi.kitchenlab.core.watch.WatchButton
import io.buszi.kitchenlab.core.watch.WatchIcon
import io.buszi.kitchenlab.core.watch.WatchItem
import io.buszi.kitchenlab.wear.R
import io.buszi.kitchenlab.wear.WatchEvent
import io.buszi.kitchenlab.wear.component.ItemIcon
import io.buszi.kitchenlab.wear.component.PreviewData
import io.buszi.kitchenlab.wear.component.WatchList
import io.buszi.kitchenlab.wear.component.WatchPreview
import io.buszi.kitchenlab.wear.theme.accent
import io.buszi.kitchenlab.wear.theme.onAccent
import io.buszi.kitchenlab.wear.time.LocalNow
import io.buszi.kitchenlab.wear.time.clockText
import io.buszi.kitchenlab.wear.time.currentText
import io.buszi.kitchenlab.wear.time.remainingText
import io.buszi.kitchenlab.wear.time.tabular
import io.buszi.kitchenlab.wear.time.withNote

/** Only headers shrink at the edges of the screen. Plain text would overlap, since nothing scales it. */
@Composable
fun ItemContent(item: WatchItem, icon: WatchIcon?, pressedButtons: Set<String>, onEvent: (WatchEvent) -> Unit) {
    val now = LocalNow.current.time
    val nextSteps = item.steps.filter { it.startsAt > now }
    val spec = rememberTransformationSpec()
    WatchList(
        tag = "watch_item",
        edgeButton = item.link?.let { link ->
            { state ->
                EdgeButton(
                    onClick = { onEvent(WatchEvent.OpenOnPhone(link)) },
                    modifier = Modifier.testTag("watch_open_on_phone")
                        .scrollable(state, Orientation.Vertical, reverseDirection = true, overscrollEffect = rememberOverscrollEffect()),
                    buttonSize = EdgeButtonSize.Large,
                    colors = ButtonDefaults.filledTonalButtonColors(),
                ) { Text(stringResource(R.string.open_on_phone)) }
            }
        },
    ) {
        item {
            ListHeader(
                Modifier.fillMaxWidth().transformedHeight(this, spec).minimumVerticalContentPadding(ListHeaderDefaults.minimumTopListContentPadding),
                transformation = SurfaceTransformation(spec),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ItemIcon(icon, item.accent)
                    Text(item.title, textAlign = TextAlign.Center)
                }
            }
        }
        item {
            val remaining = item.remainingText()
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                if (remaining != null) {
                    Text(
                        remaining,
                        Modifier.testTag("watch_remaining"),
                        color = item.accent,
                        style = MaterialTheme.typography.displayLarge.tabular(),
                        textAlign = TextAlign.Center,
                    )
                }
                Text(item.currentText(), Modifier.testTag("watch_current"), textAlign = TextAlign.Center)
            }
        }
        if (item.buttons.isNotEmpty()) {
            // Two next to each other, however many the phone sends.
            item.buttons.chunked(2).forEach { buttons ->
                item { PhoneButtons(buttons, item, pressedButtons, onEvent, Modifier.fillMaxWidth()) }
            }
        }
        if (nextSteps.isNotEmpty()) {
            item {
                ListSubHeader(Modifier.fillMaxWidth().transformedHeight(this, spec), transformation = SurfaceTransformation(spec)) {
                    Text(stringResource(R.string.next_steps), Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                }
            }
            nextSteps.forEach { step ->
                item {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(clockText(step.startsAt), color = item.accent, style = MaterialTheme.typography.labelMedium.tabular())
                        Text(withNote(step.title, step.note), textAlign = TextAlign.Center)
                    }
                }
            }
        }
        if (item.detail.isNotEmpty()) {
            item {
                Text(
                    item.detail,
                    Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun PhoneButtons(buttons: List<WatchButton>, item: WatchItem, pressed: Set<String>, onEvent: (WatchEvent) -> Unit, modifier: Modifier) {
    ButtonGroup(modifier) {
        buttons.forEach { button ->
            val interactionSource = remember(button.id) { MutableInteractionSource() }
            Button(
                onClick = { onEvent(WatchEvent.Press(button.id)) },
                modifier = Modifier.animateWidth(interactionSource).testTag("watch_button_${button.id}"),
                enabled = button.id !in pressed,
                colors = ButtonDefaults.buttonColors(containerColor = item.accent, contentColor = item.onAccent),
                interactionSource = interactionSource,
            ) { Text(button.label, Modifier.fillMaxWidth(), textAlign = TextAlign.Center) }
        }
    }
}

@WearPreviewDevices
@WearPreviewFontScales
@Composable
private fun TimerPreview() = WatchPreview {
    ItemContent(PreviewData.timer, PreviewData.summary.icons["clock"], pressedButtons = setOf("add"), onEvent = {})
}

@WearPreviewDevices
@Composable
private fun BakePreview() = WatchPreview {
    ItemContent(PreviewData.bake, PreviewData.summary.icons["clock"], pressedButtons = emptySet(), onEvent = {})
}
