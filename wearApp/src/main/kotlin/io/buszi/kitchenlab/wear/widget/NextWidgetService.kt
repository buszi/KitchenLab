package io.buszi.kitchenlab.wear.widget

import androidx.glance.wear.AssociateWithGlanceWearWidget
import androidx.glance.wear.GlanceWearWidget
import androidx.glance.wear.GlanceWearWidgetService

@AssociateWithGlanceWearWidget(NextWidget::class)
class NextWidgetService : GlanceWearWidgetService() {
    override val widget: GlanceWearWidget = NextWidget()
}
