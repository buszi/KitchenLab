package io.buszi.kitchenlab.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.model.app.AppInfo
import io.buszi.kitchenlab.core.model.watch.InstalledWatchApp
import io.buszi.kitchenlab.core.model.watch.WatchAppProvider
import io.buszi.kitchenlab.core.sync.SyncManager
import io.buszi.kitchenlab.core.sync.SyncState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.Provided

@KoinViewModel
internal class SettingsViewModel(syncManager: SyncManager, @Provided appInfo: AppInfo, @Provided watchAppProvider: WatchAppProvider) : ViewModel() {
    val sync: StateFlow<SyncState> = syncManager.state
    val versionName: String = appInfo.versionName
    val watchApp: StateFlow<InstalledWatchApp?> = watchAppProvider.installedApp.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
