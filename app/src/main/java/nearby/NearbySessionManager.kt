package com.syncwave.app.nearby

import android.content.Context
import android.util.Log
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.AdvertisingOptions
import com.google.android.gms.nearby.connection.ConnectionInfo
import com.google.android.gms.nearby.connection.ConnectionLifecycleCallback
import com.google.android.gms.nearby.connection.ConnectionResolution
import com.google.android.gms.nearby.connection.ConnectionsClient
import com.google.android.gms.nearby.connection.ConnectionsStatusCodes
import com.google.android.gms.nearby.connection.DiscoveredEndpointInfo
import com.google.android.gms.nearby.connection.DiscoveryOptions
import com.google.android.gms.nearby.connection.EndpointDiscoveryCallback
import com.google.android.gms.nearby.connection.Payload
import com.google.android.gms.nearby.connection.PayloadCallback
import com.google.android.gms.nearby.connection.PayloadTransferUpdate
import com.google.android.gms.nearby.connection.Strategy
import com.syncwave.app.model.NearbyDiscoveredSession
import com.syncwave.app.model.SessionSharePayload

class NearbySessionManager(
    context: Context,
    private val onError: (String) -> Unit
) {
    companion object {
        private const val TAG = "NearbySessionManager"
    }

    private val appContext = context.applicationContext
    private val serviceId = appContext.packageName
    private val strategy = Strategy.P2P_STAR
    private val connectionsClient: ConnectionsClient = Nearby.getConnectionsClient(appContext)

    private var advertisePayload: SessionSharePayload? = null
    private var discoveryResolvedCallback: ((SessionSharePayload) -> Unit)? = null
    private var discoveryFoundCallback: ((NearbyDiscoveredSession) -> Unit)? = null
    private var discoveryLostCallback: ((String) -> Unit)? = null

    private val discoveredMap = linkedMapOf<String, NearbyDiscoveredSession>()

    private fun ensureNearbyAvailable(): Boolean {
        val status = GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(appContext)
        if (status != ConnectionResult.SUCCESS) {
            onError("Nearby is unavailable on this device (Google Play Services missing/outdated).")
            return false
        }
        return true
    }

    fun startAdvertising(
        endpointName: String,
        payload: SessionSharePayload,
        onStarted: () -> Unit
    ) {
        if (!ensureNearbyAvailable()) return
        advertisePayload = payload

        val options = AdvertisingOptions.Builder()
            .setStrategy(strategy)
            .build()

        try {
            connectionsClient.startAdvertising(
                endpointName,
                serviceId,
                advertiserConnectionLifecycleCallback,
                options
            ).addOnSuccessListener {
                Log.i(TAG, "Advertising started")
                onStarted()
            }.addOnFailureListener { e ->
                Log.e(TAG, "Advertising failed: ${e.message}", e)
                onError("Nearby host start failed: ${e.message}")
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "Advertising permission error: ${e.message}", e)
            onError("Nearby host start failed: missing permission.")
        } catch (e: Exception) {
            Log.e(TAG, "Advertising error: ${e.message}", e)
            onError("Nearby host start failed: ${e.message}")
        }
    }

    fun stopAdvertising() {
        try {
            connectionsClient.stopAdvertising()
            connectionsClient.stopAllEndpoints()
        } catch (_: Exception) {
        }
    }

    fun startDiscovery(
        onFound: (NearbyDiscoveredSession) -> Unit,
        onLost: (String) -> Unit,
        onResolved: (SessionSharePayload) -> Unit
    ) {
        if (!ensureNearbyAvailable()) return
        discoveryFoundCallback = onFound
        discoveryLostCallback = onLost
        discoveryResolvedCallback = onResolved
        discoveredMap.clear()

        val options = DiscoveryOptions.Builder()
            .setStrategy(strategy)
            .build()

        try {
            connectionsClient.startDiscovery(
                serviceId,
                endpointDiscoveryCallback,
                options
            ).addOnSuccessListener {
                Log.i(TAG, "Discovery started")
            }.addOnFailureListener { e ->
                Log.e(TAG, "Discovery failed: ${e.message}", e)
                onError("Nearby discovery failed: ${e.message}")
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "Discovery permission error: ${e.message}", e)
            onError("Nearby discovery failed: missing permission.")
        } catch (e: Exception) {
            Log.e(TAG, "Discovery error: ${e.message}", e)
            onError("Nearby discovery failed: ${e.message}")
        }
    }

    fun stopDiscovery() {
        try {
            connectionsClient.stopDiscovery()
            connectionsClient.stopAllEndpoints()
        } catch (_: Exception) {
        }
        discoveredMap.clear()
    }

    fun requestConnection(endpointId: String, localName: String) {
        if (!ensureNearbyAvailable()) return
        try {
            connectionsClient.requestConnection(
                localName,
                endpointId,
                discovererConnectionLifecycleCallback
            ).addOnSuccessListener {
                Log.i(TAG, "Requested connection to $endpointId")
            }.addOnFailureListener { e ->
                Log.e(TAG, "Request connection failed: ${e.message}", e)
                onError("Nearby connect failed: ${e.message}")
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "Request connection permission error: ${e.message}", e)
            onError("Nearby connect failed: missing permission.")
        } catch (e: Exception) {
            Log.e(TAG, "Request connection error: ${e.message}", e)
            onError("Nearby connect failed: ${e.message}")
        }
    }

    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            val item = NearbyDiscoveredSession(endpointId, info.endpointName)
            discoveredMap[endpointId] = item
            discoveryFoundCallback?.invoke(item)
        }

        override fun onEndpointLost(endpointId: String) {
            discoveredMap.remove(endpointId)
            discoveryLostCallback?.invoke(endpointId)
        }
    }

    private val advertiserConnectionLifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, connectionInfo: ConnectionInfo) {
            try {
                connectionsClient.acceptConnection(endpointId, advertiserPayloadCallback)
            } catch (e: Exception) {
                Log.e(TAG, "Accept connection failed: ${e.message}", e)
                onError("Nearby host connection error.")
            }
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            when (result.status.statusCode) {
                ConnectionsStatusCodes.STATUS_OK -> {
                    val payload = advertisePayload ?: return
                    val bytes = payload.toJson().toByteArray(Charsets.UTF_8)
                    try {
                        connectionsClient.sendPayload(endpointId, Payload.fromBytes(bytes))
                    } catch (e: Exception) {
                        Log.e(TAG, "Send payload failed: ${e.message}", e)
                        onError("Nearby host connection error.")
                    }
                }
                ConnectionsStatusCodes.STATUS_CONNECTION_REJECTED -> {
                    onError("Nearby connection rejected.")
                }
                else -> {
                    onError("Nearby host connection error.")
                }
            }
        }

        override fun onDisconnected(endpointId: String) {
            Log.i(TAG, "Advertiser disconnected from $endpointId")
        }
    }

    private val discovererConnectionLifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, connectionInfo: ConnectionInfo) {
            try {
                connectionsClient.acceptConnection(endpointId, discovererPayloadCallback)
            } catch (e: Exception) {
                Log.e(TAG, "Accept discoverer connection failed: ${e.message}", e)
                onError("Nearby connection failed.")
            }
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            when (result.status.statusCode) {
                ConnectionsStatusCodes.STATUS_OK -> Log.i(TAG, "Connected to host $endpointId")
                ConnectionsStatusCodes.STATUS_CONNECTION_REJECTED -> onError("Nearby connection rejected by host.")
                else -> onError("Nearby connection failed.")
            }
        }

        override fun onDisconnected(endpointId: String) {
            Log.i(TAG, "Discoverer disconnected from $endpointId")
        }
    }

    private val advertiserPayloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) = Unit
        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) = Unit
    }

    private val discovererPayloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            val bytes = payload.asBytes() ?: return
            try {
                val json = bytes.toString(Charsets.UTF_8)
                val session = SessionSharePayload.fromJson(json)
                discoveryResolvedCallback?.invoke(session)
            } catch (e: Exception) {
                Log.e(TAG, "Payload parse failed: ${e.message}", e)
                onError("Nearby session data was invalid.")
            }
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) = Unit
    }
}