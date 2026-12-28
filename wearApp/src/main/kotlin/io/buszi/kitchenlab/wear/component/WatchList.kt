package io.buszi.kitchenlab.wear.component

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalScrollCaptureInProgress
import androidx.compose.ui.platform.testTag
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnScope
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnState
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.ScrollIndicator

/** The list that every screen is made of. */
@Composable
fun WatchList(
    tag: String,
    state: TransformingLazyColumnState = rememberTransformingLazyColumnState(),
    edgeButton: (@Composable BoxScope.(TransformingLazyColumnState) -> Unit)? = null,
    content: TransformingLazyColumnScope.() -> Unit,
) {
    val indicator: @Composable BoxScope.() -> Unit = { if (!LocalScrollCaptureInProgress.current) ScrollIndicator(state) }
    if (edgeButton == null) {
        ScreenScaffold(scrollState = state, scrollIndicator = indicator) { padding ->
            TransformingLazyColumn(Modifier.fillMaxSize().testTag(tag), state, padding, content = content)
        }
    } else {
        ScreenScaffold(scrollState = state, edgeButton = { edgeButton(state) }, scrollIndicator = indicator) { padding ->
            TransformingLazyColumn(Modifier.fillMaxSize().testTag(tag), state, padding, content = content)
        }
    }
}
