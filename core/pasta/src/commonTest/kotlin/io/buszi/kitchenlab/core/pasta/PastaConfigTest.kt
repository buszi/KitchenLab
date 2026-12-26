package io.buszi.kitchenlab.core.pasta

import io.buszi.kitchenlab.core.math.dough.DoughBatch
import io.buszi.kitchenlab.core.math.dough.EggSize
import io.buszi.kitchenlab.core.math.dough.gramsPerPiece
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PastaConfigTest {

    @Test
    fun planRestoresItsInputs() {
        val config = PastaConfig(PastaInput(servings = 3, semolinaPercent = 30.0, eggSize = EggSize.L))
        val draft = config.toDraft(" Sunday ")
        assertEquals("Sunday" to "pasta", draft.title to draft.plannerId)
        assertEquals(config, PastaConfig.fromJson(draft.configJson))
        assertEquals(emptyList(), draft.toppings)
    }

    /** Written by the first version. It has to stay readable. */
    @Test
    fun readsSavedPlans() {
        val saved = """{"input":{"mode":"water","servings":2,"dryGramsPerServing":120.0,"semolinaPercent":0.0,"eggSize":"l"}}"""
        assertEquals(PastaConfig(PastaInput(PastaMode.WATER, servings = 2, dryGramsPerServing = 120.0, eggSize = EggSize.L)), PastaConfig.fromJson(saved))
        assertEquals(saved, PastaConfig.fromJson(saved)!!.toJson())
    }

    @Test
    fun refusesDamagedPlans() {
        assertNull(PastaConfig.fromJson("{"))
        assertNull(PastaConfig.fromJson("""{"input":{"servings":0}}"""))
    }

    /** An egg for each yolk has to be bought too. */
    @Test
    fun shoppingListHasFlourAndEggs() {
        val config = PastaConfig(PastaInput(semolinaPercent = 50.0, eggSize = EggSize.L))
        val list = config.toDraft("Sunday").ingredients
        assertEquals(listOf("ingredient_flour", "ingredient_semolina", "ingredient_eggs_l"), list.map { it.nameKey })
        assertEquals(4, (list.last().amountGrams / gramsPerPiece("ingredient_eggs_l")!!).roundToInt())
        assertEquals(3 to 1, config.calculate().total.eggs!!.run { whole to yolks })
    }

    @Test
    fun shoppingListOfTheDoughWithWaterHasOnlySemolina() {
        assertEquals(listOf("ingredient_semolina"), PastaConfig(PastaInput(PastaMode.WATER)).toDraft("Sunday").ingredients.map { it.nameKey })
    }

    @Test
    fun batchShowsTheDryPastaThatReallyComesOut() {
        val batch = PastaConfig().batch as DoughBatch.Servings
        assertEquals(4 to 412, batch.count to batch.dryGrams.roundToInt())
    }
}
