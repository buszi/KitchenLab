package io.buszi.kitchenlab.appfunction.model

import androidx.appfunctions.AppFunctionSerializable
import io.buszi.kitchenlab.core.ai.model.PlanDetails
import java.time.LocalDateTime
import kotlin.time.Instant

/** A pizza, focaccia, bread or pasta plan saved in the app. */
@AppFunctionSerializable(isDescribedByKDoc = true)
class AppFunctionPlan(
    /** The ID of the plan. */
    val planId: String,
    /** The title of the plan. */
    val title: String,
    /** The size and hydration of the dough in a few words, in the user's language. */
    val summary: String,
    /** When the first step begins, in the phone's time zone. Null if the plan isn't being baked. */
    val startAt: LocalDateTime?,
    /** When to bake, or to cook pasta, in the phone's time zone. Null if the plan isn't being baked. */
    val bakeAt: LocalDateTime?,
    /** The dough to make. For pasta, semolinaGrams and eggs are part of it too, and for bread, speltGrams and the seeds. */
    val dough: AppFunctionDoughCalculation,
    /** Semolina in the dough in grams, besides the flour. 0 if there is none. */
    val semolinaGrams: Double,
    /** The eggs in the dough. Null if there are none. */
    val eggs: AppFunctionEggs?,
    /** Whole grain spelt flour in the dough in grams, besides the wheat flour. 0 if there is none. */
    val speltGrams: Double,
    /** Sunflower seeds in the dough in grams. 0 if there are none. */
    val sunflowerSeedGrams: Double,
    /** Pumpkin seeds in the dough in grams. 0 if there are none. */
    val pumpkinSeedGrams: Double,
    /** Grams of dough for each loaf of bread. Empty for others. */
    val doughPerLoafGrams: DoubleArray,
    /** The preparation steps in order. */
    val steps: List<AppFunctionPlanStep>,
)

internal fun PlanDetails.toAppFunction(toLocal: (Instant) -> LocalDateTime) = AppFunctionPlan(
    planId = planId,
    title = title,
    summary = summary,
    startAt = startAt?.let(toLocal),
    bakeAt = bakeAt?.let(toLocal),
    dough = dough.toAppFunction(),
    semolinaGrams = dough.total.semolinaGrams,
    eggs = dough.total.eggs?.toAppFunction(),
    speltGrams = dough.total.speltGrams,
    sunflowerSeedGrams = dough.total.sunflowerSeedGrams,
    pumpkinSeedGrams = dough.total.pumpkinSeedGrams,
    doughPerLoafGrams = dough.doughPerLoafGrams.toDoubleArray(),
    steps = steps.map { AppFunctionPlanStep(it.title, it.startAt?.let(toLocal), it.durationMinutes, it.temperatureCelsius) },
)
