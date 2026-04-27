package com.syncwave.app.ui.listener

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.syncwave.app.R
import com.syncwave.app.databinding.ActivityListenerBinding
import com.syncwave.app.model.NearbyDiscoveredSession
import com.syncwave.app.model.SessionSharePayload
import com.syncwave.app.model.TrackInfoPayload
import com.syncwave.app.nearby.NearbySessionManager
import com.syncwave.app.network.SyncWaveClient
import com.syncwave.app.ui.qr.QrScannerActivity

class ListenerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListenerBinding
    private var client: SyncWaveClient? = null

    private lateinit var nearbyManager: NearbySessionManager
    private val nearbyItems = mutableListOf<NearbyDiscoveredSession>()
    private lateinit var nearbyAdapter: NearbySessionAdapter
    private var nearbyRunning = false

    private val scannerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val json = result.data?.getStringExtra(QrScannerActivity.EXTRA_RESULT_JSON)
                if (!json.isNullOrBlank()) {
                    try {
                        val payload = SessionSharePayload.fromJson(json)
                        binding.etHostIp.setText(payload.hostIp)
                        binding.tvStatus.text = getString(R.string.qr_session_loaded, payload.hostIp)
                        connectToHost(payload.hostIp)
                    } catch (e: Exception) {
                        Toast.makeText(this, "Invalid SyncWave QR.", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            openScanner()
        } else {
            Toast.makeText(this, "Camera permission is required to scan QR.", Toast.LENGTH_LONG).show()
        }
    }

    private val nearbyPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results.values.all { it }
        if (granted) {
            toggleNearbyDiscovery()
        } else {
            Toast.makeText(this, "Nearby permissions are required.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListenerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        nearbyManager = NearbySessionManager(this) { error ->
            runOnUiThread {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show()
                setNearbyUi(false)
            }
        }

        setupToolbar()
        setupNearbyList()
        setupUi()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupNearbyList() {
        nearbyAdapter = NearbySessionAdapter(nearbyItems) { item ->
            val localName = Settings.Global.getString(contentResolver, "device_name") ?: Build.MODEL
            nearbyManager.requestConnection(item.endpointId, localName)
            binding.tvStatus.text = getString(R.string.connecting_to_nearby, item.endpointName)
        }

        binding.rvNearbySessions.layoutManager = LinearLayoutManager(this)
        binding.rvNearbySessions.adapter = nearbyAdapter
    }

    private fun setupUi() {
        binding.tvHint.text = getString(R.string.listener_hint)

        binding.btnConnect.setOnClickListener {
            val ip = binding.etHostIp.text?.toString()?.trim().orEmpty()
            if (ip.isEmpty()) {
                Toast.makeText(this, "Enter the host IP address.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            connectToHost(ip)
        }

        binding.btnDisconnect.setOnClickListener {
            disconnectFromHost()
        }

        binding.btnScanQr.setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                openScanner()
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        binding.btnNearbyDiscover.setOnClickListener {
            if (hasNearbyPermissions()) {
                toggleNearbyDiscovery()
            } else {
                requestNearbyPermissions()
            }
        }

        binding.volumeSlider.addOnChangeListener { _, value, fromUser ->
            if (fromUser) {
                client?.setVolume(value / 100f)
                binding.tvVolumeLabel.text =
                    getString(R.string.volume_percent, value.toInt())
            }
        }
    }

    private fun openScanner() {
        scannerLauncher.launch(Intent(this, QrScannerActivity::class.java))
    }

    private fun connectToHost(hostIp: String) {
        binding.btnConnect.isEnabled = false
        binding.progressBar.visibility = View.VISIBLE
        binding.tvStatus.text = getString(R.string.connecting_to_host, hostIp)

        val deviceName =
            Settings.Global.getString(contentResolver, "device_name")
                ?: Build.MODEL
        val deviceId =
            Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)

        client = SyncWaveClient(
            onConnected = {
                binding.progressBar.visibility = View.GONE
                binding.tvStatus.text = getString(R.string.listener_connected)
                binding.btnConnect.isEnabled = true
                binding.btnConnect.visibility = View.GONE
                binding.btnDisconnect.visibility = View.VISIBLE
                binding.cardVolume.visibility = View.VISIBLE
                binding.etHostIp.isEnabled = false
                binding.waveformView.setActive(true)
                Toast.makeText(this, "Connected. You will hear the host audio here.", Toast.LENGTH_SHORT).show()
            },
            onDisconnected = {
                binding.progressBar.visibility = View.GONE
                binding.tvStatus.text = getString(R.string.listener_disconnected)
                binding.btnConnect.isEnabled = true
                binding.btnConnect.visibility = View.VISIBLE
                binding.btnDisconnect.visibility = View.GONE
                binding.cardVolume.visibility = View.GONE
                binding.etHostIp.isEnabled = true
                binding.waveformView.setActive(false)
            },
            onTrackInfo = { info: TrackInfoPayload ->
                binding.tvTrackName.text = info.title
                binding.tvArtist.text = "${info.artist} • ${info.source}"
                binding.cardTrack.visibility = View.VISIBLE
            },
            onError = { error ->
                binding.progressBar.visibility = View.GONE
                binding.btnConnect.isEnabled = true
                binding.tvStatus.text = error
                binding.waveformView.setActive(false)
                Toast.makeText(this, error, Toast.LENGTH_LONG).show()
            }
        )

        client?.connect(hostIp, deviceName, deviceId)
    }

    private fun disconnectFromHost() {
        client?.disconnect()
        client = null
        binding.tvStatus.text = getString(R.string.listener_disconnected)
        binding.btnConnect.visibility = View.VISIBLE
        binding.btnDisconnect.visibility = View.GONE
        binding.cardVolume.visibility = View.GONE
        binding.etHostIp.isEnabled = true
        binding.waveformView.setActive(false)
    }

    private fun hasNearbyPermissions(): Boolean {
        val required = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(Manifest.permission.BLUETOOTH_CONNECT)
                add(Manifest.permission.BLUETOOTH_SCAN)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.NEARBY_WIFI_DEVICES)
            } else {
                add(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }

        return required.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestNearbyPermissions() {
        val required = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(Manifest.permission.BLUETOOTH_CONNECT)
                add(Manifest.permission.BLUETOOTH_SCAN)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.NEARBY_WIFI_DEVICES)
            } else {
                add(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
        nearbyPermissionsLauncher.launch(required.toTypedArray())
    }

    private fun toggleNearbyDiscovery() {
        if (nearbyRunning) {
            nearbyManager.stopDiscovery()
            nearbyItems.clear()
            nearbyAdapter.notifyDataSetChanged()
            setNearbyUi(false)
            return
        }

        nearbyItems.clear()
        nearbyAdapter.notifyDataSetChanged()

        nearbyManager.startDiscovery(
            onFound = { session ->
                runOnUiThread {
                    if (nearbyItems.none { it.endpointId == session.endpointId }) {
                        nearbyItems.add(session)
                        nearbyAdapter.notifyItemInserted(nearbyItems.size - 1)
                    }
                    binding.cardNearby.visibility = View.VISIBLE
                    binding.tvNearbyEmpty.visibility =
                        if (nearbyItems.isEmpty()) View.VISIBLE else View.GONE
                }
            },
            onLost = { endpointId ->
                runOnUiThread {
                    val idx = nearbyItems.indexOfFirst { it.endpointId == endpointId }
                    if (idx >= 0) {
                        nearbyItems.removeAt(idx)
                        nearbyAdapter.notifyItemRemoved(idx)
                    }
                    binding.tvNearbyEmpty.visibility =
                        if (nearbyItems.isEmpty()) View.VISIBLE else View.GONE
                }
            },
            onResolved = { payload ->
                runOnUiThread {
                    binding.etHostIp.setText(payload.hostIp)
                    binding.tvStatus.text = getString(R.string.nearby_session_loaded, payload.hostIp)
                    nearbyManager.stopDiscovery()
                    setNearbyUi(false)
                    connectToHost(payload.hostIp)
                }
            }
        )

        setNearbyUi(true)
    }

    private fun setNearbyUi(active: Boolean) {
        nearbyRunning = active
        binding.btnNearbyDiscover.text =
            if (active) getString(R.string.stop_nearby_discovery)
            else getString(R.string.start_nearby_discovery)

        binding.tvNearbyStatus.text =
            if (active) getString(R.string.nearby_discovery_active)
            else getString(R.string.nearby_discovery_inactive)

        binding.cardNearby.visibility =
            if (active || nearbyItems.isNotEmpty()) View.VISIBLE else View.GONE

        binding.tvNearbyEmpty.visibility =
            if (active && nearbyItems.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroy() {
        nearbyManager.stopDiscovery()
        disconnectFromHost()
        super.onDestroy()
    }
}