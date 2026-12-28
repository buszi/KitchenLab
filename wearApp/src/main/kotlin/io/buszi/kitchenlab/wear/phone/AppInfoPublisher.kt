package io.buszi.kitchenlab.wear.phone

import android.content.Context
import android.util.Log
import com.google.android.gms.wearable.PutDataRequest
import com.google.android.gms.wearable.Wearable
import io.buszi.kitchenlab.core.watch.WatchAppInfo
import io.buszi.kitchenlab.core.watch.WatchFormat

/** Tells the phone which version is installed here. Google Play services send it only if it changed. */
object AppInfoPublisher {
    private const val TAG = "AppInfoPublisher"

    fun publish(context: Context) {
        val versionName = context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
        val request = PutDataRequest.create(WatchFormat.APP_PATH).setData(WatchFormat.encode(WatchAppInfo(versionName))).setUrgent()
        Wearable.getDataClient(context).putDataItem(request).addOnFailureListener { Log.w(TAG, "Not sent", it) }
    }
}
