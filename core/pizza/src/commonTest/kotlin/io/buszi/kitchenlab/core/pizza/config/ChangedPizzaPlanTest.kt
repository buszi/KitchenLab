package io.buszi.kitchenlab.core.pizza.config

import io.buszi.kitchenlab.core.math.dough.withDough
import io.buszi.kitchenlab.core.math.topping.withToppings
import io.buszi.kitchenlab.core.model.plan.SavedPlan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class ChangedPizzaPlanTest {

    private val before = PizzaConfig(PizzaStyle.NAPOLETANA)
    private val chosen = before.classicToppings.last()
    private val plan = before.toDraft("Friday").run {
        val time = Instant.fromEpochSeconds(0)
        val toppings = listOf(chosen) + toppings.drop(1)
        SavedPlan("1", plannerId, title, null, configJson, toppings, ingredients.withToppings(toppings, before.toppingScales), time, time)
    }

    @Test
    fun oneMorePizzaKeepsTheToppingsOfTheOthers() {
        val config = before.copy(napoletana = before.napoletana.copy(ballCount = before.napoletana.ballCount + 1))
        val changed = plan.withDough(config, before, "Friday")
        assertEquals(plan.toppings + before.classicToppings.first(), changed.toppings)
        assertEquals(config, PizzaConfig.fromJson(changed.configJson))
    }

    @Test
    fun anotherStyleStartsWithItsClassicToppings() {
        val config = before.copy(style = PizzaStyle.TEGLIA)
        val changed = plan.withDough(config, before, "Friday")
        assertEquals("pizza_teglia", changed.plannerId)
        assertEquals(config.toDraft("Friday").toppings, changed.toppings)
        assertEquals(config.toDraft("Friday").ingredients.map { it.nameKey }, changed.ingredients.map { it.nameKey })
    }
}
