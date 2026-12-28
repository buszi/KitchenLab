package io.buszi.kitchenlab.timer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.graphics.drawable.Icon
import io.buszi.kitchenlab.MainActivity
import io.buszi.kitchenlab.R
import io.buszi.kitchenlab.clockText
import io.buszi.kitchenlab.core.model.timer.KitchenTimer

/** Shows each timer in a notification of its own: a Live Update while it counts down, and an alarm while it rings. */
class KitchenTimerNotifier(private val context: Context) {
    private val manager = context.getSystemService(NotificationManager::class.java)

    /** The system counts down by itself. A `MetricStyle` would be bigger, but watches show it without the numbers. */
    fun showRunning(timer: KitchenTimer) {
        val notification = builder(timer, runningChannel())
            .setContentText(context.getString(R.string.timer_until, clockText(timer.endsAt)))
            .setCategory(Notification.CATEGORY_STOPWATCH)
            .setWhen(timer.endsAt.toEpochMilliseconds())
            .setShowWhen(true)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setOngoing(true)
            .setRequestPromotedOngoing(true)
            .build()
        manager.notify(runningId(timer.id), notification)
    }

    /** Whether Android shows anything, or drops it because the user hasn't allowed notifications. */
    fun isAllowed(): Boolean = manager.areNotificationsEnabled()

    fun cancelRunning(timerId: Int) = manager.cancel(runningId(timerId))

    fun showRinging(timer: KitchenTimer) = manager.notify(ringingId(timer.id), ringing(timer))

    fun cancelRinging(timerId: Int) = manager.cancel(ringingId(timerId))

    /** It counts up from the end, and swiping it away stops the timer. */
    fun ringing(timer: KitchenTimer): Notification = builder(timer, ringingChannel())
        .setContentText(context.getString(R.string.timer_ended))
        .setCategory(Notification.CATEGORY_ALARM)
        .setWhen(timer.endsAt.toEpochMilliseconds())
        .setShowWhen(true)
        .setUsesChronometer(true)
        .setOngoing(true)
        .setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE)
        .setDeleteIntent(KitchenTimerReceiver.pendingIntent(context, KitchenTimerReceiver.ACTION_STOP, timer.id))
        .build()

    fun ringingId(timerId: Int) = FIRST_RINGING_ID + timerId

    private fun runningId(timerId: Int) = FIRST_RUNNING_ID + timerId

    private fun builder(timer: KitchenTimer, channelId: String): Notification.Builder =
        Notification.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(context.getColor(R.color.terracotta))
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setContentTitle(timer.title)
            .setContentIntent(openCooking(timer))
            .addAction(action(timer, R.drawable.ic_stop, R.string.stop_timer, KitchenTimerReceiver.ACTION_STOP))
            .addAction(action(timer, R.drawable.ic_notification, R.string.add_minute, KitchenTimerReceiver.ACTION_ADD_MINUTE))

    private fun action(timer: KitchenTimer, icon: Int, title: Int, action: String): Notification.Action = Notification.Action.Builder(
        Icon.createWithResource(context, icon),
        context.getString(title),
        KitchenTimerReceiver.pendingIntent(context, action, timer.id),
    ).build()

    private fun openCooking(timer: KitchenTimer): PendingIntent = PendingIntent.getActivity(
        context,
        runningId(timer.id),
        MainActivity.openCookingIntent(context, timer.plannedRecipeId),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    /** Silent, because the user has just started the timer. */
    private fun runningChannel(): String = createChannel("cooking_timer", R.string.cooking_timer_channel, NotificationManager.IMPORTANCE_LOW)

    /** Without a sound of its own, because [AlarmSound] plays until the timer is stopped. */
    private fun ringingChannel(): String = createChannel("ringing_timer", R.string.ringing_timer_channel, NotificationManager.IMPORTANCE_HIGH)

    private fun createChannel(id: String, name: Int, importance: Int): String {
        val channel = NotificationChannel(id, context.getString(name), importance)
        channel.setSound(null, null)
        manager.createNotificationChannel(channel)
        return id
    }

    /** The dough timer has the ids below them. */
    private companion object {
        const val FIRST_RUNNING_ID = 1_000
        const val FIRST_RINGING_ID = 1_000_000
    }
}
