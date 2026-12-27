package io.buszi.kitchenlab.core.ui.component

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.at_home_add
import io.buszi.kitchenlab.core.ui.resources.at_home_remove
import io.buszi.kitchenlab.core.ui.resources.ic_home
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Takes an ingredient off all shopping lists, because the user always has it, or puts it back.
 *
 * @param name of the ingredient.
 */
@Composable
fun AtHomeButton(isAtHome: Boolean, name: String, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    IconToggleButton(
        checked = isAtHome,
        onCheckedChange = onChange,
        modifier = modifier,
        colors = IconButtonDefaults.iconToggleButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            checkedContentColor = MaterialTheme.colorScheme.primary,
        ),
    ) {
        Icon(painterResource(Res.drawable.ic_home), stringResource(if (isAtHome) Res.string.at_home_remove else Res.string.at_home_add, name))
    }
}

@PreviewLightDark
@Composable
private fun AtHomeButtonPreview() {
    PreviewSurface {
        Row {
            AtHomeButton(isAtHome = false, "Spelt flour", onChange = {})
            AtHomeButton(isAtHome = true, "Spelt flour", onChange = {})
        }
    }
}
