package io.buszi.kitchenlab.core.ui.photo

/**
 * The shape a crop is held to.
 *
 * @property ratio of its width to its height, or null for any.
 */
internal enum class CropShape(val ratio: Float?) { FREE(null), WIDE(16f / 9), CLASSIC(4f / 3), SQUARE(1f) }
