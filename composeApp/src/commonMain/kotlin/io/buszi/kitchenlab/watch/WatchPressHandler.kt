package io.buszi.kitchenlab.watch

import io.buszi.kitchenlab.core.model.session.FermentationSessionTracker
import io.buszi.kitchenlab.core.model.timer.KitchenTimerTracker
import kotlin.time.Duration.Companion.minutes
import org.koin.core.annotation.Provided
import org.koin.core.annotation.Single

/** Does what a button on the watch says. The watch can only control timers. */
@Single
class WatchPressHandler(
    @Provided private val timerTracker: KitchenTimerTracker,
    @Provided private val sessionTracker: FermentationSessionTracker,
) {
    /**
     * Call from the main thread.
     *
     * @return false if there is no such timer any more, or if the button is unknown.
     */
    fun press(buttonId: String): Boolean {
        val (kind, id) = buttonId.split('/', limit = 2).takeIf { it.size == 2 } ?: return false
        return when (kind) {
            ADD_MINUTE -> withTimer(id) { timerTracker.addTime(it, 1.minutes) }
            STOP_TIMER -> withTimer(id, timerTracker::stop)
            STOP_SESSION -> sessionTracker.activeSessions.value.any { it.planId == id }.also { if (it) sessionTracker.stop(id) }
            else -> false
        }
    }

    private fun withTimer(id: String, change: (id: Int) -> Unit): Boolean {
        val timer = timerTracker.timers.value.all.find { it.id.toString() == id } ?: return false
        change(timer.id)
        return true
    }

    /** The watch may still have a button from an earlier version of the app, so never change what these mean. */
    internal companion object {
        private const val ADD_MINUTE = "add_minute"
        private const val STOP_TIMER = "stop_timer"
        private const val STOP_SESSION = "stop_session"

        fun addMinuteTo(timerId: Int) = "$ADD_MINUTE/$timerId"
        fun stopTimer(timerId: Int) = "$STOP_TIMER/$timerId"
        fun stopSession(planId: String) = "$STOP_SESSION/$planId"
    }
}
