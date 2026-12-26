package io.buszi.kitchenlab.core.planner

import androidx.navigation3.runtime.NavKey
import io.buszi.kitchenlab.core.math.dough.DoughConfig
import io.buszi.kitchenlab.core.math.dough.DoughPlanner
import io.buszi.kitchenlab.core.model.planner.PlannerCategory
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import io.buszi.kitchenlab.core.planner.preview.PreviewDoughConfig
import io.buszi.kitchenlab.core.planner.preview.PreviewUnleavenedDoughConfig
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.StringResource

/** Reads "{}" as damaged, and everything but [PreviewUnleavenedDoughConfig] as a [PreviewDoughConfig]. */
@OptIn(InternalResourceApi::class)
internal class FakeDoughPlanner : DoughPlanner {
    override val id = "preview"
    override val category = PlannerCategory.PIZZA
    override val titleRes = StringResource("title", "title", emptySet())
    override val subtitleRes = titleRes
    override val iconRes = DrawableResource("icon", emptySet())
    override val searchTagsRes = emptyList<StringResource>()
    override val route = object : NavKey {}

    override fun planRoute(planId: String, showTimeline: Boolean) = route
    override suspend fun stepTitle(titleKey: String) = "Name of $titleKey"
    override suspend fun stepShortTitle(titleKey: String) = error("Not used")
    override suspend fun describePlan(configJson: String) = error("Not used")
    override suspend fun ingredientName(nameKey: String) = if (nameKey.startsWith("ingredient_")) "Name of $nameKey" else nameKey

    override fun readConfig(configJson: String): DoughConfig? = when (configJson) {
        "{}" -> null
        PreviewUnleavenedDoughConfig.toJson() -> PreviewUnleavenedDoughConfig
        else -> PreviewDoughConfig()
    }
}

val fakeRegistry = PlannerRegistry(listOf(FakeDoughPlanner()))
