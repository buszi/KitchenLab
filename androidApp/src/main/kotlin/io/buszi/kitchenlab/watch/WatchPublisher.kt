package io.buszi.kitchenlab.watch

import android.content.Context
import android.util.Log
import com.google.android.gms.wearable.PutDataRequest
import com.google.android.gms.wearable.Wearable
import io.buszi.kitchenlab.core.watch.WatchFormat
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

/**
 * Keeps the summary for the watch up to date as long as the app's process lives. Nothing changes without it, and what
 * happens with time is already in the summary. Google Play services deliver it, also later if the watch is away.
 */
class WatchPublisher(private val context: Context, private val source: WatchSummarySource) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var job: Job? = null

    /** Call again when the language changes. */
    @OptIn(FlowPreview::class)
    fun start() {
        job?.cancel()
        job = scope.launch {
            // One tap can change several things.
            source.observe().debounce(300.milliseconds).collect { send(WatchFormat.encode(it)) }
        }
    }

    private fun send(summary: ByteArray) {
        val request = PutDataRequest.create(WatchFormat.SUMMARY_PATH).setData(summary).setUrgent()
        // Fails on phones that have never had a watch, which is fine.
        Wearable.getDataClient(context).putDataItem(request).addOnFailureListener { Log.i(TAG, "Not sent: ${it.message}") }
    }

    private companion object {
        const val TAG = "WatchPublisher"
    }
}
