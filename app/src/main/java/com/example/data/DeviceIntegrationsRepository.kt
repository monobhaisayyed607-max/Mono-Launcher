package com.example.data

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.example.model.BluetoothAccessoryItem
import com.example.model.CalendarEventItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Permission-light readers for opt-in Calendar events and paired Bluetooth accessories.
 * Never throws or prompts on its own — returns empty lists when permission is not granted.
 */
object DeviceIntegrationsRepository {

  fun hasCalendarPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) ==
      PackageManager.PERMISSION_GRANTED

  fun hasBluetoothPermission(context: Context): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      true
    }

  suspend fun loadUpcomingCalendarEvents(
    context: Context,
    limit: Int = 3,
  ): List<CalendarEventItem> =
    withContext(Dispatchers.IO) {
      if (!hasCalendarPermission(context)) return@withContext emptyList()
      runCatching {
        val now = System.currentTimeMillis()
        val end = now + 7L * 24L * 60L * 60L * 1000L
        val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(builder, now)
        ContentUris.appendId(builder, end)

        val projection =
          arrayOf(
            CalendarContract.Instances.EVENT_ID,
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.ALL_DAY,
            CalendarContract.Instances.DISPLAY_COLOR,
          )
        val sortOrder = "${CalendarContract.Instances.BEGIN} ASC"
        val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault())
        val dayFmt = SimpleDateFormat("EEE", Locale.getDefault())
        val results = ArrayList<CalendarEventItem>(limit)

        context.contentResolver
          .query(builder.build(), projection, null, null, sortOrder)
          ?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.EVENT_ID)
            val titleIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.TITLE)
            val beginIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.BEGIN)
            val allDayIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.ALL_DAY)
            val colorIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.DISPLAY_COLOR)

            while (cursor.moveToNext() && results.size < limit) {
              val title = cursor.getString(titleIdx)?.trim().orEmpty()
              if (title.isEmpty()) continue
              val beginMs = cursor.getLong(beginIdx)
              val allDay = cursor.getInt(allDayIdx) == 1
              val timeLabel =
                if (allDay) "${dayFmt.format(Date(beginMs))} · All day"
                else "${dayFmt.format(Date(beginMs))} · ${timeFmt.format(Date(beginMs))}"
              results.add(
                CalendarEventItem(
                  id = cursor.getLong(idIdx),
                  title = title,
                  startTimeMs = beginMs,
                  timeLabel = timeLabel,
                  colorArgb = cursor.getInt(colorIdx),
                ),
              )
            }
          }
        results
      }.getOrDefault(emptyList())
    }

  @SuppressLint("MissingPermission")
  suspend fun loadPairedBluetoothAccessories(
    context: Context,
    limit: Int = 2,
  ): List<BluetoothAccessoryItem> =
    withContext(Dispatchers.IO) {
      if (!hasBluetoothPermission(context)) return@withContext emptyList()
      runCatching {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter: BluetoothAdapter = manager?.adapter ?: return@withContext emptyList()
        if (!adapter.isEnabled) return@withContext emptyList()
        val bonded = adapter.bondedDevices.orEmpty()
        bonded
          .map { device ->
            val battery = readBatteryLevel(device)
            val isConnected = readIsConnected(device)
            BluetoothAccessoryItem(
              address = device.address.orEmpty(),
              name = device.name?.trim().orEmpty().ifBlank { "Accessory" },
              batteryPercent = battery,
              isConnected = isConnected,
              isWatch = device.name?.contains("watch", ignoreCase = true) == true,
            )
          }
          .sortedWith(
            compareByDescending<BluetoothAccessoryItem> { it.isConnected }
              .thenByDescending { it.batteryPercent ?: -1 }
              .thenBy { it.name.lowercase() },
          )
          .take(limit)
      }.getOrDefault(emptyList())
    }

  private fun readBatteryLevel(device: BluetoothDevice): Int? =
    runCatching {
      val method = device.javaClass.getMethod("getBatteryLevel")
      val value = method.invoke(device) as? Int ?: return null
      value.takeIf { it in 0..100 }
    }.getOrNull()

  private fun readIsConnected(device: BluetoothDevice): Boolean =
    runCatching {
      val method = device.javaClass.getMethod("isConnected")
      method.invoke(device) as? Boolean ?: false
    }.getOrDefault(false)
}
