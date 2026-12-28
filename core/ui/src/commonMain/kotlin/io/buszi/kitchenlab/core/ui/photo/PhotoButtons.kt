package io.buszi.kitchenlab.core.ui.photo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.buszi.kitchenlab.core.ui.component.ButtonIcon
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import io.buszi.kitchenlab.core.ui.resources.Res
import io.buszi.kitchenlab.core.ui.resources.ic_check

/** Another photo is chosen by going to it, so tapping a chosen one doesn't take the choice away. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PhotoChoiceButton(text: String, isChosen: Boolean, onChoose: () -> Unit, testTag: String) {
    ToggleButton(
        checked = isChosen,
        onCheckedChange = { onChoose() },
        modifier = Modifier.heightIn(min = 56.dp).testTag(testTag),
        // The same in both themes, since the background is.
        colors = ToggleButtonDefaults.colors(
            containerColor = Color.Black,
            contentColor = Color.White,
            checkedContainerColor = Color.White,
            checkedContentColor = Color.Black,
        ),
        border = BorderStroke(1.dp, Color.White),
    ) {
        if (isChosen) ButtonIcon(Res.drawable.ic_check)
        Text(text)
    }
}

/** Another button below an open photo. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PhotoButton(text: String, onClick: () -> Unit, testTag: String) {
    OutlinedButton(
        onClick = onClick,
        shapes = ButtonDefaults.shapes(),
        modifier = Modifier.heightIn(min = 56.dp).testTag(testTag),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
        border = BorderStroke(1.dp, Color.White),
    ) {
        Text(text)
    }
}

@PreviewLightDark
@Composable
private fun PhotoButtonsPreview() {
    PreviewSurface {
        Column(Modifier.background(Color.Black).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PhotoChoiceButton("Recipe photo", isChosen = true, {}, "a")
            PhotoChoiceButton("Recipe photo", isChosen = false, {}, "b")
            PhotoButton("Open in archive", {}, "c")
        }
    }
}
