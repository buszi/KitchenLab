package io.buszi.kitchenlab.wear.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.glance.wear.WearWidgetContentTooLargeException
import kotlin.time.Instant

object WidgetUpdates {
    private const val TAG = "WidgetUpdates"

    suspend fun redraw(context: Context) {
        try {
            NextWidget().triggerUpdateAll(context)
        } catch (e: WearWidgetContentTooLargeException) {
            Log.e(TAG, "Not drawn", e)
        }
    }

    /** Doesn't wake the watch: if it sleeps, the widget is drawn as soon as somebody looks at it. */
    fun scheduleAt(context: Context, time: Instant?) {
        val alarms = context.getSystemService(AlarmManager::class.java)
        val intent = PendingIntent.getBroadcast(context, 0, Intent(context, WidgetUpdateReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        if (time == null) alarms.cancel(intent) else alarms.setExactAndAllowWhileIdle(AlarmManager.RTC, time.toEpochMilliseconds(), intent)
    }
}
