package io.buszi.kitchenlab.session

import android.app.Notification
import android.app.Notification.Metric
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.graphics.drawable.Icon
import io.buszi.kitchenlab.MainActivity
import io.buszi.kitchenlab.R
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.planner.PlannerDescriptor
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import io.buszi.kitchenlab.core.model.session.FermentationSession
import io.buszi.kitchenlab.core.model.session.SessionStage
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.time.Instant
import kotlin.time.toJavaInstant

/**
 * Shows each session as an Android 17 Live Update, tagged with the id of its plan. The system counts the remaining time
 * down by itself. A change of a Live Update is easy to miss, so each new step also gets a notification that pops up.
 */
class SessionNotifier(private val context: Context, private val plannerRegistry: PlannerRegistry) {
    private val manager = context.getSystemService(NotificationManager::class.java)

    /** The Live Update, always silent. */
    suspend fun showStage(session: FermentationSession, stage: SessionStage) {
        val planner = plannerOf(session)
        val titleKey = stage.step?.titleKey
        val stageTitle = titleKey?.let { stepTitle(session, it) } ?: context.getString(R.string.stage_before_start)
        // Each metric gets a third of the width, so the full name goes in the title.
        val stageShortTitle = when (titleKey) {
            null -> context.getString(R.string.stage_before_start_short)
            else -> planner?.stepShortTitle(titleKey) ?: titleKey
        }
        val temperature = stage.step?.temperatureCelsius?.let { Metric.FixedFloat(it.toFloat(), "°C", 0, 1) }
            ?: Metric.FixedText(context.getString(R.string.metric_no_temperature))
        val remaining = Metric.TimeDifference.forTimer(stage.endsAt.toJavaInstant(), Metric.TimeDifference.FORMAT_ADAPTIVE)

        val builder = builder(session, timerChannel())
            .setContentTitle("$stageTitle · ${session.planTitle}")
            .setStyle(
                Notification.MetricStyle()
                    .addMetric(Metric(Metric.FixedText(stageShortTitle), context.getString(R.string.metric_stage)))
                    .addMetric(Metric(remaining, context.getString(R.string.metric_remaining), Notification.SEMANTIC_STYLE_SAFE))
                    .addMetric(Metric(temperature, context.getString(R.string.metric_temperature)))
                    .setCriticalMetric(1),
            )
            .setCategory(Notification.CATEGORY_STOPWATCH)
            .setOngoing(true)
            .setRequestPromotedOngoing(true)
            .setDeleteIntent(SessionReceiver.pendingIntent(context, SessionReceiver.ACTION_DISMISSED, session.planId))
            .addAction(stopAction(session))
            // Always the same group: Android bundles several timers together, and removes them all when one leaves its group.
            .setGroup("$GROUP ${session.planId}")
            // The group has no summary, so leaving the sound to it is the platform's way to stay silent.
            .setGroupAlertBehavior(Notification.GROUP_ALERT_SUMMARY)
        manager.notify(session.planId, STAGE_ID, builder.build())
    }

    /** Pops up with a sound when a stage starts, and stays until it is swiped away, opened or replaced by the next step. */
    suspend fun showNextStep(session: FermentationSession, stage: SessionStage) {
        val step = stage.step ?: return
        val following = session.steps.first { it.startAt == stage.endsAt }
        val notification = builder(session, stepChannel())
            .setContentTitle(stepTitle(session, step.titleKey))
            .setContentText(context.getString(R.string.following_step, stepTitle(session, following.titleKey), timeText(following.startAt)))
            .setSubText(session.planTitle)
            .setCategory(Notification.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .build()
        manager.notify(session.planId, STEP_ID, notification)
    }

    /** The last step, which ends the session. */
    fun showBake(session: FermentationSession) {
        val notification = builder(session, stepChannel())
            .setContentTitle(context.getString(if (categoryOf(session)?.isCooked == true) R.string.time_to_cook else R.string.time_to_bake))
            .setContentText(session.planTitle)
            .setCategory(Notification.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .build()
        manager.notify(session.planId, STEP_ID, notification)
    }

    fun cancel(planId: String) {
        manager.cancel(planId, STAGE_ID)
        manager.cancel(planId, STEP_ID)
    }

    /** Up to version 2.8.0 there was only one, without a tag. It may still be shown after an update. */
    fun cancelOldStage() = manager.cancel(STAGE_ID)

    private fun builder(session: FermentationSession, channelId: String): Notification.Builder =
        Notification.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(context.getColor(colorOf(session)))
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setShowWhen(false)
            .setContentIntent(openPlan(session))

    private fun timerChannel(): String {
        manager.createNotificationChannel(
            NotificationChannel(TIMER_CHANNEL_ID, context.getString(R.string.timer_channel), NotificationManager.IMPORTANCE_DEFAULT),
        )
        return TIMER_CHANNEL_ID
    }

    /** A channel of its own, so that the user can choose its sound or turn it off without losing the timer. */
    private fun stepChannel(): String {
        val channel = NotificationChannel(STEP_CHANNEL_ID, context.getString(R.string.step_channel), NotificationManager.IMPORTANCE_HIGH)
        channel.enableVibration(true)
        manager.createNotificationChannel(channel)
        return STEP_CHANNEL_ID
    }

    private suspend fun stepTitle(session: FermentationSession, titleKey: String): String =
        plannerOf(session)?.stepTitle(titleKey) ?: titleKey

    /** "14:30", or "Sat 14:30" if that isn't today. */
    private fun timeText(instant: Instant): String {
        val time = instant.toJavaInstant().atZone(ZoneId.systemDefault())
        val pattern = if (time.toLocalDate() == LocalDate.now()) "HH:mm" else "EEE HH:mm"
        return DateTimeFormatter.ofPattern(pattern).format(time)
    }

    private fun colorOf(session: FermentationSession): Int =
        when (categoryOf(session)) {
            PlannerCategory.PIZZA -> R.color.category_pizza
            PlannerCategory.FOCACCIA -> R.color.category_focaccia
            PlannerCategory.PASTA -> R.color.category_pasta
            else -> R.color.category_other
        }

    private fun plannerOf(session: FermentationSession): PlannerDescriptor? = plannerRegistry.planners.find { it.id == session.plannerId }

    private fun categoryOf(session: FermentationSession): PlannerCategory? = plannerOf(session)?.category

    private fun openPlan(session: FermentationSession): PendingIntent = PendingIntent.getActivity(
        context,
        0,
        MainActivity.openPlanIntent(context, session.plannerId, session.planId).setIdentifier(session.planId),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private fun stopAction(session: FermentationSession): Notification.Action = Notification.Action.Builder(
        Icon.createWithResource(context, R.drawable.ic_stop),
        context.getString(R.string.stop_timer),
        SessionReceiver.pendingIntent(context, SessionReceiver.ACTION_STOP, session.planId),
    ).build()

    private companion object {
        const val TIMER_CHANNEL_ID = "fermentation_timer"
        const val STEP_CHANNEL_ID = "next_step"
        const val GROUP = "timer"
        const val STAGE_ID = 1
        const val STEP_ID = 2
    }
}
