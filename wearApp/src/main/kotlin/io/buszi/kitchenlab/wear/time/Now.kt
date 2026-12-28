package io.buszi.kitchenlab.wear.time

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.wear.compose.foundation.AmbientMode
import androidx.wear.compose.foundation.AmbientTickEffect
import androidx.wear.compose.foundation.LocalAmbientModeManager
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant
import kotlinx.coroutines.delay

/** @property isDimmed true while the screen is drawn only once a minute. */
data class Now(val time: Instant, val isDimmed: Boolean = false)

/** The current time, at each second, or each minute while the screen is dimmed. */
val LocalNow = compositionLocalOf<Now> { error("No current time") }

@Composable
fun rememberNow(): Now {
    var time by remember { mutableStateOf(Clock.System.now()) }
    val ambientModeManager = LocalAmbientModeManager.current
    ambientModeManager?.AmbientTickEffect { time = Clock.System.now() }
    val isDimmed = ambientModeManager?.currentAmbientMode is AmbientMode.Ambient
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(isDimmed, lifecycle) {
        time = Clock.System.now()
        if (isDimmed) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                time = Clock.System.now()
                delay((1000 - time.toEpochMilliseconds() % 1000).milliseconds)
            }
        }
    }
    return Now(time, isDimmed)
}
