package com.example.ui

import android.app.Application
import android.appwidget.AppWidgetProviderInfo
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.AppRepository
import com.example.data.AppWidgetRepository
import com.example.data.DeviceIntegrationsRepository
import com.example.data.HealthStepMonitor
import com.example.data.PageRemovalOutcome
import com.example.data.PhotoCollageStore
import com.example.data.PreferencesRepository
import com.example.data.QuickActionOutcome
import com.example.data.QuickActionSystemController
import com.example.data.SystemStatusMonitor
import com.example.data.WeatherRepository
import com.example.model.ActiveOverlay
import com.example.model.AppEntry
import com.example.model.AuroraPreset
import com.example.model.BackdropMode
import com.example.model.BuiltInWidgetCategory
import com.example.model.CityResult
import com.example.model.ContextMenuRequest
import com.example.model.DrawerSortMode
import com.example.model.DrawerTab
import com.example.model.ExternalWidgetProvider
import com.example.model.GestureAction
import com.example.model.GridPreset
import com.example.model.HealthState
import com.example.service.LauncherAccessibilityService
import com.example.service.MonoNotificationListenerService
import com.example.model.HomeQuickActionRequest
import com.example.model.HomeWidgetKind
import com.example.model.IconStyleMode
import com.example.model.LauncherToast
import com.example.model.LauncherUiState
import com.example.model.MonoCompanionApps
import com.example.model.NotificationBadgeColor
import com.example.model.NotificationBadgePosition
import com.example.model.NotificationBadgeSize
import com.example.model.NotificationBadgeStyle
import com.example.model.OriginQuickActionEntry
import com.example.model.OriginQuickActionKind
import com.example.model.ClearedQuickNoteBackup
import com.example.model.PlacedAppWidget
import com.example.model.PlacedBuiltInWidget
import com.example.model.QuickActionSource
import com.example.model.QuickNoteItem
import com.example.model.QuickNoteSyncState
import com.example.model.ThemeMode
import com.example.model.TodayStackCardKind
import com.example.model.WeatherPlacement
import com.example.model.WeatherWidgetSize
import com.example.model.WidgetPlacementTarget
import com.example.model.WidgetSizePreset
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
  val appWidgetRepository = AppWidgetRepository(appContext)
  private val quickActionController = QuickActionSystemController(appContext)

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
  private var quickNotesSaveJob: Job? = null
  private var quickNotesSavedIdleJob: Job? = null
  private var lastChargingState: Boolean? = null
  private var isIslandAutoExpanded: Boolean = false
  private var initialWeatherLoaded = false

  init {
    observeSettings()
    observeSystemStatus()
    observePackageChanges()
    observeNotificationAndMedia()
    refreshApps()
    refreshDefaultLauncherStatus()
    refreshHealthStatus()
    refreshIntegrationPermissions()
    observeQuickActionState()
  }

  private fun observeQuickActionState() {
    quickActionController.startListening()
    viewModelScope.launch {
      quickActionController.state.collect { snapshot ->
        _uiState.update { it.copy(quickActionState = snapshot) }
      }
    }
  }

  override fun onCleared() {
    quickActionController.stopListening()
    super.onCleared()
  }

  private fun observeNotificationAndMedia() {
    viewModelScope.launch {
      MonoNotificationListenerService.notificationCounts.collect { counts ->
        _uiState.update { it.copy(notificationCounts = counts) }
      }
    }
    viewModelScope.launch {
      MonoNotificationListenerService.activeMedia.collect { media ->
        _uiState.update { state ->
          state.copy(
            activeMedia = media,
            originIsland =
              if (media.hasSession) state.originIsland.copy(isMusicActive = media.isPlaying)
              else state.originIsland,
          )
        }
      }
    }
  }

  private fun observeSettings() {
    viewModelScope.launch {
      preferencesRepository.settingsFlow.collect { settings ->
        val previous = _uiState.value.settings
        _uiState.update { state ->
          val isFirstSettingsLoad = !state.hasLoadedSettings
          val nextState =
            state.copy(
              settings = settings,
              weather = state.weather.copy(cityName = settings.weatherCityName),
              hasLoadedSettings = true,
              isMonoOs7SetupVisible =
                if (isFirstSettingsLoad && !settings.hasCompletedMonoOs7Setup) {
                  true
                } else {
                  state.isMonoOs7SetupVisible
                },
              isMonoOs7SetupReplay =
                if (isFirstSettingsLoad && !settings.hasCompletedMonoOs7Setup) {
                  false
                } else {
                  state.isMonoOs7SetupReplay
                },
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
      val defaultDock =
        if (apps.isNotEmpty()) appRepository.pickDefaultDockPackages(apps) else emptyList()
      if (!_uiState.value.settings.dockInitialized && apps.isNotEmpty()) {
        preferencesRepository.initializeDefaultDockIfNeeded(defaultDock)
      } else if (apps.isNotEmpty()) {
        preferencesRepository.pruneMissingPackages(validPackages)
        preferencesRepository.reseedDockIfEmpty(defaultDock, validPackages)
      }

      if (apps.isNotEmpty()) {
        val googleDefaults = appRepository.pickDefaultGoogleFolderPackages(apps)
        val homeDefaults =
          appRepository.pickDefaultHomePackages(
            allApps = apps,
            dockPackages = defaultDock,
            maxCount = AppRepository.DEFAULT_ESSENTIAL_HOME_COUNT,
          )
        preferencesRepository.ensureDefaultGoogleLayoutPopulated(
          defaultDockPackages = defaultDock,
          defaultHomePackages = homeDefaults,
          googleFolderPackages = googleDefaults,
          validPackages = validPackages,
        )
        val activeDock =
          _uiState.value.settings.dockPackages.filter { it in validPackages }.ifEmpty { defaultDock }
        val fallbackHomeDefaults =
          appRepository.pickDefaultHomePackages(
            allApps = apps,
            dockPackages = activeDock,
            maxCount = AppRepository.DEFAULT_ESSENTIAL_HOME_COUNT,
          )
        preferencesRepository.ensureDefaultHomePagesPopulated(fallbackHomeDefaults, validPackages)
      }
    }
  }

  fun refreshDefaultLauncherStatus() {
    viewModelScope.launch {
      val (isDefault, gestureEnabled) =
        withContext(Dispatchers.IO) {
          appRepository.isDefaultLauncher() to
            LauncherAccessibilityService.isServiceEnabled(appContext)
        }
      _uiState.update { state ->
        state.copy(
          systemStatus =
            state.systemStatus.copy(
              isDefaultLauncher = isDefault,
              isGestureServiceEnabled = gestureEnabled,
            ),
        )
      }
    }
  }

  fun refreshClockAndStatus() {
    viewModelScope.launch {
      val (clock, isDefault, musicPlaying) =
        withContext(Dispatchers.IO) {
          Triple(
            SystemStatusMonitor.readClockSnapshot(appContext),
            appRepository.isDefaultLauncher(),
            appRepository.isMusicPlaying(),
          )
        }
      val gestureEnabled =
        withContext(Dispatchers.IO) {
          LauncherAccessibilityService.isServiceEnabled(appContext)
        }
      _uiState.update { state ->
        state.copy(
          systemStatus =
            state.systemStatus.copy(
              timeText = clock.timeText,
              periodText = clock.periodText,
              dateText = clock.dateText,
              isDefaultLauncher = isDefault,
              isGestureServiceEnabled = gestureEnabled,
            ),
          originIsland = state.originIsland.copy(isMusicActive = musicPlaying || state.activeMedia.isPlaying),
        )
      }
      refreshIntegrationPermissions()
      quickActionController.refreshState()
    }
  }

  // --- Origin Island Controls ---

  fun expandOriginIsland() {
    cancelIslandAutoCollapse()
    quickActionController.refreshState()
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
    if (!MonoNotificationListenerService.togglePlayPause()) {
      appRepository.toggleMediaPlayPause()
    }
    viewModelScope.launch {
      delay(160L)
      val musicPlaying =
        _uiState.value.activeMedia.isPlaying || appRepository.isMusicPlaying()
      _uiState.update { state ->
        state.copy(originIsland = state.originIsland.copy(isMusicActive = musicPlaying))
      }
    }
  }

  fun skipMediaNext() {
    MonoNotificationListenerService.skipToNext()
  }

  fun skipMediaPrevious() {
    MonoNotificationListenerService.skipToPrevious()
  }

  fun openCameraShortcut() {
    collapseOriginIsland()
    if (!appRepository.openCamera()) {
      showToast(appContext.getString(R.string.msg_app_not_available, "Camera"))
    }
  }

  fun performOriginQuickAction(kind: OriginQuickActionKind) {
    val outcome =
      when (kind) {
        OriginQuickActionKind.FLASHLIGHT -> quickActionController.toggleFlashlight()
        OriginQuickActionKind.DND -> quickActionController.toggleDnd()
        OriginQuickActionKind.WIFI -> quickActionController.openWifiPanel()
        OriginQuickActionKind.BLUETOOTH -> quickActionController.openBluetoothSettings()
        OriginQuickActionKind.RINGER -> quickActionController.cycleRingerMode()
        OriginQuickActionKind.AUTO_ROTATE -> quickActionController.toggleAutoRotate()
        OriginQuickActionKind.MOBILE_DATA -> quickActionController.openMobileDataPanel()
      }
    when (outcome) {
      QuickActionOutcome.Success -> Unit
      QuickActionOutcome.UnavailableFlash -> showToast(appContext.getString(R.string.island_toast_no_flash))
      QuickActionOutcome.TorchFailed -> showToast(appContext.getString(R.string.island_toast_torch_error))
      QuickActionOutcome.NeedsDndAccess -> showToast(appContext.getString(R.string.island_toast_grant_dnd))
      QuickActionOutcome.NeedsWriteSettings -> showToast(appContext.getString(R.string.island_toast_grant_write_settings))
      QuickActionOutcome.LaunchFailed -> showToast(appContext.getString(R.string.island_toast_settings_unavailable))
    }
  }

  fun toggleOriginQuickActionVisibility(kind: OriginQuickActionKind, enabled: Boolean) {
    val updated =
      OriginQuickActionEntry.normalized(_uiState.value.settings.originQuickActions).map { entry ->
        if (entry.kind == kind) entry.copy(enabled = enabled) else entry
      }
    viewModelScope.launch { preferencesRepository.setOriginQuickActions(updated) }
  }

  fun moveOriginQuickAction(fromIndex: Int, toIndex: Int) {
    val current = OriginQuickActionEntry.normalized(_uiState.value.settings.originQuickActions).toMutableList()
    if (fromIndex !in current.indices || toIndex !in current.indices || fromIndex == toIndex) return
    val moved = current.removeAt(fromIndex)
    current.add(toIndex, moved)
    viewModelScope.launch { preferencesRepository.setOriginQuickActions(current) }
  }

  fun resetOriginQuickActions() {
    viewModelScope.launch {
      preferencesRepository.setOriginQuickActions(OriginQuickActionEntry.DEFAULT_LIST)
    }
  }

  fun openDndAccessSettings() {
    if (!quickActionController.openDndAccessSettings()) {
      showToast(appContext.getString(R.string.island_toast_settings_unavailable))
    }
  }

  fun openWriteSettingsScreen() {
    if (!quickActionController.openWriteSettingsScreen()) {
      showToast(appContext.getString(R.string.island_toast_settings_unavailable))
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
    _uiState.update { state ->
      if (state.activeOverlay == ActiveOverlay.SEARCH_SPOTLIGHT) {
        state.copy(
          activeOverlay = ActiveOverlay.HOME,
          searchQuery = "",
          focusSearchOnDrawerOpen = false,
          contextMenu = null,
        )
      } else {
        state.copy(
          searchQuery = "",
          focusSearchOnDrawerOpen = false,
        )
      }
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

  fun setAuroraPreset(preset: AuroraPreset) {
    _uiState.update { state ->
      state.copy(
        settings =
          state.settings.copy(
            backdropMode = BackdropMode.AMBIENT_AURORA,
            auroraPreset = preset,
          ),
      )
    }
    viewModelScope.launch { preferencesRepository.setAuroraPreset(preset) }
  }

  fun setAuroraSpeed(speed: Float) {
    val safe = speed.coerceIn(AuroraPreset.MIN_SPEED, AuroraPreset.MAX_SPEED)
    _uiState.update { state ->
      state.copy(settings = state.settings.copy(auroraSpeed = safe))
    }
    viewModelScope.launch { preferencesRepository.setAuroraSpeed(safe) }
  }

  fun setAuroraGlowIntensity(intensity: Float) {
    val safe = intensity.coerceIn(AuroraPreset.MIN_GLOW_INTENSITY, AuroraPreset.MAX_GLOW_INTENSITY)
    _uiState.update { state ->
      state.copy(settings = state.settings.copy(auroraGlowIntensity = safe))
    }
    viewModelScope.launch { preferencesRepository.setAuroraGlowIntensity(safe) }
  }

  fun resetAuroraSettings() {
    _uiState.update { state ->
      state.copy(
        settings =
          state.settings.copy(
            backdropMode = BackdropMode.AMBIENT_AURORA,
            auroraPreset = AuroraPreset.MIDNIGHT_AURORA,
            auroraSpeed = AuroraPreset.DEFAULT_SPEED,
            auroraGlowIntensity = AuroraPreset.DEFAULT_GLOW_INTENSITY,
            blurIntensity = 0.75f,
          ),
      )
    }
    viewModelScope.launch { preferencesRepository.resetAuroraSettings() }
  }

  fun openWidgetPicker() {
    _uiState.update {
      it.copy(
        activeOverlay = ActiveOverlay.WIDGET_PICKER,
        contextMenu = null,
        homeQuickAction = null,
      )
    }
    loadExternalWidgetProviders()
  }

  fun closeWidgetPicker() {
    _uiState.update { it.copy(activeOverlay = ActiveOverlay.HOME, contextMenu = null) }
  }

  fun onWidgetHostStart() {
    appWidgetRepository.startListening()
  }

  fun onWidgetHostStop() {
    appWidgetRepository.stopListening()
  }

  fun loadExternalWidgetProviders() {
    if (_uiState.value.isLoadingExternalWidgets) return
    viewModelScope.launch {
      _uiState.update { it.copy(isLoadingExternalWidgets = true) }
      val groups = appWidgetRepository.loadInstalledProviderGroups()
      _uiState.update {
        it.copy(
          externalWidgetGroups = groups,
          isLoadingExternalWidgets = false,
        )
      }
    }
  }

  suspend fun loadExternalWidgetPreview(info: AppWidgetProviderInfo): ImageBitmap? =
    appWidgetRepository.loadPreviewBitmap(info)

  fun toggleTodayStackCard(kind: TodayStackCardKind, enabled: Boolean) {
    val updated =
      _uiState.value.settings.todayStack.map { entry ->
        if (entry.kind == kind) entry.copy(enabled = enabled) else entry
      }
    viewModelScope.launch {
      preferencesRepository.setTodayStackEntries(updated)
    }
  }

  fun moveTodayStackCard(fromIndex: Int, toIndex: Int) {
    val current = _uiState.value.settings.todayStack.toMutableList()
    if (fromIndex !in current.indices || toIndex !in current.indices || fromIndex == toIndex) return
    val moved = current.removeAt(fromIndex)
    current.add(toIndex, moved)
    viewModelScope.launch {
      preferencesRepository.setTodayStackEntries(current)
    }
  }

  fun addBuiltInWidget(
    category: BuiltInWidgetCategory,
    styleIndex: Int,
    styleTitle: String,
    placementTarget: WidgetPlacementTarget = WidgetPlacementTarget.TODAY,
  ) {
    val defaultSize =
      when {
        category == BuiltInWidgetCategory.RECORDER && styleIndex == 1 -> WidgetSizePreset.COMPACT
        category == BuiltInWidgetCategory.WEATHER && styleIndex == 2 -> WidgetSizePreset.COMPACT
        category == BuiltInWidgetCategory.NOTES && styleIndex == 2 -> WidgetSizePreset.COMPACT
        else -> WidgetSizePreset.MEDIUM
      }
    val widget =
      PlacedBuiltInWidget(
        id = "bi_${category.key}_${UUID.randomUUID().toString().take(8)}",
        category = category,
        styleIndex = styleIndex.coerceIn(0, category.styles.lastIndex),
        styleTitle = styleTitle.ifBlank { category.styles.first().title },
        placementTarget = placementTarget,
        sizePreset = defaultSize,
      )
    viewModelScope.launch {
      preferencesRepository.addPlacedBuiltInWidget(widget)
      val targetPage =
        if (placementTarget == WidgetPlacementTarget.TODAY) 0
        else _uiState.value.heroHomePagerIndex
      val targetLabel =
        appContext.getString(
          if (placementTarget == WidgetPlacementTarget.TODAY) R.string.widget_place_today
          else R.string.widget_place_home,
        )
      _uiState.update {
        it.copy(
          activeOverlay = ActiveOverlay.HOME,
          requestedHomePage = targetPage,
        )
      }
      showToast(appContext.getString(R.string.widget_added_to_target, category.title, targetLabel))
    }
  }

  fun removeBuiltInWidget(widgetId: String) {
    viewModelScope.launch {
      preferencesRepository.removePlacedBuiltInWidget(widgetId)
    }
  }

  fun resizeBuiltInWidget(widgetId: String, sizePreset: WidgetSizePreset) {
    viewModelScope.launch {
      preferencesRepository.updateBuiltInWidgetSize(widgetId, sizePreset)
    }
  }

  fun moveBuiltInWidgetTarget(widgetId: String, target: WidgetPlacementTarget) {
    val item = _uiState.value.settings.placedBuiltInWidgets.firstOrNull { it.id == widgetId }
    viewModelScope.launch {
      preferencesRepository.updateBuiltInWidgetTarget(widgetId, target)
      val label = item?.category?.title ?: "Widget"
      showToast(
        appContext.getString(
          if (target == WidgetPlacementTarget.HOME) R.string.widget_moved_to_home
          else R.string.widget_moved_to_today,
          label,
        ),
      )
    }
  }

  fun updateBuiltInNoteText(widgetId: String, noteText: String) {
    // Route legacy per-widget edits into the shared auto-synced Quick Notes store.
    updateActiveQuickNoteContent(noteText)
  }

  // ---- Shared Local Auto-Synced Quick Notes ----

  private fun currentSortedNotes(state: LauncherUiState = _uiState.value): List<QuickNoteItem> =
    state.quickNotesState.sortedNotes

  private fun activeQuickNoteOf(state: LauncherUiState = _uiState.value): QuickNoteItem =
    state.quickNotesState.activeNote

  private fun scheduleQuickNotesPersist(
    notes: List<QuickNoteItem>,
    activeNoteId: String,
    immediate: Boolean = false,
  ) {
    quickNotesSaveJob?.cancel()
    quickNotesSavedIdleJob?.cancel()
    _uiState.update { it.copy(quickNotesSyncState = QuickNoteSyncState.SAVING) }
    quickNotesSaveJob =
      viewModelScope.launch {
        if (!immediate) delay(240L)
        preferencesRepository.saveQuickNotes(notes, activeNoteId)
        _uiState.update { it.copy(quickNotesSyncState = QuickNoteSyncState.SAVED) }
        quickNotesSavedIdleJob =
          viewModelScope.launch {
            delay(2200L)
            _uiState.update { cur ->
              if (cur.quickNotesSyncState == QuickNoteSyncState.SAVED) {
                cur.copy(quickNotesSyncState = QuickNoteSyncState.IDLE)
              } else {
                cur
              }
            }
          }
      }
  }

  private fun flushQuickNotesNow() {
    val cur = _uiState.value
    if (quickNotesSaveJob?.isActive == true) {
      scheduleQuickNotesPersist(
        notes = cur.settings.quickNotes,
        activeNoteId = cur.settings.activeQuickNoteId,
        immediate = true,
      )
    }
  }

  fun updateActiveQuickNoteContent(content: String) {
    val clipped = content.take(QuickNoteItem.MAX_CONTENT_LENGTH)
    val now = System.currentTimeMillis()
    val state = _uiState.value
    val active = activeQuickNoteOf(state)
    if (active.content == clipped) return
    val baseNotes = currentSortedNotes(state)
    val updatedNotes =
      baseNotes.map { note ->
        if (note.id == active.id) note.copy(content = clipped, updatedAtMillis = now) else note
      }
    _uiState.update { cur ->
      cur.copy(
        settings =
          cur.settings.copy(
            quickNotes = updatedNotes,
            activeQuickNoteId = active.id,
          ),
        clearedQuickNoteBackup =
          if (cur.clearedQuickNoteBackup?.noteId == active.id && clipped.isNotEmpty()) null
          else cur.clearedQuickNoteBackup,
      )
    }
    scheduleQuickNotesPersist(updatedNotes, active.id, immediate = false)
  }

  fun updateActiveQuickNoteTitle(title: String) {
    val clipped = title.take(QuickNoteItem.MAX_TITLE_LENGTH)
    val now = System.currentTimeMillis()
    val state = _uiState.value
    val active = activeQuickNoteOf(state)
    if (active.title == clipped) return
    val updatedNotes =
      currentSortedNotes(state).map { note ->
        if (note.id == active.id) note.copy(title = clipped, updatedAtMillis = now) else note
      }
    _uiState.update { cur ->
      cur.copy(
        settings =
          cur.settings.copy(
            quickNotes = updatedNotes,
            activeQuickNoteId = active.id,
          ),
      )
    }
    scheduleQuickNotesPersist(updatedNotes, active.id, immediate = false)
  }

  fun selectQuickNote(noteId: String) {
    val notes = currentSortedNotes()
    val target = notes.firstOrNull { it.id == noteId } ?: return
    flushQuickNotesNow()
    _uiState.update { cur ->
      cur.copy(
        settings = cur.settings.copy(activeQuickNoteId = target.id),
      )
    }
    scheduleQuickNotesPersist(notes, target.id, immediate = true)
  }

  fun cycleNextQuickNote() {
    val notes = currentSortedNotes()
    if (notes.size <= 1) return
    val active = activeQuickNoteOf()
    val idx = notes.indexOfFirst { it.id == active.id }.coerceAtLeast(0)
    val next = notes[(idx + 1) % notes.size]
    selectQuickNote(next.id)
  }

  fun createQuickNote() {
    val current = currentSortedNotes()
    if (current.size >= QuickNoteItem.MAX_NOTES) {
      showToast(appContext.getString(R.string.quick_notes_limit_toast, QuickNoteItem.MAX_NOTES))
      return
    }
    flushQuickNotesNow()
    val created = QuickNoteItem.createNew(current.size + 1)
    val updated = QuickNoteItem.sortedPinnedFirst(listOf(created) + current)
    _uiState.update { cur ->
      cur.copy(
        settings =
          cur.settings.copy(
            quickNotes = updated,
            activeQuickNoteId = created.id,
          ),
        clearedQuickNoteBackup = null,
      )
    }
    scheduleQuickNotesPersist(updated, created.id, immediate = true)
  }

  fun togglePinQuickNote(noteId: String) {
    val current = currentSortedNotes()
    var nowPinned = false
    val updated =
      QuickNoteItem.sortedPinnedFirst(
        current.map { note ->
          if (note.id == noteId) {
            nowPinned = !note.isPinned
            note.copy(isPinned = nowPinned, updatedAtMillis = System.currentTimeMillis())
          } else {
            note
          }
        },
      )
    val activeId = _uiState.value.quickNotesState.activeNote.id
    _uiState.update { cur ->
      cur.copy(
        settings = cur.settings.copy(quickNotes = updated, activeQuickNoteId = activeId),
      )
    }
    scheduleQuickNotesPersist(updated, activeId, immediate = true)
    showToast(
      appContext.getString(
        if (nowPinned) R.string.quick_notes_pinned_toast else R.string.quick_notes_unpinned_toast,
      ),
    )
  }

  fun deleteQuickNote(noteId: String) {
    val current = currentSortedNotes()
    val remaining =
      current.filterNot { it.id == noteId }
        .ifEmpty { listOf(QuickNoteItem.createDefault()) }
    val nextActiveId =
      if (_uiState.value.quickNotesState.activeNote.id == noteId) remaining.first().id
      else _uiState.value.quickNotesState.activeNote.id
    _uiState.update { cur ->
      cur.copy(
        settings = cur.settings.copy(quickNotes = remaining, activeQuickNoteId = nextActiveId),
        clearedQuickNoteBackup =
          if (cur.clearedQuickNoteBackup?.noteId == noteId) null else cur.clearedQuickNoteBackup,
      )
    }
    scheduleQuickNotesPersist(remaining, nextActiveId, immediate = true)
    showToast(appContext.getString(R.string.quick_notes_deleted_toast))
  }

  fun clearActiveQuickNote() {
    val state = _uiState.value
    val active = activeQuickNoteOf(state)
    if (active.content.isEmpty() && active.title.isEmpty()) return
    val backup = ClearedQuickNoteBackup(noteId = active.id, title = active.title, content = active.content)
    val now = System.currentTimeMillis()
    val updated =
      currentSortedNotes(state).map { note ->
        if (note.id == active.id) note.copy(title = "", content = "", updatedAtMillis = now) else note
      }
    _uiState.update { cur ->
      cur.copy(
        settings = cur.settings.copy(quickNotes = updated, activeQuickNoteId = active.id),
        clearedQuickNoteBackup = backup,
      )
    }
    scheduleQuickNotesPersist(updated, active.id, immediate = true)
    showToast(appContext.getString(R.string.quick_notes_cleared_toast))
  }

  fun undoClearQuickNote() {
    val state = _uiState.value
    val backup = state.clearedQuickNoteBackup ?: return
    val now = System.currentTimeMillis()
    val updated =
      currentSortedNotes(state).map { note ->
        if (note.id == backup.noteId) {
          note.copy(title = backup.title, content = backup.content, updatedAtMillis = now)
        } else {
          note
        }
      }
    _uiState.update { cur ->
      cur.copy(
        settings = cur.settings.copy(quickNotes = updated, activeQuickNoteId = backup.noteId),
        clearedQuickNoteBackup = null,
      )
    }
    scheduleQuickNotesPersist(updated, backup.noteId, immediate = true)
  }

  fun copyActiveQuickNote() {
    val active = activeQuickNoteOf()
    val textToCopy =
      buildString {
        if (active.title.isNotBlank()) append(active.title.trim())
        if (active.content.isNotBlank()) {
          if (isNotEmpty()) append("\n")
          append(active.content)
        }
      }
    if (textToCopy.isBlank()) {
      showToast(appContext.getString(R.string.quick_notes_nothing_to_copy))
      return
    }
    runCatching {
      val clipboard = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
      clipboard.setPrimaryClip(ClipData.newPlainText(active.displayTitle, textToCopy))
    }.onSuccess {
      showToast(appContext.getString(R.string.quick_notes_copied_toast))
    }
  }

  fun appendVoiceTextToQuickNote(spoken: String) {
    val clean = spoken.trim()
    if (clean.isEmpty()) return
    val state = _uiState.value
    val active = activeQuickNoteOf(state)
    val merged =
      if (active.content.isBlank()) clean
      else if (active.content.endsWith("\n") || active.content.endsWith(" ")) "${active.content}$clean"
      else "${active.content}\n$clean"
    val clipped = merged.take(QuickNoteItem.MAX_CONTENT_LENGTH)
    val now = System.currentTimeMillis()
    val updated =
      currentSortedNotes(state).map { note ->
        if (note.id == active.id) note.copy(content = clipped, updatedAtMillis = now) else note
      }
    _uiState.update { cur ->
      cur.copy(
        settings = cur.settings.copy(quickNotes = updated, activeQuickNoteId = active.id),
        clearedQuickNoteBackup = null,
      )
    }
    scheduleQuickNotesPersist(updated, active.id, immediate = true)
    showToast(appContext.getString(R.string.quick_notes_voice_added_toast))
  }

  fun openQuickNotesEditor() {
    _uiState.update { it.copy(isQuickNotesEditorOpen = true) }
  }

  fun closeQuickNotesEditor() {
    flushQuickNotesNow()
    _uiState.update { it.copy(isQuickNotesEditorOpen = false) }
  }

  fun commitBoundAppWidget(
    appWidgetId: Int,
    provider: ExternalWidgetProvider,
    placementTarget: WidgetPlacementTarget = WidgetPlacementTarget.TODAY,
  ) {
    val placed =
      PlacedAppWidget(
        appWidgetId = appWidgetId,
        providerPackage = provider.packageName,
        providerClass = provider.component.className,
        label = provider.widgetLabel,
        minHeightDp = provider.minHeightDp.coerceIn(88, 360),
        placementTarget = placementTarget,
        sizePreset = WidgetSizePreset.MEDIUM,
      )
    viewModelScope.launch {
      preferencesRepository.addPlacedAppWidget(placed)
      val targetPage =
        if (placementTarget == WidgetPlacementTarget.TODAY) 0
        else _uiState.value.heroHomePagerIndex
      val targetLabel =
        appContext.getString(
          if (placementTarget == WidgetPlacementTarget.TODAY) R.string.widget_place_today
          else R.string.widget_place_home,
        )
      _uiState.update {
        it.copy(
          activeOverlay = ActiveOverlay.HOME,
          requestedHomePage = targetPage,
        )
      }
      showToast(appContext.getString(R.string.widget_added_to_target, provider.widgetLabel, targetLabel))
    }
  }

  fun resizeAppWidget(appWidgetId: Int, sizePreset: WidgetSizePreset) {
    viewModelScope.launch {
      preferencesRepository.updateAppWidgetSize(appWidgetId, sizePreset)
    }
  }

  fun moveAppWidgetTarget(appWidgetId: Int, target: WidgetPlacementTarget) {
    val item = _uiState.value.settings.placedAppWidgets.firstOrNull { it.appWidgetId == appWidgetId }
    viewModelScope.launch {
      preferencesRepository.updateAppWidgetTarget(appWidgetId, target)
      val label = item?.label ?: "Widget"
      showToast(
        appContext.getString(
          if (target == WidgetPlacementTarget.HOME) R.string.widget_moved_to_home
          else R.string.widget_moved_to_today,
          label,
        ),
      )
    }
  }

  fun removePlacedAppWidget(appWidgetId: Int) {
    appWidgetRepository.deleteWidgetId(appWidgetId)
    viewModelScope.launch {
      preferencesRepository.removePlacedAppWidget(appWidgetId)
    }
  }

  fun setNotificationBadgeStyle(style: NotificationBadgeStyle) {
    viewModelScope.launch { preferencesRepository.setNotificationBadgeStyle(style) }
  }

  fun setNotificationBadgeColor(color: NotificationBadgeColor) {
    viewModelScope.launch { preferencesRepository.setNotificationBadgeColor(color) }
  }

  fun setNotificationBadgeSize(size: NotificationBadgeSize) {
    viewModelScope.launch { preferencesRepository.setNotificationBadgeSize(size) }
  }

  fun setNotificationBadgePosition(position: NotificationBadgePosition) {
    viewModelScope.launch { preferencesRepository.setNotificationBadgePosition(position) }
  }

  fun createNotificationListenerSettingsIntent(): Intent =
    MonoNotificationListenerService.createSettingsIntent()

  fun refreshIntegrationPermissions() {
    viewModelScope.launch {
      val hasCal = DeviceIntegrationsRepository.hasCalendarPermission(appContext)
      val hasBt = DeviceIntegrationsRepository.hasBluetoothPermission(appContext)
      val notifEnabled = MonoNotificationListenerService.isEnabled(appContext)
      val events =
        if (hasCal) DeviceIntegrationsRepository.loadUpcomingCalendarEvents(appContext, limit = 3)
        else emptyList()
      val btDevices =
        if (hasBt) DeviceIntegrationsRepository.loadPairedBluetoothAccessories(appContext, limit = 2)
        else emptyList()
      _uiState.update { state ->
        state.copy(
          hasCalendarPermission = hasCal,
          hasBluetoothPermission = hasBt,
          isNotificationAccessEnabled = notifEnabled,
          upcomingEvents = events,
          bluetoothAccessories = btDevices,
        )
      }
    }
  }

  fun onCalendarPermissionResult(granted: Boolean) {
    refreshIntegrationPermissions()
    if (!granted) {
      showToast(appContext.getString(R.string.settings_calendar_access_off))
    }
  }

  fun onBluetoothPermissionResult(granted: Boolean) {
    refreshIntegrationPermissions()
    if (!granted) {
      showToast(appContext.getString(R.string.settings_bluetooth_access_off))
    }
  }

  fun notifyWidgetBindCancelled() {
    showToast(appContext.getString(R.string.widget_picker_bind_cancelled))
  }

  fun openCalendarApp() {
    val intent =
      Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_APP_CALENDAR)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    val opened = runCatching { appContext.startActivity(intent) }.isSuccess
    if (!opened) {
      val fallback =
        _uiState.value.allApps.firstOrNull {
          it.searchKey.contains("calendar") || it.packageName.contains("calendar")
        }
      if (fallback != null) {
        launchApp(fallback)
      } else {
        showToast(appContext.getString(R.string.msg_app_not_available, "Calendar"))
      }
    }
  }

  fun openVoiceRecorderApp() {
    val installedRecorder =
      _uiState.value.allApps.firstOrNull {
        it.searchKey.contains("recorder") ||
          it.searchKey.contains("voice memo") ||
          it.packageName.contains("recorder")
      }
    if (installedRecorder != null) {
      launchApp(installedRecorder)
      return
    }
    val intent =
      Intent(MediaStore.Audio.Media.RECORD_SOUND_ACTION).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    val opened = runCatching { appContext.startActivity(intent) }.isSuccess
    if (!opened) {
      showToast(appContext.getString(R.string.msg_app_not_available, "Recorder"))
    }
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

  fun openAppLibraryCategory(categoryName: String) {
    _uiState.update {
      it.copy(
        expandedLibraryCategoryName = categoryName,
        expandedFolderId = null,
        contextMenu = null,
        homeQuickAction = null,
      )
    }
  }

  fun closeAppLibraryCategory() {
    _uiState.update { it.copy(expandedLibraryCategoryName = null) }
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
        expandedLibraryCategoryName = null,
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
    _uiState.update {
      it.copy(
        searchQuery = query,
        pendingMonoAiFallbackQuery = null,
      )
    }
  }

  fun askMonoAiChat(prompt: String): Boolean {
    val trimmed = prompt.trim()
    if (trimmed.isEmpty()) return false
    val launched =
      appRepository.launchMonoAiChatWithPrompt(
        packageName = MonoCompanionApps.MONO_AI_CHAT_PACKAGE,
        prompt = trimmed,
      )
    if (launched) {
      _uiState.update { it.copy(pendingMonoAiFallbackQuery = null) }
      return true
    }
    _uiState.update { it.copy(pendingMonoAiFallbackQuery = trimmed) }
    showToast(appContext.getString(R.string.spotlight_mono_ai_missing_toast))
    return false
  }

  fun dismissMonoAiFallback() {
    _uiState.update { it.copy(pendingMonoAiFallbackQuery = null) }
  }

  fun submitWebSearch(query: String = _uiState.value.searchQuery) {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return
    _uiState.update { it.copy(pendingMonoAiFallbackQuery = null) }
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

  fun setBackdropOpacity(opacity: Float) {
    viewModelScope.launch { preferencesRepository.setBackdropOpacity(opacity) }
  }

  fun setSpecularHighlightOpacity(opacity: Float) {
    viewModelScope.launch { preferencesRepository.setSpecularHighlightOpacity(opacity) }
  }

  fun setDoubleTapAction(action: GestureAction) {
    viewModelScope.launch { preferencesRepository.setDoubleTapAction(action) }
  }

  fun setSwipeUpAction(action: GestureAction) {
    viewModelScope.launch { preferencesRepository.setSwipeUpAction(action) }
  }

  fun setDrawerSortMode(mode: DrawerSortMode) {
    _uiState.update { state -> state.copy(settings = state.settings.copy(drawerSortMode = mode)) }
    viewModelScope.launch { preferencesRepository.setDrawerSortMode(mode) }
  }

  fun resetGestureActions() {
    viewModelScope.launch {
      preferencesRepository.setDoubleTapAction(GestureAction.DEFAULT_DOUBLE_TAP)
      preferencesRepository.setSwipeUpAction(GestureAction.DEFAULT_SWIPE_UP)
    }
  }

  fun createAccessibilitySettingsIntent(): Intent =
    LauncherAccessibilityService.createAccessibilitySettingsIntent()

  fun performGestureAction(action: GestureAction, onOpenSearchSpotlight: () -> Unit) {
    when (action) {
      GestureAction.NONE -> Unit
      GestureAction.OPEN_APP_DRAWER -> openDrawer(focusSearch = false)
      GestureAction.OPEN_SEARCH -> onOpenSearchSpotlight()
      GestureAction.OPEN_SETTINGS -> openSettings()
      GestureAction.OPEN_CONTROL_SHEET -> openControlSheet()
      GestureAction.EXPAND_NOTIFICATIONS -> {
        if (!LauncherAccessibilityService.expandNotifications(appContext)) {
          showToast(appContext.getString(R.string.gesture_service_prompt_toast))
        }
      }
      GestureAction.LOCK_SCREEN -> {
        if (!LauncherAccessibilityService.lockScreen()) {
          showToast(appContext.getString(R.string.gesture_service_prompt_toast))
        }
      }
      GestureAction.OPEN_RECENTS -> {
        if (!LauncherAccessibilityService.openRecents()) {
          showToast(appContext.getString(R.string.gesture_service_prompt_toast))
        }
      }
    }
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

  fun renameFolder(folderId: String, newTitle: String, announce: Boolean = false) {
    val clean = newTitle.trim().ifEmpty { appContext.getString(R.string.folder_default_name) }.take(24)
    viewModelScope.launch {
      preferencesRepository.renameFolder(folderId, clean)
      if (announce) {
        showToast(appContext.getString(R.string.msg_folder_renamed, clean))
      }
    }
  }

  fun removeAppFromFolder(folderId: String, packageName: String) {
    val appLabel = _uiState.value.appsByPackage[packageName]?.label ?: "App"
    viewModelScope.launch {
      preferencesRepository.removeAppFromFolder(folderId, packageName)
      showToast(appContext.getString(R.string.msg_removed_from_folder, appLabel))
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

  // --- MonoOS 7 First-Time System Setup Wizard ---

  fun setMonoOs7Language(language: String) {
    _uiState.update { state ->
      state.copy(settings = state.settings.copy(monoOs7Language = language))
    }
    viewModelScope.launch {
      preferencesRepository.setMonoOs7Language(language)
    }
  }

  fun setMonoOs7Region(region: String) {
    _uiState.update { state ->
      state.copy(settings = state.settings.copy(monoOs7Region = region))
    }
    viewModelScope.launch {
      preferencesRepository.setMonoOs7Region(region)
    }
  }

  fun completeMonoOs7Setup() {
    _uiState.update { state ->
      state.copy(
        isMonoOs7SetupVisible = false,
        isMonoOs7SetupReplay = false,
        settings = state.settings.copy(hasCompletedMonoOs7Setup = true),
      )
    }
    viewModelScope.launch {
      preferencesRepository.setMonoOs7SetupCompleted(true)
    }
  }

  fun replayMonoOs7Setup() {
    _uiState.update { state ->
      state.copy(
        activeOverlay = ActiveOverlay.HOME,
        contextMenu = null,
        homeQuickAction = null,
        expandedFolderId = null,
        expandedLibraryCategoryName = null,
        folderPickerApp = null,
        isMonoOs7SetupVisible = true,
        isMonoOs7SetupReplay = true,
      )
    }
  }

  fun dismissMonoOs7SetupReplay() {
    _uiState.update { state ->
      state.copy(
        isMonoOs7SetupVisible = false,
        isMonoOs7SetupReplay = false,
      )
    }
  }

  fun isMonoAiChatInstalled(): Boolean =
    runCatching {
      appContext.packageManager.getLaunchIntentForPackage(MonoCompanionApps.MONO_AI_CHAT_PACKAGE) != null
    }.getOrDefault(false)

  fun openWifiPanelShortcut() {
    val launched =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        startSystemIntent(Intent(Settings.Panel.ACTION_WIFI))
      } else {
        false
      }
    if (!launched && !startSystemIntent(Intent(Settings.ACTION_WIFI_SETTINGS))) {
      startSystemIntent(Intent(Settings.ACTION_SETTINGS))
    }
  }

  fun openSecuritySettingsShortcut() {
    if (!startSystemIntent(Intent(Settings.ACTION_SECURITY_SETTINGS))) {
      startSystemIntent(Intent(Settings.ACTION_SETTINGS))
    }
  }

  fun openLocationSettingsShortcut() {
    if (!startSystemIntent(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))) {
      startSystemIntent(Intent(Settings.ACTION_SETTINGS))
    }
  }

  private fun startSystemIntent(intent: Intent): Boolean =
    runCatching {
      intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      appContext.startActivity(intent)
      true
    }.getOrDefault(false)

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
