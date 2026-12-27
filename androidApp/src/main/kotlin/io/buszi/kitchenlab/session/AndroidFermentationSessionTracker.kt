package io.buszi.kitchenlab.session

import io.buszi.kitchenlab.core.model.session.FermentationSession
import io.buszi.kitchenlab.core.model.session.FermentationSessionTracker
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.hours

/** Keeps the Live Updates in step with the sessions. Only runs when a stage changes; the system does the rest. */
class AndroidFermentationSessionTracker(
    private val store: SessionStore,
    private val notifier: SessionNotifier,
    private val alarm: SessionAlarm,
    private val timeCalculator: TimeCalculator,
) : FermentationSessionTracker {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    /** By the id of the plan. */
    private val refreshJobs = mutableMapOf<String, Job>()

    private val mutableActiveSessions = MutableStateFlow(store.load())
    override val activeSessions: StateFlow<List<FermentationSession>> = mutableActiveSessions.asStateFlow()

    override fun start(session: FermentationSession) {
        val isRunning = activeSessions.value.any { it.planId == session.planId }
        update(activeSessions.value.filter { it.planId != session.planId } + session)
        // Changed times don't bring back a Live Update that was swiped away.
        if (!isRunning) store.setPinned(session.planId, true)
        // It may say when the next step was going to start.
        notifier.cancelStep(session.planId)
        refresh(session.planId)
    }

    override fun stop(planId: String) {
        refreshJobs.remove(planId)?.cancel()
        update(activeSessions.value.filter { it.planId != planId })
        alarm.cancel(planId)
        notifier.cancel(planId)
    }

    /** The timer keeps running, but its Live Update isn't forced back on the user. */
    fun onDismissed(planId: String) = store.setPinned(planId, false)

    /** Shows the current stage of every session and schedules the next ones. */
    fun refresh(): Job {
        notifier.cancelOldStage()
        alarm.cancelOld()
        // Started right away: an alarm that has just woken the app comes next, and must replace these, not the other way round.
        val jobs = activeSessions.value.map { refresh(it.planId) }
        return scope.launch { jobs.joinAll() }
    }

    /**
     * Shows the current stage of one session and schedules the next one.
     *
     * @param isStageChange also tells the user about the new stage, because there is something to do.
     */
    fun refresh(planId: String, isStageChange: Boolean = false): Job {
        refreshJobs[planId]?.cancel()
        return scope.launch {
            val session = activeSessions.value.find { it.planId == planId } ?: return@launch
            val now = timeCalculator.now()
            val stage = session.stageAt(now)
            if (stage == null) {
                stop(planId)
                // Old news if the phone was off at the time.
                if (now - session.endsAt < 1.hours) notifier.showBake(session)
                return@launch
            }
            alarm.schedule(planId, stage.endsAt)
            if (store.isPinned(planId)) notifier.showStage(session, stage)
            if (isStageChange) notifier.showNextStep(session, stage)
        }.also { refreshJobs[planId] = it }
    }

    private fun update(sessions: List<FermentationSession>) {
        store.save(sessions)
        mutableActiveSessions.value = sessions
    }
}
