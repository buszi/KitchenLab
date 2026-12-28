package io.buszi.kitchenlab.wear.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.glance.wear.GlanceWearWidget
import androidx.glance.wear.WearWidgetData
import androidx.glance.wear.WearWidgetDocument
import androidx.glance.wear.core.ContainerInfo
import androidx.glance.wear.core.WearWidgetParams
import androidx.glance.wear.tooling.preview.RoundAllWidgetPreviewParams
import androidx.glance.wear.tooling.preview.SquircleAllWidgetPreviewParams
import androidx.glance.wear.tooling.preview.WearWidgetPreview
import android.content.Context
import io.buszi.kitchenlab.core.watch.WatchItem
import io.buszi.kitchenlab.wear.component.PreviewData
import java.time.ZoneOffset

private class SampleWidget(private val item: WatchItem) : GlanceWearWidget() {
    override suspend fun provideWidgetData(context: Context, params: WearWidgetParams): WearWidgetData {
        val content = PreviewData.summary.copy(items = listOf(item)).widgetContentAt(PreviewData.now, ZoneOffset.UTC)
        return WearWidgetDocument(background = { NextWidgetBackground(item.id) }) {
            NextWidgetContent(content, PreviewData.summary.icons, PreviewData.now, params.containerType == ContainerInfo.CONTAINER_TYPE_LARGE, params.widthDp.toInt(), emptyText = "")
        }
    }
}

@Preview(device = "spec:width=1000dp,height=1000dp,dpi=320")
@Composable
private fun BakeWidgetPreview(@PreviewParameter(SquircleAllWidgetPreviewParams::class) params: WearWidgetParams) = WearWidgetPreview(SampleWidget(PreviewData.bake), params)

@Preview(device = "spec:width=1000dp,height=1000dp,dpi=320")
@Composable
private fun TimerWidgetPreview(@PreviewParameter(RoundAllWidgetPreviewParams::class) params: WearWidgetParams) = WearWidgetPreview(SampleWidget(PreviewData.timer), params)
