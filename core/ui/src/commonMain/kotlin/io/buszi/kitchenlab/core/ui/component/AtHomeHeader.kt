package io.buszi.kitchenlab.core.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.at_home_title
import io.buszi.kitchenlab.core.ui.resources.ic_expand_more
import io.buszi.kitchenlab.core.ui.resources.ic_home
import io.buszi.kitchenlab.core.ui.theme.tabular
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Opens and closes the part of a shopping list with what isn't on it because the user always has it. */
@Composable
fun AtHomeHeader(count: Int, isOpen: Boolean, onOpenChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val rotation by animateFloatAsState(if (isOpen) 180f else 0f, MaterialTheme.motionScheme.fastSpatialSpec())
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button) { onOpenChange(!isOpen) }
            .heightIn(min = 48.dp)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(Res.drawable.ic_home), contentDescription = null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
        Text(stringResource(Res.string.at_home_title), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
        Text(count.toString(), Modifier.testTag("at_home_count"), style = MaterialTheme.typography.labelLarge.tabular())
        Icon(painterResource(Res.drawable.ic_expand_more), contentDescription = null, Modifier.graphicsLayer { rotationZ = rotation })
    }
}

@PreviewLightDark
@Composable
private fun AtHomeHeaderPreview() {
    PreviewSurface {
        Column(Modifier.padding(16.dp)) {
            AtHomeHeader(count = 2, isOpen = false, onOpenChange = {})
            AtHomeHeader(count = 2, isOpen = true, onOpenChange = {})
        }
    }
}
