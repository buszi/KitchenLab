package io.buszi.kitchenlab.watch

import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val watchModule = module {
    single { WatchLinks(scheme = androidContext().packageName) }
    single { WatchPublisher(androidContext(), get()) }
}
