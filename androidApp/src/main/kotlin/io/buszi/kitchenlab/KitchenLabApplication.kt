package io.buszi.kitchenlab

import android.app.Application
import android.content.res.Configuration
import android.os.LocaleList
import io.buszi.kitchenlab.assistant.assistantModule
import io.buszi.kitchenlab.di.AppKoinModule
import io.buszi.kitchenlab.session.AndroidFermentationSessionTracker
import io.buszi.kitchenlab.session.sessionModule
import io.buszi.kitchenlab.tagging.taggingModule
import io.buszi.kitchenlab.timer.AndroidKitchenTimerTracker
import io.buszi.kitchenlab.timer.timerModule
import io.buszi.kitchenlab.update.updateModule
import io.buszi.kitchenlab.watch.WatchPublisher
import io.buszi.kitchenlab.watch.watchModule
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.ksp.generated.module

class KitchenLabApplication : Application() {
    /** The watch gets finished texts, so they are sent again in another language. */
    private var locales: LocaleList? = null

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@KitchenLabApplication)
            modules(AppKoinModule().module, sessionModule, timerModule, updateModule, assistantModule, taggingModule, watchModule)
        }
        // Android removes the notifications and alarms when it force-stops the app.
        get<AndroidFermentationSessionTracker>().refresh()
        get<AndroidKitchenTimerTracker>().refresh()
        get<WatchPublisher>().start()
        locales = resources.configuration.locales
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (newConfig.locales == locales) return
        locales = newConfig.locales
        get<WatchPublisher>().start()
    }
}
