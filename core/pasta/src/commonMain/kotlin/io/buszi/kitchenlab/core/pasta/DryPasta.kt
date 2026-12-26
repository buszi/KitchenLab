package io.buszi.kitchenlab.core.pasta

/** Compares a fresh dough with dry pasta by what is left without the water. */
internal object DryPasta {
    /** The most water that dry pasta may have. */
    private const val PASTA_SOLIDS = 1 - 0.125

    /** Flour and semolina as they are sold, with about 14% water. */
    private const val FLOUR_SOLIDS = 1 - 0.14

    /** From the USDA food tables: a whole egg has 76.15% water, and a yolk 52.3%. */
    private const val WHOLE_EGG_SOLIDS = 1 - 0.7615
    private const val YOLK_SOLIDS = 1 - 0.523

    /** @param flourGrams flour and semolina together. */
    fun gramsFrom(flourGrams: Double, wholeEggGrams: Double = 0.0, yolkGrams: Double = 0.0): Double =
        (flourGrams * FLOUR_SOLIDS + wholeEggGrams * WHOLE_EGG_SOLIDS + yolkGrams * YOLK_SOLIDS) / PASTA_SOLIDS

    /** The flour for [dryGrams] of pasta without eggs. */
    fun flourFor(dryGrams: Double): Double = dryGrams * PASTA_SOLIDS / FLOUR_SOLIDS
}
