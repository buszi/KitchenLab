package io.buszi.kitchenlab.watch

import io.buszi.kitchenlab.core.model.session.FermentationSession
import io.buszi.kitchenlab.core.model.session.FermentationSessionTracker
import io.buszi.kitchenlab.core.model.session.SessionStep
import io.buszi.kitchenlab.core.model.timer.KitchenTimerTracker
import io.buszi.kitchenlab.core.model.timer.KitchenTimers
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow

class WatchPressHandlerTest {

    private val now = Instant.fromEpochMilliseconds(0)
    private val cooking = object : KitchenTimerTracker {
        override val timers = MutableStateFlow(KitchenTimers().started("recipe", "Barley", 20.minutes, now))
        override fun start(plannedRecipeId: String, title: String, duration: Duration) = error("Not used")
        override fun addTime(id: Int, time: Duration) { timers.value = timers.value.extended(id, time, now) }
        override fun stop(id: Int) { timers.value = timers.value.stopped(id) }
        override fun onNotificationsAllowed() = error("Not used")
        override fun stopAll(plannedRecipeId: String) = error("Not used")
    }
    private val baking = object : FermentationSessionTracker {
        override val activeSessions = MutableStateFlow(listOf(FermentationSession("a/b", "bread", "Bread", listOf(SessionStep("step", now)))))
        override fun start(session: FermentationSession) = error("Not used")
        override fun stop(planId: String) { activeSessions.value = activeSessions.value.filter { it.planId != planId } }
    }
    private val handler = WatchPressHandler(cooking, baking)

    @Test
    fun controlsTimers() {
        assertTrue(handler.press("add_minute/1"))
        assertEquals(now + 21.minutes, cooking.timers.value.all.single().endsAt)
        assertTrue(handler.press("stop_timer/1"))
        assertEquals(emptyList(), cooking.timers.value.all)
        assertFalse(handler.press("stop_timer/1"))
    }

    @Test
    fun stopsTheTimerOfABake() {
        assertTrue(handler.press("stop_session/a/b"))
        assertEquals(emptyList(), baking.activeSessions.value)
        assertFalse(handler.press("stop_session/a/b"))
    }

    @Test
    fun ignoresWhatItDoesNotKnow() {
        listOf("", "stop_timer", "stop_timer/x", "delete/1").forEach { assertFalse(handler.press(it), it) }
        assertEquals(1, cooking.timers.value.all.size)
    }
}
