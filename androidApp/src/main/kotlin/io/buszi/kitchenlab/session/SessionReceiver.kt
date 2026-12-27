package io.buszi.kitchenlab.session

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.Job
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/** Handles stage changes, the notifications' buttons, and system events that would otherwise lose the timers. */
class SessionReceiver : BroadcastReceiver(), KoinComponent {
    private val tracker: AndroidFermentationSessionTracker by inject()

    override fun onReceive(context: Context, intent: Intent) {
        // Missing in system events.
        val planId = intent.identifier
        when {
            planId == null -> finishAfter { tracker.refresh() }
            intent.action == ACTION_STOP -> tracker.stop(planId)
            intent.action == ACTION_DISMISSED -> tracker.onDismissed(planId)
            intent.action == ACTION_NEXT_STAGE -> finishAfter { tracker.refresh(planId, isStageChange = true) }
        }
    }

    private fun finishAfter(refresh: () -> Job) {
        val result = goAsync()
        refresh().invokeOnCompletion { result.finish() }
    }

    companion object {
        const val ACTION_NEXT_STAGE = "io.buszi.kitchenlab.action.NEXT_STAGE"
        const val ACTION_STOP = "io.buszi.kitchenlab.action.STOP_TIMER"
        const val ACTION_DISMISSED = "io.buszi.kitchenlab.action.TIMER_DISMISSED"

        /** The identifier makes the intents of two plans different, since Android ignores extras when it compares them. */
        fun pendingIntent(context: Context, action: String, planId: String?): PendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            Intent(action).setClass(context, SessionReceiver::class.java).setIdentifier(planId),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}
