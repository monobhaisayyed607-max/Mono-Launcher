package com.example.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap

/** Supported glass theme modes. */
enum class ThemeMode(val key: String) {
  LIGHT("light"),
  DARK("dark"),
  AUTO("auto");

  companion object {
    fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: DARK
  }
}

/** Optional backdrop rendering mode behind the liquid glass layers. */
enum class BackdropMode(val key: String) {
  SYSTEM_WALLPAPER("system"),
  AMBIENT_AURORA("ambient");

  companion object {
    fun fromKey(key: String?): BackdropMode =
      entries.firstOrNull { it.key == key } ?: AMBIENT_AURORA
  }
}

/** Grid layout preset for pinned home pages and the Smart App Drawer. */
enum class GridPreset(val key: String, val columns: Int, val rows: Int) {
  GRID_4X5("4x5", columns = 4, rows = 5),
  GRID_5X6("5x6", columns = 5, rows = 6);

  val pageCapacity: Int
    get() = columns * rows

  companion object {
    fun fromKey(key: String?): GridPreset = entries.firstOrNull { it.key == key } ?: GRID_4X5
  }
}

/** Active overlay destination inside the single-activity launcher. */
enum class ActiveOverlay {
  HOME,
  SEARCH_SPOTLIGHT,
  DRAWER,
  CONTROL_SHEET,
  WALLPAPERS_SHEET,
  SYSTEM_STYLE_SHEET,
  WIDGET_PICKER,
  SETTINGS,
}

/** Tab selection inside the Smart App Drawer overlay. */
enum class DrawerTab {
  APPS,
  WIDGETS,
}

/** Built-in 3D Glass & Adaptive Icon Engine modes applied to all apps. */
enum class IconStyleMode(val key: String) {
  LIQUID_GLASS_COLOR("glass_color"),
  FROSTED_DARK_MONO("frosted_dark_mono"),
  SYSTEM_ADAPTIVE("system_adaptive");

  companion object {
    fun fromKey(key: String?): IconStyleMode =
      entries.firstOrNull { it.key == key } ?: LIQUID_GLASS_COLOR
  }
}

/** Frosted Glass Live Weather Widget card size presets. */
enum class WeatherWidgetSize(val key: String) {
  COMPACT("compact"),
  WIDE("wide");

  companion object {
    fun fromKey(key: String?): WeatherWidgetSize =
      entries.firstOrNull { it.key == key } ?: WIDE
  }
}

/** Home page placement for the draggable/pinnable Weather Widget card. */
enum class WeatherPlacement(val key: String) {
  HERO("hero"),
  PINNED("pinned"),
  HIDDEN("hidden");

  companion object {
    fun fromKey(key: String?): WeatherPlacement =
      entries.firstOrNull { it.key == key } ?: HERO
  }
}

/** Broad meteorological category driving gentle animated weather icons. */
enum class WeatherConditionKind {
  CLEAR,
  PARTLY_CLOUDY,
  CLOUDY,
  RAIN,
  STORM,
  SNOW,
  FOG,
}

/** Sort order applied to the Smart App Drawer app grid. */
enum class DrawerSortMode(val key: String) {
  ALPHABETICAL("az"),
  MOST_USED("most_used");

  companion object {
    fun fromKey(key: String?): DrawerSortMode =
      entries.firstOrNull { it.key == key } ?: ALPHABETICAL
  }
}

/** Configurable actions triggered by Home screen double-tap or swipe-up gestures. */
enum class GestureAction(val key: String, val requiresSystemService: Boolean = false) {
  NONE("none"),
  OPEN_APP_DRAWER("open_drawer"),
  OPEN_SEARCH("open_search"),
  EXPAND_NOTIFICATIONS("expand_notifications", requiresSystemService = true),
  LOCK_SCREEN("lock_screen", requiresSystemService = true),
  OPEN_SETTINGS("open_settings"),
  OPEN_CONTROL_SHEET("open_controls"),
  OPEN_RECENTS("open_recents", requiresSystemService = true);

  companion object {
    val DEFAULT_DOUBLE_TAP = LOCK_SCREEN
    val DEFAULT_SWIPE_UP = OPEN_APP_DRAWER

    fun fromKey(key: String?, default: GestureAction): GestureAction =
      entries.firstOrNull { it.key == key } ?: default
  }
}

/** Well-known companion apps shown in Launcher Settings > About & More Apps. */
object MonoCompanionApps {
  const val MONO_AI_CHAT_PACKAGE = "com.monobhai.monoaichat"

  // Update this constant if Mono Mobile Repair uses a different Play Store package ID.
  const val MONO_MOBILE_REPAIR_PACKAGE = "com.monobhai.mobilerepair"
  const val MAX_DOCK_ITEMS = 5
  const val MAX_RECENT_ITEMS = 6
  const val MAX_EDITABLE_PAGES = 6
}

/** Reorderable Hero Home widget card identifiers. */
enum class HomeWidgetKind(val key: String) {
  CLOCK("clock"),
  WEATHER("weather"),
  HEALTH("health"),
  MUSIC("music"),
  QUICK_STATS("quick_stats");

  companion object {
    val DEFAULT_ORDER: List<HomeWidgetKind> = listOf(CLOCK, WEATHER, HEALTH, MUSIC, QUICK_STATS)

    fun fromKey(key: String?): HomeWidgetKind? = entries.firstOrNull { it.key == key }
  }
}

/** Single hourly weather forecast entry for the Today hourly weather widget. */
@Immutable
data class HourlyForecastPoint(
  val hourLabel: String,
  val tempC: Int,
  val weatherCode: Int,
  val isDay: Boolean,
  val conditionKind: WeatherConditionKind,
)

/** Auto-categorized group displayed as a 2x2 Liquid Glass card in App Library. */
@Immutable
data class AppLibraryCategory(
  val name: String,
  val apps: List<AppEntry>,
)

/** Liquid Glass App Folder persisted on editable Home Screen pages. */
@Immutable
data class HomeFolder(
  val id: String,
  val title: String,
  val packages: List<String> = emptyList(),
)

/** Explicit editable Home Screen page holding pinned app & folder tokens (Hero Home sits after Today page). */
@Immutable
data class EditableHomePage(
  val id: String,
  val packages: List<String> = emptyList(),
  val items: List<String> = emptyList(),
) {
  /** Resolved slot tokens ("app:<pkg>" or "folder:<id>") preserving legacy package-only lists. */
  val resolvedItems: List<String>
    get() = if (items.isNotEmpty() || packages.isEmpty()) items else packages.map { appToken(it) }

  companion object {
    const val APP_PREFIX = "app:"
    const val FOLDER_PREFIX = "folder:"

    fun appToken(packageName: String): String = "$APP_PREFIX$packageName"
    fun folderToken(folderId: String): String = "$FOLDER_PREFIX$folderId"
    fun isFolderToken(token: String): Boolean = token.startsWith(FOLDER_PREFIX)
    fun unwrapApp(token: String): String? =
      if (token.startsWith(APP_PREFIX)) token.removePrefix(APP_PREFIX) else if (!isFolderToken(token)) token else null
    fun unwrapFolder(token: String): String? =
      if (token.startsWith(FOLDER_PREFIX)) token.removePrefix(FOLDER_PREFIX) else null
  }
}

/** Single launchable application entry indexed from Android PackageManager. */
@Immutable
data class AppEntry(
  val packageName: String,
  val activityName: String,
  val label: String,
  val searchKey: String,
  val icon: ImageBitmap,
  val isSystemApp: Boolean,
  val canUninstall: Boolean,
  val appCategory: Int = -1,
)

/** Persisted user customization preferences stored in DataStore. */
@Immutable
data class LauncherSettings(
  val themeMode: ThemeMode = ThemeMode.DARK,
  val backdropMode: BackdropMode = BackdropMode.AMBIENT_AURORA,
  val auroraPreset: AuroraPreset = AuroraPreset.MIDNIGHT_AURORA,
  val auroraSpeed: Float = AuroraPreset.DEFAULT_SPEED,
  val auroraGlowIntensity: Float = AuroraPreset.DEFAULT_GLOW_INTENSITY,
  val gridPreset: GridPreset = GridPreset.GRID_4X5,
  val iconSizeDp: Float = 54f,
  val iconStyleMode: IconStyleMode = IconStyleMode.LIQUID_GLASS_COLOR,
  val iconStyleLock: Boolean = true,
  val glassOpacity: Float = 0.24f,
  val blurIntensity: Float = 0.75f,
  val backdropOpacity: Float = 0.80f,
  val specularHighlightOpacity: Float = 0.75f,
  val dockPackages: List<String> = emptyList(),
  val dockInitialized: Boolean = false,
  val homePagesInitialized: Boolean = false,
  val pinnedPackages: List<String> = emptyList(),
  val editablePages: List<EditableHomePage> = emptyList(),
  val recentPackages: List<String> = emptyList(),
  val showClockWidget: Boolean = true,
  val showBatteryWidget: Boolean = true,
  val showQuickStatsWidget: Boolean = false,
  val showHealthWidget: Boolean = false,
  val showMusicWidget: Boolean = false,
  val weatherPlacement: WeatherPlacement = WeatherPlacement.HERO,
  val weatherWidgetSize: WeatherWidgetSize = WeatherWidgetSize.WIDE,
  val weatherCityName: String = "New Delhi",
  val weatherLatitude: Double = 28.6139,
  val weatherLongitude: Double = 77.2090,
  val heroWidgetOrder: List<HomeWidgetKind> = HomeWidgetKind.DEFAULT_ORDER,
  val folders: List<HomeFolder> = emptyList(),
  val collagePhotoFiles: List<String> = emptyList(),
  val doubleTapAction: GestureAction = GestureAction.DEFAULT_DOUBLE_TAP,
  val swipeUpAction: GestureAction = GestureAction.DEFAULT_SWIPE_UP,
  val drawerSortMode: DrawerSortMode = DrawerSortMode.ALPHABETICAL,
  val appLaunchCounts: Map<String, Int> = emptyMap(),
  val todayStack: List<TodayStackEntry> = TodayStackEntry.DEFAULT_STACK,
  val placedBuiltInWidgets: List<PlacedBuiltInWidget> = emptyList(),
  val placedAppWidgets: List<PlacedAppWidget> = emptyList(),
  val notificationBadgeStyle: NotificationBadgeStyle = NotificationBadgeStyle.COUNT,
  val notificationBadgeColor: NotificationBadgeColor = NotificationBadgeColor.CRIMSON,
  val notificationBadgeSize: NotificationBadgeSize = NotificationBadgeSize.MEDIUM,
  val notificationBadgePosition: NotificationBadgePosition = NotificationBadgePosition.TOP_END,
  val originQuickActions: List<OriginQuickActionEntry> = OriginQuickActionEntry.DEFAULT_LIST,
  val quickNotes: List<QuickNoteItem> = listOf(QuickNoteItem.createDefault()),
  val activeQuickNoteId: String = "",
  val hasCompletedMonoOs7Setup: Boolean = false,
  val monoOs7Language: String = "English",
  val monoOs7Region: String = "India",
) {
  val notificationBadgeConfig: NotificationBadgeConfig
    get() =
      NotificationBadgeConfig(
        style = notificationBadgeStyle,
        color = notificationBadgeColor,
        size = notificationBadgeSize,
        position = notificationBadgePosition,
      )
}

/** Live weather snapshot loaded from Open-Meteo (cached locally for instant offline display). */
@Immutable
data class WeatherState(
  val cityName: String = "New Delhi",
  val temperatureC: Int? = null,
  val lowTempC: Int? = null,
  val highTempC: Int? = null,
  val conditionLabel: String = "",
  val conditionKind: WeatherConditionKind = WeatherConditionKind.CLEAR,
  val isDay: Boolean = true,
  val precipitationPercent: Int = 0,
  val humidityPercent: Int = 0,
  val windSpeedKmh: Int = 0,
  val sunriseText: String = "",
  val sunsetText: String = "",
  val updatedTimeText: String = "",
  val hourlyItems: List<HourlyForecastPoint> = emptyList(),
  val isLoading: Boolean = false,
  val errorMessage: String? = null,
  val showCityPicker: Boolean = false,
  val cityQuery: String = "",
  val cityResults: List<CityResult> = emptyList(),
  val isSearchingCities: Boolean = false,
)

/** Geocoded city search option from Open-Meteo Geocoding API. */
@Immutable
data class CityResult(
  val name: String,
  val region: String,
  val country: String,
  val latitude: Double,
  val longitude: Double,
) {
  val subtitle: String
    get() = listOf(region, country).filter { it.isNotBlank() }.joinToString(", ")
}

/** Live device step counter snapshot for the Health Glass Widget. */
@Immutable
data class HealthState(
  val stepsToday: Int = 0,
  val hasSensor: Boolean = true,
  val permissionGranted: Boolean = false,
)

/** Live clock, date, battery, and default-home role status. */
@Immutable
data class SystemStatus(
  val timeText: String = "12:00",
  val periodText: String = "",
  val dateText: String = "",
  val batteryPercent: Int = 100,
  val isCharging: Boolean = false,
  val isDefaultLauncher: Boolean = false,
  val isGestureServiceEnabled: Boolean = false,
)

/** Live state powering the floating Origin Island top-center capsule hub. */
@Immutable
data class OriginIslandState(
  val isExpanded: Boolean = false,
  val isMusicActive: Boolean = false,
  val timerTotalSeconds: Int = 300,
  val timerRemainingSeconds: Int = 0,
  val isTimerRunning: Boolean = false,
  val timerCompletedBadge: Boolean = false,
) {
  val hasActiveTimer: Boolean
    get() = isTimerRunning || timerRemainingSeconds > 0 || timerCompletedBadge

  val formattedTimer: String
    get() {
      val mins = timerRemainingSeconds / 60
      val secs = timerRemainingSeconds % 60
      return "%d:%02d".format(mins, secs)
    }
}

/** One-shot user feedback message rendered as a frosted toast pill. */
@Immutable
data class LauncherToast(
  val id: Long,
  val message: String,
)

/** Target metadata for the floating long-press Liquid Glass app menu. */
@Immutable
data class ContextMenuRequest(
  val app: AppEntry,
  val anchorSource: String,
)

/** Origin category for the compact floating Quick Action Pill on Home / Dock. */
enum class QuickActionSource {
  HOME_GRID,
  DOCK,
  WIDGET,
}

/** Floating frosted-glass quick action pill request anchored beside an app icon or widget. */
@Immutable
data class HomeQuickActionRequest(
  val source: QuickActionSource,
  val anchorRect: androidx.compose.ui.geometry.Rect,
  val app: AppEntry? = null,
  val widgetKind: HomeWidgetKind? = null,
)

/** Unified reactive UI state for Mono Launcher. */
@Immutable
data class LauncherUiState(
  val isLoadingApps: Boolean = true,
  val allApps: List<AppEntry> = emptyList(),
  val searchQuery: String = "",
  val activeOverlay: ActiveOverlay = ActiveOverlay.HOME,
  val isEditMode: Boolean = false,
  val drawerTab: DrawerTab = DrawerTab.APPS,
  val focusSearchOnDrawerOpen: Boolean = false,
  val settings: LauncherSettings = LauncherSettings(),
  val systemStatus: SystemStatus = SystemStatus(),
  val weather: WeatherState = WeatherState(),
  val health: HealthState = HealthState(),
  val originIsland: OriginIslandState = OriginIslandState(),
  val contextMenu: ContextMenuRequest? = null,
  val homeQuickAction: HomeQuickActionRequest? = null,
  val expandedFolderId: String? = null,
  val expandedLibraryCategoryName: String? = null,
  val folderPickerApp: AppEntry? = null,
  val collageBitmaps: Map<String, ImageBitmap> = emptyMap(),
  val appLibraryCategories: List<AppLibraryCategory> = emptyList(),
  val toast: LauncherToast? = null,
  val requestedHomePage: Int? = null,
  val appVersionName: String = "1.0",
  val externalWidgetGroups: List<ExternalWidgetAppGroup> = emptyList(),
  val isLoadingExternalWidgets: Boolean = false,
  val notificationCounts: Map<String, Int> = emptyMap(),
  val activeMedia: ActiveMediaState = ActiveMediaState(),
  val upcomingEvents: List<CalendarEventItem> = emptyList(),
  val bluetoothAccessories: List<BluetoothAccessoryItem> = emptyList(),
  val hasCalendarPermission: Boolean = false,
  val hasBluetoothPermission: Boolean = false,
  val isNotificationAccessEnabled: Boolean = false,
  val quickActionState: QuickActionSystemState = QuickActionSystemState(),
  val quickNotesSyncState: QuickNoteSyncState = QuickNoteSyncState.IDLE,
  val clearedQuickNoteBackup: ClearedQuickNoteBackup? = null,
  val isQuickNotesEditorOpen: Boolean = false,
  val pendingMonoAiFallbackQuery: String? = null,
  val hasLoadedSettings: Boolean = false,
  val isMonoOs7SetupVisible: Boolean = false,
  val isMonoOs7SetupReplay: Boolean = false,
) {
  val quickNotesState: QuickNotesUiState
    get() =
      QuickNotesUiState(
        notes = settings.quickNotes,
        activeNoteId = settings.activeQuickNoteId,
        syncState = quickNotesSyncState,
        clearedBackup = clearedQuickNoteBackup,
      )
  val appsByPackage: Map<String, AppEntry>
    get() = allApps.associateBy { it.packageName }

  val foldersById: Map<String, HomeFolder>
    get() = settings.folders.associateBy { it.id }

  val dockApps: List<AppEntry>
    get() {
      val map = appsByPackage
      val resolved = settings.dockPackages.mapNotNull { map[it] }.distinctBy { it.packageName }
      if (resolved.isNotEmpty()) return resolved.take(MonoCompanionApps.MAX_DOCK_ITEMS)
      if (allApps.isEmpty()) return emptyList()
      val preferredKeywords = listOf("phone", "dialer", "messages", "camera", "whatsapp", "chrome", "browser", "settings")
      val picked = LinkedHashMap<String, AppEntry>()
      for (kw in preferredKeywords) {
        if (picked.size >= MonoCompanionApps.MAX_DOCK_ITEMS) break
        allApps.firstOrNull { it.searchKey == kw || it.searchKey.startsWith(kw) }
          ?.let { picked.putIfAbsent(it.packageName, it) }
      }
      for (app in allApps) {
        if (picked.size >= MonoCompanionApps.MAX_DOCK_ITEMS) break
        picked.putIfAbsent(app.packageName, app)
      }
      return picked.values.take(MonoCompanionApps.MAX_DOCK_ITEMS)
    }

  val recentApps: List<AppEntry>
    get() {
      val map = appsByPackage
      val recent = settings.recentPackages.mapNotNull { map[it] }
      if (recent.size >= 4) return recent.take(MonoCompanionApps.MAX_RECENT_ITEMS)
      val merged = LinkedHashMap<String, AppEntry>()
      recent.forEach { merged[it.packageName] = it }
      dockApps.forEach { merged.putIfAbsent(it.packageName, it) }
      allApps.forEach {
        if (merged.size >= MonoCompanionApps.MAX_RECENT_ITEMS) return@forEach
        merged.putIfAbsent(it.packageName, it)
      }
      return merged.values.take(MonoCompanionApps.MAX_RECENT_ITEMS)
    }

  val suggestedApps8: List<AppEntry>
    get() {
      val merged = LinkedHashMap<String, AppEntry>()
      val map = appsByPackage
      settings.recentPackages.mapNotNull { map[it] }.forEach { merged[it.packageName] = it }
      dockApps.forEach { merged.putIfAbsent(it.packageName, it) }
      allApps.forEach {
        if (merged.size >= 8) return@forEach
        merged.putIfAbsent(it.packageName, it)
      }
      return merged.values.take(8)
    }

  val pinnedApps: List<AppEntry>
    get() {
      val map = appsByPackage
      val fMap = foldersById
      if (settings.editablePages.isNotEmpty()) {
        return settings.editablePages.flatMap { page ->
          page.resolvedItems.flatMap { token ->
            val folderId = EditableHomePage.unwrapFolder(token)
            if (folderId != null) {
              fMap[folderId]?.packages?.mapNotNull { map[it] }.orEmpty()
            } else {
              EditableHomePage.unwrapApp(token)?.let { map[it] }?.let { listOf(it) }.orEmpty()
            }
          }
        }.distinctBy { it.packageName }
      }
      return settings.pinnedPackages.mapNotNull { map[it] }
    }

  val resolvedEditablePages: List<EditableHomePage>
    get() =
      if (settings.editablePages.isNotEmpty()) {
        settings.editablePages.take(MonoCompanionApps.MAX_EDITABLE_PAGES)
      } else {
        listOf(
          EditableHomePage(
            id = "page_1",
            packages = settings.pinnedPackages,
            items = settings.pinnedPackages.map { EditableHomePage.appToken(it) },
          ),
        )
      }

  val pinnedPages: List<List<AppEntry>>
    get() {
      val map = appsByPackage
      return resolvedEditablePages.map { page -> page.packages.mapNotNull { map[it] } }
    }

  /** Pager index mapping: 0 = Today, 1 = Hero Home, 2..(1+editable.size) = Pinned, last = App Library. */
  val heroHomePagerIndex: Int
    get() = 1

  val appLibraryPagerIndex: Int
    get() = 2 + resolvedEditablePages.size

  val totalHomePagerPages: Int
    get() = 3 + resolvedEditablePages.size

  val filteredDrawerApps: List<AppEntry>
    get() {
      val trimmed = searchQuery.trim().lowercase()
      val base =
        if (trimmed.isEmpty()) allApps
        else allApps.filter { it.searchKey.contains(trimmed) || it.packageName.contains(trimmed) }
      val seenPackages = HashSet<String>()
      val seenLabels = HashSet<String>()
      val deduped =
        base.filter { app ->
          val normLabel = app.label.replace(Regex("\\s+"), " ").trim().lowercase()
          seenPackages.add(app.packageName) && (normLabel.isEmpty() || seenLabels.add(normLabel))
        }
      return when (settings.drawerSortMode) {
        DrawerSortMode.ALPHABETICAL -> deduped.sortedBy { it.searchKey }
        DrawerSortMode.MOST_USED -> {
          val counts = settings.appLaunchCounts
          val recentRank = settings.recentPackages.withIndex().associate { it.value to it.index }
          deduped.sortedWith(
            compareByDescending<AppEntry> { counts[it.packageName] ?: 0 }
              .thenBy { recentRank[it.packageName] ?: Int.MAX_VALUE }
              .thenBy { it.searchKey },
          )
        }
      }
    }
}
