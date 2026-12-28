package io.buszi.kitchenlab.wear.widget

import android.content.Context
import androidx.glance.wear.GlanceWearWidget
import androidx.glance.wear.WearWidgetData
import androidx.glance.wear.WearWidgetDocument
import androidx.glance.wear.core.ContainerInfo
import androidx.glance.wear.core.WearWidgetParams
import io.buszi.kitchenlab.wear.R
import io.buszi.kitchenlab.wear.phone.DataLayerPhoneConnection
import java.time.ZoneId
import kotlin.time.Clock
import kotlinx.coroutines.flow.first

/** The nearest timer, else the current step of what is being made, else what is planned next. */
class NextWidget : GlanceWearWidget() {
    override suspend fun provideWidgetData(context: Context, params: WearWidgetParams): WearWidgetData {
        val summary = DataLayerPhoneConnection(context).summary.first()
        val now = Clock.System.now()
        val content = summary?.widgetContentAt(now, ZoneId.systemDefault())
        // Always the last one, whatever this was drawn for.
        WidgetUpdates.scheduleAt(context, content?.validUntil)
        // A tile has more room than the large widget.
        val isLarge = params.containerType != ContainerInfo.CONTAINER_TYPE_SMALL
        val emptyText = context.getString(if (summary == null) R.string.no_data else R.string.nothing_planned)
        return WearWidgetDocument(background = { NextWidgetBackground(content?.item?.id) }) {
            NextWidgetContent(content, summary?.icons.orEmpty(), now, isLarge, params.widthDp.toInt(), emptyText)
        }
    }
}
