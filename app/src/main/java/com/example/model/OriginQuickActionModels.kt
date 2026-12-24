package com.example.model

import androidx.compose.runtime.Immutable

/** Supported quick actions inside the expanded Origin Island toggle bar. */
enum class OriginQuickActionKind(
  val key: String,
  val defaultEnabled: Boolean,
) {
  FLASHLIGHT("flashlight", defaultEnabled = true),
  DND("dnd", defaultEnabled = true),
  WIFI("wifi", defaultEnabled = true),
  BLUETOOTH("bluetooth", defaultEnabled = false),
  RINGER("ringer", defaultEnabled = false),
  AUTO_ROTATE("auto_rotate", defaultEnabled = false),
  MOBILE_DATA("mobile_data", defaultEnabled = false);

  companion object {
    fun fromKey(key: String?): OriginQuickActionKind? =
      entries.firstOrNull { it.key == key }
  }
}

/** Persisted ordering and visibility configuration for a single Origin Island quick action. */
@Immutable
data class OriginQuickActionEntry(
  val kind: OriginQuickActionKind,
  val enabled: Boolean,
) {
  companion object {
    val DEFAULT_LIST: List<OriginQuickActionEntry> =
      OriginQuickActionKind.entries.map { kind ->
        OriginQuickActionEntry(kind = kind, enabled = kind.defaultEnabled)
      }

    /** Ensure newly introduced quick action kinds are always present without losing saved order. */
    fun normalized(entries: List<OriginQuickActionEntry>): List<OriginQuickActionEntry> {
      if (entries.isEmpty()) return DEFAULT_LIST
      val seen = HashSet<OriginQuickActionKind>()
      val merged = mutableListOf<OriginQuickActionEntry>()
      for (entry in entries) {
        if (seen.add(entry.kind)) {
          merged.add(entry)
        }
      }
      for (kind in OriginQuickActionKind.entries) {
        if (seen.add(kind)) {
          merged.add(OriginQuickActionEntry(kind = kind, enabled = kind.defaultEnabled))
        }
      }
      return merged
    }
  }
}

/** Normalized device ringer mode surfaced in Origin Island quick actions. */
enum class QuickRingerMode {
  NORMAL,
  VIBRATE,
  SILENT,
}

/** Real-time hardware and system status powering the Origin Island quick action toggle tiles. */
@Immutable
data class QuickActionSystemState(
  val hasFlashUnit: Boolean = false,
  val isTorchOn: Boolean = false,
  val isDndActive: Boolean = false,
  val hasDndAccess: Boolean = false,
  val isWifiEnabled: Boolean = false,
  val isWifiConnected: Boolean = false,
  val isBluetoothEnabled: Boolean = false,
  val ringerMode: QuickRingerMode = QuickRingerMode.NORMAL,
  val isAutoRotateOn: Boolean = false,
  val canWriteSystemSettings: Boolean = false,
  val isMobileDataConnected: Boolean = false,
)
