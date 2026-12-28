package io.buszi.kitchenlab.wear

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.ConfirmationDialogDefaults
import androidx.wear.compose.material3.FailureConfirmationDialog
import androidx.wear.compose.material3.OpenOnPhoneDialog
import androidx.wear.compose.material3.confirmationDialogCurvedText
import androidx.wear.compose.navigation3.rememberSwipeDismissableSceneStrategy
import io.buszi.kitchenlab.wear.item.ItemContent
import io.buszi.kitchenlab.wear.navigation.ItemRoute
import io.buszi.kitchenlab.wear.navigation.OverviewRoute
import io.buszi.kitchenlab.wear.overview.OverviewContent
import io.buszi.kitchenlab.wear.theme.WatchTheme
import io.buszi.kitchenlab.wear.time.LocalNow
import io.buszi.kitchenlab.wear.time.rememberNow
import kotlinx.coroutines.flow.Flow

/** @param openedItems ids of items the widget wants to be shown, or null for the list. */
@Composable
fun WatchApp(viewModel: WatchViewModel, openedItems: Flow<String?>) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backStack = rememberNavBackStack(OverviewRoute)
    LaunchedEffect(openedItems) {
        openedItems.collect { id ->
            backStack.removeAll { it != OverviewRoute }
            if (id != null) backStack.add(ItemRoute(id))
        }
    }
    WatchTheme {
        CompositionLocalProvider(LocalNow provides rememberNow()) {
            AppScaffold(Modifier.semantics { testTagsAsResourceId = true }) {
                NavDisplay(
                    backStack = backStack,
                    sceneStrategies = listOf(rememberSwipeDismissableSceneStrategy()),
                    entryProvider = entryProvider {
                        entry<OverviewRoute> {
                            if (!uiState.isLoading) OverviewContent(uiState.summary, onOpen = { backStack.add(ItemRoute(it.id)) })
                        }
                        entry<ItemRoute> { route ->
                            val item = uiState.item(route.id)?.takeIf { it.sectionAt(LocalNow.current.time) != null }
                            if (item != null) ItemContent(item, uiState.summary?.icons?.get(item.icon), uiState.pressedButtons, viewModel::onEvent)
                            // Stopped or finished meanwhile.
                            LaunchedEffect(item == null, uiState.isLoading) { if (item == null && !uiState.isLoading) backStack.removeAll { it == route } }
                        }
                    },
                )
                val onDismiss = { viewModel.onEvent(WatchEvent.MessageDismissed) }
                val notReached = stringResource(R.string.phone_not_reached)
                val curvedStyle = ConfirmationDialogDefaults.curvedTextStyle
                FailureConfirmationDialog(uiState.isPhoneMissing, onDismiss, curvedText = { confirmationDialogCurvedText(notReached, curvedStyle) })
                OpenOnPhoneDialog(uiState.isOpenedOnPhone, onDismiss, curvedText = null)
            }
        }
    }
}
