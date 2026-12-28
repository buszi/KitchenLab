package io.buszi.kitchenlab.core.planner.calculator.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.planner.resources.Res
import io.buszi.kitchenlab.core.planner.resources.plan_name
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface
import org.jetbrains.compose.resources.stringResource

/** The name of a saved plan. It can't be saved without one, so an empty field is marked as wrong. */
@Composable
internal fun PlanNameField(name: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = name,
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth().testTag("input_plan_title"),
        label = { Text(stringResource(Res.string.plan_name)) },
        isError = name.isBlank(),
        keyboardOptions = KeyboardOptions(KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
        singleLine = true,
    )
}

@PreviewLightDark
@Composable
private fun PlanNameFieldPreview() {
    PreviewSurface { PlanNameField("Friday pizza", {}) }
}

@PreviewLightDark
@Composable
private fun EmptyPlanNameFieldPreview() {
    PreviewSurface { PlanNameField("", {}) }
}
