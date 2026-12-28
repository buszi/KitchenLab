package io.buszi.kitchenlab.wear.overview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ListHeaderDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices
import androidx.wear.compose.ui.tooling.preview.WearPreviewFontScales
import io.buszi.kitchenlab.core.watch.WatchIcon
import io.buszi.kitchenlab.core.watch.WatchItem
import io.buszi.kitchenlab.core.watch.WatchSummary
import io.buszi.kitchenlab.wear.R
import io.buszi.kitchenlab.wear.component.ItemIcon
import io.buszi.kitchenlab.wear.component.PreviewData
import io.buszi.kitchenlab.wear.component.WatchList
import io.buszi.kitchenlab.wear.component.WatchPreview
import io.buszi.kitchenlab.wear.theme.accent
import io.buszi.kitchenlab.wear.time.LocalNow
import io.buszi.kitchenlab.wear.time.currentText
import io.buszi.kitchenlab.wear.time.remainingText
import io.buszi.kitchenlab.wear.time.tabular

/** @param summary null if the phone has never sent anything. */
@Composable
fun OverviewContent(summary: WatchSummary?, onOpen: (WatchItem) -> Unit) {
    val sections = summary?.contentAt(LocalNow.current.time).orEmpty()
    if (sections.isEmpty()) {
        EmptyOverview(stringResource(if (summary == null) R.string.no_data else R.string.nothing_planned))
        return
    }
    val spec = rememberTransformationSpec()
    val state = rememberTransformingLazyColumnState()
    // Otherwise a timer that has just started would be above what is on the screen.
    val firstId = sections.first().items.first().id
    var shownFirstId by rememberSaveable { mutableStateOf(firstId) }
    LaunchedEffect(firstId) {
        if (firstId != shownFirstId) state.scrollToItem(0)
        shownFirstId = firstId
    }
    WatchList(tag = "watch_overview", state = state) {
        sections.forEach { section ->
            if (section.title.isNotEmpty()) {
                item(key = "section/${section.title}") {
                    ListHeader(
                        Modifier.fillMaxWidth().transformedHeight(this, spec).minimumVerticalContentPadding(ListHeaderDefaults.minimumTopListContentPadding),
                        transformation = SurfaceTransformation(spec),
                    ) { Text(section.title) }
                }
            }
            items(section.items, key = { it.id }) { item ->
                ItemButton(
                    item,
                    icon = summary?.icons?.get(item.icon),
                    onClick = { onOpen(item) },
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, spec)
                        .minimumVerticalContentPadding(ButtonDefaults.minimumVerticalListContentPadding).animateItem().testTag("watch_item_${item.id}"),
                    transformation = SurfaceTransformation(spec),
                )
            }
        }
    }
}

/** Short enough to fit without scrolling, also with large text. */
@Composable
private fun EmptyOverview(text: String) {
    ScreenScaffold { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            Text(text, Modifier.testTag("watch_empty"), textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun ItemButton(item: WatchItem, icon: WatchIcon?, onClick: () -> Unit, modifier: Modifier, transformation: SurfaceTransformation) {
    val remaining = item.remainingText()
    val current = item.currentText()
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier,
        transformation = transformation,
        icon = icon?.let { { ItemIcon(it, item.accent) } },
        secondaryLabel = {
            Column {
                if (current.isNotEmpty()) Text(current, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (remaining != null) Text(remaining, color = item.accent, style = MaterialTheme.typography.titleMedium.tabular())
            }
        },
        label = { Text(item.title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
    )
}

@WearPreviewDevices
@WearPreviewFontScales
@Composable
private fun OverviewPreview() = WatchPreview { OverviewContent(PreviewData.summary, onOpen = {}) }

@WearPreviewDevices
@Composable
private fun OverviewWithoutDataPreview() = WatchPreview { OverviewContent(summary = null, onOpen = {}) }
