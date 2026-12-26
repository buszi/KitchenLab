package io.buszi.kitchenlab.core.planner.calculator.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.buszi.kitchenlab.core.ui.preview.PreviewSurface

/**
 * The inputs of one choice slide out to the side, and those of the other one in, as the buttons above are placed.
 *
 * @param choiceOf which inputs a state shows, in the order of the buttons.
 */
@Composable
fun <T, C : Comparable<C>> SlidingInputs(
    state: T,
    choiceOf: (T) -> C,
    modifier: Modifier = Modifier,
    inputs: @Composable (T) -> Unit,
) {
    val motion = MaterialTheme.motionScheme
    AnimatedContent(
        targetState = state,
        modifier = modifier,
        transitionSpec = {
            val direction = if (choiceOf(targetState) > choiceOf(initialState)) 1 else -1
            slideInHorizontally(motion.defaultEffectsSpec()) { direction * it } + fadeIn(motion.defaultEffectsSpec()) togetherWith
                slideOutHorizontally(motion.defaultEffectsSpec()) { -direction * it } + fadeOut(motion.defaultEffectsSpec()) using
                SizeTransform(clip = false) { _, _ -> motion.defaultEffectsSpec() }
        },
        contentKey = choiceOf,
    ) { shown ->
        // What slides out is no longer there for screen readers and tests. Its numbers stay as they were.
        val isLeaving = choiceOf(shown) != choiceOf(state)
        Box(if (isLeaving) Modifier.clearAndSetSemantics {} else Modifier) { inputs(shown) }
    }
}

@PreviewLightDark
@Composable
private fun SlidingInputsPreview() {
    PreviewSurface { SlidingInputs(state = 1, choiceOf = { it }) { Text("Inputs $it") } }
}
