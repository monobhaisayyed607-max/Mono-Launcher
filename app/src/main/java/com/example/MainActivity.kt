package com.example

import android.Manifest
import android.app.Activity
import android.appwidget.AppWidgetManager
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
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
import com.example.model.ExternalWidgetProvider
import com.example.model.MonoCompanionApps
import com.example.model.WidgetPlacementTarget
import com.example.ui.LauncherViewModel
import com.example.ui.components.AmbientAuroraBackdrop
import com.example.ui.components.AppLaunchMorphOverlay
import com.example.ui.components.AppLaunchVisual
import com.example.ui.components.ExpandedAppLibraryCategoryOverlay
import com.example.ui.components.ExpandedFolderOverlay
import com.example.ui.components.ExpandedQuickNotesEditor
import com.example.ui.components.FolderPickerOverlay
import com.example.ui.components.HomeQuickActionPillOverlay
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LocalNotificationBadgeConfig
import com.example.ui.components.LocalNotificationBadgeStyle
import com.example.ui.components.LocalNotificationCounts
import com.example.ui.components.LocalQuickNotesActions
import com.example.ui.components.MonoMotion
import com.example.ui.components.OriginIslandHost
import com.example.ui.components.QuickNotesActions
import com.example.ui.components.WeatherCityPickerOverlay
import com.example.ui.screens.AppContextMenuOverlay
import com.example.ui.screens.AppDrawerOverlay
import com.example.ui.screens.ControlSheetOverlay
import com.example.ui.screens.HomeEditModeOverlay
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MonoOs7SetupWizard
import com.example.ui.screens.OriginWidgetPickerSheet
import com.example.ui.screens.SearchSpotlightOverlay
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SystemStyleSheetOverlay
import com.example.ui.screens.WallpapersSheetOverlay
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
  private var pendingBindAppWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID
  private var pendingBindProvider: ExternalWidgetProvider? = null
  private var pendingBindTarget: WidgetPlacementTarget = WidgetPlacementTarget.TODAY

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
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
      var expandedFolderSourceRect by remember { mutableStateOf(Rect.Zero) }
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
            viewModel.closeSearchSpotlight()
          }
        }
      }

      MonoLauncherTheme(
        themeMode = uiState.settings.themeMode,
        glassOpacity = uiState.settings.glassOpacity,
        blurIntensity = uiState.settings.blurIntensity,
        backdropOpacity = uiState.settings.backdropOpacity,
        specularHighlightOpacity = uiState.settings.specularHighlightOpacity,
        iconStyleMode = uiState.settings.iconStyleMode,
        iconStyleLock = uiState.settings.iconStyleLock,
      ) {
        val quickNoteVoiceLauncher =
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
                viewModel.appendVoiceTextToQuickNote(spoken)
              }
            }
          }

        val launchVoiceForQuickNotes: () -> Unit = {
          val intent =
            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
              putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
              )
              putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
              putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.quick_notes_voice_prompt))
            }
          runCatching { quickNoteVoiceLauncher.launch(intent) }
            .onFailure {
              Toast.makeText(
                this@MainActivity,
                getString(R.string.spotlight_voice_unavailable),
                Toast.LENGTH_SHORT,
              ).show()
            }
        }

        val quickNotesActions =
          remember(viewModel, launchVoiceForQuickNotes) {
            QuickNotesActions(
              onUpdateContent = viewModel::updateActiveQuickNoteContent,
              onUpdateTitle = viewModel::updateActiveQuickNoteTitle,
              onSelectNote = viewModel::selectQuickNote,
              onCycleNextNote = viewModel::cycleNextQuickNote,
              onCreateNote = viewModel::createQuickNote,
              onTogglePin = viewModel::togglePinQuickNote,
              onDeleteNote = viewModel::deleteQuickNote,
              onClearActive = viewModel::clearActiveQuickNote,
              onUndoClear = viewModel::undoClearQuickNote,
              onCopyActive = viewModel::copyActiveQuickNote,
              onStartVoiceDictation = launchVoiceForQuickNotes,
              onOpenExpandedEditor = viewModel::openQuickNotesEditor,
              onCloseExpandedEditor = viewModel::closeQuickNotesEditor,
            )
          }

        CompositionLocalProvider(
          LocalNotificationCounts provides uiState.notificationCounts,
          LocalNotificationBadgeStyle provides uiState.settings.notificationBadgeStyle,
          LocalNotificationBadgeConfig provides uiState.settings.notificationBadgeConfig,
          LocalQuickNotesActions provides quickNotesActions,
        ) {
        val glass = MonoGlass

        // Defer cross-window blur mutations until after the initial SurfaceSyncGroup frame commits
        // so WindowManager never stalls waiting on blur layers during startup or activity resume.
        var isFirstFrameDrawn by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
          withFrameNanos { }
          isFirstFrameDrawn = true
        }

        val targetSettledBlurPx =
          when {
            !isFirstFrameDrawn -> 0
            uiState.settings.backdropMode != BackdropMode.SYSTEM_WALLPAPER -> 0
            uiState.activeOverlay == ActiveOverlay.SETTINGS ->
              (uiState.settings.blurIntensity * 72f).roundToInt().coerceIn(0, 72)
            uiState.activeOverlay == ActiveOverlay.DRAWER ->
              (uiState.settings.blurIntensity * 64f).roundToInt().coerceIn(0, 64)
            uiState.activeOverlay == ActiveOverlay.CONTROL_SHEET ||
              uiState.activeOverlay == ActiveOverlay.WALLPAPERS_SHEET ||
              uiState.activeOverlay == ActiveOverlay.SYSTEM_STYLE_SHEET ||
              uiState.activeOverlay == ActiveOverlay.WIDGET_PICKER ||
              uiState.isEditMode ||
              uiState.expandedFolderId != null ||
              uiState.expandedLibraryCategoryName != null ||
              uiState.folderPickerApp != null ||
              isSpotlightSettledOpen ||
              effectiveSpotlightProgress > 0.12f ->
                (uiState.settings.blurIntensity * 64f).roundToInt().coerceIn(0, 64)
            else -> 0
          }
        LaunchedEffect(targetSettledBlurPx, isFirstFrameDrawn) {
          if (isFirstFrameDrawn) {
            applyCrossWindowBlurIfChanged(targetSettledBlurPx)
          }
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

        val calendarPermissionLauncher =
          rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
          ) { granted ->
            viewModel.onCalendarPermissionResult(granted)
          }

        val bluetoothPermissionLauncher =
          rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
          ) { granted ->
            viewModel.onBluetoothPermissionResult(granted)
          }

        val requestCalendarPermission: () -> Unit = {
          calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
        }

        val requestBluetoothPermission: () -> Unit = {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            bluetoothPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
          } else {
            viewModel.onBluetoothPermissionResult(true)
          }
        }

        val openNotificationAccessSettings: () -> Unit = {
          runCatching { startActivity(viewModel.createNotificationListenerSettingsIntent()) }
        }

        val configureAppWidgetLauncher =
          rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult(),
          ) { result ->
            val widgetId = pendingBindAppWidgetId
            val provider = pendingBindProvider
            val target = pendingBindTarget
            pendingBindAppWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
            pendingBindProvider = null
            if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID && provider != null) {
              if (result.resultCode == Activity.RESULT_OK) {
                viewModel.commitBoundAppWidget(widgetId, provider, target)
              } else {
                viewModel.appWidgetRepository.deleteWidgetId(widgetId)
                viewModel.notifyWidgetBindCancelled()
              }
            }
          }

        val proceedAfterWidgetBound: (Int, ExternalWidgetProvider, WidgetPlacementTarget) -> Unit =
          { widgetId, provider, target ->
            val info = viewModel.appWidgetRepository.getAppWidgetInfo(widgetId) ?: provider.info
            val configureComponent = info.configure
            if (configureComponent != null) {
              pendingBindAppWidgetId = widgetId
              pendingBindProvider = provider
              pendingBindTarget = target
              val configIntent =
                Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
                  component = configureComponent
                  putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                }
              runCatching { configureAppWidgetLauncher.launch(configIntent) }
                .onFailure {
                  pendingBindAppWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                  pendingBindProvider = null
                  viewModel.commitBoundAppWidget(widgetId, provider, target)
                }
            } else {
              viewModel.commitBoundAppWidget(widgetId, provider, target)
            }
          }

        val bindAppWidgetLauncher =
          rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult(),
          ) { result ->
            val widgetId = pendingBindAppWidgetId
            val provider = pendingBindProvider
            val target = pendingBindTarget
            pendingBindAppWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
            pendingBindProvider = null
            if (widgetId != AppWidgetManager.INVALID_APPWIDGET_ID && provider != null) {
              if (result.resultCode == Activity.RESULT_OK) {
                proceedAfterWidgetBound(widgetId, provider, target)
              } else {
                viewModel.appWidgetRepository.deleteWidgetId(widgetId)
                viewModel.notifyWidgetBindCancelled()
              }
            }
          }

        val requestAddExternalWidget: (ExternalWidgetProvider, WidgetPlacementTarget) -> Unit =
          { provider, target ->
            val widgetId = viewModel.appWidgetRepository.allocateWidgetId()
            val bound = viewModel.appWidgetRepository.tryBindWidget(widgetId, provider.component)
            if (bound) {
              proceedAfterWidgetBound(widgetId, provider, target)
            } else {
              pendingBindAppWidgetId = widgetId
              pendingBindProvider = provider
              pendingBindTarget = target
              val bindIntent =
                viewModel.appWidgetRepository.createBindIntent(widgetId, provider.component)
              runCatching { bindAppWidgetLauncher.launch(bindIntent) }
                .onFailure {
                  pendingBindAppWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
                  pendingBindProvider = null
                  viewModel.appWidgetRepository.deleteWidgetId(widgetId)
                  viewModel.notifyWidgetBindCancelled()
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
            uiState.isQuickNotesEditorOpen -> viewModel.closeQuickNotesEditor()
            uiState.folderPickerApp != null -> viewModel.closeFolderPicker()
            uiState.expandedLibraryCategoryName != null -> viewModel.closeAppLibraryCategory()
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
            uiState.expandedFolderId != null ||
              uiState.expandedLibraryCategoryName != null ||
              uiState.folderPickerApp != null -> 0.42f
            else -> 0f
          }
        val editModeProgress by
          animateFloatAsState(
            targetValue = if (uiState.isEditMode) 1f else 0f,
            animationSpec = MonoMotion.EditModeSpring,
            label = "edit_mode_home_zoom",
          )
        val nonLaunchDepthProgress =
          maxOf(
            effectiveSpotlightProgress.coerceIn(0f, 1f) * 0.58f,
            activeOverlayFactor,
          )
        val launchBlurDp by
          remember {
            derivedStateOf {
              MonoMotion.quantizedBlurDp(launchProgress.value.coerceIn(0f, 1f), maxBlurDp = 14f)
            }
          }
        val hideIslandForLaunch by
          remember {
            derivedStateOf { launchProgress.value > 0.08f }
          }
        val isDrawerOpen = uiState.activeOverlay == ActiveOverlay.DRAWER
        val isSettingsOpen = uiState.activeOverlay == ActiveOverlay.SETTINGS
        val isFolderOrCategoryOpen =
          uiState.expandedFolderId != null || uiState.expandedLibraryCategoryName != null
        val backdropBlurDp =
          when {
            launchBlurDp > 0.dp -> launchBlurDp
            isSettingsOpen -> (uiState.settings.blurIntensity * 22f).dp
            isDrawerOpen -> (uiState.settings.blurIntensity * 22f).dp
            isFolderOrCategoryOpen -> (uiState.settings.blurIntensity * 28f).dp
            uiState.activeOverlay == ActiveOverlay.WALLPAPERS_SHEET ->
              (uiState.settings.blurIntensity * 14f).dp
            effectiveSpotlightProgress > 0.08f ->
              MonoMotion.quantizedBlurDp(
                rawProgress = effectiveSpotlightProgress.coerceIn(0f, 1f),
                maxBlurDp = (uiState.settings.blurIntensity * 18f),
              )
            else -> 0.dp
          }
        val baseFrostDimAlpha =
          when {
            isDrawerOpen -> (uiState.settings.backdropOpacity * 0.90f).coerceIn(0.36f, 0.92f)
            isFolderOrCategoryOpen -> (uiState.settings.backdropOpacity * 0.72f).coerceIn(0.32f, 0.74f)
            else -> (nonLaunchDepthProgress * 0.30f).coerceIn(0f, 0.38f)
          }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
          val density = LocalDensity.current
          val containerWidthPx = with(density) { maxWidth.toPx() }
          val containerHeightPx = with(density) { maxHeight.toPx() }

          // Cache hardware BlurEffect by integer pixel radius so graphicsLayer never rebuilds the
          // modifier tree or allocates RenderEffect objects mid-frame on 60/90/120Hz displays.
          val backdropBlurPx = with(density) { backdropBlurDp.toPx() }.roundToInt().coerceAtLeast(0)
          val cachedBackdropBlurEffect =
            remember(backdropBlurPx) {
              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && backdropBlurPx > 0) {
                BlurEffect(
                  radiusX = backdropBlurPx.toFloat(),
                  radiusY = backdropBlurPx.toFloat(),
                  edgeTreatment = TileMode.Decal,
                )
              } else {
                null
              }
            }

          // Optional ambient aurora wallpaper (zooms gently out + softens behind Drawer or launching window).
          if (uiState.settings.backdropMode == BackdropMode.AMBIENT_AURORA) {
            AmbientAuroraBackdrop(
              preset = uiState.settings.auroraPreset,
              speed = uiState.settings.auroraSpeed,
              glowIntensity = uiState.settings.auroraGlowIntensity,
              modifier =
                Modifier.graphicsLayer {
                  val bScale = lerp(1.0f, 0.94f, launchProgress.value.coerceIn(0f, 1f))
                  scaleX = bScale
                  scaleY = bScale
                  renderEffect = cachedBackdropBlurEffect
                },
            )
          }

          // Home canvas zooms out, blurs strongly, and hides cleanly behind App Drawer & Settings so zero widgets bleed through.
          val homeCanvasAlphaTarget =
            when {
              isDrawerOpen || isSettingsOpen -> 0.06f
              else -> lerp(1.0f, 0.78f, nonLaunchDepthProgress) * lerp(1.0f, 0.0f, editModeProgress)
            }
          val homeCanvasAlpha by
            animateFloatAsState(
              targetValue = homeCanvasAlphaTarget,
              animationSpec = MonoMotion.SpotlightSpring,
              label = "home_canvas_alpha",
            )
          Box(
            modifier =
              Modifier.fillMaxSize()
                .graphicsLayer {
                  val lp = launchProgress.value.coerceIn(0f, 1f)
                  val liveDepth = maxOf(lp, nonLaunchDepthProgress)
                  val hScale =
                    lerp(1.0f, MonoMotion.BACKDROP_ZOOM_OUT_SCALE, liveDepth) *
                      lerp(1.0f, 0.68f, editModeProgress)
                  scaleX = hScale
                  scaleY = hScale
                  alpha = homeCanvasAlpha * lerp(1.0f, 0.72f, lp)
                  renderEffect = cachedBackdropBlurEffect
                },
          ) {
            HomeScreen(
              uiState = uiState,
              appWidgetHost = viewModel.appWidgetRepository.appWidgetHost,
              getAppWidgetInfo = viewModel.appWidgetRepository::getAppWidgetInfo,
              onLaunchApp = startElasticAppLaunch,
              onShowQuickAction = viewModel::showHomeQuickAction,
              onMoveWorkspaceItemBetweenPages = viewModel::moveWorkspaceItemBetweenPages,
              onMergeAppsIntoFolder = viewModel::mergeAppsIntoFolder,
              onDropAppIntoFolder = viewModel::dropAppIntoFolder,
              onOpenFolder = { folderId ->
                expandedFolderSourceRect = Rect.Zero
                viewModel.openExpandedFolder(folderId)
              },
              onOpenFolderWithBounds = { folderId, bounds ->
                expandedFolderSourceRect = bounds
                viewModel.openExpandedFolder(folderId)
              },
              onExpandAppLibraryCategory = viewModel::openAppLibraryCategory,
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
              onSearchDragEnd = { velocityY ->
                snapSpotlightTo(effectiveSpotlightProgress > 0.12f || velocityY > 420f)
              },
              onOpenDrawer = { focus -> viewModel.openDrawer(focusSearch = focus) },
              onTriggerDoubleTapGesture = {
                viewModel.performGestureAction(
                  action = uiState.settings.doubleTapAction,
                  onOpenSearchSpotlight = { snapSpotlightTo(true) },
                )
              },
              onTriggerSwipeUpGesture = {
                viewModel.performGestureAction(
                  action = uiState.settings.swipeUpAction,
                  onOpenSearchSpotlight = { snapSpotlightTo(true) },
                )
              },
              onOpenSettings = viewModel::openSettings,
              onOpenWidgetPicker = viewModel::openWidgetPicker,
              onToggleTodayStackCard = viewModel::toggleTodayStackCard,
              onMoveTodayStackCard = viewModel::moveTodayStackCard,
              onRemoveBuiltInWidget = viewModel::removeBuiltInWidget,
              onResizeBuiltInWidget = viewModel::resizeBuiltInWidget,
              onMoveBuiltInWidget = viewModel::moveBuiltInWidgetTarget,
              onUpdateBuiltInNote = viewModel::updateBuiltInNoteText,
              onRemoveAppWidget = viewModel::removePlacedAppWidget,
              onResizeAppWidget = viewModel::resizeAppWidget,
              onMoveAppWidget = viewModel::moveAppWidgetTarget,
              onOpenCalendar = viewModel::openCalendarApp,
              onRequestCalendarPermission = requestCalendarPermission,
              onRequestBluetoothPermission = requestBluetoothPermission,
              onRequestNotificationAccess = openNotificationAccessSettings,
              onOpenRecorder = viewModel::openVoiceRecorderApp,
              onEnterEditMode = viewModel::enterEditMode,
              onCurrentPageChanged = { currentHomePage = it },
              onRefreshWeather = { viewModel.refreshWeather() },
              onOpenWeatherCityPicker = viewModel::openWeatherCityPicker,
              onMoveWeatherPlacement = { placement ->
                viewModel.setWeatherPlacement(placement, announceMove = true)
              },
              onRequestHealthPermission = requestActivityPermission,
              onToggleMediaPlayback = viewModel::toggleMediaPlayback,
              onSkipNext = viewModel::skipMediaNext,
              onSkipPrevious = viewModel::skipMediaPrevious,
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

          // Lightweight GPU fade scrim representing wallpaper blur depth without per-frame recomposition.
          Box(
            modifier =
              Modifier.fillMaxSize()
                .graphicsLayer {
                  val lp = launchProgress.value.coerceIn(0f, 1f)
                  val liveAlpha =
                    if (isDrawerOpen || isFolderOrCategoryOpen) baseFrostDimAlpha
                    else maxOf(baseFrostDimAlpha, lp * 0.32f).coerceIn(0f, 0.42f)
                  alpha = liveAlpha
                }
                .background(if (glass.isDark) Color(0xFF050811) else Color(0xFFE7EFFC)),
          )

          // Interactive floating Origin Island pill/hub at top center of Home screen.
          val showOriginIsland =
            uiState.activeOverlay == ActiveOverlay.HOME &&
              !uiState.isEditMode &&
              uiState.expandedFolderId == null &&
              uiState.expandedLibraryCategoryName == null &&
              uiState.folderPickerApp == null &&
              effectiveSpotlightProgress <= 0.04f &&
              !hideIslandForLaunch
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
            quickActions = uiState.settings.originQuickActions,
            quickActionState = uiState.quickActionState,
            onPerformQuickAction = viewModel::performOriginQuickAction,
            onToggleQuickActionVisibility = viewModel::toggleOriginQuickActionVisibility,
            onMoveQuickAction = viewModel::moveOriginQuickAction,
            onResetQuickActions = viewModel::resetOriginQuickActions,
          )

          // Super-fast iOS 27 swipe-down "Search or Ask" frosted glass overlay.
          SearchSpotlightOverlay(
            progress = effectiveSpotlightProgress,
            isSettledOpen = isSpotlightSettledOpen,
            isOpening = isSpotlightOpening,
            uiState = uiState,
            onQueryChange = viewModel::updateSearchQuery,
            onVoiceSearchClick = launchSystemVoiceInput,
            onAskMonoAi = { prompt ->
              if (viewModel.askMonoAiChat(prompt)) {
                snapSpotlightTo(false)
              }
            },
            onDismissMonoAiFallback = viewModel::dismissMonoAiFallback,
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
            onDismissDragEnd = { velocityY ->
              snapSpotlightTo(effectiveSpotlightProgress > 0.78f && velocityY > -420f)
            },
            onClose = {
              viewModel.dismissMonoAiFallback()
              snapSpotlightTo(false)
            },
          )

          AppDrawerOverlay(
            visible = uiState.activeOverlay == ActiveOverlay.DRAWER,
            uiState = uiState,
            onSelectTab = viewModel::selectDrawerTab,
            onSelectSortMode = viewModel::setDrawerSortMode,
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
            onSelectDrawerSortMode = viewModel::setDrawerSortMode,
            onSelectIconStyleMode = viewModel::setIconStyleMode,
            onToggleIconStyleLock = viewModel::setIconStyleLock,
            onIconSizeChange = viewModel::setIconSizeDp,
            onGlassOpacityChange = viewModel::setGlassOpacity,
            onBlurIntensityChange = viewModel::setBlurIntensity,
            onBackdropOpacityChange = viewModel::setBackdropOpacity,
            onSpecularHighlightOpacityChange = viewModel::setSpecularHighlightOpacity,
            onSelectDoubleTapAction = viewModel::setDoubleTapAction,
            onSelectSwipeUpAction = viewModel::setSwipeUpAction,
            onResetGestureActions = viewModel::resetGestureActions,
            onOpenAccessibilitySettings = {
              runCatching { startActivity(viewModel.createAccessibilitySettingsIntent()) }
            },
            onSelectNotificationBadgeStyle = viewModel::setNotificationBadgeStyle,
            onSelectNotificationBadgeColor = viewModel::setNotificationBadgeColor,
            onSelectNotificationBadgeSize = viewModel::setNotificationBadgeSize,
            onSelectNotificationBadgePosition = viewModel::setNotificationBadgePosition,
            onOpenNotificationAccessSettings = openNotificationAccessSettings,
            onRequestCalendarPermission = requestCalendarPermission,
            onRequestBluetoothPermission = requestBluetoothPermission,
            onPerformOriginQuickAction = viewModel::performOriginQuickAction,
            onToggleOriginQuickActionVisibility = viewModel::toggleOriginQuickActionVisibility,
            onMoveOriginQuickAction = viewModel::moveOriginQuickAction,
            onResetOriginQuickActions = viewModel::resetOriginQuickActions,
            onOpenDndAccessSettings = viewModel::openDndAccessSettings,
            onOpenWriteSettingsScreen = viewModel::openWriteSettingsScreen,
            onOpenCompanionApp = viewModel::openCompanionApp,
            onReplayMonoOs7Setup = viewModel::replayMonoOs7Setup,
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
            onSelectAuroraPreset = viewModel::setAuroraPreset,
            onAuroraSpeedChange = viewModel::setAuroraSpeed,
            onAuroraGlowIntensityChange = viewModel::setAuroraGlowIntensity,
            onBlurIntensityChange = viewModel::setBlurIntensity,
            onResetAurora = viewModel::resetAuroraSettings,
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

          OriginWidgetPickerSheet(
            visible = uiState.activeOverlay == ActiveOverlay.WIDGET_PICKER,
            uiState = uiState,
            onDismiss = viewModel::closeWidgetPicker,
            onSwitchToApps = {
              viewModel.closeWidgetPicker()
              viewModel.openDrawer(focusSearch = false)
            },
            onAddBuiltInWidget = viewModel::addBuiltInWidget,
            onAddExternalWidget = requestAddExternalWidget,
            onLoadExternalPreview = viewModel::loadExternalWidgetPreview,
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
              val seenPkgs = HashSet<String>()
              val seenLabels = HashSet<String>()
              expandedFolder?.packages
                ?.mapNotNull { uiState.appsByPackage[it] }
                ?.filter { app ->
                  val normLabel =
                    app.label
                      .replace(Regex("[\\u200B-\\u200D\\uFEFF\\u00A0]"), " ")
                      .replace(Regex("\\s+"), " ")
                      .trim()
                      .lowercase()
                  seenPkgs.add(app.packageName) && (normLabel.isEmpty() || seenLabels.add(normLabel))
                }
                .orEmpty()
            }
          ExpandedFolderOverlay(
            folder = expandedFolder,
            apps = expandedFolderApps,
            allApps = uiState.allApps,
            sourceRect = expandedFolderSourceRect,
            onDismiss = viewModel::closeExpandedFolder,
            onLaunchApp = startElasticAppLaunch,
            onRenameFolder = viewModel::renameFolder,
            onRemoveAppFromFolder = viewModel::removeAppFromFolder,
            onDissolveFolder = viewModel::dissolveFolder,
            onAddAppToFolder = { folderId, app ->
              viewModel.dropAppIntoFolder(
                folderId = folderId,
                app = app,
                fromDock = app.packageName in uiState.settings.dockPackages,
              )
            },
          )

          // Root-level expanded App Library category sheet (e.g. Social) over dense blurred backdrop.
          val expandedLibraryCategory =
            remember(uiState.expandedLibraryCategoryName, uiState.appLibraryCategories) {
              uiState.expandedLibraryCategoryName?.let { name ->
                uiState.appLibraryCategories.firstOrNull { it.name == name }
              }
            }
          ExpandedAppLibraryCategoryOverlay(
            category = expandedLibraryCategory,
            onDismiss = viewModel::closeAppLibraryCategory,
            onLaunchApp = startElasticAppLaunch,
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

          // Full-screen frosted Dark 3D Liquid Glass Quick Notes editor.
          ExpandedQuickNotesEditor(
            visible = uiState.isQuickNotesEditorOpen,
            state = uiState.quickNotesState,
            actions = quickNotesActions,
          )

          // Full-colour iOS-inspired 9-step MonoOS 7 First-Time System Setup Wizard.
          val isMonoAiInstalled =
            remember(uiState.allApps) { viewModel.isMonoAiChatInstalled() }
          MonoOs7SetupWizard(
            visible = uiState.isMonoOs7SetupVisible,
            isReplay = uiState.isMonoOs7SetupReplay,
            selectedLanguage = uiState.settings.monoOs7Language,
            selectedRegion = uiState.settings.monoOs7Region,
            quickActionState = uiState.quickActionState,
            isMonoAiInstalled = isMonoAiInstalled,
            onSelectLanguage = viewModel::setMonoOs7Language,
            onSelectRegion = viewModel::setMonoOs7Region,
            onOpenWifiPanel = viewModel::openWifiPanelShortcut,
            onOpenSecuritySettings = viewModel::openSecuritySettingsShortcut,
            onOpenLocationSettings = viewModel::openLocationSettingsShortcut,
            onConnectMonoAi = {
              viewModel.openCompanionApp(
                packageName = MonoCompanionApps.MONO_AI_CHAT_PACKAGE,
                displayName = "Mono AI Chat",
              )
            },
            onCompleteSetup = viewModel::completeMonoOs7Setup,
            onDismissReplay = viewModel::dismissMonoOs7SetupReplay,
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

  override fun onStart() {
    super.onStart()
    viewModel.onWidgetHostStart()
  }

  override fun onStop() {
    viewModel.onWidgetHostStop()
    super.onStop()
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
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val decor = window.decorView
    decor.post {
      if (isFinishing || isDestroyed || !decor.isAttachedToWindow) return@post
      if (appliedBlurRadiusPx == radiusPx) return@post
      val blurEnabled =
        runCatching { windowManager.isCrossWindowBlurEnabled }.getOrDefault(false)
      if (!blurEnabled) return@post
      appliedBlurRadiusPx = radiusPx
      val hasFlag = (window.attributes.flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND) != 0
      if (radiusPx > 0) {
        if (!hasFlag) {
          window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
        }
        window.setBackgroundBlurRadius(radiusPx)
      } else {
        window.setBackgroundBlurRadius(0)
        if (hasFlag) {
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
