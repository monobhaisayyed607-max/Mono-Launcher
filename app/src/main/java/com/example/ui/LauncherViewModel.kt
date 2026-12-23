package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.AppRepository
import com.example.data.HealthStepMonitor
import com.example.data.PageRemovalOutcome
import com.example.data.PhotoCollageStore
import com.example.data.PreferencesRepository
import com.example.data.SystemStatusMonitor
import com.example.data.WeatherRepository
import com.example.model.ActiveOverlay
import com.example.model.AppEntry
import com.example.model.BackdropMode
import com.example.model.CityResult
import com.example.model.ContextMenuRequest
import com.example.model.DrawerTab
import com.example.model.GridPreset
import com.example.model.HealthState
import com.example.model.HomeQuickActionRequest
import com.example.model.HomeWidgetKind
import com.example.model.IconStyleMode
import com.example.model.LauncherToast
import com.example.model.LauncherUiState
import com.example.model.QuickActionSource
import com.example.model.ThemeMode
import com.example.model.WeatherPlacement
import com.example.model.WeatherWidgetSize
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Coordinates installed app indexing, DataStore settings persistence, live system broadcasts,
 * overlay navigation state, and safe launcher intents for Mono Launcher.
 */
class LauncherViewModel(application: Application) : AndroidViewModel(application) {

  private val appContext = application.applicationContext
  private val appRepository = AppRepository(appContext)
  private val preferencesRepository = PreferencesRepository(appContext)
  private val weatherRepository = WeatherRepository(appContext)
  private val photoCollageStore = PhotoCollageStore(appContext)

  private val _uiState =
    MutableStateFlow(
      LauncherUiState(appVersionName = appRepository.getVersionName()),
    )
  val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

  private var toastCounter = 0L
  private var timerJob: Job? = null
  private var weatherJob: Job? = null
  private var citySearchJob: Job? = null
  private var healthJob: Job? = null
  private var islandAutoCollapseJob: Job? = null
  private var lastChargingState: Boolean? = null
  private var isIslandAutoExpanded: Boolean = false
  private var initialWeatherLoaded = false

  init {
    observeSettings()
    observeSystemStatus()
    observePackageChanges()
    refreshApps()
    refreshDefaultLauncherStatus()
    refreshHealthStatus()
  }

  private fun observeSettings() {
    viewModelScope.launch {
      preferencesRepository.settingsFlow.collect { settings ->
        val previous = _uiState.value.settings
        _uiState.update { state ->
          val nextState =
            state.copy(
              settings = settings,
              weather = state.weather.copy(cityName = settings.weatherCityName),
            )
          val categories =
            if (nextState.allApps.isNotEmpty() &&
              (previous.recentPackages != settings.recentPackages || nextState.appLibraryCategories.isEmpty())
            ) {
              appRepository.categorizeForAppLibrary(nextState.allApps, nextState.recentApps)
            } else {
              nextState.appLibraryCategories
            }
          val safeExpandedFolder =
            nextState.expandedFolderId?.takeIf { id -> settings.folders.any { it.id == id } }
          nextState.copy(
            appLibraryCategories = categories,
            expandedFolderId = safeExpandedFolder,
          )
        }
        if (previous.collagePhotoFiles != settings.collagePhotoFiles ||
          (_uiState.value.collageBitmaps.isEmpty() && settings.collagePhotoFiles.isNotEmpty())
        ) {
          refreshCollageBitmaps(settings.collagePhotoFiles)
        }
        val coordsChanged =
          previous.weatherLatitude != settings.weatherLatitude ||
            previous.weatherLongitude != settings.weatherLongitude
        if (!initialWeatherLoaded || coordsChanged) {
          initialWeatherLoaded = true
          refreshWeather(
            latitude = settings.weatherLatitude,
            longitude = settings.weatherLongitude,
            cityName = settings.weatherCityName,
          )
        }
      }
    }
  }

  private fun refreshCollageBitmaps(filenames: List<String>) {
    viewModelScope.launch {
      val bitmaps = photoCollageStore.loadThumbnails(filenames)
      _uiState.update { it.copy(collageBitmaps = bitmaps) }
    }
  }

  fun onCollagePhotosPicked(uris: List<Uri>) {
    if (uris.isEmpty()) return
    viewModelScope.launch {
      val current = _uiState.value.settings.collagePhotoFiles
      val updated = photoCollageStore.importPickedPhotos(uris, current)
      preferencesRepository.setCollagePhotoFiles(updated)
      refreshCollageBitmaps(updated)
      showToast(appContext.getString(R.string.msg_photos_updated))
    }
  }

  fun removeCollagePhoto(filename: String) {
    viewModelScope.launch {
      val updated = _uiState.value.settings.collagePhotoFiles.filterNot { it == filename }
      preferencesRepository.setCollagePhotoFiles(updated)
      photoCollageStore.deletePhoto(filename)
      refreshCollageBitmaps(updated)
    }
  }

  private fun observeSystemStatus() {
    viewModelScope.launch {
      SystemStatusMonitor.clockFlow(appContext).collect { clock ->
        _uiState.update { state ->
          state.copy(
            systemStatus =
              state.systemStatus.copy(
                timeText = clock.timeText,
                periodText = clock.periodText,
                dateText = clock.dateText,
              ),
          )
        }
      }
    }
    viewModelScope.launch {
      SystemStatusMonitor.batteryFlow(appContext).collect { battery ->
        val previousCharging = lastChargingState
        lastChargingState = battery.isCharging
        _uiState.update { state ->
          state.copy(
            systemStatus =
              state.systemStatus.copy(
                batteryPercent = battery.percent,
                isCharging = battery.isCharging,
              ),
          )
        }
        if (previousCharging != null && previousCharging != battery.isCharging) {
          triggerAutoExpandOriginIsland()
        }
      }
    }
  }

  private fun observePackageChanges() {
    viewModelScope.launch {
      SystemStatusMonitor.packageChangesFlow(appContext).collect {
        refreshApps(forceRefreshIcons = false)
      }
    }
  }

  fun refreshApps(forceRefreshIcons: Boolean = false) {
    viewModelScope.launch {
      val apps = appRepository.loadLaunchableApps(forceRefreshIcons = forceRefreshIcons)
      _uiState.update { state ->
        val next = state.copy(isLoadingApps = false, allApps = apps)
        next.copy(
          appLibraryCategories = appRepository.categorizeForAppLibrary(apps, next.recentApps),
        )
      }

      val validPackages = apps.mapTo(HashSet()) { it.packageName }
      if (!_uiState.value.settings.dockInitialized && apps.isNotEmpty()) {
        val defaults = appRepository.pickDefaultDockPackages(apps)
        preferencesRepository.initializeDefaultDockIfNeeded(defaults)
      } else if (apps.isNotEmpty()) {
        preferencesRepository.pruneMissingPackages(validPackages)
      }
    }
  }

  fun refreshDefaultLauncherStatus() {
    val isDefault = appRepository.isDefaultLauncher()
    _uiState.update { state ->
      state.copy(systemStatus = state.systemStatus.copy(isDefaultLauncher = isDefault))
    }
  }

  fun refreshClockAndStatus() {
    val clock = SystemStatusMonitor.readClockSnapshot(appContext)
    val isDefault = appRepository.isDefaultLauncher()
    val musicPlaying = appRepository.isMusicPlaying()
    _uiState.update { state ->
      state.copy(
        systemStatus =
          state.systemStatus.copy(
            timeText = clock.timeText,
            periodText = clock.periodText,
            dateText = clock.dateText,
            isDefaultLauncher = isDefault,
          ),
        originIsland = state.originIsland.copy(isMusicActive = musicPlaying),
      )
    }
  }

  // --- Origin Island Controls ---

  fun expandOriginIsland() {
    cancelIslandAutoCollapse()
    val musicPlaying = appRepository.isMusicPlaying()
    _uiState.update { state ->
      state.copy(
        contextMenu = null,
        originIsland =
          state.originIsland.copy(
            isExpanded = true,
            isMusicActive = musicPlaying,
            timerCompletedBadge = false,
          ),
      )
    }
  }

  fun collapseOriginIsland() {
    cancelIslandAutoCollapse()
    _uiState.update { state ->
      state.copy(originIsland = state.originIsland.copy(isExpanded = false))
    }
  }

  fun toggleOriginIsland() {
    if (_uiState.value.originIsland.isExpanded) collapseOriginIsland() else expandOriginIsland()
  }

  private fun cancelIslandAutoCollapse() {
    islandAutoCollapseJob?.cancel()
    islandAutoCollapseJob = null
    isIslandAutoExpanded = false
  }

  private fun triggerAutoExpandOriginIsland() {
    val snapshot = _uiState.value
    if (snapshot.activeOverlay != ActiveOverlay.HOME ||
      snapshot.isEditMode ||
      snapshot.expandedFolderId != null ||
      snapshot.folderPickerApp != null
    ) {
      return
    }
    if (snapshot.originIsland.isExpanded && !isIslandAutoExpanded) {
      return
    }
    islandAutoCollapseJob?.cancel()
    isIslandAutoExpanded = true
    _uiState.update { state ->
      state.copy(
        contextMenu = null,
        originIsland = state.originIsland.copy(isExpanded = true),
      )
    }
    islandAutoCollapseJob =
      viewModelScope.launch {
        delay(3200L)
        if (isIslandAutoExpanded) {
          isIslandAutoExpanded = false
          _uiState.update { state ->
            state.copy(originIsland = state.originIsland.copy(isExpanded = false))
          }
        }
      }
  }

  fun startFocusTimer(durationSeconds: Int) {
    cancelIslandAutoCollapse()
    timerJob?.cancel()
    val safeSeconds = durationSeconds.coerceAtLeast(10)
    _uiState.update { state ->
      state.copy(
        originIsland =
          state.originIsland.copy(
            timerTotalSeconds = safeSeconds,
            timerRemainingSeconds = safeSeconds,
            isTimerRunning = true,
            timerCompletedBadge = false,
          ),
      )
    }
    launchTimerCountdown()
  }

  fun toggleFocusTimerPause() {
    cancelIslandAutoCollapse()
    val island = _uiState.value.originIsland
    if (island.isTimerRunning) {
      timerJob?.cancel()
      _uiState.update { state ->
        state.copy(originIsland = state.originIsland.copy(isTimerRunning = false))
      }
    } else if (island.timerRemainingSeconds > 0) {
      _uiState.update { state ->
        state.copy(originIsland = state.originIsland.copy(isTimerRunning = true))
      }
      launchTimerCountdown()
    } else {
      startFocusTimer(island.timerTotalSeconds)
    }
  }

  fun resetFocusTimer() {
    cancelIslandAutoCollapse()
    timerJob?.cancel()
    _uiState.update { state ->
      state.copy(
        originIsland =
          state.originIsland.copy(
            timerRemainingSeconds = 0,
            isTimerRunning = false,
            timerCompletedBadge = false,
          ),
      )
    }
  }

  private fun launchTimerCountdown() {
    timerJob?.cancel()
    timerJob =
      viewModelScope.launch {
        while (_uiState.value.originIsland.isTimerRunning &&
          _uiState.value.originIsland.timerRemainingSeconds > 0
        ) {
          delay(1000L)
          var timerFinished = false
          _uiState.update { state ->
            val next = (state.originIsland.timerRemainingSeconds - 1).coerceAtLeast(0)
            if (next == 0) timerFinished = true
            state.copy(
              originIsland =
                state.originIsland.copy(
                  timerRemainingSeconds = next,
                  isTimerRunning = next > 0,
                  timerCompletedBadge = next == 0,
                ),
            )
          }
          if (timerFinished) {
            triggerAutoExpandOriginIsland()
          }
        }
      }
  }

  fun toggleMediaPlayback() {
    cancelIslandAutoCollapse()
    appRepository.toggleMediaPlayPause()
    viewModelScope.launch {
      delay(160L)
      val musicPlaying = appRepository.isMusicPlaying()
      _uiState.update { state ->
        state.copy(originIsland = state.originIsland.copy(isMusicActive = musicPlaying))
      }
    }
  }

  fun openCameraShortcut() {
    collapseOriginIsland()
    if (!appRepository.openCamera()) {
      showToast(appContext.getString(R.string.msg_app_not_available, "Camera"))
    }
  }

  // --- Live Weather & City Picker Controls ---

  fun refreshWeather(
    latitude: Double = _uiState.value.settings.weatherLatitude,
    longitude: Double = _uiState.value.settings.weatherLongitude,
    cityName: String = _uiState.value.settings.weatherCityName,
    showLoading: Boolean = true,
  ) {
    weatherJob?.cancel()
    weatherJob =
      viewModelScope.launch {
        if (showLoading) {
          _uiState.update { state ->
            state.copy(
              weather =
                state.weather.copy(
                  cityName = cityName,
                  isLoading = true,
                  errorMessage = null,
                ),
            )
          }
        }
        val result = weatherRepository.fetchCurrentWeather(latitude, longitude)
        result
          .onSuccess { payload ->
            _uiState.update { state ->
              state.copy(
                weather =
                  state.weather.copy(
                    cityName = cityName,
                    temperatureC = payload.temperatureC,
                    lowTempC = payload.lowTempC,
                    highTempC = payload.highTempC,
                    conditionLabel = payload.conditionLabel,
                    conditionKind = payload.conditionKind,
                    isDay = payload.isDay,
                    precipitationPercent = payload.precipitationPercent,
                    humidityPercent = payload.humidityPercent,
                    windSpeedKmh = payload.windSpeedKmh,
                    sunriseText = payload.sunriseText,
                    sunsetText = payload.sunsetText,
                    updatedTimeText = payload.updatedTimeText,
                    hourlyItems = payload.hourlyItems,
                    isLoading = false,
                    errorMessage = null,
                  ),
              )
            }
          }
          .onFailure {
            _uiState.update { state ->
              state.copy(
                weather =
                  state.weather.copy(
                    cityName = cityName,
                    isLoading = false,
                    errorMessage = appContext.getString(R.string.weather_offline_hint),
                  ),
              )
            }
          }
      }
  }

  fun openWeatherCityPicker() {
    _uiState.update { state ->
      state.copy(
        weather = state.weather.copy(showCityPicker = true, cityQuery = "", cityResults = emptyList()),
      )
    }
  }

  fun closeWeatherCityPicker() {
    citySearchJob?.cancel()
    _uiState.update { state ->
      state.copy(
        weather = state.weather.copy(showCityPicker = false, isSearchingCities = false),
      )
    }
  }

  fun updateWeatherCityQuery(query: String) {
    _uiState.update { state ->
      state.copy(weather = state.weather.copy(cityQuery = query))
    }
    citySearchJob?.cancel()
    if (query.trim().length < 2) {
      _uiState.update { state ->
        state.copy(weather = state.weather.copy(cityResults = emptyList(), isSearchingCities = false))
      }
      return
    }
    citySearchJob =
      viewModelScope.launch {
        delay(280L)
        _uiState.update { state ->
          state.copy(weather = state.weather.copy(isSearchingCities = true))
        }
        val results = weatherRepository.searchCities(query)
        _uiState.update { state ->
          state.copy(
            weather = state.weather.copy(cityResults = results, isSearchingCities = false),
          )
        }
      }
  }

  fun selectWeatherCity(city: CityResult) {
    closeWeatherCityPicker()
    viewModelScope.launch {
      preferencesRepository.setWeatherCity(city.name, city.latitude, city.longitude)
    }
    refreshWeather(city.latitude, city.longitude, city.name, showLoading = true)
  }

  fun useCurrentLocationForWeather() {
    viewModelScope.launch {
      val resolved = weatherRepository.resolveLastKnownCity()
      if (resolved == null) {
        showToast(appContext.getString(R.string.weather_location_unavailable))
        return@launch
      }
      closeWeatherCityPicker()
      preferencesRepository.setWeatherCity(
        resolved.cityName,
        resolved.latitude,
        resolved.longitude,
      )
      refreshWeather(
        resolved.latitude,
        resolved.longitude,
        resolved.cityName,
        showLoading = true,
      )
    }
  }

  fun onLocationPermissionResult(granted: Boolean) {
    if (granted) {
      useCurrentLocationForWeather()
    } else {
      showToast(appContext.getString(R.string.weather_location_denied))
    }
  }

  fun setWeatherPlacement(placement: WeatherPlacement, announceMove: Boolean = false) {
    viewModelScope.launch { preferencesRepository.setWeatherPlacement(placement) }
    if (announceMove) {
      val resId =
        when (placement) {
          WeatherPlacement.HERO -> R.string.weather_moved_to_hero
          WeatherPlacement.PINNED -> R.string.weather_moved_to_page
          WeatherPlacement.HIDDEN -> return
        }
      showToast(appContext.getString(resId))
    }
  }

  fun setWeatherWidgetSize(size: WeatherWidgetSize) {
    viewModelScope.launch { preferencesRepository.setWeatherWidgetSize(size) }
  }

  // --- Health Step Sensor Widget ---

  fun refreshHealthStatus() {
    val hasSensor = HealthStepMonitor.hasStepSensor(appContext)
    val granted = HealthStepMonitor.hasActivityPermission(appContext)
    _uiState.update { state ->
      state.copy(
        health =
          HealthState(
            stepsToday = state.health.stepsToday,
            hasSensor = hasSensor,
            permissionGranted = granted,
          ),
      )
    }
    healthJob?.cancel()
    if (hasSensor && granted) {
      healthJob =
        viewModelScope.launch {
          HealthStepMonitor.stepsFlow(appContext).collect { steps ->
            _uiState.update { state ->
              state.copy(health = state.health.copy(stepsToday = steps))
            }
          }
        }
    }
  }

  fun onActivityPermissionResult(granted: Boolean) {
    refreshHealthStatus()
    if (granted) {
      viewModelScope.launch { preferencesRepository.setShowHealthWidget(true) }
    }
  }

  // --- Overlay Navigation ---

  fun openSearchSpotlight() {
    _uiState.update {
      it.copy(
        activeOverlay = ActiveOverlay.SEARCH_SPOTLIGHT,
        focusSearchOnDrawerOpen = true,
        contextMenu = null,
      )
    }
  }

  fun closeSearchSpotlight() {
    _uiState.update {
      it.copy(
        activeOverlay = ActiveOverlay.HOME,
        searchQuery = "",
        focusSearchOnDrawerOpen = false,
        contextMenu = null,
      )
    }
  }

  fun openDrawer(focusSearch: Boolean = false, initialTab: DrawerTab = DrawerTab.APPS) {
    _uiState.update {
      it.copy(
        activeOverlay = ActiveOverlay.DRAWER,
        drawerTab = initialTab,
        focusSearchOnDrawerOpen = focusSearch,
        contextMenu = null,
      )
    }
  }

  fun selectDrawerTab(tab: DrawerTab) {
    _uiState.update { it.copy(drawerTab = tab) }
  }

  fun closeDrawer() {
    _uiState.update {
      it.copy(
        activeOverlay = ActiveOverlay.HOME,
        searchQuery = "",
        focusSearchOnDrawerOpen = false,
        contextMenu = null,
      )
    }
  }

  fun consumeSearchFocusRequest() {
    _uiState.update { it.copy(focusSearchOnDrawerOpen = false) }
  }

  fun openControlSheet() {
    _uiState.update {
      it.copy(
        activeOverlay = ActiveOverlay.CONTROL_SHEET,
        contextMenu = null,
        homeQuickAction = null,
      )
    }
  }

  fun closeControlSheet() {
    _uiState.update { it.copy(activeOverlay = ActiveOverlay.HOME, contextMenu = null) }
  }

  fun openWallpapersSheet() {
    _uiState.update {
      it.copy(
        activeOverlay = ActiveOverlay.WALLPAPERS_SHEET,
        contextMenu = null,
        homeQuickAction = null,
      )
    }
  }

  fun openSystemStyleSheet() {
    _uiState.update {
      it.copy(
        activeOverlay = ActiveOverlay.SYSTEM_STYLE_SHEET,
        contextMenu = null,
        homeQuickAction = null,
      )
    }
  }

  fun closeInlineSheet() {
    _uiState.update { it.copy(activeOverlay = ActiveOverlay.HOME, contextMenu = null) }
  }

  fun openSystemWallpaperPicker() {
    if (!appRepository.openSystemWallpaperPicker()) {
      showToast(appContext.getString(R.string.msg_wallpaper_picker_unavailable))
    }
  }

  fun openWidgetPicker() {
    _uiState.update {
      it.copy(
        activeOverlay = ActiveOverlay.WIDGET_PICKER,
        contextMenu = null,
        homeQuickAction = null,
      )
    }
  }

  fun closeWidgetPicker() {
    _uiState.update { it.copy(activeOverlay = ActiveOverlay.HOME, contextMenu = null) }
  }

  fun openSettings() {
    refreshDefaultLauncherStatus()
    _uiState.update {
      it.copy(
        activeOverlay = ActiveOverlay.SETTINGS,
        contextMenu = null,
        homeQuickAction = null,
      )
    }
  }

  fun closeSettings() {
    _uiState.update { it.copy(activeOverlay = ActiveOverlay.HOME, contextMenu = null) }
  }

  // --- Home Screen Edit Mode & Page Management ---

  fun enterEditMode() {
    _uiState.update {
      it.copy(
        isEditMode = true,
        activeOverlay = ActiveOverlay.HOME,
        contextMenu = null,
        homeQuickAction = null,
        originIsland = it.originIsland.copy(isExpanded = false),
      )
    }
  }

  fun exitEditMode(targetPageIndex: Int? = null) {
    _uiState.update { state ->
      val minPage = state.heroHomePagerIndex
      val maxPage = state.heroHomePagerIndex + state.resolvedEditablePages.size
      val requested = targetPageIndex?.coerceIn(minPage, maxPage)
      state.copy(
        isEditMode = false,
        activeOverlay = ActiveOverlay.HOME,
        requestedHomePage = requested ?: state.requestedHomePage,
      )
    }
  }

  fun addEditablePage() {
    viewModelScope.launch {
      val added = preferencesRepository.addEditablePage()
      if (added) {
        showToast(appContext.getString(R.string.msg_page_added))
      } else {
        showToast(appContext.getString(R.string.msg_page_limit_reached))
      }
    }
  }

  fun removeEditablePage(pageId: String) {
    viewModelScope.launch {
      val outcome = preferencesRepository.removeEditablePage(pageId)
      val msgRes =
        when (outcome) {
          PageRemovalOutcome.MERGED -> R.string.msg_page_removed_merged
          PageRemovalOutcome.UNPINNED_LAST -> R.string.msg_page_removed_unpinned
          PageRemovalOutcome.REMOVED_EMPTY -> R.string.msg_page_removed
        }
      showToast(appContext.getString(msgRes))
    }
  }

  fun reorderEditablePage(fromIndex: Int, toIndex: Int) {
    viewModelScope.launch {
      preferencesRepository.reorderEditablePage(fromIndex, toIndex)
    }
  }

  fun returnHomeToHeroPage() {
    _uiState.update {
      it.copy(
        activeOverlay = ActiveOverlay.HOME,
        isEditMode = false,
        searchQuery = "",
        focusSearchOnDrawerOpen = false,
        contextMenu = null,
        homeQuickAction = null,
        expandedFolderId = null,
        folderPickerApp = null,
        requestedHomePage = it.heroHomePagerIndex,
      )
    }
  }

  fun consumeRequestedHomePage() {
    _uiState.update { it.copy(requestedHomePage = null) }
  }

  // --- Search ---

  fun updateSearchQuery(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun submitWebSearch(query: String = _uiState.value.searchQuery) {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return
    val launched = appRepository.searchWeb(trimmed)
    if (!launched) {
      showToast(appContext.getString(R.string.msg_no_browser))
    } else {
      closeDrawer()
    }
  }

  // --- Context Menu & Floating Quick Action Pill ---

  fun showContextMenu(app: AppEntry, source: String) {
    _uiState.update {
      it.copy(
        contextMenu = ContextMenuRequest(app = app, anchorSource = source),
        homeQuickAction = null,
      )
    }
  }

  fun dismissContextMenu() {
    _uiState.update { it.copy(contextMenu = null) }
  }

  fun showHomeQuickAction(request: HomeQuickActionRequest) {
    _uiState.update {
      it.copy(
        homeQuickAction = request,
        contextMenu = null,
        originIsland = it.originIsland.copy(isExpanded = false),
      )
    }
  }

  fun dismissHomeQuickAction() {
    _uiState.update { it.copy(homeQuickAction = null) }
  }

  fun removeQuickActionTarget(request: HomeQuickActionRequest) {
    dismissHomeQuickAction()
    when (request.source) {
      QuickActionSource.HOME_GRID -> {
        val app = request.app ?: return
        viewModelScope.launch {
          preferencesRepository.unpinFromHome(app.packageName)
          showToast(appContext.getString(R.string.msg_unpinned_from_home, app.label))
        }
      }
      QuickActionSource.DOCK -> {
        val app = request.app ?: return
        viewModelScope.launch {
          preferencesRepository.removeFromDock(app.packageName)
          showToast(appContext.getString(R.string.msg_removed_from_dock, app.label))
        }
      }
      QuickActionSource.WIDGET -> {
        val kind = request.widgetKind ?: return
        removeWidget(kind)
      }
    }
  }

  fun removeWidget(kind: HomeWidgetKind) {
    val labelRes =
      when (kind) {
        HomeWidgetKind.CLOCK -> R.string.widget_quick_clock
        HomeWidgetKind.WEATHER -> R.string.widget_quick_weather
        HomeWidgetKind.HEALTH -> R.string.widget_quick_health
        HomeWidgetKind.MUSIC -> R.string.widget_quick_music
        HomeWidgetKind.QUICK_STATS -> R.string.widget_quick_stats
      }
    viewModelScope.launch {
      when (kind) {
        HomeWidgetKind.CLOCK -> preferencesRepository.setShowClockWidget(false)
        HomeWidgetKind.WEATHER -> preferencesRepository.setWeatherPlacement(WeatherPlacement.HIDDEN)
        HomeWidgetKind.HEALTH -> preferencesRepository.setShowHealthWidget(false)
        HomeWidgetKind.MUSIC -> preferencesRepository.setShowMusicWidget(false)
        HomeWidgetKind.QUICK_STATS -> preferencesRepository.setShowQuickStatsWidget(false)
      }
      showToast(
        appContext.getString(R.string.widget_removed_format, appContext.getString(labelRes)),
      )
    }
  }

  fun toggleWeatherWidgetSize() {
    dismissHomeQuickAction()
    val next =
      if (_uiState.value.settings.weatherWidgetSize == WeatherWidgetSize.WIDE) {
        WeatherWidgetSize.COMPACT
      } else {
        WeatherWidgetSize.WIDE
      }
    viewModelScope.launch {
      preferencesRepository.setWeatherWidgetSize(next)
      showToast(
        appContext.getString(
          if (next == WeatherWidgetSize.COMPACT) R.string.widget_resized_compact
          else R.string.widget_resized_wide,
        ),
      )
    }
  }

  // --- App Actions ---

  fun launchApp(app: AppEntry): Boolean {
    dismissContextMenu()
    val launched = appRepository.launchApp(app)
    if (!launched) {
      showToast(appContext.getString(R.string.msg_app_not_available, app.label))
      return false
    }
    viewModelScope.launch { preferencesRepository.recordRecentApp(app.packageName) }
    if (_uiState.value.activeOverlay == ActiveOverlay.DRAWER ||
      _uiState.value.activeOverlay == ActiveOverlay.SEARCH_SPOTLIGHT
    ) {
      _uiState.update {
        it.copy(
          activeOverlay = ActiveOverlay.HOME,
          searchQuery = "",
          focusSearchOnDrawerOpen = false,
        )
      }
    }
    return true
  }

  fun openAppInfo(app: AppEntry) {
    dismissContextMenu()
    if (!appRepository.openAppInfo(app.packageName)) {
      showToast(appContext.getString(R.string.msg_app_not_available, app.label))
    }
  }

  fun requestUninstall(app: AppEntry) {
    dismissContextMenu()
    if (!app.canUninstall) {
      showToast(appContext.getString(R.string.msg_uninstall_unavailable))
      return
    }
    if (!appRepository.requestUninstall(app.packageName)) {
      showToast(appContext.getString(R.string.msg_uninstall_unavailable))
    }
  }

  fun toggleDockMembership(app: AppEntry) {
    dismissContextMenu()
    val inDock = app.packageName in _uiState.value.settings.dockPackages
    viewModelScope.launch {
      if (inDock) {
        preferencesRepository.removeFromDock(app.packageName)
        showToast(appContext.getString(R.string.msg_removed_from_dock, app.label))
      } else {
        val added = preferencesRepository.addToDock(app.packageName)
        if (added) {
          showToast(appContext.getString(R.string.msg_added_to_dock, app.label))
        } else {
          showToast(appContext.getString(R.string.msg_dock_full))
        }
      }
    }
  }

  fun togglePinnedMembership(app: AppEntry) {
    dismissContextMenu()
    val isPinned = app.packageName in _uiState.value.settings.pinnedPackages
    viewModelScope.launch {
      if (isPinned) {
        preferencesRepository.unpinFromHome(app.packageName)
        showToast(appContext.getString(R.string.msg_unpinned_from_home, app.label))
      } else {
        preferencesRepository.pinToHome(app.packageName)
        showToast(appContext.getString(R.string.msg_pinned_to_home, app.label))
      }
    }
  }

  // --- Settings Actions ---

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
  }

  fun setBackdropMode(mode: BackdropMode) {
    viewModelScope.launch { preferencesRepository.setBackdropMode(mode) }
  }

  fun setGridPreset(preset: GridPreset) {
    viewModelScope.launch { preferencesRepository.setGridPreset(preset) }
  }

  fun setIconSizeDp(sizeDp: Float) {
    viewModelScope.launch { preferencesRepository.setIconSizeDp(sizeDp) }
  }

  fun setIconStyleMode(mode: IconStyleMode) {
    viewModelScope.launch { preferencesRepository.setIconStyleMode(mode) }
  }

  fun setIconStyleLock(locked: Boolean) {
    viewModelScope.launch { preferencesRepository.setIconStyleLock(locked) }
  }

  fun setGlassOpacity(opacity: Float) {
    viewModelScope.launch { preferencesRepository.setGlassOpacity(opacity) }
  }

  fun setBlurIntensity(intensity: Float) {
    viewModelScope.launch { preferencesRepository.setBlurIntensity(intensity) }
  }

  fun setShowClockWidget(show: Boolean) {
    viewModelScope.launch { preferencesRepository.setShowClockWidget(show) }
  }

  fun setShowBatteryWidget(show: Boolean) {
    viewModelScope.launch { preferencesRepository.setShowBatteryWidget(show) }
  }

  fun setShowQuickStatsWidget(show: Boolean) {
    viewModelScope.launch { preferencesRepository.setShowQuickStatsWidget(show) }
  }

  fun setShowHealthWidget(show: Boolean) {
    viewModelScope.launch { preferencesRepository.setShowHealthWidget(show) }
    if (show) refreshHealthStatus()
  }

  fun setShowMusicWidget(show: Boolean) {
    viewModelScope.launch { preferencesRepository.setShowMusicWidget(show) }
  }

  fun movePinnedApp(packageName: String, targetIndexInAllPinned: Int) {
    viewModelScope.launch {
      preferencesRepository.movePinnedApp(packageName, targetIndexInAllPinned)
    }
  }

  fun movePinnedAppBetweenPages(
    packageName: String,
    targetPageIndex: Int,
    targetLocalIndex: Int,
    announcePageNumber: Int? = null,
  ) {
    viewModelScope.launch {
      preferencesRepository.movePinnedAppBetweenPages(packageName, targetPageIndex, targetLocalIndex)
      if (announcePageNumber != null) {
        showToast(appContext.getString(R.string.msg_moved_to_page, announcePageNumber))
      }
    }
  }

  fun reorderDockApp(packageName: String, targetDockIndex: Int) {
    viewModelScope.launch {
      preferencesRepository.reorderDockPackages(packageName, targetDockIndex)
    }
  }

  fun moveDockAppToPinnedPage(
    app: AppEntry,
    targetPageIndex: Int,
    targetLocalIndex: Int,
    announcePageNumber: Int,
  ) {
    viewModelScope.launch {
      preferencesRepository.moveDockAppToPinnedPage(app.packageName, targetPageIndex, targetLocalIndex)
      showToast(appContext.getString(R.string.msg_moved_to_page, announcePageNumber))
    }
  }

  fun movePinnedAppToDock(app: AppEntry, targetDockIndex: Int) {
    viewModelScope.launch {
      val moved = preferencesRepository.movePinnedAppToDock(app.packageName, targetDockIndex)
      if (moved) {
        showToast(appContext.getString(R.string.msg_moved_to_dock, app.label))
      } else {
        showToast(appContext.getString(R.string.msg_dock_full))
      }
    }
  }

  fun reorderHeroWidgets(newOrder: List<HomeWidgetKind>) {
    viewModelScope.launch {
      preferencesRepository.setHeroWidgetOrder(newOrder)
    }
  }

  // --- Liquid Glass App Folders ---

  fun moveWorkspaceItemBetweenPages(
    token: String,
    targetPageIndex: Int,
    targetLocalIndex: Int,
    announcePageNumber: Int? = null,
  ) {
    viewModelScope.launch {
      preferencesRepository.moveItemBetweenPages(token, targetPageIndex, targetLocalIndex)
      if (announcePageNumber != null) {
        showToast(appContext.getString(R.string.msg_moved_to_page, announcePageNumber))
      }
    }
  }

  fun mergeAppsIntoFolder(
    draggedApp: AppEntry,
    targetApp: AppEntry,
    fromDock: Boolean,
  ) {
    val suggestedTitle = suggestFolderTitle(draggedApp, targetApp)
    viewModelScope.launch {
      val createdId =
        preferencesRepository.createFolderFromApps(
          draggedPackage = draggedApp.packageName,
          targetPackage = targetApp.packageName,
          title = suggestedTitle,
          fromDock = fromDock,
        )
      if (createdId != null) {
        showToast(appContext.getString(R.string.msg_folder_created, suggestedTitle))
      }
    }
  }

  fun dropAppIntoFolder(folderId: String, app: AppEntry, fromDock: Boolean = false) {
    val folderTitle = _uiState.value.foldersById[folderId]?.title ?: appContext.getString(R.string.folder_default_name)
    viewModelScope.launch {
      val added = preferencesRepository.addAppToFolder(folderId, app.packageName, fromDock)
      if (added) {
        showToast(appContext.getString(R.string.msg_added_to_folder, app.label, folderTitle))
      }
    }
  }

  fun openExpandedFolder(folderId: String) {
    _uiState.update {
      it.copy(
        expandedFolderId = folderId,
        homeQuickAction = null,
        contextMenu = null,
        originIsland = it.originIsland.copy(isExpanded = false),
      )
    }
  }

  fun closeExpandedFolder() {
    _uiState.update { it.copy(expandedFolderId = null) }
  }

  fun openFolderPickerForApp(app: AppEntry) {
    dismissHomeQuickAction()
    _uiState.update { it.copy(folderPickerApp = app) }
  }

  fun closeFolderPicker() {
    _uiState.update { it.copy(folderPickerApp = null) }
  }

  fun createFolderForPickerApp(app: AppEntry, title: String) {
    val cleanTitle = title.trim().ifEmpty { appContext.getString(R.string.folder_default_name) }
    closeFolderPicker()
    viewModelScope.launch {
      val createdId = preferencesRepository.createFolderWithApp(app.packageName, cleanTitle)
      if (createdId != null) {
        showToast(appContext.getString(R.string.msg_folder_created, cleanTitle))
      }
    }
  }

  fun addPickerAppToFolder(app: AppEntry, folderId: String) {
    closeFolderPicker()
    dropAppIntoFolder(folderId, app, fromDock = app.packageName in _uiState.value.settings.dockPackages)
  }

  fun renameFolder(folderId: String, newTitle: String) {
    viewModelScope.launch {
      preferencesRepository.renameFolder(folderId, newTitle)
    }
  }

  fun removeAppFromFolder(folderId: String, packageName: String) {
    viewModelScope.launch {
      preferencesRepository.removeAppFromFolder(folderId, packageName)
      showToast(appContext.getString(R.string.msg_removed_from_folder))
    }
  }

  fun dissolveFolder(folderId: String) {
    closeExpandedFolder()
    viewModelScope.launch {
      preferencesRepository.dissolveFolder(folderId)
      showToast(appContext.getString(R.string.msg_folder_ungrouped))
    }
  }

  private fun suggestFolderTitle(a: AppEntry, b: AppEntry): String {
    val categories = _uiState.value.appLibraryCategories
    for (cat in categories) {
      if (cat.name == "Recent") continue
      val hasA = cat.apps.any { it.packageName == a.packageName }
      val hasB = cat.apps.any { it.packageName == b.packageName }
      if (hasA && hasB) return cat.name
    }
    return appContext.getString(R.string.folder_default_name)
  }

  fun createDefaultLauncherRequestIntent(): Intent = appRepository.createDefaultLauncherIntent()

  fun createFallbackHomeSettingsIntent(): Intent = appRepository.createFallbackHomeSettingsIntent()

  fun openCompanionApp(packageName: String, displayName: String) {
    if (!appRepository.openCompanionAppOrStore(packageName)) {
      showToast(appContext.getString(R.string.msg_app_not_available, displayName))
    }
  }

  fun dismissToast() {
    _uiState.update { it.copy(toast = null) }
  }

  private fun showToast(message: String) {
    val id = ++toastCounter
    _uiState.update { it.copy(toast = LauncherToast(id = id, message = message)) }
    viewModelScope.launch {
      delay(2600L)
      if (_uiState.value.toast?.id == id) {
        _uiState.update { it.copy(toast = null) }
      }
    }
  }
}
