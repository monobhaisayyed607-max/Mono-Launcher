package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.WindowManager
import android.widget.Toast
import java.util.Locale
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.PhotoCollageStore
import com.example.model.ActiveOverlay
import com.example.model.AppEntry
import com.example.model.BackdropMode
import com.example.model.MonoCompanionApps
import com.example.ui.LauncherViewModel
import com.example.ui.components.AmbientAuroraBackdrop
import com.example.ui.components.AppLaunchMorphOverlay
import com.example.ui.components.AppLaunchVisual
import com.example.ui.components.ExpandedFolderOverlay
import com.example.ui.components.FolderPickerOverlay
import com.example.ui.components.HomeQuickActionPillOverlay
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MonoMotion
import com.example.ui.components.OriginIslandHost
import com.example.ui.components.WeatherCityPickerOverlay
import com.example.ui.screens.AppContextMenuOverlay
import com.example.ui.screens.AppDrawerOverlay
import com.example.ui.screens.ControlSheetOverlay
import com.example.ui.screens.HomeEditModeOverlay
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SearchSpotlightOverlay
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SystemStyleSheetOverlay
import com.example.ui.screens.WallpapersSheetOverlay
import com.example.ui.screens.WidgetPickerOverlay
import com.example.ui.theme.MonoGlass
import com.example.ui.theme.MonoLauncherTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

  private val viewModel: LauncherViewModel by viewModels()
  private var returnSignal by mutableIntStateOf(0)
  private var awaitingAppReturn: Boolean = false
  private var appliedBlurRadiusPx: Int = -1

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
    )

    setContent {
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      val scope = rememberCoroutineScope()

      // Interruptible 120Hz Animatables for App Open/Close Morph and One-Swipe Search Drawer.
      val launchProgress = remember { Animatable(0f) }
      var launchVisual by remember { mutableStateOf<AppLaunchVisual?>(null) }
      var launchJob by remember { mutableStateOf<Job?>(null) }

      val spotlightProgress = remember { Animatable(0f) }
      var isDraggingSpotlight by remember { mutableStateOf(false) }
      var dragSpotlightProgress by remember { mutableFloatStateOf(0f) }
      var isSpotlightSettledOpen by remember { mutableStateOf(false) }
      var isSpotlightOpening by remember { mutableStateOf(false) }
      var currentHomePage by remember { mutableIntStateOf(1) }
      val effectiveSpotlightProgress =
        if (isDraggingSpotlight) dragSpotlightProgress else spotlightProgress.value

      // Reverse the elastic app-launch morph smoothly back into the source icon upon returning.
      LaunchedEffect(returnSignal) {
        if (returnSignal > 0 && launchVisual != null) {
          launchJob?.cancel()
          launchProgress.snapTo(1.0f)
          launchProgress.animateTo(
            targetValue = 0f,
            animationSpec = MonoMotion.AppCloseSpring,
          )
          launchVisual = null
        }
      }

      // Keep spotlight Animatable synchronized if ViewModel toggles overlay state externally.
      LaunchedEffect(uiState.activeOverlay) {
        if (uiState.activeOverlay != ActiveOverlay.SEARCH_SPOTLIGHT && spotlightProgress.value > 0.01f) {
          isSpotlightOpening = false
          isSpotlightSettledOpen = false
          spotlightProgress.animateTo(0f, animationSpec = MonoMotion.SpotlightSpring)
        }
      }

      val startElasticAppLaunch: (AppEntry, Rect) -> Unit = { app, sourceBounds ->
        launchJob?.cancel()
        val cornerDp = (uiState.settings.iconSizeDp * 0.23f).coerceIn(10f, 16f)
        launchVisual =
          AppLaunchVisual(
            app = app,
            sourceRect = sourceBounds,
            sourceCornerRadiusDp = cornerDp,
          )
        isSpotlightOpening = false
        isSpotlightSettledOpen = false
        launchJob =
          scope.launch {
            launchProgress.snapTo(0.02f)
            // Start the elastic outward spring immediately; hand off to Android Activity seamlessly.
            val animJob =
              launch {
                launchProgress.animateTo(
                  targetValue = 1.0f,
                  animationSpec = MonoMotion.AppSpring,
                )
              }
            delay(MonoMotion.LAUNCH_HANDOFF_DELAY_MS)
            val launched = viewModel.launchApp(app)
            if (launched) {
              awaitingAppReturn = true
              spotlightProgress.snapTo(0f)
            } else {
              // Gracefully spring back into the icon if launch failed.
              animJob.cancel()
              awaitingAppReturn = false
              launchProgress.animateTo(0f, animationSpec = MonoMotion.AppCloseSpring)
              launchVisual = null
            }
          }
      }

      val snapSpotlightTo: (Boolean) -> Unit = { open ->
        scope.launch {
          val startVal = if (isDraggingSpotlight) dragSpotlightProgress else spotlightProgress.value
          isDraggingSpotlight = false
          spotlightProgress.snapTo(startVal)
          if (open) {
            viewModel.openSearchSpotlight()
            isSpotlightOpening = true
            isSpotlightSettledOpen = false
            spotlightProgress.animateTo(1f, animationSpec = MonoMotion.SpotlightSpring)
            isSpotlightSettledOpen = true
          } else {
            isSpotlightOpening = false
            isSpotlightSettledOpen = false
            spotlightProgress.animateTo(0f, animationSpec = MonoMotion.SpotlightSpring)
            if (uiState.activeOverlay == ActiveOverlay.SEARCH_SPOTLIGHT) {
              viewModel.closeSearchSpotlight()
            }
          }
        }
      }

      MonoLauncherTheme(
        themeMode = uiState.settings.themeMode,
        glassOpacity = uiState.settings.glassOpacity,
        blurIntensity = uiState.settings.blurIntensity,
        iconStyleMode = uiState.settings.iconStyleMode,
        iconStyleLock = uiState.settings.iconStyleLock,
      ) {
        val glass = MonoGlass

        // Sync transparent status & navigation bar icon polarity with active glass mode.
        DisposableEffect(glass.isDark) {
          enableEdgeToEdge(
            statusBarStyle =
              if (glass.isDark) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
              } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
              },
            navigationBarStyle =
              if (glass.isDark) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
              } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
              },
          )
          onDispose {}
        }

        // Apply cross-window blur strictly at discrete settled states (lightweight across 60/90/120Hz).
        val targetSettledBlurPx =
          when {
            uiState.settings.backdropMode != BackdropMode.SYSTEM_WALLPAPER -> 0
            uiState.activeOverlay == ActiveOverlay.DRAWER ->
              (uiState.settings.blurIntensity * 60f).roundToInt().coerceAtLeast(24)
            uiState.activeOverlay == ActiveOverlay.SETTINGS ||
              uiState.activeOverlay == ActiveOverlay.CONTROL_SHEET ||
              uiState.activeOverlay == ActiveOverlay.WALLPAPERS_SHEET ||
              uiState.activeOverlay == ActiveOverlay.SYSTEM_STYLE_SHEET ||
              uiState.activeOverlay == ActiveOverlay.WIDGET_PICKER ||
              uiState.isEditMode ||
              uiState.expandedFolderId != null ||
              uiState.folderPickerApp != null ||
              isSpotlightSettledOpen ||
              effectiveSpotlightProgress > 0.12f -> (uiState.settings.blurIntensity * 48f).roundToInt()
            else -> (uiState.settings.blurIntensity * 22f).roundToInt()
          }
        LaunchedEffect(targetSettledBlurPx) {
          applyCrossWindowBlurIfChanged(targetSettledBlurPx)
        }

        val roleLauncher =
          rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult(),
          ) {
            viewModel.refreshDefaultLauncherStatus()
          }

        val locationPermissionLauncher =
          rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
          ) { granted ->
            viewModel.onLocationPermissionResult(granted)
          }

        val activityPermissionLauncher =
          rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
          ) { granted ->
            viewModel.onActivityPermissionResult(granted)
          }

        val photoPickerLauncher =
          rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickMultipleVisualMedia(PhotoCollageStore.MAX_PHOTOS),
          ) { uris ->
            viewModel.onCollagePhotosPicked(uris)
          }

        val voiceSearchLauncher =
          rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult(),
          ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
              val spoken =
                result.data
                  ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                  ?.firstOrNull()
                  ?.trim()
                  .orEmpty()
              if (spoken.isNotEmpty()) {
                viewModel.updateSearchQuery(spoken)
                snapSpotlightTo(true)
              }
            }
          }

        val launchSystemVoiceInput: () -> Unit = {
          val intent =
            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
              putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
              )
              putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
              putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.spotlight_input_hint))
            }
          runCatching { voiceSearchLauncher.launch(intent) }
            .onFailure {
              Toast.makeText(
                this@MainActivity,
                getString(R.string.spotlight_voice_unavailable),
                Toast.LENGTH_SHORT,
              ).show()
            }
        }

        val requestLocationWeather = {
          locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }

        val requestActivityPermission = {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            activityPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
          } else {
            viewModel.onActivityPermissionResult(true)
          }
        }

        // Interruptible BackHandler: dismisses menus/sheets/launch morph before returning to Hero page.
        BackHandler(enabled = true) {
          when {
            launchVisual != null && launchProgress.value > 0.05f -> {
              launchJob?.cancel()
              awaitingAppReturn = false
              scope.launch {
                launchProgress.animateTo(0f, animationSpec = MonoMotion.AppCloseSpring)
                launchVisual = null
              }
            }
            uiState.weather.showCityPicker -> viewModel.closeWeatherCityPicker()
            uiState.folderPickerApp != null -> viewModel.closeFolderPicker()
            uiState.expandedFolderId != null -> viewModel.closeExpandedFolder()
            uiState.homeQuickAction != null -> viewModel.dismissHomeQuickAction()
            uiState.contextMenu != null -> viewModel.dismissContextMenu()
            uiState.originIsland.isExpanded -> viewModel.collapseOriginIsland()
            uiState.activeOverlay == ActiveOverlay.WIDGET_PICKER -> viewModel.closeWidgetPicker()
            uiState.activeOverlay == ActiveOverlay.WALLPAPERS_SHEET -> viewModel.closeInlineSheet()
            uiState.activeOverlay == ActiveOverlay.SYSTEM_STYLE_SHEET -> viewModel.closeInlineSheet()
            uiState.activeOverlay == ActiveOverlay.CONTROL_SHEET -> viewModel.closeControlSheet()
            uiState.activeOverlay == ActiveOverlay.SETTINGS -> viewModel.closeSettings()
            uiState.isEditMode -> viewModel.exitEditMode()
            uiState.activeOverlay == ActiveOverlay.SEARCH_SPOTLIGHT || effectiveSpotlightProgress > 0.05f -> {
              snapSpotlightTo(false)
            }
            uiState.activeOverlay == ActiveOverlay.DRAWER -> viewModel.closeDrawer()
            else -> viewModel.returnHomeToHeroPage()
          }
        }

        // Compute GPU-only backdrop zoom-out & quantized soft blur caching behind launching window.
        val activeOverlayFactor =
          when {
            uiState.activeOverlay == ActiveOverlay.DRAWER ||
              uiState.activeOverlay == ActiveOverlay.SETTINGS -> 0.55f
            uiState.activeOverlay == ActiveOverlay.CONTROL_SHEET ||
              uiState.activeOverlay == ActiveOverlay.WALLPAPERS_SHEET ||
              uiState.activeOverlay == ActiveOverlay.SYSTEM_STYLE_SHEET ||
              uiState.activeOverlay == ActiveOverlay.WIDGET_PICKER -> 0.40f
            uiState.expandedFolderId != null || uiState.folderPickerApp != null -> 0.42f
            else -> 0f
          }
        val editModeProgress by
          animateFloatAsState(
            targetValue = if (uiState.isEditMode) 1f else 0f,
            animationSpec = MonoMotion.EditModeSpring,
            label = "edit_mode_home_zoom",
          )
        val launchP = launchProgress.value.coerceIn(0f, 1f)
        val depthProgress =
          maxOf(
            launchP,
            effectiveSpotlightProgress.coerceIn(0f, 1f) * 0.58f,
            activeOverlayFactor,
          )
        val baseHomeScale = lerp(1.0f, MonoMotion.BACKDROP_ZOOM_OUT_SCALE, depthProgress)
        val homeScale = baseHomeScale * lerp(1.0f, 0.68f, editModeProgress)
        val backdropScale = lerp(1.0f, 0.94f, launchP)
        val launchBlurDp = MonoMotion.quantizedBlurDp(launchP, maxBlurDp = 14f)
        val isDrawerOpen = uiState.activeOverlay == ActiveOverlay.DRAWER
        val isSettingsOpen = uiState.activeOverlay == ActiveOverlay.SETTINGS
        val backdropBlurDp =
          when {
            launchBlurDp > 0.dp -> launchBlurDp
            isDrawerOpen -> (uiState.settings.blurIntensity * 20f).coerceAtLeast(10f).dp
            effectiveSpotlightProgress > 0.08f ->
              MonoMotion.quantizedBlurDp(
                rawProgress = effectiveSpotlightProgress.coerceIn(0f, 1f),
                maxBlurDp = (uiState.settings.blurIntensity * 14f).coerceAtLeast(6f),
              )
            else -> 0.dp
          }
        val frostDimAlpha =
          if (isDrawerOpen) (0.76f + uiState.settings.blurIntensity * 0.09f).coerceIn(0.75f, 0.85f)
          else (depthProgress * 0.30f).coerceIn(0f, 0.38f)

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
          val density = LocalDensity.current
          val containerWidthPx = with(density) { maxWidth.toPx() }
          val containerHeightPx = with(density) { maxHeight.toPx() }

          // Optional ambient aurora wallpaper (zooms gently out + softens behind Drawer or launching window).
          if (uiState.settings.backdropMode == BackdropMode.AMBIENT_AURORA) {
            AmbientAuroraBackdrop(
              modifier =
                Modifier
                  .graphicsLayer {
                    scaleX = backdropScale
                    scaleY = backdropScale
                  }
                  .let { mod -> if (backdropBlurDp > 0.dp) mod.blur(backdropBlurDp) else mod },
            )
          }

          // Home canvas zooms out, blurs strongly, and hides cleanly behind App Drawer & Settings so zero widgets bleed through.
          Box(
            modifier =
              Modifier.fillMaxSize()
                .graphicsLayer {
                  scaleX = homeScale
                  scaleY = homeScale
                  alpha =
                    when {
                      isDrawerOpen || isSettingsOpen -> 0.06f
                      else -> lerp(1.0f, 0.72f, depthProgress) * lerp(1.0f, 0.0f, editModeProgress)
                    }
                }
                .let { mod -> if (backdropBlurDp > 0.dp) mod.blur(backdropBlurDp) else mod },
          ) {
            HomeScreen(
              uiState = uiState,
              onLaunchApp = startElasticAppLaunch,
              onShowQuickAction = viewModel::showHomeQuickAction,
              onMoveWorkspaceItemBetweenPages = viewModel::moveWorkspaceItemBetweenPages,
              onMergeAppsIntoFolder = viewModel::mergeAppsIntoFolder,
              onDropAppIntoFolder = viewModel::dropAppIntoFolder,
              onOpenFolder = viewModel::openExpandedFolder,
              onPickCollagePhotos = {
                photoPickerLauncher.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
              },
              onRemoveCollagePhoto = viewModel::removeCollagePhoto,
              onReorderDockApp = viewModel::reorderDockApp,
              onMoveDockAppToPinnedPage = viewModel::moveDockAppToPinnedPage,
              onMovePinnedAppToDock = viewModel::movePinnedAppToDock,
              onReorderHeroWidgets = viewModel::reorderHeroWidgets,
              onOpenSearchSpotlight = { snapSpotlightTo(true) },
              onSearchDragDelta = { deltaPx ->
                val rangePx = (containerHeightPx * 0.42f).coerceAtLeast(320f)
                val base = if (isDraggingSpotlight) dragSpotlightProgress else spotlightProgress.value
                val raw = base + (deltaPx / rangePx)
                dragSpotlightProgress =
                  when {
                    raw < 0f -> 0f
                    raw > 1f -> 1f + ((raw - 1f) * 0.16f).coerceAtMost(0.05f)
                    else -> raw
                  }
                isDraggingSpotlight = true
                isSpotlightOpening = false
                isSpotlightSettledOpen = false
              },
              onSearchDragEnd = {
                snapSpotlightTo(effectiveSpotlightProgress > 0.18f)
              },
              onOpenDrawer = { focus -> viewModel.openDrawer(focusSearch = focus) },
              onOpenSettings = viewModel::openSettings,
              onEnterEditMode = viewModel::enterEditMode,
              onCurrentPageChanged = { currentHomePage = it },
              onRefreshWeather = { viewModel.refreshWeather() },
              onOpenWeatherCityPicker = viewModel::openWeatherCityPicker,
              onMoveWeatherPlacement = { placement ->
                viewModel.setWeatherPlacement(placement, announceMove = true)
              },
              onRequestHealthPermission = requestActivityPermission,
              onToggleMediaPlayback = viewModel::toggleMediaPlayback,
              onOpenOriginIsland = viewModel::expandOriginIsland,
              onRequestedPageHandled = viewModel::consumeRequestedHomePage,
            )
          }

          // Home Screen Edit Mode overlay (thumbnail strip, 1/N counter, add/remove/reorder, 4-action toolbar).
          HomeEditModeOverlay(
            visible = uiState.isEditMode && uiState.activeOverlay != ActiveOverlay.SETTINGS,
            uiState = uiState,
            currentHomePage = currentHomePage,
            onSelectPageAndExit = { targetIdx -> viewModel.exitEditMode(targetIdx) },
            onDone = { viewModel.exitEditMode() },
            onAddPage = viewModel::addEditablePage,
            onRemovePage = viewModel::removeEditablePage,
            onReorderPage = viewModel::reorderEditablePage,
            onOpenWallpapers = viewModel::openWallpapersSheet,
            onOpenSystemStyle = viewModel::openSystemStyleSheet,
            onOpenWidgets = viewModel::openWidgetPicker,
            onOpenSettings = viewModel::openSettings,
          )

          // Lightweight GPU fade scrim representing wallpaper blur depth without per-frame recalculation.
          if (frostDimAlpha > 0.005f) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .graphicsLayer { alpha = frostDimAlpha }
                  .background(if (glass.isDark) Color(0xFF050811) else Color(0xFFE7EFFC)),
            )
          }

          // Interactive floating Origin Island pill/hub at top center of Home screen.
          val showOriginIsland =
            uiState.activeOverlay == ActiveOverlay.HOME &&
              !uiState.isEditMode &&
              uiState.expandedFolderId == null &&
              uiState.folderPickerApp == null &&
              effectiveSpotlightProgress <= 0.04f &&
              launchP <= 0.08f
          OriginIslandHost(
            island = uiState.originIsland,
            systemStatus = uiState.systemStatus,
            visible = showOriginIsland,
            onExpand = viewModel::expandOriginIsland,
            onCollapse = viewModel::collapseOriginIsland,
            onOpenMonoAi = {
              viewModel.collapseOriginIsland()
              viewModel.openCompanionApp(MonoCompanionApps.MONO_AI_CHAT_PACKAGE, "Mono AI Chat")
            },
            onOpenCamera = viewModel::openCameraShortcut,
            onOpenSettings = {
              viewModel.collapseOriginIsland()
              viewModel.openSettings()
            },
            onStartTimer = viewModel::startFocusTimer,
            onToggleTimerPause = viewModel::toggleFocusTimerPause,
            onResetTimer = viewModel::resetFocusTimer,
            onToggleMediaPlayback = viewModel::toggleMediaPlayback,
          )

          // Super-fast iOS 27 swipe-down "Search or Ask" frosted glass overlay.
          SearchSpotlightOverlay(
            progress = effectiveSpotlightProgress,
            isSettledOpen = isSpotlightSettledOpen,
            isOpening = isSpotlightOpening,
            uiState = uiState,
            onQueryChange = viewModel::updateSearchQuery,
            onVoiceSearchClick = launchSystemVoiceInput,
            onWebSearch = { query ->
              viewModel.submitWebSearch(query)
              snapSpotlightTo(false)
            },
            onLaunchApp = startElasticAppLaunch,
            onLongPressApp = viewModel::showContextMenu,
            onOpenAllApps = {
              snapSpotlightTo(false)
              viewModel.openDrawer(false)
            },
            onOpenSettings = {
              snapSpotlightTo(false)
              viewModel.openSettings()
            },
            onDismissDragDelta = { deltaPx ->
              val rangePx = (containerHeightPx * 0.36f).coerceAtLeast(280f)
              val base = if (isDraggingSpotlight) dragSpotlightProgress else spotlightProgress.value
              dragSpotlightProgress = (base + (deltaPx / rangePx)).coerceIn(0f, 1.04f)
              isDraggingSpotlight = true
              isSpotlightOpening = false
              isSpotlightSettledOpen = false
            },
            onDismissDragEnd = {
              snapSpotlightTo(effectiveSpotlightProgress > 0.74f)
            },
            onClose = { snapSpotlightTo(false) },
          )

          AppDrawerOverlay(
            visible = uiState.activeOverlay == ActiveOverlay.DRAWER,
            uiState = uiState,
            onSelectTab = viewModel::selectDrawerTab,
            onQueryChange = viewModel::updateSearchQuery,
            onWebSearch = viewModel::submitWebSearch,
            onLaunchApp = startElasticAppLaunch,
            onLongPressApp = viewModel::showContextMenu,
            onClose = viewModel::closeDrawer,
            onOpenSettings = viewModel::openSettings,
            onFocusRequestConsumed = viewModel::consumeSearchFocusRequest,
            onToggleClock = viewModel::setShowClockWidget,
            onToggleBattery = viewModel::setShowBatteryWidget,
            onToggleQuickStats = viewModel::setShowQuickStatsWidget,
            onToggleHealth = { enable ->
              if (enable && uiState.health.hasSensor && !uiState.health.permissionGranted) {
                requestActivityPermission()
              } else {
                viewModel.setShowHealthWidget(enable)
              }
            },
            onToggleMusic = viewModel::setShowMusicWidget,
            onSelectWeatherPlacement = { placement ->
              viewModel.setWeatherPlacement(placement, announceMove = false)
            },
            onSelectWeatherSize = viewModel::setWeatherWidgetSize,
            onRefreshWeather = { viewModel.refreshWeather() },
            onOpenWeatherCityPicker = viewModel::openWeatherCityPicker,
          )

          SettingsScreen(
            visible = uiState.activeOverlay == ActiveOverlay.SETTINGS,
            uiState = uiState,
            onClose = viewModel::closeSettings,
            onRequestDefaultLauncher = {
              runCatching {
                roleLauncher.launch(viewModel.createDefaultLauncherRequestIntent())
              }.onFailure {
                runCatching { startActivity(viewModel.createFallbackHomeSettingsIntent()) }
              }
            },
            onSelectThemeMode = viewModel::setThemeMode,
            onSelectBackdropMode = viewModel::setBackdropMode,
            onSelectGridPreset = viewModel::setGridPreset,
            onSelectIconStyleMode = viewModel::setIconStyleMode,
            onToggleIconStyleLock = viewModel::setIconStyleLock,
            onIconSizeChange = viewModel::setIconSizeDp,
            onGlassOpacityChange = viewModel::setGlassOpacity,
            onBlurIntensityChange = viewModel::setBlurIntensity,
            onOpenCompanionApp = viewModel::openCompanionApp,
          )

          ControlSheetOverlay(
            visible = uiState.activeOverlay == ActiveOverlay.CONTROL_SHEET,
            uiState = uiState,
            onDismiss = viewModel::closeControlSheet,
            onSelectThemeMode = viewModel::setThemeMode,
            onSelectBackdropMode = viewModel::setBackdropMode,
            onGlassOpacityChange = viewModel::setGlassOpacity,
            onBlurIntensityChange = viewModel::setBlurIntensity,
            onOpenWidgets = viewModel::openWidgetPicker,
            onOpenSettings = viewModel::openSettings,
          )

          WallpapersSheetOverlay(
            visible = uiState.activeOverlay == ActiveOverlay.WALLPAPERS_SHEET,
            uiState = uiState,
            onDismiss = viewModel::closeInlineSheet,
            onSelectBackdropAndTheme = { backdrop, theme ->
              viewModel.setBackdropMode(backdrop)
              if (theme != null) viewModel.setThemeMode(theme)
            },
            onOpenSystemWallpaperPicker = viewModel::openSystemWallpaperPicker,
          )

          SystemStyleSheetOverlay(
            visible = uiState.activeOverlay == ActiveOverlay.SYSTEM_STYLE_SHEET,
            uiState = uiState,
            onDismiss = viewModel::closeInlineSheet,
            onSelectThemeMode = viewModel::setThemeMode,
            onSelectIconStyleMode = viewModel::setIconStyleMode,
            onToggleIconStyleLock = viewModel::setIconStyleLock,
            onGlassOpacityChange = viewModel::setGlassOpacity,
            onBlurIntensityChange = viewModel::setBlurIntensity,
          )

          WidgetPickerOverlay(
            visible = uiState.activeOverlay == ActiveOverlay.WIDGET_PICKER,
            uiState = uiState,
            onDismiss = viewModel::closeWidgetPicker,
            onToggleClock = viewModel::setShowClockWidget,
            onToggleBattery = viewModel::setShowBatteryWidget,
            onToggleQuickStats = viewModel::setShowQuickStatsWidget,
            onToggleHealth = { enable ->
              if (enable && uiState.health.hasSensor && !uiState.health.permissionGranted) {
                requestActivityPermission()
              } else {
                viewModel.setShowHealthWidget(enable)
              }
            },
            onToggleMusic = viewModel::setShowMusicWidget,
            onSelectWeatherPlacement = { placement ->
              viewModel.setWeatherPlacement(placement, announceMove = false)
            },
            onSelectWeatherSize = viewModel::setWeatherWidgetSize,
          )

          WeatherCityPickerOverlay(
            weather = uiState.weather,
            onDismiss = viewModel::closeWeatherCityPicker,
            onQueryChange = viewModel::updateWeatherCityQuery,
            onSelectCity = viewModel::selectWeatherCity,
            onUseCurrentLocation = requestLocationWeather,
          )

          // Compact floating frosted Quick Action Pill for Home icons, Dock icons, and widgets.
          HomeQuickActionPillOverlay(
            request = uiState.homeQuickAction,
            onDismiss = viewModel::dismissHomeQuickAction,
            onRemove = viewModel::removeQuickActionTarget,
            onAppInfo = viewModel::openAppInfo,
            onOpenApp = startElasticAppLaunch,
            onAddToFolder = viewModel::openFolderPickerForApp,
            onResizeWeather = viewModel::toggleWeatherWidgetSize,
            onOpenWeatherCityPicker = viewModel::openWeatherCityPicker,
          )

          // Liquid Glass expanded 3x3 app folder card with inline rename & ungroup.
          val expandedFolder = uiState.expandedFolderId?.let { uiState.foldersById[it] }
          val expandedFolderApps =
            remember(expandedFolder, uiState.appsByPackage) {
              expandedFolder?.packages?.mapNotNull { uiState.appsByPackage[it] }.orEmpty()
            }
          ExpandedFolderOverlay(
            folder = expandedFolder,
            apps = expandedFolderApps,
            onDismiss = viewModel::closeExpandedFolder,
            onLaunchApp = startElasticAppLaunch,
            onRenameFolder = viewModel::renameFolder,
            onRemoveAppFromFolder = viewModel::removeAppFromFolder,
            onDissolveFolder = viewModel::dissolveFolder,
          )

          // Folder picker dialog launched from the Quick Action Pill ("Folder").
          FolderPickerOverlay(
            app = uiState.folderPickerApp,
            existingFolders = uiState.settings.folders,
            onDismiss = viewModel::closeFolderPicker,
            onCreateFolder = viewModel::createFolderForPickerApp,
            onAddToFolder = viewModel::addPickerAppToFolder,
          )

          AppContextMenuOverlay(
            request = uiState.contextMenu,
            dockPackages = uiState.settings.dockPackages,
            pinnedPackages = uiState.settings.pinnedPackages,
            onDismiss = viewModel::dismissContextMenu,
            onLaunch = { app -> startElasticAppLaunch(app, Rect.Zero) },
            onAppInfo = viewModel::openAppInfo,
            onToggleDock = viewModel::toggleDockMembership,
            onTogglePin = viewModel::togglePinnedMembership,
            onUninstall = viewModel::requestUninstall,
          )

          // Elastic full-screen app icon -> window morph overlay.
          AppLaunchMorphOverlay(
            launchVisual = launchVisual,
            progress = launchProgress,
            containerWidthPx = containerWidthPx,
            containerHeightPx = containerHeightPx,
          )

          // Frosted feedback toast pill.
          FrostedToastHost(
            message = uiState.toast?.message,
            modifier =
              Modifier.align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 112.dp, start = 24.dp, end = 24.dp),
          )
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
      viewModel.returnHomeToHeroPage()
      if (awaitingAppReturn) {
        awaitingAppReturn = false
        returnSignal++
      }
    }
  }

  override fun onResume() {
    super.onResume()
    viewModel.refreshClockAndStatus()
    if (awaitingAppReturn) {
      awaitingAppReturn = false
      returnSignal++
    }
  }

  private fun applyCrossWindowBlurIfChanged(radiusPx: Int) {
    if (appliedBlurRadiusPx == radiusPx) return
    appliedBlurRadiusPx = radiusPx
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val blurEnabled =
        runCatching { windowManager.isCrossWindowBlurEnabled }.getOrDefault(false)
      if (blurEnabled) {
        if (radiusPx > 0) {
          window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
          window.setBackgroundBlurRadius(radiusPx)
        } else {
          window.setBackgroundBlurRadius(0)
          window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
        }
      }
    }
  }
}

@Composable
private fun FrostedToastHost(
  message: String?,
  modifier: Modifier = Modifier,
) {
  AnimatedVisibility(
    visible = message != null,
    enter =
      fadeIn(animationSpec = MonoMotion.SheetSpring) +
        slideInVertically(
          initialOffsetY = { it / 2 },
          animationSpec = MonoMotion.SheetSlideSpring,
        ),
    exit =
      fadeOut(animationSpec = MonoMotion.SheetSpring) +
        slideOutVertically(
          targetOffsetY = { it / 2 },
          animationSpec = MonoMotion.SheetSlideSpring,
        ),
    modifier = modifier,
  ) {
    LiquidGlassSurface(
      shape = RoundedCornerShape(24.dp),
      elevated = true,
      strongAuroraBorder = true,
      shadowElevation = 14.dp,
    ) {
      Text(
        text = message.orEmpty(),
        style = MaterialTheme.typography.labelLarge,
        color = MonoGlass.textPrimary,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
      )
    }
  }
}
