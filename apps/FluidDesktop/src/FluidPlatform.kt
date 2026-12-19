// SPDX-License-Identifier: Apache-2.0
package com.android.axion.platform

import android.app.NotificationManager
import android.app.UiModeManager
import android.bluetooth.BluetoothManager
import android.content.*
import android.content.res.Configuration
import android.database.ContentObserver
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.ConnectivityManager
import android.net.wifi.WifiManager
import android.os.*
import android.provider.Settings
import android.telephony.TelephonyManager
import java.util.concurrent.Executor

object AxPlatformFeature {
    const val WIFI = "wifi"
    const val BLUETOOTH = "bt"
    const val MOBILE_DATA = "cell"
    const val ZEN = "zen"
    const val ROTATION = "rotation"
    const val DARK_MODE = "dark"
    const val FLASHLIGHT = "flashlight"
    const val AIRPLANE_MODE = "airplane"
}

data class AxFeatureState(
    val label: String,
    val isActive: Boolean,
    val isAvailable: Boolean = true,
    val secondaryLabel: String = "",
    private val data: Bundle = Bundle.EMPTY,
) {
    val isEmpty get() = false
    val tileState get() = if (!isAvailable) 0 else if (isActive) 2 else 1
    fun getInt(k: String, fallback: Int) = data.getInt(k, fallback)
    fun getBoolean(k: String, fallback: Boolean) = data.getBoolean(k, fallback)
    fun getString(k: String, fallback: String) = data.getString(k, fallback)
    fun toBundle() = data
}

/** Observe Android services only while a desktop panel or taskbar is attached. */
class AxPlatformClient private constructor() {
    companion object {
        const val KEY_BATTERY = "battery"
        const val KEY_WIFI_SCAN = "wifi_scan"
        private val instance = AxPlatformClient()
        fun getInstance() = instance
    }
    fun interface StateCallback { fun update(key: String, state: AxFeatureState) }
    private val callbacks = mutableMapOf<StateCallback, Executor>()
    private lateinit var app: Context
    private val handler = Handler(Looper.getMainLooper())
    private val resolver get() = app.contentResolver
    private val wifi get() = app.getSystemService(WifiManager::class.java)
    private val bt get() = app.getSystemService(BluetoothManager::class.java)?.adapter
    private val mobile get() = app.getSystemService(TelephonyManager::class.java)
    private val dnd get() = app.getSystemService(NotificationManager::class.java)!!
    private val camera get() = app.getSystemService(CameraManager::class.java)!!
    private var torch = false
    private var battery = Bundle()
    private val torchId by lazy {
        runCatching {
            camera.cameraIdList.firstOrNull {
                camera.getCameraCharacteristics(it)[CameraCharacteristics.FLASH_INFO_AVAILABLE] == true
            }
        }.getOrNull()
    }
    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId == torchId) { torch = enabled; schedule() }
        }
    }
    private val observer = object : ContentObserver(handler) {
        override fun onChange(selfChange: Boolean) = schedule()
    }
    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_BATTERY_CHANGED) {
                battery = Bundle().apply {
                    putInt("level", intent.getIntExtra("level", 0) * 100 /
                        intent.getIntExtra("scale", 100).coerceAtLeast(1))
                    putBoolean("isPluggedIn", intent.getIntExtra("plugged", 0) != 0)
                }
            }
            schedule()
        }
    }
    private val refresh = Runnable {
        for (key in getSupportedFeatures() + KEY_BATTERY + KEY_WIFI_SCAN) {
            val state = getState(key)
            callbacks.forEach { (callback, executor) -> executor.execute { callback.update(key, state) } }
        }
    }
    private fun schedule() {
        handler.removeCallbacks(refresh)
        handler.postDelayed(refresh, 100)
    }
    fun init(context: Context) { app = context.applicationContext }

    fun registerCallback(executor: Executor, callback: StateCallback) {
        callbacks[callback] = executor
        if (callbacks.size > 1) return
        app.registerReceiver(receiver, IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_CONFIGURATION_CHANGED)
            addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
            addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
            addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION)
            addAction(WifiManager.RSSI_CHANGED_ACTION)
            addAction(android.bluetooth.BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(android.bluetooth.BluetoothAdapter.ACTION_CONNECTION_STATE_CHANGED)
            addAction(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED)
        }, Context.RECEIVER_NOT_EXPORTED)
        resolver.registerContentObserver(Settings.System.getUriFor("accelerometer_rotation"), false, observer)
        if (torchId != null) runCatching { camera.registerTorchCallback(torchCallback, handler) }
        schedule()
    }

    fun unregisterCallback(callback: StateCallback) {
        if (callbacks.remove(callback) == null || callbacks.isNotEmpty()) return
        handler.removeCallbacks(refresh)
        app.unregisterReceiver(receiver)
        resolver.unregisterContentObserver(observer)
        runCatching { camera.unregisterTorchCallback(torchCallback) }
    }

    fun getSupportedFeatures() = listOfNotNull("wifi", "bt", "cell".takeIf {
        app.packageManager.hasSystemFeature("android.hardware.telephony")
    }, "flashlight".takeIf { torchId != null }, "zen", "rotation", "dark", "airplane").toTypedArray()

    fun getState(key: String): AxFeatureState = runCatching {
        when (key) {
            KEY_BATTERY -> AxFeatureState("Battery", true, data = battery)
            "wifi", KEY_WIFI_SCAN -> {
                val info = wifi?.connectionInfo
                val connected = (info?.networkId ?: -1) >= 0
                AxFeatureState("Wi-Fi", wifi?.isWifiEnabled == true, wifi != null,
                    data = Bundle().apply {
                        putBoolean("connected", connected)
                        putParcelableArrayList("networks", arrayListOf(Bundle().apply {
                            putBoolean("isConnected", connected)
                            putInt("level", WifiManager.calculateSignalLevel(info?.rssi ?: -100, 5))
                        }))
                    })
            }
            "bt" -> AxFeatureState("Bluetooth", bt?.isEnabled == true, bt != null,
                data = Bundle().apply {
                    val devices = bt?.bondedDevices.orEmpty().filter { it.isConnected }.map {
                        Bundle().apply {
                            putBoolean("isConnected", true)
                            putInt("batteryLevel", it.batteryLevel)
                        }
                    }
                    putParcelableArrayList("devices", ArrayList(devices))
                })
            "cell" -> AxFeatureState("Mobile data", mobile?.isDataEnabled == true,
                mobile?.simState == TelephonyManager.SIM_STATE_READY)
            "zen" -> AxFeatureState("Do not disturb", dnd.currentInterruptionFilter != 1)
            "rotation" -> AxFeatureState("Auto-rotate", Settings.System.getInt(resolver,
                Settings.System.ACCELEROMETER_ROTATION, 0) == 1)
            "dark" -> AxFeatureState("Dark theme", app.resources.configuration.isNightModeActive)
            "airplane" -> AxFeatureState("Airplane mode", Settings.Global.getInt(resolver,
                Settings.Global.AIRPLANE_MODE_ON, 0) == 1)
            "flashlight" -> AxFeatureState("Flashlight", torch, torchId != null)
            else -> AxFeatureState(key, false, false)
        }
    }.getOrElse { AxFeatureState(key, false, false) }

    fun toggle(key: String) {
        val current = getState(key)
        if (!current.isAvailable) return
        val on = !current.isActive
        runCatching {
            when (key) {
                "wifi" -> wifi?.setWifiEnabled(on)
                "bt" -> if (on) bt?.enable() else bt?.disable()
                "cell" -> mobile?.setDataEnabled(on)
                "zen" -> dnd.setInterruptionFilter(if (on) 2 else 1)
                "rotation" -> Settings.System.putInt(resolver, Settings.System.ACCELEROMETER_ROTATION,
                    if (on) 1 else 0)
                "dark" -> app.getSystemService(UiModeManager::class.java)?.setNightMode(
                    if (on) UiModeManager.MODE_NIGHT_YES else UiModeManager.MODE_NIGHT_NO)
                "airplane" -> app.getSystemService(ConnectivityManager::class.java)?.setAirplaneMode(on)
                "flashlight" -> torchId?.let { camera.setTorchMode(it, on) }
                else -> Unit
            }
        }.onFailure { android.util.Log.w("FluidDesktop", "Cannot switch $key", it) }
        schedule()
    }
}
