package io.buszi.kitchenlab.core.model.session

import kotlinx.coroutines.flow.StateFlow

/** Follows any number of bakes and shows them outside of the app. Survives restarts. Call from the main thread. */
interface FermentationSessionTracker {
    /** At most one for each plan, in the order in which they were started. */
    val activeSessions: StateFlow<List<FermentationSession>>

    /** Replaces only a running session of the same plan. */
    fun start(session: FermentationSession)

    /** Does nothing if the plan has no session. */
    fun stop(planId: String)
}
