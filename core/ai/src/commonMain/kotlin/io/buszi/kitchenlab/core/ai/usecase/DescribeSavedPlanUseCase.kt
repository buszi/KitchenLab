package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.ai.model.DoughAmounts
import io.buszi.kitchenlab.core.ai.model.EggAmounts
import io.buszi.kitchenlab.core.ai.model.PlanStep
import io.buszi.kitchenlab.core.database.repository.PlanRepository
import io.buszi.kitchenlab.core.database.repository.observeLastResultFor
import io.buszi.kitchenlab.core.math.dough.Biga
import io.buszi.kitchenlab.core.model.plan.SavedPlanSummary
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.coroutines.flow.first
import org.koin.core.annotation.Factory

/**
 * Writes down everything about a saved plan for a language model, so that it doesn't have to look the plan up.
 * The text is in English, with the names of ingredients and steps as the user sees them.
 */
@Factory
class DescribeSavedPlanUseCase(
    private val getPlan: GetSavedPlanUseCase,
    private val getChecklist: GetSavedPlanChecklistUseCase,
    private val planRepository: PlanRepository,
    private val timeCalculator: TimeCalculator,
) {
    /** @throws NoSuchElementException if the plan doesn't exist or can't be read. */
    suspend operator fun invoke(planId: String): String {
        val plan = getPlan(planId)
        val dough = plan.dough
        val lastBake = planRepository.observePlan(plan.planId).first()?.let { planRepository.observeLastResultFor(it).first() }
        val startButton = if (plan.isCooked) "\"Start cooking\"" else "\"Start baking\""
        return buildString {
            appendLine("Title: ${plan.title}")
            if (plan.summary.isNotEmpty()) appendLine("Summary: ${plan.summary}")
            plan.startAt?.let { appendLine("Start: ${format(it)}") }
            plan.bakeAt?.let { appendLine("${if (plan.isCooked) "Cook" else "Bake"}: ${format(it)}") }
                ?: appendLine("This is a saved plan and not ${if (plan.isCooked) "being cooked" else "a bake"}, so it has no dates. The user picks them with the $startButton button.")
            lastBake?.let { appendLine(lastResultText(it, plan.isCooked)) }
            appendLine("Whole dough: ${format(dough.totalDoughGrams)} g${dough.hydrationPercent?.let { ", hydration ${format(it)}%" }.orEmpty()}")
            if (dough.doughPerPanGrams.isNotEmpty()) {
                appendLine("Dough for each ${if (plan.isCooked) "dish" else "pan"}: ${dough.doughPerPanGrams.joinToString { "${format(it)} g" }}")
            }
            if (dough.doughPerLoafGrams.isNotEmpty()) {
                appendLine("Dough for each loaf: ${dough.doughPerLoafGrams.joinToString { "${format(it)} g" }}")
            }
            appendLine("To weigh for the whole dough: ${format(dough.total)}")
            if ((dough.total.eggs?.yolks ?: 0) > 0) appendLine("Each yolk comes from an egg of its own, which the shopping list counts too.")
            if (dough.total.speltGrams > 0) appendLine("Both flours together: ${format(dough.total.flourGrams + dough.total.speltGrams)} g")
            dough.biga?.let {
                appendLine("Biga, mixed first: ${format(it)}")
                appendLine("Added to the ripe biga: ${format(dough.finalDough)}")
            }
            if (plan.toppings.isNotEmpty()) appendLine(if (dough.doughPerPanGrams.isEmpty()) "Pizzas:" else "Pans:")
            plan.toppings.forEachIndexed { index, set ->
                val toppings = set.toppings.map { (name, grams) -> if (grams > 0) "$name ${format(grams)} g" else name }
                appendLine("- ${index + 1}, ${set.name}: ${toppings.joinToString()}")
            }
            val isBaking = plan.bakeAt != null
            val ticks = if (isBaking) "the only things to tick" else "which can be ticked only after $startButton"
            appendLine(
                if (plan.toppings.isEmpty()) "Shopping list, $ticks:"
                else "Shopping list for all of them, $ticks. Dough ingredients and staples aren't on it:",
            )
            val items = getChecklist(planId).items
            if (items.isEmpty()) appendLine("- nothing to buy")
            items.forEach { item ->
                val pieces = item.pieces
                val amount = when {
                    pieces != null -> ": $pieces pieces"
                    item.amountGrams > 0 -> ": ${format(item.amountGrams)} g"
                    else -> ""
                }
                val tick = when {
                    !isBaking -> ""
                    item.isChecked -> ", ticked"
                    else -> ", not ticked"
                }
                appendLine("- ${item.name}$amount$tick")
            }
            if (plan.steps.isNotEmpty()) {
                appendLine("Steps:")
                plan.steps.forEach { appendLine("- ${format(it)}") }
            }
        }.trim()
    }

    /** On one line, so that nothing in the note looks like another part of the plan. */
    private fun lastResultText(bake: SavedPlanSummary, isCooked: Boolean): String {
        val date = bake.bakedAt?.let { " on ${format(it)}" }.orEmpty()
        val rating = bake.result.rating?.let { "rated $it out of ${CookingResult.RATINGS.last}" }
        val note = bake.result.note.split(Regex("\\s+")).joinToString(" ").ifBlank { null }?.let { "the user's note says \"$it\"" }
        return "Last time this plan was ${if (isCooked) "cooked" else "baked"}$date: ${listOfNotNull(rating, note).joinToString()}"
    }

    private fun format(step: PlanStep): String {
        val startAt = step.startAt
        val duration = step.durationMinutes
        val time = when {
            startAt != null -> format(startAt) + duration?.let { " to ${format(startAt + it.minutes)}" }.orEmpty()
            duration != null -> format(duration.minutes)
            else -> null
        }
        val temperature = step.temperatureCelsius?.let { "${format(it)} °C" }
        val details = listOfNotNull(time, temperature).joinToString()
        return if (details.isEmpty()) step.title else "${step.title}: $details"
    }

    private fun format(amounts: DoughAmounts) = listOf(
        (if (amounts.speltGrams > 0) "wheat flour" else "flour") to amounts.flourGrams,
        "whole grain spelt flour" to amounts.speltGrams,
        "semolina" to amounts.semolinaGrams,
        "water" to amounts.waterGrams,
        "salt" to amounts.saltGrams,
        "fresh yeast" to amounts.freshYeastGrams,
        "olive oil" to amounts.oliveOilGrams,
        "sunflower seeds" to amounts.sunflowerSeedGrams,
        "pumpkin seeds" to amounts.pumpkinSeedGrams,
    ).filter { (_, grams) -> grams > 0 }.map { (name, grams) -> "$name ${format(grams)} g" }
        .plus(amounts.eggs?.let(::format).orEmpty())
        .joinToString()

    /** "3 whole eggs of size L (180 g without shells)" and "1 yolk of size L (20 g)" */
    private fun format(eggs: EggAmounts): List<String> = listOfNotNull(
        "${eggs.whole} whole ${if (eggs.whole == 1) "egg" else "eggs"} of size ${eggs.size} (${format(eggs.wholeGrams)} g without shells)".takeIf { eggs.whole > 0 },
        "${eggs.yolks} ${if (eggs.yolks == 1) "yolk" else "yolks"} of size ${eggs.size} (${format(eggs.yolkGrams)} g)".takeIf { eggs.yolks > 0 },
    )

    /** Not localized, because only the model reads it. */
    private fun format(number: Double) = number.toString().removeSuffix(".0")

    /** "1h 40m" */
    private fun format(duration: Duration) = duration.toString()

    private fun format(instant: Instant) = timeCalculator.toLocal(instant).toModelText()
}
