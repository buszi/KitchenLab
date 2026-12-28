package io.buszi.kitchenlab.watch

import android.content.Context
import android.net.Uri
import android.util.Log
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.PutDataRequest
import com.google.android.gms.wearable.Wearable
import io.buszi.kitchenlab.core.model.watch.InstalledWatchApp
import io.buszi.kitchenlab.core.model.watch.WatchAppProvider
import io.buszi.kitchenlab.core.watch.WatchAppInfo
import io.buszi.kitchenlab.core.watch.WatchFormat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/** Reads what the watch app said about itself. Google Play services keep it, also while the watch is away. */
class DataLayerWatchAppProvider(context: Context, private val latestVersionName: String) : WatchAppProvider {
    private val dataClient = Wearable.getDataClient(context)
    private val anyWatch = Uri.Builder().scheme(PutDataRequest.WEAR_URI_SCHEME).authority("*").path(WatchFormat.APP_PATH).build()

    override val installedApp: Flow<InstalledWatchApp?> = callbackFlow {
        val listener = DataClient.OnDataChangedListener { trySend(Unit) }
        // Fails on phones that have never had a watch, as reading does.
        dataClient.addListener(listener, anyWatch, DataClient.FILTER_LITERAL).addOnFailureListener { Log.i(TAG, "No watch: ${it.message}") }
        send(Unit)
        awaitClose { dataClient.removeListener(listener) }
    }.conflate().map { read() }

    private suspend fun read(): InstalledWatchApp? = try {
        val items = dataClient.getDataItems(anyWatch).await()
        try {
            items.firstNotNullOfOrNull { item -> item.data?.let { WatchFormat.decode<WatchAppInfo>(it) } }?.let { InstalledWatchApp.of(it.versionName, latestVersionName) }
        } finally {
            items.release()
        }
    } catch (e: ApiException) {
        Log.i(TAG, "No watch: ${e.message}")
        null
    }

    private companion object {
        const val TAG = "WatchAppProvider"
    }
}
