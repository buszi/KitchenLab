package io.buszi.kitchenlab.watch

import io.buszi.kitchenlab.core.model.timer.KitchenTimerTracker
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_timer
import io.buszi.kitchenlab.core.watch.WatchSummary
import io.buszi.kitchenlab.feature.home.HomeItemSources
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import org.koin.core.annotation.Provided
import org.koin.core.annotation.Single

/** What the watch should show, from everything on Home and the cooking timers. */
@Single
class WatchSummarySource(
    private val homeItems: HomeItemSources,
    @Provided private val timerTracker: KitchenTimerTracker,
    @Provided private val links: WatchLinks,
) {
    /** In the language used when collecting starts. */
    fun observe(): Flow<WatchSummary> = flow {
        val builder = WatchSummaryBuilder(WatchTexts.load(), links, Res.drawable.ic_timer, ::loadWatchIcon)
        emitAll(combine(homeItems.observeItems(), timerTracker.timers) { items, timers -> builder.build(items, timers.all) }.distinctUntilChanged())
    }
}
