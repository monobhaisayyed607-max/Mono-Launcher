package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AuroraPreset
import com.example.model.BackdropMode
import com.example.model.BuiltInWidgetCategory
import com.example.model.DrawerSortMode
import com.example.model.EditableHomePage
import com.example.model.GestureAction
import com.example.model.GridPreset
import com.example.model.HomeFolder
import com.example.model.HomeWidgetKind
import com.example.model.IconStyleMode
import com.example.model.LauncherSettings
import com.example.model.MonoCompanionApps
import com.example.model.NotificationBadgeColor
import com.example.model.NotificationBadgePosition
import com.example.model.NotificationBadgeSize
import com.example.model.NotificationBadgeStyle
import com.example.model.OriginQuickActionEntry
import com.example.model.OriginQuickActionKind
import com.example.model.PlacedAppWidget
import com.example.model.PlacedBuiltInWidget
import com.example.model.QuickNoteItem
import com.example.model.ThemeMode
import com.example.model.TodayStackCardKind
import com.example.model.TodayStackEntry
import com.example.model.WeatherPlacement
import com.example.model.WeatherWidgetSize
import com.example.model.WidgetPlacementTarget
import com.example.model.WidgetSizePreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.launcherDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "mono_launcher_preferences")

/** Result returned when deleting an editable Home Screen page. */
enum class PageRemovalOutcome {
  MERGED,
  UNPINNED_LAST,
  REMOVED_EMPTY,
}

/**
 * Lightweight DataStore-backed persistence for Mono Launcher preferences, customizable
 * dock slots, explicit editable Home pages (apps & Liquid Glass folders), photo collage thumbnails,
 * widget ordering, and live weather city coordinates.
 */
class PreferencesRepository(private val context: Context) {

  val settingsFlow: Flow<LauncherSettings> =
    context.launcherDataStore.data.map { prefs ->
      val pinned = decodePackageList(prefs[KEY_PINNED_PACKAGES])
      val folders = decodeFolders(prefs[KEY_FOLDERS])
      val editablePages = readEditablePages(prefs, fallbackPinned = pinned, folders = folders)
      val flattenedPinned =
        (editablePages.flatMap { it.packages } + folders.flatMap { it.packages }).distinct()

      val darkDefaultApplied = prefs[KEY_DARK_THEME_DEFAULT_APPLIED] ?: false
      val resolvedThemeMode =
        if (!darkDefaultApplied) ThemeMode.DARK
        else ThemeMode.fromKey(prefs[KEY_THEME_MODE])

      val iconPackV1Applied = prefs[KEY_LIQUID_GLASS_ICON_PACK_V1] ?: false
      val resolvedIconStyleMode =
        if (!iconPackV1Applied) IconStyleMode.LIQUID_GLASS_COLOR
        else IconStyleMode.fromKey(prefs[KEY_ICON_STYLE_MODE])
      val resolvedIconStyleLock =
        if (!iconPackV1Applied) true
        else (prefs[KEY_ICON_STYLE_LOCK] ?: true)

      val auroraDefaultApplied = prefs[KEY_AURORA_BACKDROP_DEFAULT_V1] ?: false
      val resolvedBackdropMode =
        if (!auroraDefaultApplied) BackdropMode.AMBIENT_AURORA
        else BackdropMode.fromKey(prefs[KEY_BACKDROP_MODE])

      LauncherSettings(
        themeMode = resolvedThemeMode,
        backdropMode = resolvedBackdropMode,
        auroraPreset = AuroraPreset.fromKey(prefs[KEY_AURORA_PRESET]),
        auroraSpeed =
          (prefs[KEY_AURORA_SPEED] ?: AuroraPreset.DEFAULT_SPEED)
            .coerceIn(AuroraPreset.MIN_SPEED, AuroraPreset.MAX_SPEED),
        auroraGlowIntensity =
          (prefs[KEY_AURORA_GLOW_INTENSITY] ?: AuroraPreset.DEFAULT_GLOW_INTENSITY)
            .coerceIn(AuroraPreset.MIN_GLOW_INTENSITY, AuroraPreset.MAX_GLOW_INTENSITY),
        gridPreset = GridPreset.fromKey(prefs[KEY_GRID_PRESET]),
        iconSizeDp = (prefs[KEY_ICON_SIZE_DP] ?: DEFAULT_ICON_SIZE_DP).coerceIn(44f, 64f),
        iconStyleMode = resolvedIconStyleMode,
        iconStyleLock = resolvedIconStyleLock,
        glassOpacity = (prefs[KEY_GLASS_OPACITY] ?: DEFAULT_GLASS_OPACITY).coerceIn(0.10f, 0.58f),
        blurIntensity = (prefs[KEY_BLUR_INTENSITY] ?: DEFAULT_BLUR_INTENSITY).coerceIn(0.0f, 1.0f),
        backdropOpacity = (prefs[KEY_BACKDROP_OPACITY] ?: DEFAULT_BACKDROP_OPACITY).coerceIn(0.40f, 0.95f),
        specularHighlightOpacity =
          (prefs[KEY_SPECULAR_HIGHLIGHT_OPACITY] ?: DEFAULT_SPECULAR_HIGHLIGHT_OPACITY).coerceIn(0.0f, 1.0f),
        dockPackages = decodePackageList(prefs[KEY_DOCK_PACKAGES]),
        dockInitialized = prefs[KEY_DOCK_INITIALIZED] ?: false,
        homePagesInitialized = prefs[KEY_HOME_PAGES_INITIALIZED] ?: false,
        pinnedPackages = flattenedPinned.ifEmpty { pinned },
        editablePages = editablePages,
        recentPackages = decodePackageList(prefs[KEY_RECENT_PACKAGES]),
        showClockWidget = prefs[KEY_SHOW_CLOCK_WIDGET] ?: true,
        showBatteryWidget = prefs[KEY_SHOW_BATTERY_WIDGET] ?: true,
        showQuickStatsWidget = prefs[KEY_SHOW_QUICK_STATS_WIDGET] ?: false,
        showHealthWidget = prefs[KEY_SHOW_HEALTH_WIDGET] ?: false,
        showMusicWidget = prefs[KEY_SHOW_MUSIC_WIDGET] ?: false,
        weatherPlacement = WeatherPlacement.fromKey(prefs[KEY_WEATHER_PLACEMENT]),
        weatherWidgetSize = WeatherWidgetSize.fromKey(prefs[KEY_WEATHER_WIDGET_SIZE]),
        weatherCityName = prefs[KEY_WEATHER_CITY_NAME] ?: DEFAULT_CITY_NAME,
        weatherLatitude = prefs[KEY_WEATHER_LATITUDE] ?: DEFAULT_CITY_LAT,
        weatherLongitude = prefs[KEY_WEATHER_LONGITUDE] ?: DEFAULT_CITY_LON,
        heroWidgetOrder = decodeWidgetOrder(prefs[KEY_HERO_WIDGET_ORDER]),
        folders = folders,
        collagePhotoFiles = decodePackageList(prefs[KEY_COLLAGE_PHOTOS]),
        doubleTapAction = GestureAction.fromKey(prefs[KEY_DOUBLE_TAP_ACTION], GestureAction.DEFAULT_DOUBLE_TAP),
        swipeUpAction = GestureAction.fromKey(prefs[KEY_SWIPE_UP_ACTION], GestureAction.DEFAULT_SWIPE_UP),
        drawerSortMode = DrawerSortMode.fromKey(prefs[KEY_DRAWER_SORT_MODE]),
        appLaunchCounts = decodeLaunchCounts(prefs[KEY_APP_LAUNCH_COUNTS]),
        todayStack = decodeTodayStack(prefs[KEY_TODAY_STACK_JSON]),
        placedBuiltInWidgets = decodePlacedBuiltInWidgets(prefs[KEY_PLACED_BUILTIN_WIDGETS_JSON]),
        placedAppWidgets = decodePlacedAppWidgets(prefs[KEY_PLACED_APP_WIDGETS_JSON]),
        notificationBadgeStyle = NotificationBadgeStyle.fromKey(prefs[KEY_NOTIFICATION_BADGE_STYLE]),
        notificationBadgeColor = NotificationBadgeColor.fromKey(prefs[KEY_NOTIFICATION_BADGE_COLOR]),
        notificationBadgeSize = NotificationBadgeSize.fromKey(prefs[KEY_NOTIFICATION_BADGE_SIZE]),
        notificationBadgePosition = NotificationBadgePosition.fromKey(prefs[KEY_NOTIFICATION_BADGE_POSITION]),
        originQuickActions = decodeOriginQuickActions(prefs[KEY_ORIGIN_QUICK_ACTIONS_JSON]),
        quickNotes = decodeQuickNotes(prefs[KEY_QUICK_NOTES_JSON]),
        activeQuickNoteId = prefs[KEY_ACTIVE_QUICK_NOTE_ID].orEmpty(),
        hasCompletedMonoOs7Setup = prefs[KEY_MONO_OS7_SETUP_DONE] ?: false,
        monoOs7Language = prefs[KEY_MONO_OS7_LANGUAGE] ?: "English",
        monoOs7Region = prefs[KEY_MONO_OS7_REGION] ?: "India",
      )
    }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.launcherDataStore.edit {
      it[KEY_THEME_MODE] = mode.key
      it[KEY_DARK_THEME_DEFAULT_APPLIED] = true
    }
  }

  suspend fun setBackdropMode(mode: BackdropMode) {
    context.launcherDataStore.edit {
      it[KEY_BACKDROP_MODE] = mode.key
      it[KEY_AURORA_BACKDROP_DEFAULT_V1] = true
    }
  }

  suspend fun setAuroraPreset(preset: AuroraPreset) {
    context.launcherDataStore.edit {
      it[KEY_AURORA_PRESET] = preset.key
      it[KEY_BACKDROP_MODE] = BackdropMode.AMBIENT_AURORA.key
      it[KEY_AURORA_BACKDROP_DEFAULT_V1] = true
    }
  }

  suspend fun setAuroraSpeed(speed: Float) {
    val safe = speed.coerceIn(AuroraPreset.MIN_SPEED, AuroraPreset.MAX_SPEED)
    context.launcherDataStore.edit { it[KEY_AURORA_SPEED] = safe }
  }

  suspend fun setAuroraGlowIntensity(intensity: Float) {
    val safe = intensity.coerceIn(AuroraPreset.MIN_GLOW_INTENSITY, AuroraPreset.MAX_GLOW_INTENSITY)
    context.launcherDataStore.edit { it[KEY_AURORA_GLOW_INTENSITY] = safe }
  }

  suspend fun resetAuroraSettings() {
    context.launcherDataStore.edit {
      it[KEY_BACKDROP_MODE] = BackdropMode.AMBIENT_AURORA.key
      it[KEY_AURORA_BACKDROP_DEFAULT_V1] = true
      it[KEY_AURORA_PRESET] = AuroraPreset.MIDNIGHT_AURORA.key
      it[KEY_AURORA_SPEED] = AuroraPreset.DEFAULT_SPEED
      it[KEY_AURORA_GLOW_INTENSITY] = AuroraPreset.DEFAULT_GLOW_INTENSITY
      it[KEY_BLUR_INTENSITY] = DEFAULT_BLUR_INTENSITY
    }
  }

  suspend fun setGridPreset(preset: GridPreset) {
    context.launcherDataStore.edit { it[KEY_GRID_PRESET] = preset.key }
  }

  suspend fun setDrawerSortMode(mode: DrawerSortMode) {
    context.launcherDataStore.edit { it[KEY_DRAWER_SORT_MODE] = mode.key }
  }

  suspend fun setIconSizeDp(sizeDp: Float) {
    context.launcherDataStore.edit { it[KEY_ICON_SIZE_DP] = sizeDp.coerceIn(44f, 64f) }
  }

  suspend fun setIconStyleMode(mode: IconStyleMode) {
    context.launcherDataStore.edit {
      it[KEY_ICON_STYLE_MODE] = mode.key
      it[KEY_LIQUID_GLASS_ICON_PACK_V1] = true
    }
  }

  suspend fun setIconStyleLock(locked: Boolean) {
    context.launcherDataStore.edit {
      it[KEY_ICON_STYLE_LOCK] = locked
      it[KEY_LIQUID_GLASS_ICON_PACK_V1] = true
    }
  }

  suspend fun setGlassOpacity(opacity: Float) {
    context.launcherDataStore.edit { it[KEY_GLASS_OPACITY] = opacity.coerceIn(0.10f, 0.58f) }
  }

  suspend fun setBlurIntensity(intensity: Float) {
    context.launcherDataStore.edit { it[KEY_BLUR_INTENSITY] = intensity.coerceIn(0.0f, 1.0f) }
  }

  suspend fun setBackdropOpacity(opacity: Float) {
    context.launcherDataStore.edit { it[KEY_BACKDROP_OPACITY] = opacity.coerceIn(0.40f, 0.95f) }
  }

  suspend fun setSpecularHighlightOpacity(opacity: Float) {
    context.launcherDataStore.edit { it[KEY_SPECULAR_HIGHLIGHT_OPACITY] = opacity.coerceIn(0.0f, 1.0f) }
  }

  suspend fun setDoubleTapAction(action: GestureAction) {
    context.launcherDataStore.edit { it[KEY_DOUBLE_TAP_ACTION] = action.key }
  }

  suspend fun setSwipeUpAction(action: GestureAction) {
    context.launcherDataStore.edit { it[KEY_SWIPE_UP_ACTION] = action.key }
  }

  suspend fun setTodayStackEntries(entries: List<TodayStackEntry>) {
    context.launcherDataStore.edit {
      it[KEY_TODAY_STACK_JSON] = encodeTodayStack(entries)
    }
  }

  suspend fun saveQuickNotes(notes: List<QuickNoteItem>, activeNoteId: String) {
    val safeNotes = notes.ifEmpty { listOf(QuickNoteItem.createDefault()) }.take(QuickNoteItem.MAX_NOTES)
    context.launcherDataStore.edit { prefs ->
      prefs[KEY_QUICK_NOTES_JSON] = encodeQuickNotes(safeNotes)
      prefs[KEY_ACTIVE_QUICK_NOTE_ID] = activeNoteId
    }
  }

  suspend fun setMonoOs7SetupCompleted(completed: Boolean) {
    context.launcherDataStore.edit { it[KEY_MONO_OS7_SETUP_DONE] = completed }
  }

  suspend fun setMonoOs7Language(language: String) {
    context.launcherDataStore.edit { it[KEY_MONO_OS7_LANGUAGE] = language }
  }

  suspend fun setMonoOs7Region(region: String) {
    context.launcherDataStore.edit { it[KEY_MONO_OS7_REGION] = region }
  }

  suspend fun addPlacedBuiltInWidget(widget: PlacedBuiltInWidget) {
    context.launcherDataStore.edit { prefs ->
      val current = decodePlacedBuiltInWidgets(prefs[KEY_PLACED_BUILTIN_WIDGETS_JSON])
      prefs[KEY_PLACED_BUILTIN_WIDGETS_JSON] = encodePlacedBuiltInWidgets(current + widget)
    }
  }

  suspend fun removePlacedBuiltInWidget(widgetId: String) {
    context.launcherDataStore.edit { prefs ->
      val updated =
        decodePlacedBuiltInWidgets(prefs[KEY_PLACED_BUILTIN_WIDGETS_JSON])
          .filterNot { it.id == widgetId }
      prefs[KEY_PLACED_BUILTIN_WIDGETS_JSON] = encodePlacedBuiltInWidgets(updated)
    }
  }

  suspend fun updatePlacedBuiltInNote(widgetId: String, noteText: String) {
    context.launcherDataStore.edit { prefs ->
      val updated =
        decodePlacedBuiltInWidgets(prefs[KEY_PLACED_BUILTIN_WIDGETS_JSON]).map { item ->
          if (item.id == widgetId) item.copy(noteText = noteText.take(400)) else item
        }
      prefs[KEY_PLACED_BUILTIN_WIDGETS_JSON] = encodePlacedBuiltInWidgets(updated)
    }
  }

  suspend fun addPlacedAppWidget(widget: PlacedAppWidget) {
    context.launcherDataStore.edit { prefs ->
      val current =
        decodePlacedAppWidgets(prefs[KEY_PLACED_APP_WIDGETS_JSON])
          .filterNot { it.appWidgetId == widget.appWidgetId }
      prefs[KEY_PLACED_APP_WIDGETS_JSON] = encodePlacedAppWidgets(current + widget)
    }
  }

  suspend fun setNotificationBadgeStyle(style: NotificationBadgeStyle) {
    context.launcherDataStore.edit { it[KEY_NOTIFICATION_BADGE_STYLE] = style.key }
  }

  suspend fun setNotificationBadgeColor(color: NotificationBadgeColor) {
    context.launcherDataStore.edit { it[KEY_NOTIFICATION_BADGE_COLOR] = color.key }
  }

  suspend fun setNotificationBadgeSize(size: NotificationBadgeSize) {
    context.launcherDataStore.edit { it[KEY_NOTIFICATION_BADGE_SIZE] = size.key }
  }

  suspend fun setNotificationBadgePosition(position: NotificationBadgePosition) {
    context.launcherDataStore.edit { it[KEY_NOTIFICATION_BADGE_POSITION] = position.key }
  }

  suspend fun setOriginQuickActions(entries: List<OriginQuickActionEntry>) {
    context.launcherDataStore.edit {
      it[KEY_ORIGIN_QUICK_ACTIONS_JSON] = encodeOriginQuickActions(entries)
    }
  }

  suspend fun updateBuiltInWidgetSize(widgetId: String, sizePreset: WidgetSizePreset) {
    context.launcherDataStore.edit { prefs ->
      val updated =
        decodePlacedBuiltInWidgets(prefs[KEY_PLACED_BUILTIN_WIDGETS_JSON]).map { item ->
          if (item.id == widgetId) item.copy(sizePreset = sizePreset) else item
        }
      prefs[KEY_PLACED_BUILTIN_WIDGETS_JSON] = encodePlacedBuiltInWidgets(updated)
    }
  }

  suspend fun updateBuiltInWidgetTarget(widgetId: String, target: WidgetPlacementTarget) {
    context.launcherDataStore.edit { prefs ->
      val updated =
        decodePlacedBuiltInWidgets(prefs[KEY_PLACED_BUILTIN_WIDGETS_JSON]).map { item ->
          if (item.id == widgetId) item.copy(placementTarget = target) else item
        }
      prefs[KEY_PLACED_BUILTIN_WIDGETS_JSON] = encodePlacedBuiltInWidgets(updated)
    }
  }

  suspend fun updateAppWidgetSize(appWidgetId: Int, sizePreset: WidgetSizePreset) {
    context.launcherDataStore.edit { prefs ->
      val updated =
        decodePlacedAppWidgets(prefs[KEY_PLACED_APP_WIDGETS_JSON]).map { item ->
          if (item.appWidgetId == appWidgetId) item.copy(sizePreset = sizePreset) else item
        }
      prefs[KEY_PLACED_APP_WIDGETS_JSON] = encodePlacedAppWidgets(updated)
    }
  }

  suspend fun updateAppWidgetTarget(appWidgetId: Int, target: WidgetPlacementTarget) {
    context.launcherDataStore.edit { prefs ->
      val updated =
        decodePlacedAppWidgets(prefs[KEY_PLACED_APP_WIDGETS_JSON]).map { item ->
          if (item.appWidgetId == appWidgetId) item.copy(placementTarget = target) else item
        }
      prefs[KEY_PLACED_APP_WIDGETS_JSON] = encodePlacedAppWidgets(updated)
    }
  }

  suspend fun removePlacedAppWidget(appWidgetId: Int) {
    context.launcherDataStore.edit { prefs ->
      val updated =
        decodePlacedAppWidgets(prefs[KEY_PLACED_APP_WIDGETS_JSON])
          .filterNot { it.appWidgetId == appWidgetId }
      prefs[KEY_PLACED_APP_WIDGETS_JSON] = encodePlacedAppWidgets(updated)
    }
  }

  suspend fun setCollagePhotoFiles(files: List<String>) {
    context.launcherDataStore.edit { prefs ->
      prefs[KEY_COLLAGE_PHOTOS] = encodePackageList(files.take(PhotoCollageStore.MAX_PHOTOS))
    }
  }

  suspend fun initializeDefaultDockIfNeeded(defaultPackages: List<String>) {
    context.launcherDataStore.edit { prefs ->
      if (prefs[KEY_DOCK_INITIALIZED] != true) {
        prefs[KEY_DOCK_PACKAGES] =
          encodePackageList(defaultPackages.take(MonoCompanionApps.MAX_DOCK_ITEMS))
        prefs[KEY_DOCK_INITIALIZED] = true
      }
    }
  }

  suspend fun reseedDockIfEmpty(defaultPackages: List<String>, validPackages: Set<String>) {
    context.launcherDataStore.edit { prefs ->
      val existing = decodePackageList(prefs[KEY_DOCK_PACKAGES]).filter { it in validPackages }
      if (existing.isEmpty() && defaultPackages.isNotEmpty()) {
        prefs[KEY_DOCK_PACKAGES] =
          encodePackageList(defaultPackages.take(MonoCompanionApps.MAX_DOCK_ITEMS))
        prefs[KEY_DOCK_INITIALIZED] = true
      }
    }
  }

  /** Pre-populates editable Home Screen page(s) out of the box when no apps/folders are pinned yet. */
  suspend fun ensureDefaultHomePagesPopulated(
    defaultHomePackages: List<String>,
    validPackages: Set<String>,
  ) {
    if (defaultHomePackages.isEmpty()) return
    context.launcherDataStore.edit { prefs ->
      val folders = decodeFolders(prefs[KEY_FOLDERS]).toMutableList()
      val pages = readMutableEditablePages(prefs, folders)
      val hasAnyValidItem =
        pages.any { page ->
          page.resolvedItems.any { tok ->
            val fId = EditableHomePage.unwrapFolder(tok)
            if (fId != null) folders.any { it.id == fId && it.packages.isNotEmpty() }
            else EditableHomePage.unwrapApp(tok)?.let { it in validPackages } == true
          }
        }
      if (!hasAnyValidItem || prefs[KEY_HOME_PAGES_INITIALIZED] != true && pages.all { it.resolvedItems.isEmpty() }) {
        val cleanPkgs = defaultHomePackages.filter { it in validPackages }.distinct().take(20)
        if (cleanPkgs.isNotEmpty()) {
          val firstPage =
            EditableHomePage(
              id = "page_1",
              packages = cleanPkgs,
              items = cleanPkgs.map { EditableHomePage.appToken(it) },
            )
          writeWorkspaceState(prefs, listOf(firstPage), folders)
          prefs[KEY_HOME_PAGES_INITIALIZED] = true
        }
      }
    }
  }

  /**
   * One-time minimal Vivo-style Home Screen layout migration (v2) seeding the 2×2 Dark 3D Liquid
   * Glass "Google" folder (Google, Gmail, Maps, YouTube, Meet, Photos, Calendar, Gemini, Contacts),
   * ONLY the 4 essential Page 1 apps (Clock, Settings, Albums/Photos, Play Store), and the 5-app
   * Dock (Phone, Contacts, Messages, Chrome/Browser, Camera). Removes previously seeded loose and
   * test icons (Gmail, Maps, YouTube, Calendar, Drive, Files, YT Music, MTaaS Tools, Safety).
   */
  suspend fun ensureDefaultGoogleLayoutPopulated(
    defaultDockPackages: List<String>,
    defaultHomePackages: List<String>,
    googleFolderPackages: List<String>,
    validPackages: Set<String>,
  ) {
    context.launcherDataStore.edit { prefs ->
      if (prefs[KEY_HOME_LAYOUT_VIVO_MINIMAL_V2] == true) return@edit

      val cleanDock = defaultDockPackages.filter { it in validPackages }.distinct().take(MonoCompanionApps.MAX_DOCK_ITEMS)
      if (cleanDock.isNotEmpty()) {
        prefs[KEY_DOCK_PACKAGES] = encodePackageList(cleanDock)
        prefs[KEY_DOCK_INITIALIZED] = true
      }

      val cleanGooglePkgs = googleFolderPackages.filter { it in validPackages }.distinct().take(9)
      val folders = decodeFolders(prefs[KEY_FOLDERS]).toMutableList()
      val existingIdx = folders.indexOfFirst { it.id == com.example.ui.components.DEFAULT_GOOGLE_FOLDER_ID }
      val googleFolder =
        HomeFolder(
          id = com.example.ui.components.DEFAULT_GOOGLE_FOLDER_ID,
          title = com.example.ui.components.DEFAULT_GOOGLE_FOLDER_TITLE,
          packages = cleanGooglePkgs,
        )
      if (existingIdx >= 0) {
        folders[existingIdx] = googleFolder
      } else {
        folders.add(0, googleFolder)
      }

      val cleanHomePkgs =
        defaultHomePackages
          .filter { it in validPackages }
          .distinct()
          .take(AppRepository.DEFAULT_ESSENTIAL_HOME_COUNT)
      val firstPageTokens =
        buildList {
          add(EditableHomePage.folderToken(com.example.ui.components.DEFAULT_GOOGLE_FOLDER_ID))
          cleanHomePkgs.forEach { pkg -> add(EditableHomePage.appToken(pkg)) }
        }
      val minimalFirstPage =
        EditableHomePage(
          id = "page_1",
          packages = cleanHomePkgs,
          items = firstPageTokens,
        )
      val existingPages = readMutableEditablePages(prefs, folders)
      val updatedPages =
        if (existingPages.size <= 1) {
          listOf(minimalFirstPage)
        } else {
          existingPages.toMutableList().apply {
            this[0] = minimalFirstPage.copy(id = this[0].id)
          }
        }
      writeWorkspaceState(prefs, updatedPages, folders)
      prefs[KEY_HOME_PAGES_INITIALIZED] = true
      prefs[KEY_HOME_LAYOUT_GOOGLE_V1] = true
      prefs[KEY_HOME_LAYOUT_VIVO_MINIMAL_V2] = true
    }
  }

  suspend fun addToDock(packageName: String): Boolean {
    var added = false
    context.launcherDataStore.edit { prefs ->
      val current = decodePackageList(prefs[KEY_DOCK_PACKAGES]).toMutableList()
      if (packageName in current) {
        added = true
        return@edit
      }
      if (current.size >= MonoCompanionApps.MAX_DOCK_ITEMS) {
        added = false
        return@edit
      }
      current.add(packageName)
      prefs[KEY_DOCK_PACKAGES] = encodePackageList(current)
      prefs[KEY_DOCK_INITIALIZED] = true
      added = true
    }
    return added
  }

  suspend fun removeFromDock(packageName: String) {
    context.launcherDataStore.edit { prefs ->
      val current = decodePackageList(prefs[KEY_DOCK_PACKAGES]).filterNot { it == packageName }
      prefs[KEY_DOCK_PACKAGES] = encodePackageList(current)
    }
  }

  suspend fun reorderDockPackages(packageName: String, targetIndex: Int) {
    context.launcherDataStore.edit { prefs ->
      val current = decodePackageList(prefs[KEY_DOCK_PACKAGES]).toMutableList()
      val fromIndex = current.indexOf(packageName)
      if (fromIndex == -1) return@edit
      val safeTarget = targetIndex.coerceIn(0, current.lastIndex)
      if (fromIndex == safeTarget) return@edit
      current.removeAt(fromIndex)
      current.add(safeTarget, packageName)
      prefs[KEY_DOCK_PACKAGES] = encodePackageList(current)
    }
  }

  suspend fun moveDockAppToPinnedPage(
    packageName: String,
    targetPageIndex: Int,
    targetLocalIndex: Int,
  ) {
    context.launcherDataStore.edit { prefs ->
      val dock = decodePackageList(prefs[KEY_DOCK_PACKAGES]).filterNot { it == packageName }
      prefs[KEY_DOCK_PACKAGES] = encodePackageList(dock)

      val folders = decodeFolders(prefs[KEY_FOLDERS]).toMutableList()
      val pages = readMutableEditablePages(prefs, folders)
      removeAppTokenEverywhere(pages, folders, packageName)

      val safePageIdx = targetPageIndex.coerceIn(0, pages.lastIndex)
      val items = pages[safePageIdx].resolvedItems.toMutableList()
      val safeLocal = targetLocalIndex.coerceIn(0, items.size)
      items.add(safeLocal, EditableHomePage.appToken(packageName))
      pages[safePageIdx] = syncPagePackages(pages[safePageIdx], items)
      writeWorkspaceState(prefs, pages, folders)
    }
  }

  suspend fun movePinnedAppToDock(packageName: String, targetDockIndex: Int): Boolean {
    var moved = false
    context.launcherDataStore.edit { prefs ->
      val dock = decodePackageList(prefs[KEY_DOCK_PACKAGES]).toMutableList()
      if (packageName !in dock && dock.size >= MonoCompanionApps.MAX_DOCK_ITEMS) {
        moved = false
        return@edit
      }
      dock.remove(packageName)
      val safeDockIndex = targetDockIndex.coerceIn(0, dock.size)
      dock.add(safeDockIndex, packageName)
      prefs[KEY_DOCK_PACKAGES] = encodePackageList(dock)

      val folders = decodeFolders(prefs[KEY_FOLDERS]).toMutableList()
      val pages = readMutableEditablePages(prefs, folders)
      removeAppTokenEverywhere(pages, folders, packageName)
      writeWorkspaceState(prefs, pages, folders)
      moved = true
    }
    return moved
  }

  suspend fun pinToHome(packageName: String) {
    context.launcherDataStore.edit { prefs ->
      val folders = decodeFolders(prefs[KEY_FOLDERS]).toMutableList()
      val pages = readMutableEditablePages(prefs, folders)
      val appToken = EditableHomePage.appToken(packageName)
      if (pages.any { appToken in it.resolvedItems } || folders.any { packageName in it.packages }) {
        return@edit
      }
      val lastIdx = pages.lastIndex
      val updatedItems = pages[lastIdx].resolvedItems + appToken
      pages[lastIdx] = syncPagePackages(pages[lastIdx], updatedItems)
      writeWorkspaceState(prefs, pages, folders)
    }
  }

  suspend fun unpinFromHome(packageName: String) {
    context.launcherDataStore.edit { prefs ->
      val folders = decodeFolders(prefs[KEY_FOLDERS]).toMutableList()
      val pages = readMutableEditablePages(prefs, folders)
      removeAppTokenEverywhere(pages, folders, packageName)
      writeWorkspaceState(prefs, pages, folders)
    }
  }

  suspend fun moveItemBetweenPages(
    token: String,
    targetPageIndex: Int,
    targetLocalIndex: Int,
  ) {
    context.launcherDataStore.edit { prefs ->
      val folders = decodeFolders(prefs[KEY_FOLDERS]).toMutableList()
      val pages = readMutableEditablePages(prefs, folders)
      val fromPageIdx = pages.indexOfFirst { token in it.resolvedItems }
      if (fromPageIdx == -1) return@edit
      val fromLocalIdx = pages[fromPageIdx].resolvedItems.indexOf(token)
      val safeTargetPage = targetPageIndex.coerceIn(0, pages.lastIndex)

      if (fromPageIdx == safeTargetPage) {
        val list = pages[fromPageIdx].resolvedItems.toMutableList()
        val safeTargetLocal = targetLocalIndex.coerceIn(0, list.lastIndex)
        if (fromLocalIdx == safeTargetLocal) return@edit
        list.removeAt(fromLocalIdx)
        list.add(safeTargetLocal, token)
        pages[fromPageIdx] = syncPagePackages(pages[fromPageIdx], list)
      } else {
        val sourceList = pages[fromPageIdx].resolvedItems.filterNot { it == token }
        pages[fromPageIdx] = syncPagePackages(pages[fromPageIdx], sourceList)
        val destList = pages[safeTargetPage].resolvedItems.toMutableList()
        val safeTargetLocal = targetLocalIndex.coerceIn(0, destList.size)
        destList.add(safeTargetLocal, token)
        pages[safeTargetPage] = syncPagePackages(pages[safeTargetPage], destList)
      }
      writeWorkspaceState(prefs, pages, folders)
    }
  }

  // --- Liquid Glass Folder CRUD ---

  suspend fun createFolderFromApps(
    draggedPackage: String,
    targetPackage: String,
    title: String,
    fromDock: Boolean,
  ): String? {
    if (draggedPackage == targetPackage) return null
    var createdId: String? = null
    context.launcherDataStore.edit { prefs ->
      if (fromDock) {
        val dock = decodePackageList(prefs[KEY_DOCK_PACKAGES]).filterNot { it == draggedPackage }
        prefs[KEY_DOCK_PACKAGES] = encodePackageList(dock)
      }
      val folders = decodeFolders(prefs[KEY_FOLDERS]).toMutableList()
      val pages = readMutableEditablePages(prefs, folders)
      val targetToken = EditableHomePage.appToken(targetPackage)
      val draggedToken = EditableHomePage.appToken(draggedPackage)

      val targetPageIdx = pages.indexOfFirst { targetToken in it.resolvedItems }
      if (targetPageIdx == -1) return@edit
      val targetSlotIdx = pages[targetPageIdx].resolvedItems.indexOf(targetToken)

      val folderId = "fld_${System.currentTimeMillis()}"
      val newFolder =
        HomeFolder(
          id = folderId,
          title = title.trim().ifEmpty { "Folder" },
          packages = listOf(targetPackage, draggedPackage).distinct(),
        )
      folders.add(newFolder)
      val folderToken = EditableHomePage.folderToken(folderId)

      // Replace target app slot with new folder token and remove dragged app from everywhere else.
      val updatedTargetItems = pages[targetPageIdx].resolvedItems.toMutableList()
      updatedTargetItems[targetSlotIdx] = folderToken
      pages[targetPageIdx] = syncPagePackages(pages[targetPageIdx], updatedTargetItems)

      for (i in pages.indices) {
        val filtered = pages[i].resolvedItems.filterNot { it == draggedToken }
        pages[i] = syncPagePackages(pages[i], filtered)
      }
      writeWorkspaceState(prefs, pages, folders)
      createdId = folderId
    }
    return createdId
  }

  suspend fun createFolderWithApp(
    packageName: String,
    title: String,
  ): String? {
    var createdId: String? = null
    context.launcherDataStore.edit { prefs ->
      val folders = decodeFolders(prefs[KEY_FOLDERS]).toMutableList()
      val pages = readMutableEditablePages(prefs, folders)
      val appToken = EditableHomePage.appToken(packageName)

      val folderId = "fld_${System.currentTimeMillis()}"
      val folderToken = EditableHomePage.folderToken(folderId)
      val newFolder =
        HomeFolder(
          id = folderId,
          title = title.trim().ifEmpty { "Folder" },
          packages = listOf(packageName),
        )
      folders.add(newFolder)

      val pageIdx = pages.indexOfFirst { appToken in it.resolvedItems }
      if (pageIdx != -1) {
        val list = pages[pageIdx].resolvedItems.toMutableList()
        val slot = list.indexOf(appToken)
        list[slot] = folderToken
        pages[pageIdx] = syncPagePackages(pages[pageIdx], list)
      } else {
        // App came from dock or drawer; add folder on last page and remove from dock if present.
        val dock = decodePackageList(prefs[KEY_DOCK_PACKAGES]).filterNot { it == packageName }
        prefs[KEY_DOCK_PACKAGES] = encodePackageList(dock)
        val lastIdx = pages.lastIndex
        val list = pages[lastIdx].resolvedItems + folderToken
        pages[lastIdx] = syncPagePackages(pages[lastIdx], list)
      }
      writeWorkspaceState(prefs, pages, folders)
      createdId = folderId
    }
    return createdId
  }

  suspend fun addAppToFolder(
    folderId: String,
    packageName: String,
    fromDock: Boolean = false,
  ): Boolean {
    var added = false
    context.launcherDataStore.edit { prefs ->
      val folders = decodeFolders(prefs[KEY_FOLDERS]).toMutableList()
      val fIdx = folders.indexOfFirst { it.id == folderId }
      if (fIdx == -1) return@edit
      if (fromDock) {
        val dock = decodePackageList(prefs[KEY_DOCK_PACKAGES]).filterNot { it == packageName }
        prefs[KEY_DOCK_PACKAGES] = encodePackageList(dock)
      }
      val pages = readMutableEditablePages(prefs, folders)
      // Remove app from any page or other folder first.
      val appToken = EditableHomePage.appToken(packageName)
      for (i in pages.indices) {
        pages[i] = syncPagePackages(pages[i], pages[i].resolvedItems.filterNot { it == appToken })
      }
      for (i in folders.indices) {
        if (folders[i].id != folderId && packageName in folders[i].packages) {
          folders[i] = folders[i].copy(packages = folders[i].packages.filterNot { it == packageName })
        }
      }
      val target = folders[fIdx]
      if (packageName !in target.packages && target.packages.size < 9) {
        folders[fIdx] = target.copy(packages = target.packages + packageName)
        added = true
      } else if (packageName in target.packages) {
        added = true
      }
      writeWorkspaceState(prefs, pages, folders)
    }
    return added
  }

  suspend fun removeAppFromFolder(folderId: String, packageName: String) {
    context.launcherDataStore.edit { prefs ->
      val folders = decodeFolders(prefs[KEY_FOLDERS]).toMutableList()
      val fIdx = folders.indexOfFirst { it.id == folderId }
      if (fIdx == -1) return@edit
      val pages = readMutableEditablePages(prefs, folders)
      val folderToken = EditableHomePage.folderToken(folderId)
      val pageIdx = pages.indexOfFirst { folderToken in it.resolvedItems }

      val remaining = folders[fIdx].packages.filterNot { it == packageName }
      if (remaining.size <= 1) {
        // Auto-dissolve folder cleanly back into standalone app icons.
        folders.removeAt(fIdx)
        val expandedTokens = (remaining + packageName).map { EditableHomePage.appToken(it) }
        replaceFolderTokenWithTokens(pages, pageIdx, folderToken, expandedTokens)
      } else {
        folders[fIdx] = folders[fIdx].copy(packages = remaining)
        val targetPage = if (pageIdx != -1) pageIdx else pages.lastIndex
        val list = pages[targetPage].resolvedItems.toMutableList()
        list.add(EditableHomePage.appToken(packageName))
        pages[targetPage] = syncPagePackages(pages[targetPage], list)
      }
      writeWorkspaceState(prefs, pages, folders)
    }
  }

  suspend fun renameFolder(folderId: String, newTitle: String) {
    val clean = newTitle.trim().ifEmpty { "Folder" }.take(24)
    context.launcherDataStore.edit { prefs ->
      val folders =
        decodeFolders(prefs[KEY_FOLDERS]).map { folder ->
          if (folder.id == folderId) folder.copy(title = clean) else folder
        }
      prefs[KEY_FOLDERS] = encodeFolders(folders)
    }
  }

  suspend fun dissolveFolder(folderId: String) {
    context.launcherDataStore.edit { prefs ->
      val folders = decodeFolders(prefs[KEY_FOLDERS]).toMutableList()
      val fIdx = folders.indexOfFirst { it.id == folderId }
      if (fIdx == -1) return@edit
      val folder = folders.removeAt(fIdx)
      val pages = readMutableEditablePages(prefs, folders)
      val folderToken = EditableHomePage.folderToken(folderId)
      val pageIdx = pages.indexOfFirst { folderToken in it.resolvedItems }
      val expandedTokens = folder.packages.map { EditableHomePage.appToken(it) }
      replaceFolderTokenWithTokens(pages, pageIdx, folderToken, expandedTokens)
      writeWorkspaceState(prefs, pages, folders)
    }
  }

  private fun replaceFolderTokenWithTokens(
    pages: MutableList<EditableHomePage>,
    pageIdx: Int,
    folderToken: String,
    replacementTokens: List<String>,
  ) {
    if (pageIdx == -1) {
      val lastIdx = pages.lastIndex
      val merged = (pages[lastIdx].resolvedItems + replacementTokens).distinct()
      pages[lastIdx] = syncPagePackages(pages[lastIdx], merged)
      return
    }
    val list = pages[pageIdx].resolvedItems.toMutableList()
    val slotIdx = list.indexOf(folderToken)
    if (slotIdx != -1) {
      list.removeAt(slotIdx)
      list.addAll(slotIdx, replacementTokens)
    } else {
      list.addAll(replacementTokens)
    }
    pages[pageIdx] = syncPagePackages(pages[pageIdx], list.distinct())
  }

  private fun removeAppTokenEverywhere(
    pages: MutableList<EditableHomePage>,
    folders: MutableList<HomeFolder>,
    packageName: String,
  ) {
    val appToken = EditableHomePage.appToken(packageName)
    for (i in pages.indices) {
      val cleaned = pages[i].resolvedItems.filterNot { it == appToken }
      pages[i] = syncPagePackages(pages[i], cleaned)
    }
    val emptyOrSingle = mutableListOf<HomeFolder>()
    val iter = folders.iterator()
    while (iter.hasNext()) {
      val folder = iter.next()
      if (packageName in folder.packages) {
        val nextPkgs = folder.packages.filterNot { it == packageName }
        if (nextPkgs.size <= 1) {
          iter.remove()
          emptyOrSingle.add(folder.copy(packages = nextPkgs))
        } else {
          // Replace inline via index outside iterator.
        }
      }
    }
    for (i in folders.indices) {
      val f = folders[i]
      if (packageName in f.packages) {
        folders[i] = f.copy(packages = f.packages.filterNot { it == packageName })
      }
    }
    for (dissolved in emptyOrSingle) {
      val token = EditableHomePage.folderToken(dissolved.id)
      val pIdx = pages.indexOfFirst { token in it.resolvedItems }
      replaceFolderTokenWithTokens(pages, pIdx, token, dissolved.packages.map { EditableHomePage.appToken(it) })
    }
  }

  suspend fun movePinnedApp(packageName: String, targetIndexInAllPinned: Int) {
    context.launcherDataStore.edit { prefs ->
      val folders = decodeFolders(prefs[KEY_FOLDERS]).toMutableList()
      val pages = readMutableEditablePages(prefs, folders)
      val flat = pages.flatMap { it.packages }.toMutableList()
      val fromIndex = flat.indexOf(packageName)
      if (fromIndex == -1) return@edit
      val safeTarget = targetIndexInAllPinned.coerceIn(0, flat.lastIndex)
      if (fromIndex == safeTarget) return@edit
      flat.removeAt(fromIndex)
      flat.add(safeTarget, packageName)
      var cursor = 0
      val rebuilt =
        pages.map { page ->
          val takeCount = page.packages.size
          val slice = flat.subList(cursor, (cursor + takeCount).coerceAtMost(flat.size)).toList()
          cursor += slice.size
          syncPagePackages(page, slice.map { EditableHomePage.appToken(it) })
        }
      writeWorkspaceState(prefs, rebuilt, folders)
    }
  }

  suspend fun movePinnedAppBetweenPages(
    packageName: String,
    targetPageIndex: Int,
    targetLocalIndex: Int,
  ) {
    moveItemBetweenPages(EditableHomePage.appToken(packageName), targetPageIndex, targetLocalIndex)
  }

  suspend fun addEditablePage(): Boolean {
    var added = false
    context.launcherDataStore.edit { prefs ->
      val folders = decodeFolders(prefs[KEY_FOLDERS]).toMutableList()
      val pages = readMutableEditablePages(prefs, folders)
      if (pages.size >= MonoCompanionApps.MAX_EDITABLE_PAGES) {
        added = false
        return@edit
      }
      val newId = "page_${System.currentTimeMillis()}_${pages.size + 1}"
      pages.add(EditableHomePage(id = newId, packages = emptyList(), items = emptyList()))
      writeWorkspaceState(prefs, pages, folders)
      added = true
    }
    return added
  }

  suspend fun removeEditablePage(pageId: String): PageRemovalOutcome {
    var outcome = PageRemovalOutcome.REMOVED_EMPTY
    context.launcherDataStore.edit { prefs ->
      val folders = decodeFolders(prefs[KEY_FOLDERS]).toMutableList()
      val pages = readMutableEditablePages(prefs, folders)
      val index = pages.indexOfFirst { it.id == pageId }
      if (index == -1) return@edit
      val target = pages[index]
      val targetItems = target.resolvedItems
      if (pages.size <= 1) {
        outcome =
          if (targetItems.isNotEmpty()) PageRemovalOutcome.UNPINNED_LAST
          else PageRemovalOutcome.REMOVED_EMPTY
        // Remove folders hosted solely on this last page.
        val removedFolderIds = targetItems.mapNotNull { EditableHomePage.unwrapFolder(it) }.toHashSet()
        folders.removeAll { it.id in removedFolderIds }
        pages[0] = EditableHomePage(id = "page_1", packages = emptyList(), items = emptyList())
      } else {
        pages.removeAt(index)
        if (targetItems.isNotEmpty()) {
          val mergeIdx = (index - 1).coerceIn(0, pages.lastIndex)
          val mergedItems = (pages[mergeIdx].resolvedItems + targetItems).distinct()
          pages[mergeIdx] = syncPagePackages(pages[mergeIdx], mergedItems)
          outcome = PageRemovalOutcome.MERGED
        } else {
          outcome = PageRemovalOutcome.REMOVED_EMPTY
        }
      }
      writeWorkspaceState(prefs, pages, folders)
    }
    return outcome
  }

  suspend fun reorderEditablePage(fromIndex: Int, toIndex: Int) {
    context.launcherDataStore.edit { prefs ->
      val folders = decodeFolders(prefs[KEY_FOLDERS]).toMutableList()
      val pages = readMutableEditablePages(prefs, folders)
      if (fromIndex !in pages.indices || toIndex !in pages.indices || fromIndex == toIndex) {
        return@edit
      }
      val moved = pages.removeAt(fromIndex)
      pages.add(toIndex, moved)
      writeWorkspaceState(prefs, pages, folders)
    }
  }

  suspend fun setHeroWidgetOrder(order: List<HomeWidgetKind>) {
    val normalized = (order + HomeWidgetKind.DEFAULT_ORDER).distinct()
    context.launcherDataStore.edit { it[KEY_HERO_WIDGET_ORDER] = encodeWidgetOrder(normalized) }
  }

  suspend fun setShowClockWidget(show: Boolean) {
    context.launcherDataStore.edit { it[KEY_SHOW_CLOCK_WIDGET] = show }
  }

  suspend fun setShowBatteryWidget(show: Boolean) {
    context.launcherDataStore.edit { it[KEY_SHOW_BATTERY_WIDGET] = show }
  }

  suspend fun setShowQuickStatsWidget(show: Boolean) {
    context.launcherDataStore.edit { it[KEY_SHOW_QUICK_STATS_WIDGET] = show }
  }

  suspend fun setShowHealthWidget(show: Boolean) {
    context.launcherDataStore.edit { it[KEY_SHOW_HEALTH_WIDGET] = show }
  }

  suspend fun setShowMusicWidget(show: Boolean) {
    context.launcherDataStore.edit { it[KEY_SHOW_MUSIC_WIDGET] = show }
  }

  suspend fun setWeatherPlacement(placement: WeatherPlacement) {
    context.launcherDataStore.edit { it[KEY_WEATHER_PLACEMENT] = placement.key }
  }

  suspend fun setWeatherWidgetSize(size: WeatherWidgetSize) {
    context.launcherDataStore.edit { it[KEY_WEATHER_WIDGET_SIZE] = size.key }
  }

  suspend fun setWeatherCity(cityName: String, latitude: Double, longitude: Double) {
    context.launcherDataStore.edit { prefs ->
      prefs[KEY_WEATHER_CITY_NAME] = cityName.trim().ifEmpty { DEFAULT_CITY_NAME }
      prefs[KEY_WEATHER_LATITUDE] = latitude
      prefs[KEY_WEATHER_LONGITUDE] = longitude
    }
  }

  suspend fun recordRecentApp(packageName: String) {
    if (packageName.isBlank()) return
    context.launcherDataStore.edit { prefs ->
      val current = decodePackageList(prefs[KEY_RECENT_PACKAGES]).toMutableList()
      current.remove(packageName)
      current.add(0, packageName)
      prefs[KEY_RECENT_PACKAGES] = encodePackageList(current.take(MonoCompanionApps.MAX_RECENT_ITEMS))

      val counts = decodeLaunchCounts(prefs[KEY_APP_LAUNCH_COUNTS]).toMutableMap()
      counts[packageName] = (counts[packageName] ?: 0) + 1
      prefs[KEY_APP_LAUNCH_COUNTS] = encodeLaunchCounts(counts)
    }
  }

  suspend fun pruneMissingPackages(validPackages: Set<String>) {
    context.launcherDataStore.edit { prefs ->
      val dock = decodePackageList(prefs[KEY_DOCK_PACKAGES])
      val cleanedDock = dock.filter { it in validPackages }
      if (cleanedDock.size != dock.size) {
        prefs[KEY_DOCK_PACKAGES] = encodePackageList(cleanedDock)
      }
      val folders = decodeFolders(prefs[KEY_FOLDERS]).toMutableList()
      val pages = readMutableEditablePages(prefs, folders)
      var workspaceChanged = false

      for (i in folders.indices) {
        val cleaned = folders[i].packages.filter { it in validPackages }
        if (cleaned.size != folders[i].packages.size) {
          folders[i] = folders[i].copy(packages = cleaned)
          workspaceChanged = true
        }
      }
      val deadFolders =
        folders
          .filter { it.packages.isEmpty() && it.id != com.example.ui.components.DEFAULT_GOOGLE_FOLDER_ID }
          .map { it.id }
          .toHashSet()
      if (deadFolders.isNotEmpty()) {
        folders.removeAll { it.id in deadFolders }
        workspaceChanged = true
      }

      val validFolderIds = folders.mapTo(HashSet()) { it.id }
      for (i in pages.indices) {
        val items = pages[i].resolvedItems
        val cleanedItems =
          items.filter { token ->
            val fId = EditableHomePage.unwrapFolder(token)
            if (fId != null) fId in validFolderIds
            else EditableHomePage.unwrapApp(token) in validPackages
          }
        if (cleanedItems != items) {
          pages[i] = syncPagePackages(pages[i], cleanedItems)
          workspaceChanged = true
        }
      }
      if (workspaceChanged) {
        writeWorkspaceState(prefs, pages, folders)
      }

      val recent = decodePackageList(prefs[KEY_RECENT_PACKAGES])
      val cleanedRecent = recent.filter { it in validPackages }
      if (cleanedRecent.size != recent.size) {
        prefs[KEY_RECENT_PACKAGES] = encodePackageList(cleanedRecent)
      }
    }
  }

  private fun readEditablePages(
    prefs: Preferences,
    fallbackPinned: List<String>,
    folders: List<HomeFolder>,
  ): List<EditableHomePage> {
    val validFolderIds = folders.mapTo(HashSet()) { it.id }
    val rawItemsJson = prefs[KEY_EDITABLE_PAGE_ITEMS]
    if (!rawItemsJson.isNullOrBlank()) {
      val parsed =
        runCatching {
          val arr = JSONArray(rawItemsJson)
          buildList {
            for (i in 0 until arr.length()) {
              val obj = arr.optJSONObject(i) ?: continue
              val id = obj.optString("id").trim()
              if (id.isEmpty()) continue
              val itemsArr = obj.optJSONArray("items") ?: JSONArray()
              val items =
                buildList {
                  for (j in 0 until itemsArr.length()) {
                    val tok = itemsArr.optString(j).trim()
                    if (tok.isEmpty()) continue
                    val fId = EditableHomePage.unwrapFolder(tok)
                    if (fId != null && fId !in validFolderIds) continue
                    add(tok)
                  }
                }.distinct()
              val appOnly = items.mapNotNull { EditableHomePage.unwrapApp(it) }
              add(EditableHomePage(id = id, packages = appOnly, items = items))
            }
          }
        }.getOrDefault(emptyList())
      if (parsed.isNotEmpty()) {
        return parsed.take(MonoCompanionApps.MAX_EDITABLE_PAGES)
      }
    }
    return decodeLegacyEditablePages(prefs[KEY_EDITABLE_PAGES], fallbackPinned)
  }

  private fun readMutableEditablePages(
    prefs: Preferences,
    folders: List<HomeFolder>,
  ): MutableList<EditableHomePage> {
    val fallback = decodePackageList(prefs[KEY_PINNED_PACKAGES])
    return readEditablePages(prefs, fallback, folders).toMutableList()
  }

  private fun syncPagePackages(page: EditableHomePage, items: List<String>): EditableHomePage {
    val cleanItems = items.distinct()
    val purePkgs = cleanItems.mapNotNull { EditableHomePage.unwrapApp(it) }
    return page.copy(packages = purePkgs, items = cleanItems)
  }

  private fun writeWorkspaceState(
    prefs: MutablePreferences,
    pages: List<EditableHomePage>,
    folders: List<HomeFolder>,
  ) {
    val safePages =
      pages.take(MonoCompanionApps.MAX_EDITABLE_PAGES).ifEmpty {
        listOf(EditableHomePage(id = "page_1", packages = emptyList(), items = emptyList()))
      }
    val itemsJson = JSONArray()
    safePages.forEach { page ->
      val obj = JSONObject()
      obj.put("id", page.id)
      val arr = JSONArray()
      page.resolvedItems.forEach { arr.put(it) }
      obj.put("items", arr)
      itemsJson.put(obj)
    }
    prefs[KEY_EDITABLE_PAGE_ITEMS] = itemsJson.toString()
    prefs[KEY_EDITABLE_PAGES] = encodeLegacyEditablePages(safePages)
    prefs[KEY_FOLDERS] = encodeFolders(folders)
    val allPinned = (safePages.flatMap { it.packages } + folders.flatMap { it.packages }).distinct()
    prefs[KEY_PINNED_PACKAGES] = encodePackageList(allPinned)
  }

  private fun encodeFolders(folders: List<HomeFolder>): String {
    val arr = JSONArray()
    folders.forEach { folder ->
      val obj = JSONObject()
      obj.put("id", folder.id)
      obj.put("title", folder.title)
      val pkgArr = JSONArray()
      folder.packages.distinct().forEach { pkgArr.put(it) }
      obj.put("packages", pkgArr)
      arr.put(obj)
    }
    return arr.toString()
  }

  private fun decodeFolders(raw: String?): List<HomeFolder> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          val id = obj.optString("id").trim()
          if (id.isEmpty()) continue
          val title = obj.optString("title", "Folder").trim().ifEmpty { "Folder" }
          val pkgArr = obj.optJSONArray("packages") ?: JSONArray()
          val pkgs =
            buildList {
              for (j in 0 until pkgArr.length()) {
                val p = pkgArr.optString(j).trim()
                if (p.isNotEmpty()) add(p)
              }
            }.distinct()
          if (pkgs.isNotEmpty()) {
            add(HomeFolder(id = id, title = title, packages = pkgs))
          }
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun encodeLegacyEditablePages(pages: List<EditableHomePage>): String =
    pages.joinToString(PAGE_DELIMITER) { page ->
      val pkgString = page.packages.filter { it.isNotBlank() }.distinct().joinToString(ITEM_DELIMITER)
      "${page.id}$PAGE_ID_SEP$pkgString"
    }

  private fun decodeLegacyEditablePages(raw: String?, fallbackPinned: List<String>): List<EditableHomePage> {
    if (raw.isNullOrBlank()) {
      return listOf(
        EditableHomePage(
          id = "page_1",
          packages = fallbackPinned,
          items = fallbackPinned.map { EditableHomePage.appToken(it) },
        ),
      )
    }
    val decoded =
      raw.split(PAGE_DELIMITER).mapNotNull { segment ->
        val sepIdx = segment.indexOf(PAGE_ID_SEP)
        if (sepIdx <= 0) return@mapNotNull null
        val id = segment.substring(0, sepIdx).trim()
        if (id.isEmpty()) return@mapNotNull null
        val pkgRaw = segment.substring(sepIdx + PAGE_ID_SEP.length)
        val pkgs = pkgRaw.split(ITEM_DELIMITER).filter { it.isNotBlank() }.distinct()
        EditableHomePage(
          id = id,
          packages = pkgs,
          items = pkgs.map { EditableHomePage.appToken(it) },
        )
      }
    return decoded.take(MonoCompanionApps.MAX_EDITABLE_PAGES).ifEmpty {
      listOf(
        EditableHomePage(
          id = "page_1",
          packages = fallbackPinned,
          items = fallbackPinned.map { EditableHomePage.appToken(it) },
        ),
      )
    }
  }

  private fun encodeWidgetOrder(order: List<HomeWidgetKind>): String =
    order.distinct().joinToString(ITEM_DELIMITER) { it.key }

  private fun decodeWidgetOrder(raw: String?): List<HomeWidgetKind> {
    if (raw.isNullOrBlank()) return HomeWidgetKind.DEFAULT_ORDER
    val parsed = raw.split(ITEM_DELIMITER).mapNotNull { HomeWidgetKind.fromKey(it.trim()) }
    return (parsed + HomeWidgetKind.DEFAULT_ORDER).distinct()
  }

  private fun encodeLaunchCounts(counts: Map<String, Int>): String =
    counts.entries
      .filter { it.key.isNotBlank() && it.value > 0 }
      .sortedByDescending { it.value }
      .take(MAX_TRACKED_LAUNCH_APPS)
      .joinToString(ITEM_DELIMITER) { "${it.key}=${it.value}" }

  private fun decodeLaunchCounts(raw: String?): Map<String, Int> {
    if (raw.isNullOrBlank()) return emptyMap()
    val result = LinkedHashMap<String, Int>()
    raw.split(ITEM_DELIMITER).forEach { entry ->
      val sep = entry.lastIndexOf('=')
      if (sep <= 0 || sep >= entry.lastIndex) return@forEach
      val pkg = entry.substring(0, sep).trim()
      val count = entry.substring(sep + 1).trim().toIntOrNull() ?: return@forEach
      if (pkg.isNotEmpty() && count > 0) result[pkg] = count
    }
    return result
  }

  private fun encodePackageList(list: List<String>): String =
    list.filter { it.isNotBlank() }.distinct().joinToString(DELIMITER)

  private fun decodePackageList(raw: String?): List<String> =
    raw?.split(DELIMITER)?.filter { it.isNotBlank() }?.distinct().orEmpty()

  private fun encodeTodayStack(entries: List<TodayStackEntry>): String {
    val arr = JSONArray()
    val normalized = normalizeTodayStack(entries)
    for (entry in normalized) {
      arr.put(
        JSONObject().apply {
          put("kind", entry.kind.key)
          put("enabled", entry.enabled)
        },
      )
    }
    return arr.toString()
  }

  private fun decodeTodayStack(raw: String?): List<TodayStackEntry> {
    if (raw.isNullOrBlank()) return TodayStackEntry.DEFAULT_STACK
    return runCatching {
      val arr = JSONArray(raw)
      val parsed = ArrayList<TodayStackEntry>()
      for (i in 0 until arr.length()) {
        val obj = arr.optJSONObject(i) ?: continue
        val kind = TodayStackCardKind.fromKey(obj.optString("kind")) ?: continue
        parsed.add(TodayStackEntry(kind = kind, enabled = obj.optBoolean("enabled", true)))
      }
      normalizeTodayStack(parsed)
    }.getOrDefault(TodayStackEntry.DEFAULT_STACK)
  }

  private fun normalizeTodayStack(entries: List<TodayStackEntry>): List<TodayStackEntry> {
    val seen = HashSet<TodayStackCardKind>()
    val result = ArrayList<TodayStackEntry>()
    for (entry in entries) {
      if (seen.add(entry.kind)) result.add(entry)
    }
    for (kind in TodayStackCardKind.DEFAULT_ORDER) {
      if (seen.add(kind)) result.add(TodayStackEntry(kind = kind, enabled = true))
    }
    return result
  }

  private fun encodePlacedBuiltInWidgets(widgets: List<PlacedBuiltInWidget>): String {
    val arr = JSONArray()
    for (widget in widgets) {
      arr.put(
        JSONObject().apply {
          put("id", widget.id)
          put("category", widget.category.key)
          put("styleIndex", widget.styleIndex)
          put("styleTitle", widget.styleTitle)
          put("noteText", widget.noteText)
          put("placementTarget", widget.placementTarget.key)
          put("sizePreset", widget.sizePreset.key)
        },
      )
    }
    return arr.toString()
  }

  private fun decodePlacedBuiltInWidgets(raw: String?): List<PlacedBuiltInWidget> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      val list = ArrayList<PlacedBuiltInWidget>()
      for (i in 0 until arr.length()) {
        val obj = arr.optJSONObject(i) ?: continue
        val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
        val cat = BuiltInWidgetCategory.fromKey(obj.optString("category")) ?: continue
        val styleIndex = obj.optInt("styleIndex", 0).coerceIn(0, cat.styles.lastIndex)
        val styleTitle = obj.optString("styleTitle").ifBlank { cat.styles[styleIndex].title }
        val noteText = obj.optString("noteText", "")
        val target = WidgetPlacementTarget.fromKey(obj.optString("placementTarget"))
        val sizePreset = WidgetSizePreset.fromKey(obj.optString("sizePreset"))
        list.add(
          PlacedBuiltInWidget(
            id = id,
            category = cat,
            styleIndex = styleIndex,
            styleTitle = styleTitle,
            noteText = noteText,
            placementTarget = target,
            sizePreset = sizePreset,
          ),
        )
      }
      list
    }.getOrDefault(emptyList())
  }

  private fun encodePlacedAppWidgets(widgets: List<PlacedAppWidget>): String {
    val arr = JSONArray()
    for (widget in widgets) {
      arr.put(
        JSONObject().apply {
          put("appWidgetId", widget.appWidgetId)
          put("providerPackage", widget.providerPackage)
          put("providerClass", widget.providerClass)
          put("label", widget.label)
          put("minHeightDp", widget.minHeightDp)
          put("placementTarget", widget.placementTarget.key)
          put("sizePreset", widget.sizePreset.key)
        },
      )
    }
    return arr.toString()
  }

  private fun decodePlacedAppWidgets(raw: String?): List<PlacedAppWidget> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      val list = ArrayList<PlacedAppWidget>()
      for (i in 0 until arr.length()) {
        val obj = arr.optJSONObject(i) ?: continue
        val id = obj.optInt("appWidgetId", -1)
        if (id < 0) continue
        list.add(
          PlacedAppWidget(
            appWidgetId = id,
            providerPackage = obj.optString("providerPackage"),
            providerClass = obj.optString("providerClass"),
            label = obj.optString("label").ifBlank { "Widget" },
            minHeightDp = obj.optInt("minHeightDp", 110).coerceIn(72, 420),
            placementTarget = WidgetPlacementTarget.fromKey(obj.optString("placementTarget")),
            sizePreset = WidgetSizePreset.fromKey(obj.optString("sizePreset")),
          ),
        )
      }
      list
    }.getOrDefault(emptyList())
  }

  private fun encodeOriginQuickActions(entries: List<OriginQuickActionEntry>): String {
    val array = JSONArray()
    for (entry in OriginQuickActionEntry.normalized(entries)) {
      array.put(
        JSONObject()
          .put("kind", entry.kind.key)
          .put("enabled", entry.enabled),
      )
    }
    return array.toString()
  }

  private fun decodeOriginQuickActions(raw: String?): List<OriginQuickActionEntry> {
    if (raw.isNullOrBlank()) return OriginQuickActionEntry.DEFAULT_LIST
    return runCatching {
      val array = JSONArray(raw)
      val list = mutableListOf<OriginQuickActionEntry>()
      for (i in 0 until array.length()) {
        val obj = array.optJSONObject(i) ?: continue
        val kind = OriginQuickActionKind.fromKey(obj.optString("kind")) ?: continue
        val enabled = obj.optBoolean("enabled", kind.defaultEnabled)
        list.add(OriginQuickActionEntry(kind = kind, enabled = enabled))
      }
      OriginQuickActionEntry.normalized(list)
    }.getOrDefault(OriginQuickActionEntry.DEFAULT_LIST)
  }

  companion object {
    private const val DELIMITER = "|"
    private const val PAGE_DELIMITER = "|"
    private const val PAGE_ID_SEP = "::"
    private const val ITEM_DELIMITER = ","
    private const val MAX_TRACKED_LAUNCH_APPS = 300
    private const val DEFAULT_ICON_SIZE_DP = 54f
    private const val DEFAULT_GLASS_OPACITY = 0.24f
    private const val DEFAULT_BLUR_INTENSITY = 0.75f
    private const val DEFAULT_BACKDROP_OPACITY = 0.80f
    private const val DEFAULT_SPECULAR_HIGHLIGHT_OPACITY = 0.75f
    private const val DEFAULT_CITY_NAME = "New Delhi"
    private const val DEFAULT_CITY_LAT = 28.6139
    private const val DEFAULT_CITY_LON = 77.2090

    private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
    private val KEY_DARK_THEME_DEFAULT_APPLIED = booleanPreferencesKey("dark_theme_default_applied_v1")
    private val KEY_BACKDROP_MODE = stringPreferencesKey("backdrop_mode")
    private val KEY_AURORA_BACKDROP_DEFAULT_V1 = booleanPreferencesKey("aurora_backdrop_default_v1")
    private val KEY_AURORA_PRESET = stringPreferencesKey("aurora_preset")
    private val KEY_AURORA_SPEED = floatPreferencesKey("aurora_speed")
    private val KEY_AURORA_GLOW_INTENSITY = floatPreferencesKey("aurora_glow_intensity")
    private val KEY_GRID_PRESET = stringPreferencesKey("grid_preset")
    private val KEY_ICON_SIZE_DP = floatPreferencesKey("icon_size_dp")
    private val KEY_ICON_STYLE_MODE = stringPreferencesKey("icon_style_mode")
    private val KEY_ICON_STYLE_LOCK = booleanPreferencesKey("icon_style_lock")
    private val KEY_LIQUID_GLASS_ICON_PACK_V1 = booleanPreferencesKey("liquid_glass_icon_pack_v1")
    private val KEY_GLASS_OPACITY = floatPreferencesKey("glass_opacity")
    private val KEY_BLUR_INTENSITY = floatPreferencesKey("blur_intensity")
    private val KEY_BACKDROP_OPACITY = floatPreferencesKey("backdrop_opacity")
    private val KEY_SPECULAR_HIGHLIGHT_OPACITY = floatPreferencesKey("specular_highlight_opacity")
    private val KEY_DOCK_PACKAGES = stringPreferencesKey("dock_packages")
    private val KEY_DOCK_INITIALIZED = booleanPreferencesKey("dock_initialized")
    private val KEY_HOME_PAGES_INITIALIZED = booleanPreferencesKey("home_pages_initialized_v1")
    private val KEY_HOME_LAYOUT_GOOGLE_V1 = booleanPreferencesKey("home_layout_google_v1")
    private val KEY_HOME_LAYOUT_VIVO_MINIMAL_V2 = booleanPreferencesKey("home_layout_vivo_minimal_v2")
    private val KEY_PINNED_PACKAGES = stringPreferencesKey("pinned_packages")
    private val KEY_EDITABLE_PAGES = stringPreferencesKey("editable_pages")
    private val KEY_EDITABLE_PAGE_ITEMS = stringPreferencesKey("editable_page_items_json")
    private val KEY_FOLDERS = stringPreferencesKey("home_folders_json")
    private val KEY_COLLAGE_PHOTOS = stringPreferencesKey("collage_photo_files")
    private val KEY_HERO_WIDGET_ORDER = stringPreferencesKey("hero_widget_order")
    private val KEY_RECENT_PACKAGES = stringPreferencesKey("recent_packages")
    private val KEY_DRAWER_SORT_MODE = stringPreferencesKey("drawer_sort_mode")
    private val KEY_APP_LAUNCH_COUNTS = stringPreferencesKey("app_launch_counts")
    private val KEY_SHOW_CLOCK_WIDGET = booleanPreferencesKey("show_clock_widget")
    private val KEY_SHOW_BATTERY_WIDGET = booleanPreferencesKey("show_battery_widget")
    private val KEY_SHOW_QUICK_STATS_WIDGET = booleanPreferencesKey("show_quick_stats_widget")
    private val KEY_SHOW_HEALTH_WIDGET = booleanPreferencesKey("show_health_widget")
    private val KEY_SHOW_MUSIC_WIDGET = booleanPreferencesKey("show_music_widget")
    private val KEY_WEATHER_PLACEMENT = stringPreferencesKey("weather_placement")
    private val KEY_WEATHER_WIDGET_SIZE = stringPreferencesKey("weather_widget_size")
    private val KEY_WEATHER_CITY_NAME = stringPreferencesKey("weather_city_name")
    private val KEY_WEATHER_LATITUDE = doublePreferencesKey("weather_latitude")
    private val KEY_WEATHER_LONGITUDE = doublePreferencesKey("weather_longitude")
    private val KEY_DOUBLE_TAP_ACTION = stringPreferencesKey("gesture_double_tap_action")
    private val KEY_SWIPE_UP_ACTION = stringPreferencesKey("gesture_swipe_up_action")
    private val KEY_TODAY_STACK_JSON = stringPreferencesKey("today_stack_json")
    private val KEY_PLACED_BUILTIN_WIDGETS_JSON = stringPreferencesKey("placed_builtin_widgets_json")
    private val KEY_PLACED_APP_WIDGETS_JSON = stringPreferencesKey("placed_app_widgets_json")
    private val KEY_NOTIFICATION_BADGE_STYLE = stringPreferencesKey("notification_badge_style")
    private val KEY_NOTIFICATION_BADGE_COLOR = stringPreferencesKey("notification_badge_color")
    private val KEY_NOTIFICATION_BADGE_SIZE = stringPreferencesKey("notification_badge_size")
    private val KEY_NOTIFICATION_BADGE_POSITION = stringPreferencesKey("notification_badge_position")
    private val KEY_ORIGIN_QUICK_ACTIONS_JSON = stringPreferencesKey("origin_quick_actions_json")
    private val KEY_QUICK_NOTES_JSON = stringPreferencesKey("quick_notes_json")
    private val KEY_ACTIVE_QUICK_NOTE_ID = stringPreferencesKey("active_quick_note_id")
    private val KEY_MONO_OS7_SETUP_DONE = booleanPreferencesKey("mono_os7_setup_done")
    private val KEY_MONO_OS7_LANGUAGE = stringPreferencesKey("mono_os7_language")
    private val KEY_MONO_OS7_REGION = stringPreferencesKey("mono_os7_region")
  }

  private fun encodeQuickNotes(notes: List<QuickNoteItem>): String {
    val arr = JSONArray()
    notes.forEach { note ->
      arr.put(
        JSONObject().apply {
          put("id", note.id)
          put("title", note.title.take(QuickNoteItem.MAX_TITLE_LENGTH))
          put("content", note.content.take(QuickNoteItem.MAX_CONTENT_LENGTH))
          put("isPinned", note.isPinned)
          put("updatedAtMillis", note.updatedAtMillis)
        },
      )
    }
    return arr.toString()
  }

  private fun decodeQuickNotes(raw: String?): List<QuickNoteItem> {
    if (raw.isNullOrBlank()) return listOf(QuickNoteItem.createDefault())
    val parsed =
      runCatching {
        val arr = JSONArray(raw)
        buildList {
          for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("id").trim()
            if (id.isEmpty()) continue
            add(
              QuickNoteItem(
                id = id,
                title = obj.optString("title", "").take(QuickNoteItem.MAX_TITLE_LENGTH),
                content = obj.optString("content", "").take(QuickNoteItem.MAX_CONTENT_LENGTH),
                isPinned = obj.optBoolean("isPinned", false),
                updatedAtMillis = obj.optLong("updatedAtMillis", 0L),
              ),
            )
          }
        }
      }.getOrDefault(emptyList())
    return parsed.ifEmpty { listOf(QuickNoteItem.createDefault()) }
  }
}
