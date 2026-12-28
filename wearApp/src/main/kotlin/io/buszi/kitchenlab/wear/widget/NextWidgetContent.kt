package io.buszi.kitchenlab.wear.widget

import android.app.PendingIntent
import android.content.Context
import android.graphics.Bitmap
import androidx.compose.remote.creation.compose.action.RemoteAction
import androidx.compose.remote.creation.compose.action.rememberPendingIntentAction
import androidx.compose.remote.creation.compose.layout.RemoteAlignment
import androidx.compose.remote.creation.compose.layout.RemoteArrangement
import androidx.compose.remote.creation.compose.layout.RemoteBox
import androidx.compose.remote.creation.compose.layout.RemoteColumn
import androidx.compose.remote.creation.compose.layout.RemoteComposable
import androidx.compose.remote.creation.compose.layout.RemoteImage
import androidx.compose.remote.creation.compose.layout.RemoteRow
import androidx.compose.remote.creation.compose.modifier.RemoteModifier
import androidx.compose.remote.creation.compose.modifier.background
import androidx.compose.remote.creation.compose.modifier.clickable
import androidx.compose.remote.creation.compose.modifier.fillMaxSize
import androidx.compose.remote.creation.compose.modifier.fillMaxWidth
import androidx.compose.remote.creation.compose.modifier.size
import androidx.compose.remote.creation.compose.modifier.width
import androidx.compose.remote.creation.compose.state.RemoteColor
import androidx.compose.remote.creation.compose.state.RemoteImageBitmap
import androidx.compose.remote.creation.compose.state.rc
import androidx.compose.remote.creation.compose.state.rdp
import androidx.compose.remote.creation.compose.state.rf
import androidx.compose.remote.creation.compose.state.rs
import androidx.compose.remote.creation.compose.text.RemoteTextAlign
import androidx.compose.remote.creation.compose.text.RemoteTextOverflow
import androidx.compose.remote.creation.compose.text.RemoteTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.wear.compose.remote.material3.RemoteMaterialTheme
import androidx.wear.compose.remote.material3.RemoteText
import io.buszi.kitchenlab.core.watch.WatchIcon
import io.buszi.kitchenlab.wear.MainActivity
import io.buszi.kitchenlab.wear.theme.WatchColors
import io.buszi.kitchenlab.wear.theme.parseColor
import io.buszi.kitchenlab.wear.time.clockText
import io.buszi.kitchenlab.wear.time.withNote
import java.time.ZoneId
import kotlin.time.Instant

/** Up to the edges, so that a tap there opens the item too. */
@RemoteComposable
@Composable
fun NextWidgetBackground(itemId: String?) {
    RemoteBox(RemoteModifier.fillMaxSize().background(WatchColors.surfaceContainer.rc).clickable(openAction(itemId)))
}

@RemoteComposable
@Composable
fun NextWidgetContent(content: WidgetContent?, icons: Map<String, WatchIcon>, now: Instant, isLarge: Boolean, width: Int, emptyText: String) {
    val modifier = RemoteModifier.fillMaxSize().clickable(openAction(content?.item?.id))
    if (content == null) {
        RemoteBox(modifier, contentAlignment = RemoteAlignment.Center) {
            Line(emptyText, WatchColors.onSurface.rc, RemoteMaterialTheme.typography.bodyMedium, align = RemoteTextAlign.Center, maxLines = if (isLarge) 4 else 3)
        }
        return
    }
    val color = content.item.color?.let(::parseColor) ?: WatchColors.primary
    val accent = color.rc
    val icon = remember { icons[content.item.icon]?.toBitmap(color.toArgb()) }
    if (isLarge) LargeContent(content, icon, accent, now, modifier) else SmallContent(content, icon, accent, now, textWidth = width - if (icon == null) 0 else 38, modifier)
}

@RemoteComposable
@Composable
/** @param textWidth in dp. With a weight instead, a long title is measured by the width of the row and cut off without an ellipsis. */
private fun SmallContent(content: WidgetContent, icon: Bitmap?, accent: RemoteColor, now: Instant, textWidth: Int, modifier: RemoteModifier) {
    RemoteRow(modifier, verticalAlignment = RemoteAlignment.CenterVertically) {
        // The space is a part of the box, because the row leaves its own spacing out when it measures a long title.
        if (icon != null) RemoteBox(RemoteModifier.width(38.rdp)) { ItemImage(icon, RemoteModifier.size(28.rdp)) }
        RemoteColumn(RemoteModifier.width(textWidth.rdp)) {
            Line(content.item.title, WatchColors.onSurface.rc, RemoteMaterialTheme.typography.titleMedium)
            TimeOrText(content, accent, now, RemoteMaterialTheme.typography.numeralExtraSmall)
        }
    }
}

@RemoteComposable
@Composable
private fun LargeContent(content: WidgetContent, icon: Bitmap?, accent: RemoteColor, now: Instant, modifier: RemoteModifier) {
    val next = content.nextStep
    RemoteColumn(modifier, verticalArrangement = RemoteArrangement.Center) {
        RemoteRow(RemoteModifier.fillMaxWidth(), horizontalArrangement = RemoteArrangement.spacedBy(8.rdp), verticalAlignment = RemoteAlignment.CenterVertically) {
            if (icon != null) ItemImage(icon, RemoteModifier.size(20.rdp))
            Line(content.item.title, WatchColors.onSurface.rc, RemoteMaterialTheme.typography.titleMedium, RemoteModifier.weight(1f.rf))
        }
        TimeOrText(content, accent, now, RemoteMaterialTheme.typography.numeralSmall)
        if (content.hasTime && content.text.isNotEmpty()) Line(content.text, WatchColors.onSurface.rc, RemoteMaterialTheme.typography.bodyMedium)
        if (next != null) {
            val time = clockText(next.startsAt, now, ZoneId.systemDefault(), LocalConfiguration.current.locales[0])
            Line("$time ${withNote(next.title, next.note)}", WatchColors.onSurfaceVariant.rc, RemoteMaterialTheme.typography.bodySmall)
        }
    }
}

private val WidgetContent.hasTime: Boolean get() = endsAt != null || endedText != null

/** The countdown, or that it is over, or else what the phone wrote. */
@RemoteComposable
@Composable
private fun TimeOrText(content: WidgetContent, accent: RemoteColor, now: Instant, style: RemoteTextStyle) {
    val end = content.endsAt
    when {
        end != null -> RemoteText(remoteCountdown(end, now), color = accent, maxLines = 1, style = style)
        content.endedText != null -> Line(content.endedText, accent, RemoteMaterialTheme.typography.titleMedium)
        else -> Line(content.text, accent, RemoteMaterialTheme.typography.bodyMedium)
    }
}

@RemoteComposable
@Composable
private fun Line(
    text: String,
    color: RemoteColor,
    style: RemoteTextStyle,
    modifier: RemoteModifier = RemoteModifier.fillMaxWidth(),
    align: RemoteTextAlign = RemoteTextAlign.Start,
    maxLines: Int = 1,
) {
    RemoteText(text.rs, modifier, color = color, textAlign = align, overflow = RemoteTextOverflow.Ellipsis, maxLines = maxLines, style = style)
}

@RemoteComposable
@Composable
private fun ItemImage(icon: Bitmap, modifier: RemoteModifier) {
    RemoteImage(RemoteImageBitmap(icon.asImageBitmap()), contentDescription = null, modifier = modifier)
}

@Composable
private fun openAction(itemId: String?): RemoteAction = rememberPendingIntentAction { context: Context ->
    PendingIntent.getActivity(context, 0, MainActivity.intentFor(context, itemId), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
}
