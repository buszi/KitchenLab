package io.buszi.kitchenlab.wear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.wear.compose.foundation.LocalAmbientModeManager
import androidx.wear.compose.foundation.rememberAmbientModeManager
import io.buszi.kitchenlab.wear.phone.DataLayerPhoneConnection

class MainActivity : ComponentActivity() {
    private val viewModel: WatchViewModel by viewModels {
        viewModelFactory { initializer { WatchViewModel(DataLayerPhoneConnection(applicationContext)) } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalAmbientModeManager provides rememberAmbientModeManager()) {
                WatchApp(viewModel)
            }
        }
    }
}
