package io.buszi.kitchenlab.feature.dough

import io.buszi.kitchenlab.core.model.session.FermentationSession
import io.buszi.kitchenlab.core.model.session.FermentationSessionTracker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeSessionTracker : FermentationSessionTracker {
    override val activeSessions = MutableStateFlow<List<FermentationSession>>(emptyList())

    override fun start(session: FermentationSession) =
        activeSessions.update { running -> running.filter { it.planId != session.planId } + session }

    override fun stop(planId: String) = activeSessions.update { running -> running.filter { it.planId != planId } }
}
