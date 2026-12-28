package io.buszi.kitchenlab.core.ui.photo

/**
 * What a finger holds of the frame around the shown part of a photo.
 *
 * @property x -1 for the left edge, 1 for the right one, 0 for neither.
 * @property y -1 for the top edge, 1 for the bottom one, 0 for neither.
 */
internal enum class CropHandle(val x: Int, val y: Int) {
    TOP_LEFT(-1, -1),
    TOP_RIGHT(1, -1),
    BOTTOM_LEFT(-1, 1),
    BOTTOM_RIGHT(1, 1),
    LEFT(-1, 0),
    TOP(0, -1),
    RIGHT(1, 0),
    BOTTOM(0, 1),

    /** Moves the whole frame. */
    MIDDLE(0, 0),
    ;

    val isCorner: Boolean get() = x != 0 && y != 0
}
