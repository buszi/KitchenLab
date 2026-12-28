package io.buszi.kitchenlab.wear

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.wear.compose.foundation.LocalAmbientModeManager
import androidx.wear.compose.foundation.rememberAmbientModeManager
import io.buszi.kitchenlab.wear.phone.AppInfoPublisher
import io.buszi.kitchenlab.wear.phone.DataLayerPhoneConnection
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

class MainActivity : ComponentActivity() {
    private val viewModel: WatchViewModel by viewModels {
        viewModelFactory { initializer { WatchViewModel(DataLayerPhoneConnection(applicationContext)) } }
    }

    /** Ids of items to show, from the widget. */
    private val openedItems = Channel<String?>(Channel.CONFLATED)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) AppInfoPublisher.publish(applicationContext)
        if (savedInstanceState == null) read(intent)
        val items = openedItems.receiveAsFlow()
        setContent {
            CompositionLocalProvider(LocalAmbientModeManager provides rememberAmbientModeManager()) {
                WatchApp(viewModel, items)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        read(intent)
    }

    private fun read(intent: Intent) {
        if (intent.action == ACTION_SHOW) openedItems.trySend(intent.getStringExtra(EXTRA_ITEM_ID))
    }

    companion object {
        private const val ACTION_SHOW = "io.buszi.kitchenlab.wear.SHOW"
        private const val EXTRA_ITEM_ID = "itemId"

        /** Opens an item, or the list if it is null. */
        fun intentFor(context: Context, itemId: String?): Intent =
            Intent(context, MainActivity::class.java).setAction(ACTION_SHOW).putExtra(EXTRA_ITEM_ID, itemId)
    }
}
