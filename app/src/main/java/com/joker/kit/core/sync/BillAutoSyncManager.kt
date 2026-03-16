package com.joker.kit.core.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.joker.kit.core.data.repository.BillRepository
import com.joker.kit.core.state.UserState
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import timber.log.Timber

@Singleton
class BillAutoSyncManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val billRepository: BillRepository,
    private val userState: UserState
) {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val started = AtomicBoolean(false)
    private val syncing = AtomicBoolean(false)

    fun start() {
        if (!started.compareAndSet(false, true)) return
        triggerSync("app_start")
        registerNetworkCallback()
    }

    private fun registerNetworkCallback() {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                triggerSync("network_available")
            }
        }

        runCatching {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                cm.registerDefaultNetworkCallback(callback)
            } else {
                val request = NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build()
                cm.registerNetworkCallback(request, callback)
            }
        }.onFailure {
            Timber.w(it, "Register network callback failed")
        }
    }

    private fun triggerSync(reason: String) {
        if (!userState.isLoggedIn.value) return
        if (!isNetworkAvailable()) return
        if (!syncing.compareAndSet(false, true)) return

        appScope.launch {
            runCatching {
                billRepository.syncPendingBills()
                billRepository.syncBills()
            }.onSuccess {
                Timber.d("Bill auto sync succeeded, reason=%s", reason)
            }.onFailure {
                Timber.w(it, "Bill auto sync failed, reason=%s", reason)
            }
            syncing.set(false)
        }
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
