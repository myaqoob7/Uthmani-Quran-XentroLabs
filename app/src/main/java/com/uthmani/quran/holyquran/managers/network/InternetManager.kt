package com.uthmani.quran.holyquran.managers.network

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

class InternetManager(private val connectivityManager: ConnectivityManager) {

    /**
     * True when a network with internet is active. It does not have to be validated:
     * right after connecting, or behind a VPN, a working network is not validated (yet)
     * and that must not block the download.
     */
    val isInternetConnected: Boolean
        get() {
            return try {
                val network = connectivityManager.activeNetwork ?: return false
                val capabilities =
                    connectivityManager.getNetworkCapabilities(network) ?: return false

                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            } catch (ex: Exception) {
                ex.printStackTrace()
                false
            }
        }

    /** Emits when the internet is turned on or off. */
    val connection: LiveData<Boolean> = ConnectionLiveData()

    private inner class ConnectionLiveData : MutableLiveData<Boolean>() {

        private val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                publish(networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET))
            }

            // The default network is gone, a replacement is reported by onCapabilitiesChanged
            override fun onLost(network: Network) {
                publish(false)
            }
        }

        /** The network reports its signal all the time, only a real change is passed on. */
        @Volatile
        private var lastPublished: Boolean? = null

        private fun publish(isConnected: Boolean) {
            if (lastPublished == isConnected) return
            lastPublished = isConnected
            this@ConnectionLiveData.postValue(isConnected)
        }

        override fun onActive() {
            isInternetConnected.let {
                lastPublished = it
                this@ConnectionLiveData.value = it
            }
            try {
                connectivityManager.registerDefaultNetworkCallback(callback)
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }

        override fun onInactive() {
            try {
                connectivityManager.unregisterNetworkCallback(callback)
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }
    }
}
