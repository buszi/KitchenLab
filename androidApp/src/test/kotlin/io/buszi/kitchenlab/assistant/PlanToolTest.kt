package io.buszi.kitchenlab.assistant

import kotlin.test.Test
import kotlin.test.assertEquals

class PlanToolTest {

    @Test
    fun findsTheNameInACopiedLineOfThePlan() {
        assertEquals("Flour", PlanTool.cleanIngredientName("- Flour: 619.31 g, not ticked"))
        assertEquals("Eggs (L)", PlanTool.cleanIngredientName("- Eggs (L): 4 pieces, not ticked"))
        assertEquals("Eggs (L)", PlanTool.cleanIngredientName("Eggs (L)"))
        assertEquals("Spelt flour (1850)", PlanTool.cleanIngredientName("- Spelt flour (1850): 198 g, not ticked"))
    }
}
