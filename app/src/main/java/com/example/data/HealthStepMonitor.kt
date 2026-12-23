package com.example.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Streams real hardware step counts from Sensor.TYPE_STEP_COUNTER (with graceful fallback when
 * permission is missing or the device lacks a step sensor).
 */
object HealthStepMonitor {

  fun hasStepSensor(context: Context): Boolean {
    val sm = context.getSystemService(SensorManager::class.java) ?: return false
    return sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null
  }

  fun hasActivityPermission(context: Context): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      true
    }

  fun stepsFlow(context: Context): Flow<Int> =
    callbackFlow {
      val sm = context.getSystemService(SensorManager::class.java)
      val sensor = sm?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
      if (sm == null || sensor == null || !hasActivityPermission(context)) {
        close()
        return@callbackFlow
      }
      val listener =
        object : SensorEventListener {
          override fun onSensorChanged(event: SensorEvent) {
            val total = event.values.firstOrNull()?.toInt()?.coerceAtLeast(0) ?: return
            trySend(total)
          }

          override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
      sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
      awaitClose { sm.unregisterListener(listener) }
    }
}
