package io.buszi.kitchenlab.watch

import io.buszi.kitchenlab.navigation.OpenRequest

/**
 * Links that the watch opens on the phone. The ones it got last week must still work, so never change them.
 *
 * @param scheme the application id, so that the test app and the real one don't take each other's links.
 */
class WatchLinks(private val scheme: String) {
    internal fun toItem(id: String) = "$scheme://$ITEM/$id"

    internal fun toCooking(plannedRecipeId: String) = "$scheme://$COOKING/$plannedRecipeId"

    /** Null for anything else. Other apps can open these links too, so all they do is show a screen. */
    fun read(link: String): OpenRequest? {
        val parts = link.substringAfter("$scheme://", missingDelimiterValue = "").split('/')
        if (parts.size != 2 || parts[1].isEmpty()) return null
        return when (parts[0]) {
            ITEM -> OpenRequest.HomeItem(parts[1])
            COOKING -> OpenRequest.Cooking(parts[1])
            else -> null
        }
    }

    private companion object {
        const val ITEM = "item"
        const val COOKING = "cooking"
    }
}
