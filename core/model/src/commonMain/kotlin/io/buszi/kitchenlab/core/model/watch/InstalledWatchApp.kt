package io.buszi.kitchenlab.core.model.watch

/**
 * The app on the user's watch. They install it themselves, so it is often older than the phone app.
 *
 * @property versionName such as `1.0.0`.
 * @property newerVersionName the one that can be installed instead, or null if it is up to date.
 */
data class InstalledWatchApp(val versionName: String, val newerVersionName: String? = null) {
    companion object {
        /** @param latest the version that belongs to this phone app. */
        fun of(installed: String, latest: String) =
            InstalledWatchApp(installed, latest.takeIf { numbers(it).zip(numbers(installed)).firstOrNull { (new, old) -> new != old }?.let { (new, old) -> new > old } ?: false })

        /** Without what follows them in the test app, `-trial`. */
        private fun numbers(version: String): List<Int> = version.substringBefore('-').split('.').map { it.toIntOrNull() ?: 0 }
    }
}
