package io.buszi.kitchenlab.core.bread

import io.buszi.kitchenlab.core.math.dough.DoughBatch
import io.buszi.kitchenlab.core.math.dough.DoughIngredientKeys
import io.buszi.kitchenlab.core.math.yeast.FermentationProfile
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.TimeZone

class BreadConfigTest {

    @Test
    fun planRestoresItsInputs() {
        val config = BreadConfig(BreadInput(flourGrams = 1200.0, loaves = 2, speltPercent = 40.0, seeds = BreadSeeds.PUMPKIN))
        val draft = config.toDraft(" Sunday ")
        assertEquals("Sunday" to "bread", draft.title to draft.plannerId)
        assertEquals(config, BreadConfig.fromJson(draft.configJson))
        assertEquals(emptyList(), draft.toppings)
    }

    /** Written by the first version. It has to stay readable. */
    @Test
    fun keepsItsFormat() {
        val saved = """{"input":{"flourGrams":900.0,"loaves":1,"speltPercent":22.0,"hydrationPercent":75.0,"saltPercent":2.0,"oilPercent":3.0,""" +
            """"seeds":"both","seedsPercent":11.0,"fermentation":{"totalHours":9.5,"firstRiseHours":2.5,"finalRiseHours":0.0,""" +
            """"roomCelsius":24.0,"coldCelsius":4.0},"yeastPercentOverride":null}}"""
        assertEquals(BreadConfig(BreadInput(seeds = BreadSeeds.BOTH)), BreadConfig.fromJson(saved))
        assertEquals(saved, BreadConfig.fromJson(saved)!!.toJson())
    }

    @Test
    fun refusesDamagedPlans() {
        assertNull(BreadConfig.fromJson("{"))
        assertNull(BreadConfig.fromJson("""{"input":{"loaves":9}}"""))
    }

    @Test
    fun loavesShareTheDough() {
        val config = BreadConfig(BreadInput(loaves = 2))
        val batch = config.batch as DoughBatch.Loaves
        assertEquals(2, batch.count)
        assertEquals(config.calculate().total.totalGrams, batch.gramsPerLoaf * 2, 0.001)
    }

    @Test
    fun shoppingListHasSpeltAndSeeds() {
        fun shopping(input: BreadInput) = BreadConfig(input).toDraft("Sunday").ingredients.map { it.nameKey to it.amountGrams }

        assertEquals(
            listOf(DoughIngredientKeys.SPELT to 198.0, DoughIngredientKeys.SUNFLOWER_SEEDS to 45.0, DoughIngredientKeys.PUMPKIN_SEEDS to 45.0),
            shopping(BreadInput(seeds = BreadSeeds.BOTH, seedsPercent = 10.0)),
        )
        assertEquals(emptyList(), shopping(BreadInput(speltPercent = 0.0)))
    }

    @Test
    fun keepsTimeForTheFoldsAndTheOven() {
        fun changed(total: Double, first: Double) =
            BreadConfig().withFermentation(FermentationProfile(total, first, finalRiseHours = 0.0)).fermentation.run { totalHours to firstRiseHours }

        assertEquals(24.0 to 3.0, changed(24.0, 3.0))
        assertEquals(9.5 to 2.0, changed(9.5, 0.5))
        assertEquals(3.5 to 2.5, changed(2.5, 2.5))
        assertEquals(120.0 to 119.0, changed(120.0, 120.0))
    }

    @Test
    fun suggestsBakingInTheAfternoon() {
        fun suggestedAt(now: String): String {
            val clock = object : Clock {
                override fun now() = Instant.parse(now)
            }
            return BreadConfig().suggestedBakeAt(TimeCalculator(clock) { TimeZone.UTC }).toString()
        }
        assertEquals("2026-12-26T17:30:00Z", suggestedAt("2026-12-26T08:00:00Z"))
        assertEquals("2026-12-27T17:30:00Z", suggestedAt("2026-12-26T08:01:00Z"))
    }
}
