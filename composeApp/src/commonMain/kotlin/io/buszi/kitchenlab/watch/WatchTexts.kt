package io.buszi.kitchenlab.watch

import io.buszi.kitchenlab.core.ui.format.DateFormat
import io.buszi.kitchenlab.core.ui.format.loadDateFormat
import io.buszi.kitchenlab.composeapp.resources.Res
import io.buszi.kitchenlab.composeapp.resources.watch_active
import io.buszi.kitchenlab.composeapp.resources.watch_add_minute
import io.buszi.kitchenlab.composeapp.resources.watch_planned
import io.buszi.kitchenlab.composeapp.resources.watch_stop
import io.buszi.kitchenlab.composeapp.resources.watch_time_up
import io.buszi.kitchenlab.composeapp.resources.watch_timers
import org.jetbrains.compose.resources.getString

/** The words of the summary for the watch, in the app's language. */
internal data class WatchTexts(
    val timers: String,
    val active: String,
    val planned: String,
    val stop: String,
    val addMinute: String,
    val timeUp: String,
    val dates: DateFormat,
) {
    companion object {
        suspend fun load() = WatchTexts(
            timers = getString(Res.string.watch_timers),
            active = getString(Res.string.watch_active),
            planned = getString(Res.string.watch_planned),
            stop = getString(Res.string.watch_stop),
            addMinute = getString(Res.string.watch_add_minute),
            timeUp = getString(Res.string.watch_time_up),
            dates = loadDateFormat(),
        )
    }
}
