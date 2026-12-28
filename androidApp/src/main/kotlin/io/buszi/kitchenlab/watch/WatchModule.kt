package io.buszi.kitchenlab.watch

import io.buszi.kitchenlab.BuildConfig
import io.buszi.kitchenlab.core.model.watch.WatchAppProvider
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val watchModule = module {
    single { WatchLinks(scheme = androidContext().packageName) }
    single { WatchPublisher(androidContext(), get()) }
    single<WatchAppProvider> { DataLayerWatchAppProvider(androidContext(), BuildConfig.WATCH_VERSION_NAME) }
}
