package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.text.format.DateFormat
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/** Formatted snapshot of clock time and date strings respecting the device 12/24h preference. */
data class ClockSnapshot(
  val timeText: String,
  val periodText: String,
  val dateText: String,
)

/** Live battery charge percentage and charging state from Android's sticky battery broadcast. */
data class BatterySnapshot(
  val percent: Int,
  val isCharging: Boolean,
)

/**
 * Battery-friendly broadcast monitors for clock ticks, battery status, and package install/removal
 * events. Uses zero polling timers.
 */
object SystemStatusMonitor {

  fun readClockSnapshot(context: Context): ClockSnapshot {
    val now = Date()
    val is24Hour = DateFormat.is24HourFormat(context)
    val locale = Locale.ENGLISH
    val timePattern = if (is24Hour) "HH:mm" else "h:mm"
    val timeText = SimpleDateFormat(timePattern, locale).format(now)
    val periodText = if (is24Hour) "" else SimpleDateFormat("a", locale).format(now).uppercase(locale)
    val dateText = SimpleDateFormat("EEE, MMM d", locale).format(now)
    return ClockSnapshot(timeText = timeText, periodText = periodText, dateText = dateText)
  }

  fun clockFlow(context: Context): Flow<ClockSnapshot> = callbackFlow {
    trySend(readClockSnapshot(context))
    val receiver =
      object : BroadcastReceiver() {
        override fun onReceive(ctx: Context, intent: Intent) {
          trySend(readClockSnapshot(ctx))
        }
      }
    val filter =
      IntentFilter().apply {
        addAction(Intent.ACTION_TIME_TICK)
        addAction(Intent.ACTION_TIME_CHANGED)
        addAction(Intent.ACTION_TIMEZONE_CHANGED)
        addAction(Intent.ACTION_LOCALE_CHANGED)
      }
    ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    awaitClose { runCatching { context.unregisterReceiver(receiver) } }
  }

  fun batteryFlow(context: Context): Flow<BatterySnapshot> = callbackFlow {
    val parseBattery: (Intent?) -> BatterySnapshot = { intent ->
      if (intent == null) {
        BatterySnapshot(percent = 100, isCharging = false)
      } else {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val percent =
          if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 100
        val charging =
          status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        BatterySnapshot(percent = percent, isCharging = charging)
      }
    }

    val sticky =
      ContextCompat.registerReceiver(
        context,
        null,
        IntentFilter(Intent.ACTION_BATTERY_CHANGED),
        ContextCompat.RECEIVER_NOT_EXPORTED,
      )
    trySend(parseBattery(sticky))

    val receiver =
      object : BroadcastReceiver() {
        override fun onReceive(ctx: Context, intent: Intent) {
          trySend(parseBattery(intent))
        }
      }
    ContextCompat.registerReceiver(
      context,
      receiver,
      IntentFilter(Intent.ACTION_BATTERY_CHANGED),
      ContextCompat.RECEIVER_NOT_EXPORTED,
    )
    awaitClose { runCatching { context.unregisterReceiver(receiver) } }
  }

  /** Emits whenever any package is installed, updated, or removed on the device. */
  fun packageChangesFlow(context: Context): Flow<Unit> = callbackFlow {
    val receiver =
      object : BroadcastReceiver() {
        override fun onReceive(ctx: Context, intent: Intent) {
          trySend(Unit)
        }
      }
    val filter =
      IntentFilter().apply {
        addAction(Intent.ACTION_PACKAGE_ADDED)
        addAction(Intent.ACTION_PACKAGE_REMOVED)
        addAction(Intent.ACTION_PACKAGE_CHANGED)
        addAction(Intent.ACTION_PACKAGE_REPLACED)
        addDataScheme("package")
      }
    ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
    awaitClose { runCatching { context.unregisterReceiver(receiver) } }
  }
}
