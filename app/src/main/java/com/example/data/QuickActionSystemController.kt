package com.example.data

import android.app.NotificationManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import com.example.model.QuickActionSystemState
import com.example.model.QuickRingerMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

sealed interface QuickActionOutcome {
  data object Success : QuickActionOutcome
  data object UnavailableFlash : QuickActionOutcome
  data object TorchFailed : QuickActionOutcome
  data object NeedsDndAccess : QuickActionOutcome
  data object NeedsWriteSettings : QuickActionOutcome
  data object LaunchFailed : QuickActionOutcome
}

/**
 * Coordinates real Android hardware and system controls for Origin Island quick actions:
 * instant Flashlight (CameraManager torch), Do Not Disturb (NotificationManager), Ringer mode
 * (AudioManager), Auto-Rotate (Settings.System), and native Settings Panels for Wi-Fi, Bluetooth,
 * and Mobile Data.
 */
class QuickActionSystemController(private val context: Context) {

  private val appContext = context.applicationContext
  private val cameraManager = appContext.getSystemService(CameraManager::class.java)
  private val notificationManager = appContext.getSystemService(NotificationManager::class.java)
  private val audioManager = appContext.getSystemService(AudioManager::class.java)
  private val connectivityManager = appContext.getSystemService(ConnectivityManager::class.java)
  private val wifiManager = appContext.getSystemService(WifiManager::class.java)
  private val bluetoothManager = appContext.getSystemService(BluetoothManager::class.java)

  private val rearTorchCameraId: String? = resolveRearTorchCameraId()
  private var torchCallbackRegistered = false

  private val _state = MutableStateFlow(readSnapshot(isTorchKnownOn = false))
  val state: StateFlow<QuickActionSystemState> = _state.asStateFlow()

  private val torchCallback =
    object : CameraManager.TorchCallback() {
      override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
        if (cameraId == rearTorchCameraId) {
          _state.update { it.copy(hasFlashUnit = true, isTorchOn = enabled) }
        }
      }

      override fun onTorchModeUnavailable(cameraId: String) {
        if (cameraId == rearTorchCameraId) {
          _state.update { it.copy(isTorchOn = false) }
        }
      }
    }

  fun startListening() {
    if (!torchCallbackRegistered && rearTorchCameraId != null) {
      runCatching {
        cameraManager?.registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
        torchCallbackRegistered = true
      }
    }
    refreshState()
  }

  fun stopListening() {
    if (torchCallbackRegistered) {
      runCatching { cameraManager?.unregisterTorchCallback(torchCallback) }
      torchCallbackRegistered = false
    }
  }

  fun refreshState() {
    val currentTorch = _state.value.isTorchOn
    _state.value = readSnapshot(isTorchKnownOn = currentTorch)
  }

  fun toggleFlashlight(): QuickActionOutcome {
    val camId = rearTorchCameraId ?: return QuickActionOutcome.UnavailableFlash
    val next = !_state.value.isTorchOn
    val ok =
      runCatching {
        cameraManager?.setTorchMode(camId, next)
      }.isSuccess
    return if (ok) {
      _state.update { it.copy(hasFlashUnit = true, isTorchOn = next) }
      QuickActionOutcome.Success
    } else {
      QuickActionOutcome.TorchFailed
    }
  }

  fun toggleDnd(): QuickActionOutcome {
    val nm = notificationManager ?: return QuickActionOutcome.LaunchFailed
    if (!nm.isNotificationPolicyAccessGranted) {
      openDndAccessSettings()
      return QuickActionOutcome.NeedsDndAccess
    }
    val currentlyOn = nm.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
    val targetFilter =
      if (currentlyOn) NotificationManager.INTERRUPTION_FILTER_ALL
      else NotificationManager.INTERRUPTION_FILTER_PRIORITY
    val ok = runCatching { nm.setInterruptionFilter(targetFilter) }.isSuccess
    refreshState()
    return if (ok) QuickActionOutcome.Success else QuickActionOutcome.NeedsDndAccess
  }

  fun cycleRingerMode(): QuickActionOutcome {
    val am = audioManager ?: return QuickActionOutcome.LaunchFailed
    val current = am.ringerMode
    val next =
      when (current) {
        AudioManager.RINGER_MODE_NORMAL -> AudioManager.RINGER_MODE_VIBRATE
        AudioManager.RINGER_MODE_VIBRATE -> AudioManager.RINGER_MODE_SILENT
        else -> AudioManager.RINGER_MODE_NORMAL
      }
    val hasDndPolicy = notificationManager?.isNotificationPolicyAccessGranted == true
    if (next == AudioManager.RINGER_MODE_SILENT && !hasDndPolicy) {
      // Fall back to Normal cleanly if policy access isn't granted, or prompt user for DND access.
      openDndAccessSettings()
      return QuickActionOutcome.NeedsDndAccess
    }
    val ok = runCatching { am.ringerMode = next }.isSuccess
    refreshState()
    return if (ok) QuickActionOutcome.Success else QuickActionOutcome.NeedsDndAccess
  }

  fun toggleAutoRotate(): QuickActionOutcome {
    if (!Settings.System.canWrite(appContext)) {
      openWriteSettingsScreen()
      return QuickActionOutcome.NeedsWriteSettings
    }
    val current = readAutoRotate()
    val nextVal = if (current) 0 else 1
    val ok =
      runCatching {
        Settings.System.putInt(
          appContext.contentResolver,
          Settings.System.ACCELEROMETER_ROTATION,
          nextVal,
        )
      }.isSuccess
    refreshState()
    return if (ok) QuickActionOutcome.Success else QuickActionOutcome.NeedsWriteSettings
  }

  fun openWifiPanel(): QuickActionOutcome {
    val primaryIntent =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        Intent(Settings.Panel.ACTION_WIFI)
      } else {
        Intent(Settings.ACTION_WIFI_SETTINGS)
      }.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }

    val openedPrimary = runCatching { appContext.startActivity(primaryIntent) }.isSuccess
    if (openedPrimary) return QuickActionOutcome.Success

    val fallback =
      Intent(Settings.ACTION_WIFI_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    return if (runCatching { appContext.startActivity(fallback) }.isSuccess) {
      QuickActionOutcome.Success
    } else {
      QuickActionOutcome.LaunchFailed
    }
  }

  fun openMobileDataPanel(): QuickActionOutcome {
    val primaryIntent =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
      } else {
        Intent(Settings.ACTION_DATA_ROAMING_SETTINGS)
      }.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }

    val openedPrimary = runCatching { appContext.startActivity(primaryIntent) }.isSuccess
    if (openedPrimary) return QuickActionOutcome.Success

    val fallback =
      Intent(Settings.ACTION_WIRELESS_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    return if (runCatching { appContext.startActivity(fallback) }.isSuccess) {
      QuickActionOutcome.Success
    } else {
      QuickActionOutcome.LaunchFailed
    }
  }

  fun openBluetoothSettings(): QuickActionOutcome {
    val intent =
      Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    return if (runCatching { appContext.startActivity(intent) }.isSuccess) {
      QuickActionOutcome.Success
    } else {
      QuickActionOutcome.LaunchFailed
    }
  }

  fun openDndAccessSettings(): Boolean {
    val intent =
      Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return runCatching { appContext.startActivity(intent) }.isSuccess
  }

  fun openWriteSettingsScreen(): Boolean {
    val intent =
      Intent(
        Settings.ACTION_MANAGE_WRITE_SETTINGS,
        Uri.parse("package:${appContext.packageName}"),
      ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    val openedSpecific = runCatching { appContext.startActivity(intent) }.isSuccess
    if (openedSpecific) return true
    val fallback =
      Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    return runCatching { appContext.startActivity(fallback) }.isSuccess
  }

  private fun readSnapshot(isTorchKnownOn: Boolean): QuickActionSystemState {
    val hasDndAccess = runCatching { notificationManager?.isNotificationPolicyAccessGranted == true }.getOrDefault(false)
    val isDndActive =
      runCatching {
        val nm = notificationManager ?: return@runCatching false
        nm.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
      }.getOrDefault(false)

    val isWifiEnabled = runCatching { wifiManager?.isWifiEnabled == true }.getOrDefault(false)
    val (wifiConnected, cellularConnected) = readTransportStates()
    val isBtEnabled = runCatching { bluetoothManager?.adapter?.isEnabled == true }.getOrDefault(false)

    val ringer =
      when (runCatching { audioManager?.ringerMode }.getOrNull()) {
        AudioManager.RINGER_MODE_VIBRATE -> QuickRingerMode.VIBRATE
        AudioManager.RINGER_MODE_SILENT -> QuickRingerMode.SILENT
        else -> QuickRingerMode.NORMAL
      }

    return QuickActionSystemState(
      hasFlashUnit = rearTorchCameraId != null,
      isTorchOn = isTorchKnownOn,
      isDndActive = isDndActive,
      hasDndAccess = hasDndAccess,
      isWifiEnabled = isWifiEnabled || wifiConnected,
      isWifiConnected = wifiConnected,
      isBluetoothEnabled = isBtEnabled,
      ringerMode = ringer,
      isAutoRotateOn = readAutoRotate(),
      canWriteSystemSettings = runCatching { Settings.System.canWrite(appContext) }.getOrDefault(false),
      isMobileDataConnected = cellularConnected,
    )
  }

  private fun readTransportStates(): Pair<Boolean, Boolean> {
    val cm = connectivityManager ?: return false to false
    return runCatching {
      val network = cm.activeNetwork ?: return@runCatching false to false
      val caps = cm.getNetworkCapabilities(network) ?: return@runCatching false to false
      val hasWifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
      val hasCell = caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
      hasWifi to hasCell
    }.getOrDefault(false to false)
  }

  private fun readAutoRotate(): Boolean =
    runCatching {
      Settings.System.getInt(appContext.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0) == 1
    }.getOrDefault(false)

  private fun resolveRearTorchCameraId(): String? {
    val cm = cameraManager ?: return null
    return runCatching {
      val ids = cm.cameraIdList
      var fallbackFlashId: String? = null
      for (id in ids) {
        val chars = cm.getCameraCharacteristics(id)
        val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        if (!hasFlash) continue
        val facing = chars.get(CameraCharacteristics.LENS_FACING)
        if (facing == CameraCharacteristics.LENS_FACING_BACK) return@runCatching id
        if (fallbackFlashId == null) fallbackFlashId = id
      }
      fallbackFlashId
    }.getOrNull()
  }
}
