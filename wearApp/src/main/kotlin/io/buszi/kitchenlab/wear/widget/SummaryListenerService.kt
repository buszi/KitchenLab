package io.buszi.kitchenlab.wear.widget

import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.WearableListenerService
import io.buszi.kitchenlab.wear.phone.AppInfoPublisher
import kotlinx.coroutines.runBlocking

/** Draws the widget again when the phone sent something, also when the app isn't running, and answers with the version of this app. */
class SummaryListenerService : WearableListenerService() {
    /** Called on a thread of its own, which must not end before the widget is drawn. */
    override fun onDataChanged(events: DataEventBuffer) {
        AppInfoPublisher.publish(applicationContext)
        runBlocking { WidgetUpdates.redraw(this@SummaryListenerService) }
    }
}
