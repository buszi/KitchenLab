package io.buszi.kitchenlab.watch

import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.TaskCompletionSource
import com.google.android.gms.wearable.WearableListenerService
import io.buszi.kitchenlab.core.watch.WatchFormat
import io.buszi.kitchenlab.core.watch.WatchPress
import io.buszi.kitchenlab.core.watch.WatchPressResult
import org.koin.android.ext.android.inject

/**
 * Answers button presses from the watch, also when the app isn't running. Google Play services deliver only those of an
 * app with the same id and signing key.
 */
class WatchPressService : WearableListenerService() {
    private val handler: WatchPressHandler by inject()

    override fun onRequest(nodeId: String, path: String, request: ByteArray): Task<ByteArray>? {
        if (path != WatchFormat.PRESS_PATH) return null
        val answer = TaskCompletionSource<ByteArray>()
        mainExecutor.execute {
            val press = WatchFormat.decode<WatchPress>(request)
            answer.setResult(WatchFormat.encode(WatchPressResult(isDone = press != null && handler.press(press.buttonId))))
        }
        return answer.task
    }
}
