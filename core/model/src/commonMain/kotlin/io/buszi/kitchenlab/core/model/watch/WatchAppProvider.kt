package io.buszi.kitchenlab.core.model.watch

import kotlinx.coroutines.flow.Flow

interface WatchAppProvider {
    /** Null if there is no watch, or the app isn't on it. */
    val installedApp: Flow<InstalledWatchApp?>
}
