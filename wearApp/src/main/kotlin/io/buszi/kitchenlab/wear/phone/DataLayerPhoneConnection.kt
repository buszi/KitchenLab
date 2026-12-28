package io.buszi.kitchenlab.wear.phone

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.concurrent.futures.await
import androidx.core.net.toUri
import androidx.wear.remote.interactions.RemoteActivityHelper
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.PutDataRequest
import com.google.android.gms.wearable.Wearable
import io.buszi.kitchenlab.core.watch.WatchFormat
import io.buszi.kitchenlab.core.watch.WatchPress
import io.buszi.kitchenlab.core.watch.WatchSummary
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

/** Google Play services keep what the phone sent, so nothing has to be saved here. */
class DataLayerPhoneConnection(private val context: Context) : PhoneConnection {
    private val dataClient = Wearable.getDataClient(context)
    private val anyPhone = Uri.Builder().scheme(PutDataRequest.WEAR_URI_SCHEME).authority("*").path(WatchFormat.SUMMARY_PATH).build()

    override val summary: Flow<WatchSummary?> = callbackFlow {
        val listener = DataClient.OnDataChangedListener { trySend(Unit) }
        dataClient.addListener(listener, anyPhone, DataClient.FILTER_LITERAL)
        send(Unit)
        awaitClose { dataClient.removeListener(listener) }
    }.conflate().map { read()?.second }

    override suspend fun press(buttonId: String): Boolean = reachPhone { phoneId ->
        Wearable.getMessageClient(context).sendRequest(phoneId, WatchFormat.PRESS_PATH, WatchFormat.encode(WatchPress(buttonId))).await()
    }

    override suspend fun open(link: String): Boolean = reachPhone { phoneId ->
        val intent = Intent(Intent.ACTION_VIEW, link.toUri()).addCategory(Intent.CATEGORY_BROWSABLE)
        RemoteActivityHelper(context).startRemoteActivity(intent, phoneId).await()
    }

    /** The summary with the id of the phone that sent it. */
    private suspend fun read(): Pair<String, WatchSummary>? = try {
        val items = dataClient.getDataItems(anyPhone).await()
        try {
            items.firstNotNullOfOrNull { item ->
                val phoneId = item.uri.host
                val summary = item.data?.let { WatchFormat.decode<WatchSummary>(it) }
                if (phoneId != null && summary != null) phoneId to summary else null
            }
        } finally {
            items.release()
        }
    } catch (e: ApiException) {
        Log.w(TAG, "Not read", e)
        null
    }

    private suspend fun reachPhone(send: suspend (phoneId: String) -> Unit): Boolean = try {
        withTimeoutOrNull(TIMEOUT) {
            val phoneId = read()?.first ?: return@withTimeoutOrNull false
            // Without this, opening something would wait for a phone that isn't there.
            if (Wearable.getNodeClient(context).connectedNodes.await().none { it.id == phoneId }) return@withTimeoutOrNull false
            send(phoneId)
            true
        } ?: false
    } catch (e: ApiException) {
        Log.w(TAG, "Not reached", e)
        false
    } catch (e: RemoteActivityHelper.RemoteIntentException) {
        Log.w(TAG, "Not opened", e)
        false
    }

    private companion object {
        const val TAG = "PhoneConnection"
        val TIMEOUT = 10.seconds
    }
}
