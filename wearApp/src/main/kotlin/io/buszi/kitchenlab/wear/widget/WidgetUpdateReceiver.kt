package io.buszi.kitchenlab.wear.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.buszi.kitchenlab.wear.phone.AppInfoPublisher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** When something changes with time, and after what makes Android forget the alarm or changes how times are shown. */
class WidgetUpdateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) AppInfoPublisher.publish(context.applicationContext)
        val result = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                WidgetUpdates.redraw(context.applicationContext)
            } finally {
                result.finish()
            }
        }
    }
}
