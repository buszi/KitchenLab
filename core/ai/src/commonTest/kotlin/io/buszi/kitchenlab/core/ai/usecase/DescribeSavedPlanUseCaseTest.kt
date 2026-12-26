package io.buszi.kitchenlab.core.ai.usecase

import io.buszi.kitchenlab.core.ai.FakePlanRepository
import io.buszi.kitchenlab.core.ai.FakePlanner
import io.buszi.kitchenlab.core.ai.UnleavenedConfig
import io.buszi.kitchenlab.core.ai.fakeRegistry
import io.buszi.kitchenlab.core.focaccia.FocacciaConfig
import io.buszi.kitchenlab.core.math.dough.Biga
import io.buszi.kitchenlab.core.math.dough.EggSize
import io.buszi.kitchenlab.core.math.dough.PrefermentMode
import io.buszi.kitchenlab.core.math.pan.RectangularPan
import io.buszi.kitchenlab.core.model.result.CookingResult
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.model.planner.PlannerRegistry
import io.buszi.kitchenlab.core.pasta.LasagnaInput
import io.buszi.kitchenlab.core.pasta.PastaConfig
import io.buszi.kitchenlab.core.pasta.PastaInput
import io.buszi.kitchenlab.core.pasta.PastaMeasure
import io.buszi.kitchenlab.core.pasta.PastaMode
import io.buszi.kitchenlab.core.pizza.config.PizzaConfig
import io.buszi.kitchenlab.core.pizza.config.PizzaStyle
import io.buszi.kitchenlab.core.pizza.napoletana.NapoletanaInput
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone

class DescribeSavedPlanUseCaseTest {
    private val repository = FakePlanRepository()
    private val bakeAt = Instant.parse("2026-12-25T18:00:00Z")
    private val registry = PlannerRegistry(fakeRegistry.planners + FakePlanner(UnleavenedConfig.plannerId, "Plain", "plain") + FakePlanner(PastaConfig.PLANNER_ID, "Pasta", "egg"))
    private val describe = DescribeSavedPlanUseCase(
        getPlan = GetSavedPlanUseCase(repository, registry),
        getChecklist = GetSavedPlanChecklistUseCase(repository, registry),
        planRepository = repository,
        timeCalculator = TimeCalculator(clock = Clock.System, timeZoneProvider = { TimeZone.UTC }),
    )

    @Test
    fun describesTheRightPlanWithItsCurrentTicks() = runTest {
        val friday = repository.startBake(repository.createPlan(PizzaConfig(PizzaStyle.NAPOLETANA).toDraft("Friday")), bakeAt)!!
        val teglia = repository.createPlan(PizzaConfig(PizzaStyle.TEGLIA).toDraft("Teglia"))
        UpdateIngredientCheckedUseCase(repository, fakeRegistry)(friday, "bazylia", checked = true)

        val lines = describe(friday).lines()
        assertEquals("Title: Friday", lines.first())
        assertContains(lines, "Bake: Friday 2026-12-25 18:00")
        assertContains(lines, "Whole dough: 1040 g, hydration 65%")
        assertTrue(lines.any { it.startsWith("To weigh for the whole dough: flour 619.31 g, water ") })
        assertContains(lines, "- 4, Margherita: ingredient_tomatoes 75 g, Fior di latte 80 g, Świeża bazylia 2 g, Olive oil 7 g")
        assertContains(lines, "- Świeża bazylia: 8 g, ticked")
        assertContains(lines, "- Fior di latte: 320 g, not ticked")
        assertEquals(1, lines.count { it.endsWith(", ticked") })
        assertFalse(lines.any { it.startsWith("Biga") })

        assertContains(describe(teglia), "Title: Teglia")
        assertContains(describe(teglia), "Dough for each pan: ")
        assertContains(lines, "- Step step_bake: Friday 2026-12-25 18:00")
    }

    @Test
    fun givesASavedPlanLengthsInsteadOfDates() = runTest {
        val lines = describe(repository.createPlan(PizzaConfig(PizzaStyle.NAPOLETANA).toDraft("Friday"))).lines()
        assertContains(lines, "This is a saved plan and not a bake, so it has no dates. The user picks them with the \"Start baking\" button.")
        assertFalse(lines.any { it.startsWith("Bake: ") || "202" in it })
        assertContains(lines, "- Step step_cold_ferment: 18h, 4 °C")
        assertContains(lines, "- Świeża bazylia: 8 g")
        assertFalse(lines.any { it.endsWith("ticked") })
        assertContains(lines, "- Step step_bake")
    }

    @Test
    fun tellsHowTheLastBakeTurnedOut() = runTest {
        val planId = repository.createPlan(PizzaConfig(PizzaStyle.NAPOLETANA).toDraft("Friday"))
        val last = repository.startBake(planId, bakeAt - 7.days)!!
        val next = repository.startBake(planId, bakeAt)!!
        assertFalse(describe(planId).contains("Last time"))

        repository.setBakeResult(last, CookingResult(4, "Less yeast.\nSteps: longer in the fridge"))
        repository.finishBake(last)
        val text = "Last time this plan was baked on Friday 2026-12-18 18:00: rated 4 out of 5, the user's note says \"Less yeast. Steps: longer in the fridge\""
        assertContains(describe(planId).lines(), text)
        assertContains(describe(next).lines(), text)

        repository.setBakeResult(last, CookingResult(note = "Too salty"))
        assertContains(describe(next).lines(), "Last time this plan was baked on Friday 2026-12-18 18:00: the user's note says \"Too salty\"")
        repository.deletePlan(last)
        assertFalse(describe(next).contains("Last time"))
    }

    @Test
    fun splitsTheDoughWithBiga() = runTest {
        val config = PizzaConfig(PizzaStyle.NAPOLETANA, NapoletanaInput(prefermentMode = PrefermentMode.BIGA))
        val text = describe(repository.createPlan(config.toDraft("Biga")))
        assertContains(text, "Biga, mixed first: flour ")
        assertContains(text, "Added to the ripe biga: ")
    }

    @Test
    fun leavesOutToppingsAndYeastOfADoughWithoutThem() = runTest {
        val text = describe(repository.createPlan(UnleavenedConfig.toDraft("Plain")))
        assertContains(text, "To weigh for the whole dough: flour 400 g, water 200 g\nShopping list, ")
        for (word in listOf("yeast", "Pizzas", "Pans", "staples")) assertFalse(word in text, word)
    }

    @Test
    fun describesFocaccia() = runTest {
        val text = describe(repository.createPlan(FocacciaConfig().toDraft("Focaccia")))
        assertContains(text, "Whole dough: 960 g, hydration 80%")
        assertContains(text, "Dough for each pan: 960 g")
    }

    private val pastaWords = listOf("yeast", "salt", "hydration", "ferment", "bake", "Bake", "baking", "baked", "Biga", "Pizzas", "Pans", "pan:", "taples")

    @Test
    fun describesPastaWithEggs() = runTest {
        val config = PastaConfig(PastaInput(semolinaPercent = 30.0, eggSize = EggSize.L))
        val text = describe(repository.createPlan(config.toDraft("Tagliatelle")))
        val lines = text.lines()
        assertContains(lines, "This is a saved plan and not being cooked, so it has no dates. The user picks them with the \"Start cooking\" button.")
        assertContains(lines, "Whole dough: 558.04 g")
        assertContains(
            lines,
            "To weigh for the whole dough: flour 250.63 g, semolina 107.41 g, 3 whole eggs of size L (180 g without shells), 1 yolk of size L (20 g)",
        )
        assertContains(lines, "Each yolk comes from an egg of its own, which the shopping list counts too.")
        assertContains(lines, "Shopping list, which can be ticked only after \"Start cooking\":")
        assertContains(lines, "- Jajka (L): 4 pieces")
        assertContains(lines, "- Step step_rest_pasta: 30m")
        assertEquals("- Step step_cook_pasta", lines.last())
        for (word in pastaWords) assertFalse(word in text, word)
    }

    @Test
    fun ticksEggsByPartOfTheirName() = runTest {
        val planId = repository.createPlan(PastaConfig(PastaInput(eggSize = EggSize.L)).toDraft("Tagliatelle"))
        val update = UpdateIngredientCheckedUseCase(repository, registry)
        assertContains(assertFailsWith<IllegalArgumentException> { update(planId, "jajka", checked = true) }.message!!, "\"Start cooking\"")
        val cooking = repository.startBake(planId, bakeAt)!!
        update(cooking, "jajka", checked = true)
        assertContains(describe(cooking).lines(), "- Jajka (L): 4 pieces, ticked")
    }

    @Test
    fun describesPastaWithWaterThatIsBeingCooked() = runTest {
        val planId = repository.createPlan(PastaConfig(PastaInput(PastaMode.WATER)).toDraft("Orecchiette"))
        val last = repository.startBake(planId, bakeAt - 7.days)!!
        repository.setBakeResult(last, CookingResult(rating = 5))
        repository.finishBake(last)

        val text = describe(repository.startBake(planId, bakeAt)!!)
        val lines = text.lines()
        assertContains(lines, "Start: Friday 2026-12-25 16:45")
        assertContains(lines, "Cook: Friday 2026-12-25 18:00")
        assertContains(lines, "Last time this plan was cooked on Friday 2026-12-18 18:00: rated 5 out of 5")
        assertContains(lines, "To weigh for the whole dough: semolina 406.98 g, water 203.49 g")
        assertContains(lines, "- ingredient_semolina: 406.98 g, not ticked")
        assertContains(lines, "- Step step_knead_pasta: Friday 2026-12-25 16:45 to Friday 2026-12-25 17:00")
        for (word in pastaWords + "yolk") assertFalse(word in text, word)
    }

    @Test
    fun describesLasagnaWithTheDoughForEachDish() = runTest {
        val lasagna = LasagnaInput(listOf(RectangularPan(30.0, 20.0), RectangularPan(20.0, 15.0)))
        val config = PastaConfig(PastaInput(PastaMode.WATER, measure = PastaMeasure.LASAGNA, lasagna = lasagna))
        val text = describe(repository.createPlan(config.toDraft("Lasagne")))
        assertContains(text, "Whole dough: 562.5 g\nDough for each dish: 375 g, 187.5 g\n")
        for (word in pastaWords) assertFalse(word in text, word)
    }
}
