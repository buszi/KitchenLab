package io.buszi.kitchenlab.session

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import kotlin.time.Instant

/** Wakes the app when the next stage of a session starts, also while the phone is idle. Each session has its own alarm. */
class SessionAlarm(private val context: Context) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun schedule(planId: String, at: Instant) =
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.toEpochMilliseconds(), intent(planId))

    fun cancel(planId: String) = alarmManager.cancel(intent(planId))

    /** Up to version 2.8.0 there was only one, without an id. Android keeps it when the app is updated. */
    fun cancelOld() = alarmManager.cancel(intent(planId = null))

    private fun intent(planId: String?): PendingIntent = SessionReceiver.pendingIntent(context, SessionReceiver.ACTION_NEXT_STAGE, planId)
}
