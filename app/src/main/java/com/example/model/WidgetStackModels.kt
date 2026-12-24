package com.example.model

import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap

/** Card types supported inside the customizable swipeable Today Widget Stack. */
enum class TodayStackCardKind(val key: String) {
  WEATHER("weather"),
  BATTERY("battery"),
  CALENDAR("calendar"),
  QUICK_NOTES("quick_notes");

  companion object {
    val DEFAULT_ORDER: List<TodayStackCardKind> = listOf(WEATHER, BATTERY, CALENDAR, QUICK_NOTES)

    fun fromKey(key: String?): TodayStackCardKind? =
      entries.firstOrNull { it.key == key }
  }
}

/** Persisted card entry inside the customizable Today Widget Stack. */
@Immutable
data class TodayStackEntry(
  val kind: TodayStackCardKind,
  val enabled: Boolean = true,
) {
  companion object {
    val DEFAULT_STACK: List<TodayStackEntry> =
      TodayStackCardKind.DEFAULT_ORDER.map { TodayStackEntry(kind = it, enabled = true) }
  }
}

/** Style option displayed inside the OriginOS-style horizontal carousel preview. */
@Immutable
data class BuiltInWidgetStyleSpec(
  val index: Int,
  val title: String,
  val sizeLabel: String,
  val subtitle: String,
)

/** Eight built-in Dark 3D Liquid Glass widget categories inside the OriginOS-style picker. */
enum class BuiltInWidgetCategory(
  val key: String,
  val title: String,
  val styles: List<BuiltInWidgetStyleSpec>,
) {
  CLOCK(
    key = "clock",
    title = "Clock",
    styles =
      listOf(
        BuiltInWidgetStyleSpec(0, "Digital Glass", "4×2", "Crisp tabular clock with date"),
        BuiltInWidgetStyleSpec(1, "Dual Minimal", "2×2", "Compact local & day readout"),
        BuiltInWidgetStyleSpec(2, "Analog Dial", "2×2", "Smoked glass dial with sweep hand"),
      ),
  ),
  WEATHER(
    key = "weather",
    title = "Weather",
    styles =
      listOf(
        BuiltInWidgetStyleSpec(0, "Live Forecast", "4×2", "Temperature, H/L & hourly strip"),
        BuiltInWidgetStyleSpec(1, "Compact Temp", "2×2", "City & live weather condition"),
        BuiltInWidgetStyleSpec(2, "Atmospheric Bar", "4×1", "Slim live conditions capsule"),
      ),
  ),
  BATTERY(
    key = "battery",
    title = "Battery",
    styles =
      listOf(
        BuiltInWidgetStyleSpec(0, "Multi-Device Rings", "4×2", "Phone charge ring & companion slots"),
        BuiltInWidgetStyleSpec(1, "Power Ring", "2×2", "Circular charge gauge & status"),
      ),
  ),
  CALENDAR(
    key = "calendar",
    title = "Calendar",
    styles =
      listOf(
        BuiltInWidgetStyleSpec(0, "Upcoming Schedule", "4×2", "Live date, week strip & events"),
        BuiltInWidgetStyleSpec(1, "Month Grid", "2×2", "Compact calendar with today pill"),
      ),
  ),
  NOTES(
    key = "notes",
    title = "Notes",
    styles =
      listOf(
        BuiltInWidgetStyleSpec(0, "Quick Notes", "4×2", "Synced glass scratchpad & quick actions"),
        BuiltInWidgetStyleSpec(1, "Pinned Checklist", "2×2", "Daily focus items at a glance"),
        BuiltInWidgetStyleSpec(2, "Compact Note", "2×2", "Slim auto-synced note & voice capture"),
      ),
  ),
  RECORDER(
    key = "recorder",
    title = "Recorder",
    styles =
      listOf(
        BuiltInWidgetStyleSpec(0, "Quick Record", "2×2", "One-tap shortcut to voice recorder"),
        BuiltInWidgetStyleSpec(1, "Voice Memo Bar", "4×1", "Slim waveform capture launcher"),
      ),
  ),
  MUSIC(
    key = "music",
    title = "Music Player",
    styles =
      listOf(
        BuiltInWidgetStyleSpec(0, "Media Hub", "4×2", "Play/pause control & Origin Island"),
        BuiltInWidgetStyleSpec(1, "Compact Player", "2×2", "Minimal frosted playback card"),
      ),
  ),
  ALBUMS(
    key = "albums",
    title = "Album Highlights",
    styles =
      listOf(
        BuiltInWidgetStyleSpec(0, "Memory Collage", "4×2", "Showcase up to 3 favorite photos"),
        BuiltInWidgetStyleSpec(1, "Photo Frame", "2×2", "Single frosted highlight frame"),
      ),
  );

  val count: Int get() = styles.size

  companion object {
    fun fromKey(key: String?): BuiltInWidgetCategory? =
      entries.firstOrNull { it.key == key }
  }
}

/** Page where a placed built-in or third-party widget is displayed. */
enum class WidgetPlacementTarget(val key: String) {
  TODAY("today"),
  HOME("home");

  companion object {
    fun fromKey(key: String?): WidgetPlacementTarget =
      entries.firstOrNull { it.key == key } ?: TODAY
  }
}

/** User-selectable height preset for resizing placed widgets. */
enum class WidgetSizePreset(val key: String, val label: String, val heightDp: Int) {
  COMPACT("compact", "S", 112),
  MEDIUM("medium", "M", 168),
  LARGE("large", "L", 236);

  companion object {
    fun fromKey(key: String?): WidgetSizePreset =
      entries.firstOrNull { it.key == key } ?: MEDIUM
  }
}

/** Notification badge presentation style on app icons. */
enum class NotificationBadgeStyle(val key: String) {
  COUNT("count"),
  DOT("dot"),
  OFF("off");

  companion object {
    fun fromKey(key: String?): NotificationBadgeStyle =
      entries.firstOrNull { it.key == key } ?: COUNT
  }
}

/** Accent color preset for notification dots and unread count badges. */
enum class NotificationBadgeColor(
  val key: String,
  val fillArgb: Long,
  val onFillArgb: Long,
) {
  CRIMSON("crimson", 0xFFFF453A, 0xFFFFFFFF),
  CYAN("cyan", 0xFF38BDF8, 0xFF04141F),
  VIOLET("violet", 0xFFA78BFA, 0xFFFFFFFF),
  AMBER("amber", 0xFFFBBF24, 0xFF1A1200),
  EMERALD("emerald", 0xFF34D399, 0xFF042016),
  MONO("mono", 0xFFF8FAFC, 0xFF0B1120);

  companion object {
    fun fromKey(key: String?): NotificationBadgeColor =
      entries.firstOrNull { it.key == key } ?: CRIMSON
  }
}

/** Size preset for notification dots and unread count badges. */
enum class NotificationBadgeSize(
  val key: String,
  val label: String,
  val dotDp: Float,
  val pillHeightDp: Float,
  val fontSp: Float,
) {
  SMALL("small", "S", 9f, 15f, 8.5f),
  MEDIUM("medium", "M", 12f, 19f, 10f),
  LARGE("large", "L", 15f, 22f, 11f);

  companion object {
    fun fromKey(key: String?): NotificationBadgeSize =
      entries.firstOrNull { it.key == key } ?: MEDIUM
  }
}

/** Corner anchor position for notification badges on icons and folders. */
enum class NotificationBadgePosition(val key: String) {
  TOP_END("top_end"),
  TOP_START("top_start"),
  BOTTOM_END("bottom_end");

  companion object {
    fun fromKey(key: String?): NotificationBadgePosition =
      entries.firstOrNull { it.key == key } ?: TOP_END
  }
}

/** Unified customization config for app icon & folder notification badges. */
@Immutable
data class NotificationBadgeConfig(
  val style: NotificationBadgeStyle = NotificationBadgeStyle.COUNT,
  val color: NotificationBadgeColor = NotificationBadgeColor.CRIMSON,
  val size: NotificationBadgeSize = NotificationBadgeSize.MEDIUM,
  val position: NotificationBadgePosition = NotificationBadgePosition.TOP_END,
)

/** Upcoming Calendar event read strictly when READ_CALENDAR is granted. */
@Immutable
data class CalendarEventItem(
  val id: Long,
  val title: String,
  val startTimeMs: Long,
  val timeLabel: String,
  val colorArgb: Int,
)

/** Paired Bluetooth accessory read strictly when BLUETOOTH_CONNECT is granted. */
@Immutable
data class BluetoothAccessoryItem(
  val address: String,
  val name: String,
  val batteryPercent: Int?,
  val isConnected: Boolean,
  val isWatch: Boolean,
)

/** Live active MediaSession snapshot read via opt-in NotificationListenerService. */
@Immutable
data class ActiveMediaState(
  val hasSession: Boolean = false,
  val title: String = "",
  val artist: String = "",
  val packageName: String = "",
  val isPlaying: Boolean = false,
  val albumArt: ImageBitmap? = null,
)

/** Persisted built-in Dark 3D Liquid Glass widget added from the Widget Picker. */
@Immutable
data class PlacedBuiltInWidget(
  val id: String,
  val category: BuiltInWidgetCategory,
  val styleIndex: Int,
  val styleTitle: String,
  val noteText: String = "",
  val placementTarget: WidgetPlacementTarget = WidgetPlacementTarget.TODAY,
  val sizePreset: WidgetSizePreset = WidgetSizePreset.MEDIUM,
)

/** Persisted metadata for a third-party Android AppWidget bound via AppWidgetHost. */
@Immutable
data class PlacedAppWidget(
  val appWidgetId: Int,
  val providerPackage: String,
  val providerClass: String,
  val label: String,
  val minHeightDp: Int,
  val placementTarget: WidgetPlacementTarget = WidgetPlacementTarget.TODAY,
  val sizePreset: WidgetSizePreset = WidgetSizePreset.MEDIUM,
)

/** Single third-party Android AppWidget provider discovered on the device. */
@Immutable
data class ExternalWidgetProvider(
  val component: ComponentName,
  val info: AppWidgetProviderInfo,
  val packageName: String,
  val appLabel: String,
  val widgetLabel: String,
  val appIcon: ImageBitmap?,
  val minWidthDp: Int,
  val minHeightDp: Int,
)

/** Third-party widgets grouped by owning application for the Widget Picker list. */
@Immutable
data class ExternalWidgetAppGroup(
  val packageName: String,
  val appLabel: String,
  val appIcon: ImageBitmap?,
  val providers: List<ExternalWidgetProvider>,
)
