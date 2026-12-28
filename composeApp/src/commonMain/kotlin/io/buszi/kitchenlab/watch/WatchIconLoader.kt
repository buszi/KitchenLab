package io.buszi.kitchenlab.watch

import io.buszi.kitchenlab.core.watch.WatchIcon
import io.buszi.kitchenlab.core.watch.WatchPath
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.getDrawableResourceBytes
import org.jetbrains.compose.resources.getSystemResourceEnvironment

@OptIn(ExperimentalResourceApi::class)
internal suspend fun loadWatchIcon(icon: DrawableResource): WatchIcon? =
    readVectorDrawable(getDrawableResourceBytes(getSystemResourceEnvironment(), icon).decodeToString())

/** The app's icons are vector drawables with nothing but paths in one colour. Null for a picture. */
internal fun readVectorDrawable(xml: String): WatchIcon? {
    val size = attribute(xml, "viewportWidth")?.toFloatOrNull() ?: return null
    val paths = PATH.findAll(xml).mapNotNull { path ->
        attribute(path.value, "pathData")?.let { WatchPath(it, isEvenOdd = attribute(path.value, "fillType") == "evenOdd") }
    }.toList()
    return if (paths.isEmpty()) null else WatchIcon(size, paths)
}

private val PATH = Regex("<path[^>]*>")

private fun attribute(xml: String, name: String): String? = Regex("android:$name=\"([^\"]*)\"").find(xml)?.groupValues?.get(1)
