package com.uthmani.quran.holyquran.ads

import android.content.Context
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Starts the Mobile Ads SDK on a background thread, as Google recommends.
 * Without it the SDK starts itself, on the main thread, on the first ad request.
 * Ad requests made before it finishes are queued by the SDK.
 */
object AdsInitializer {

    private val started = AtomicBoolean(false)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun initialize(context: Context) {
        if (!started.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        scope.launch {
            runCatching { MobileAds.initialize(appContext) {} }
                .onFailure { started.set(false) }
        }
    }
}
