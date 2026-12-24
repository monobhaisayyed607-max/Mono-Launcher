package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.launch
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.ImageVector
import kotlin.math.roundToInt
import com.example.R
import com.example.model.AppEntry
import com.example.model.DrawerSortMode
import com.example.model.DrawerTab
import com.example.model.LauncherUiState
import com.example.model.WeatherPlacement
import com.example.model.WeatherWidgetSize
import com.example.ui.components.LauncherAppIconTile
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MonoMotion
import com.example.ui.components.ScrubbableGlassTabPill
import com.example.ui.components.WeatherGlassWidget
import com.example.ui.theme.MonoGlass

/**
 * Full-height Smart App Drawer overlay featuring a shared frosted Liquid Glass tab switcher
 * between "Apps" (live alphabetical filtering + Web Search shortcut) and "Widgets" (Weather
 * sizing/placement, Clock, Battery, Health, Music/Origin Player, and Quick Stats).
 */
@Composable
fun AppDrawerOverlay(
  visible: Boolean,
  uiState: LauncherUiState,
  onSelectTab: (DrawerTab) -> Unit,
  onSelectSortMode: (DrawerSortMode) -> Unit,
  onQueryChange: (String) -> Unit,
  onWebSearch: (String) -> Unit,
  onLaunchApp: (AppEntry, Rect) -> Unit,
  onLongPressApp: (AppEntry, String) -> Unit,
  onClose: () -> Unit,
  onOpenSettings: () -> Unit,
  onFocusRequestConsumed: () -> Unit,
  onToggleClock: (Boolean) -> Unit,
  onToggleBattery: (Boolean) -> Unit,
  onToggleQuickStats: (Boolean) -> Unit,
  onToggleHealth: (Boolean) -> Unit,
  onToggleMusic: (Boolean) -> Unit,
  onSelectWeatherPlacement: (WeatherPlacement) -> Unit,
  onSelectWeatherSize: (WeatherWidgetSize) -> Unit,
  onRefreshWeather: () -> Unit,
  onOpenWeatherCityPicker: () -> Unit,
) {
  val glass = MonoGlass
  val focusRequester = remember { FocusRequester() }
  val keyboardController = LocalSoftwareKeyboardController.current
  val gridState = rememberLazyGridState()

  LaunchedEffect(visible, uiState.focusSearchOnDrawerOpen, uiState.drawerTab) {
    if (visible && uiState.focusSearchOnDrawerOpen && uiState.drawerTab == DrawerTab.APPS) {
      focusRequester.requestFocus()
      keyboardController?.show()
      onFocusRequestConsumed()
    }
    if (!visible || uiState.drawerTab != DrawerTab.APPS) {
      keyboardController?.hide()
    }
  }

  AnimatedVisibility(
    visible = visible,
    enter =
      fadeIn(animationSpec = MonoMotion.SpotlightSpring) +
        scaleIn(initialScale = 0.94f, animationSpec = MonoMotion.SpotlightSpring) +
        slideInVertically(
          initialOffsetY = { (it * 0.14f).toInt() },
          animationSpec = MonoMotion.SpotlightSlideSpring,
        ),
    exit =
      fadeOut(animationSpec = MonoMotion.SpotlightSpring) +
        scaleOut(targetScale = 0.95f, animationSpec = MonoMotion.SpotlightSpring) +
        slideOutVertically(
          targetOffsetY = { (it * 0.16f).toInt() },
          animationSpec = MonoMotion.SpotlightSlideSpring,
        ),
  ) {
    val drawerLiftTiltX by
      transition.animateFloat(
        transitionSpec = { MonoMotion.SpotlightSpring },
        label = "drawer_3d_lift_tilt",
      ) { state ->
        if (state == androidx.compose.animation.EnterExitState.Visible) 0f else 6.0f
      }
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    var accumulatedSwipeDown by remember { mutableFloatStateOf(0f) }
    val overscrollScope = rememberCoroutineScope()
    val overscrollOffsetY = remember { Animatable(0f) }
    val drawerDragY = remember { Animatable(0f) }
    var liveOverscrollY by remember { mutableFloatStateOf(0f) }
    var liveDrawerDragY by remember { mutableFloatStateOf(0f) }
    var settleOverscrollJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var settleDrawerDragJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val dismissThresholdPx = with(density) { 128.dp.toPx() }
    val isScrolledDown =
      remember {
        androidx.compose.runtime.derivedStateOf {
          gridState.firstVisibleItemIndex > 0 || gridState.firstVisibleItemScrollOffset > 8
        }
      }

    // Reset drawer pull offset whenever drawer opens cleanly.
    LaunchedEffect(visible) {
      if (visible) {
        settleDrawerDragJob?.cancel()
        settleOverscrollJob?.cancel()
        liveDrawerDragY = 0f
        liveOverscrollY = 0f
        drawerDragY.snapTo(0f)
        overscrollOffsetY.snapTo(0f)
      }
    }

    val elasticNestedScroll =
      remember {
        object : NestedScrollConnection {
          override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (source == NestedScrollSource.UserInput && liveDrawerDragY > 0f && available.y < 0f) {
              settleDrawerDragJob?.cancel()
              val next = (liveDrawerDragY + available.y).coerceAtLeast(0f)
              val consumedY = next - liveDrawerDragY
              liveDrawerDragY = next
              return Offset(0f, consumedY)
            }
            return Offset.Zero
          }

          override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource,
          ): Offset {
            if (source == NestedScrollSource.UserInput && available.y != 0f) {
              val atTop =
                gridState.firstVisibleItemIndex == 0 && gridState.firstVisibleItemScrollOffset == 0
              if (available.y > 0f && (atTop || liveDrawerDragY > 0f)) {
                // Pull entire drawer downward smoothly to reveal Home Screen (zero coroutine churn).
                settleDrawerDragJob?.cancel()
                liveDrawerDragY = (liveDrawerDragY + available.y * 0.85f).coerceAtLeast(0f)
                return Offset(0f, available.y)
              }
              settleOverscrollJob?.cancel()
              liveOverscrollY = (liveOverscrollY + available.y * 0.28f).coerceIn(-120f, 120f)
              return Offset(0f, available.y * 0.5f)
            }
            return Offset.Zero
          }

          override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            val currentDrag = liveDrawerDragY
            if (currentDrag > dismissThresholdPx || (currentDrag > 44f && available.y > 1400f)) {
              keyboardController?.hide()
              onClose()
              liveDrawerDragY = 0f
              liveOverscrollY = 0f
              drawerDragY.snapTo(0f)
              return available
            }
            if (currentDrag > 0f) {
              settleDrawerDragJob?.cancel()
              settleDrawerDragJob =
                overscrollScope.launch {
                  drawerDragY.snapTo(currentDrag)
                  drawerDragY.animateTo(
                    targetValue = 0f,
                    animationSpec = MonoMotion.AppSpring,
                  ) {
                    liveDrawerDragY = value
                  }
                  liveDrawerDragY = 0f
                }
            }
            val currentOverscroll = liveOverscrollY
            if (currentOverscroll != 0f) {
              settleOverscrollJob?.cancel()
              settleOverscrollJob =
                overscrollScope.launch {
                  overscrollOffsetY.snapTo(currentOverscroll)
                  overscrollOffsetY.animateTo(
                    targetValue = 0f,
                    initialVelocity = (available.y * 0.14f).coerceIn(-900f, 900f),
                    animationSpec = MonoMotion.AppSpring,
                  ) {
                    liveOverscrollY = value
                  }
                  liveOverscrollY = 0f
                }
            }
            return super.onPostFling(consumed, available)
          }
        }
      }
    val filteredApps = uiState.filteredDrawerApps
    val sortMode = uiState.settings.drawerSortMode
    val isAlphabeticalSort = sortMode == DrawerSortMode.ALPHABETICAL
    val trimmedQuery = uiState.searchQuery.trim()
    val columns = uiState.settings.gridPreset.columns

    val suggestedApps =
      remember(uiState.recentApps, uiState.allApps, columns) {
        uiState.recentApps.take(columns)
      }
    val showSuggestions = trimmedQuery.isEmpty() && suggestedApps.isNotEmpty()
    val hasStandaloneSortHeader = !showSuggestions && trimmedQuery.isEmpty()
    val sectionOffset =
      when {
        showSuggestions -> 2 + suggestedApps.size
        hasStandaloneSortHeader -> 1
        else -> 0
      }

    // Precompute A-Z jump indices once whenever the app list changes.
    val letterIndexMap =
      remember(filteredApps, sectionOffset) {
        val map = LinkedHashMap<Char, Int>()
        filteredApps.forEachIndexed { idx, app ->
          val ch = app.label.firstOrNull()?.uppercaseChar() ?: '#'
          val bucket = if (ch in 'A'..'Z') ch else '#'
          map.putIfAbsent(bucket, sectionOffset + idx)
        }
        map
      }
    val activeLetters = remember(letterIndexMap) { (('A'..'Z').toList() + '#') }
    var scrubbingLetter by remember { mutableStateOf<Char?>(null) }
    var scrubbingFraction by remember { mutableFloatStateOf(0f) }

    // Smooth GPU-only spring fade & scale pulse when switching between A–Z and Most Used.
    var previousSortMode by remember { mutableStateOf(sortMode) }
    val sortGridAlpha = remember { Animatable(1f) }
    val sortGridScale = remember { Animatable(1f) }
    LaunchedEffect(sortMode) {
      if (sortMode != previousSortMode) {
        previousSortMode = sortMode
        scrubbingLetter = null
        sortGridAlpha.snapTo(0.62f)
        sortGridScale.snapTo(0.955f)
        launch {
          sortGridAlpha.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.86f, stiffness = 500f),
          )
        }
        launch {
          sortGridScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.70f, stiffness = 420f),
          )
        }
      }
    }

    Box(
      modifier =
        Modifier.fillMaxSize()
          .graphicsLayer {
            val drag = liveDrawerDragY
            val dim = (1f - (drag / (dismissThresholdPx * 3.2f))).coerceIn(0.45f, 1f)
            alpha = dim
          }
          .background(glass.overlayScrimColor)
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  glass.accentCyan.copy(alpha = 0.07f),
                  Color.Transparent,
                  glass.accentViolet.copy(alpha = 0.09f),
                ),
            ),
          )
          .testTag("app_drawer_overlay"),
    ) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .graphicsLayer {
              val dragRatio = (liveDrawerDragY / dismissThresholdPx).coerceIn(0f, 1.4f)
              translationY = liveDrawerDragY
              val shrink = (1f - (liveDrawerDragY / (dismissThresholdPx * 10f))).coerceIn(0.92f, 1f)
              scaleX = shrink
              scaleY = shrink
              cameraDistance = 16f * this.density
              rotationX = drawerLiftTiltX - dragRatio * 2.8f
            }
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
            .widthIn(max = 640.dp)
            .align(Alignment.TopCenter),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Draggable top handle & title header (swipe down to close drawer).
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .pointerInput(Unit) {
                detectVerticalDragGestures(
                  onDragStart = { accumulatedSwipeDown = 0f },
                  onDragEnd = {
                    if (accumulatedSwipeDown > 72f) {
                      keyboardController?.hide()
                      onClose()
                    }
                    accumulatedSwipeDown = 0f
                  },
                  onDragCancel = { accumulatedSwipeDown = 0f },
                  onVerticalDrag = { _, dragAmount ->
                    if (dragAmount > 0f) accumulatedSwipeDown += dragAmount
                  },
                )
              }
              .padding(horizontal = 16.dp, vertical = 6.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Box(
            modifier =
              Modifier.width(44.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(glass.textSecondary.copy(alpha = 0.45f)),
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.drawer_title),
              style = MaterialTheme.typography.headlineSmall,
              color = glass.textPrimary,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
              modifier =
                Modifier.clip(RoundedCornerShape(12.dp))
                  .background(
                    if (glass.isDark) Color.White.copy(alpha = 0.10f)
                    else Color.White.copy(alpha = 0.65f),
                  )
                  .border(0.75.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(12.dp))
                  .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
              Text(
                text = stringResource(R.string.drawer_app_count, filteredApps.size),
                style = MaterialTheme.typography.labelSmall,
                color = glass.textSecondary,
              )
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(
              onClick = {
                keyboardController?.hide()
                onOpenSettings()
              },
              modifier = Modifier.size(48.dp).testTag("drawer_settings_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = stringResource(R.string.cd_open_settings),
                tint = glass.textPrimary,
                modifier = Modifier.size(22.dp),
              )
            }
            IconButton(
              onClick = {
                keyboardController?.hide()
                onClose()
              },
              modifier = Modifier.size(48.dp).testTag("drawer_close_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = stringResource(R.string.cd_close_drawer),
                tint = glass.textPrimary,
                modifier = Modifier.size(26.dp),
              )
            }
          }
        }

        // Shared Frosted Liquid Glass tab switcher ("Apps" <-> "Widgets").
        DrawerTabSwitcher(
          selectedTab = uiState.drawerTab,
          onSelectTab = { tab ->
            if (tab == DrawerTab.WIDGETS) keyboardController?.hide()
            onSelectTab(tab)
          },
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )

        Spacer(modifier = Modifier.height(10.dp))

        AnimatedContent(
          targetState = uiState.drawerTab,
          transitionSpec = {
            val forward = targetState == DrawerTab.WIDGETS
            (fadeIn(MonoMotion.AppSpring) +
              slideInHorizontally(
                initialOffsetX = { if (forward) it / 4 else -it / 4 },
                animationSpec = MonoMotion.SheetSlideSpring,
              ))
              .togetherWith(
                fadeOut(MonoMotion.AppSpring) +
                  slideOutHorizontally(
                    targetOffsetX = { if (forward) -it / 4 else it / 4 },
                    animationSpec = MonoMotion.SheetSlideSpring,
                  ),
              )
          },
          label = "drawer_tab_content",
          modifier = Modifier.weight(1f).fillMaxWidth(),
        ) { activeTab ->
          if (activeTab == DrawerTab.APPS) {
            Column(modifier = Modifier.fillMaxSize()) {
              // Frosted live search bar.
              LiquidGlassSurface(
                modifier =
                  Modifier.fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                elevated = true,
                strongAuroraBorder = true,
                shadowElevation = 10.dp,
              ) {
                Row(
                  modifier = Modifier.fillMaxSize().padding(start = 16.dp, end = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.cd_search_icon),
                    tint = glass.accentCyan,
                    modifier = Modifier.size(21.dp),
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (uiState.searchQuery.isEmpty()) {
                      Text(
                        text = stringResource(R.string.drawer_search_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = glass.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    BasicTextField(
                      value = uiState.searchQuery,
                      onValueChange = onQueryChange,
                      singleLine = true,
                      textStyle =
                        MaterialTheme.typography.bodyLarge.copy(color = glass.textPrimary),
                      cursorBrush = SolidColor(glass.accentCyan),
                      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                      keyboardActions =
                        KeyboardActions(
                          onSearch = {
                            if (trimmedQuery.isNotEmpty()) {
                              val firstMatch = filteredApps.firstOrNull()
                              if (firstMatch != null) {
                                keyboardController?.hide()
                                onLaunchApp(firstMatch, Rect.Zero)
                              } else {
                                onWebSearch(trimmedQuery)
                              }
                            }
                          },
                        ),
                      modifier =
                        Modifier.fillMaxWidth()
                          .focusRequester(focusRequester)
                          .testTag("drawer_search_input"),
                    )
                  }
                  if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(
                      onClick = { onQueryChange("") },
                      modifier = Modifier.size(48.dp).testTag("drawer_clear_search_button"),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_clear_search),
                        tint = glass.textSecondary,
                        modifier = Modifier.size(20.dp),
                      )
                    }
                  } else {
                    Spacer(modifier = Modifier.width(12.dp))
                  }
                }
              }

              Spacer(modifier = Modifier.height(6.dp))

              // Sleek Dark 3D Liquid Glass sort selector (Alphabetical A–Z vs Most Used).
              DrawerSortBar(
                selectedMode = sortMode,
                onSelectMode = { mode ->
                  if (mode != sortMode) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    scrubbingLetter = null
                    onSelectSortMode(mode)
                    overscrollScope.launch { gridState.animateScrollToItem(0) }
                  }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
              )

              Spacer(modifier = Modifier.height(6.dp))

              // Hairline frost divider fading in via draw-phase alpha (zero layout shift on scroll).
              Box(
                modifier =
                  Modifier.fillMaxWidth()
                    .height(0.8.dp)
                    .padding(horizontal = 20.dp)
                    .graphicsLayer { alpha = if (isScrolledDown.value) 1f else 0f }
                    .background(glass.dividerColor),
              )

              // App Grid with "App suggestions", "All apps", right-edge A–Z fast scroller, & letter bubble.
              if (uiState.isLoadingApps) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                      painter = painterResource(id = R.drawable.mono_launcher_logo),
                      contentDescription = stringResource(R.string.app_name),
                      contentScale = ContentScale.Crop,
                      modifier =
                        Modifier.size(64.dp)
                          .clip(RoundedCornerShape(16.dp))
                          .border(1.dp, glass.auroraBorderBrush, RoundedCornerShape(16.dp)),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    CircularProgressIndicator(color = glass.accentCyan, strokeWidth = 2.5.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                      text = stringResource(R.string.drawer_loading),
                      style = MaterialTheme.typography.bodyMedium,
                      color = glass.textSecondary,
                    )
                  }
                }
              } else {
                BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                  val trackHeightPx = with(density) { (maxHeight - 28.dp).coerceAtLeast(120.dp).toPx() }
                  LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(columns),
                    contentPadding =
                      PaddingValues(
                        start = 12.dp,
                        end = if (trimmedQuery.isEmpty() && isAlphabeticalSort) 30.dp else 12.dp,
                        top = 6.dp,
                        bottom = 32.dp,
                      ),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier =
                      Modifier.fillMaxSize()
                        .nestedScroll(elasticNestedScroll)
                        .graphicsLayer {
                          translationY = liveOverscrollY
                          val elasticRatio = (liveOverscrollY / 120f).coerceIn(-1f, 1f)
                          cameraDistance = 16f * this.density
                          rotationX = elasticRatio * 2.6f
                          val stretch = 1f + kotlin.math.abs(elasticRatio) * 0.014f
                          val sortScale = sortGridScale.value
                          scaleX = sortScale
                          scaleY = stretch * sortScale
                          alpha = sortGridAlpha.value
                        }
                        .testTag("drawer_apps_grid"),
                  ) {
                    if (trimmedQuery.isNotEmpty()) {
                      item(
                        span = { GridItemSpan(maxLineSpan) },
                        key = "web_search_shortcut",
                        contentType = "web_shortcut",
                      ) {
                        WebSearchShortcutCard(
                          query = trimmedQuery,
                          onClick = { onWebSearch(trimmedQuery) },
                          modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                        )
                      }
                    }

                    if (showSuggestions) {
                      item(
                        span = { GridItemSpan(maxLineSpan) },
                        key = "suggestions_header",
                        contentType = "header",
                      ) {
                        Text(
                          text = stringResource(R.string.drawer_suggestions_header),
                          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                          color = glass.textSecondary,
                          modifier = Modifier.padding(start = 8.dp, top = 4.dp, bottom = 2.dp),
                        )
                      }
                      items(
                        items = suggestedApps,
                        key = { "sug_${it.packageName}_${it.activityName}" },
                        contentType = { "app_tile" },
                      ) { app ->
                        val itemBounds = remember(app.packageName, app.activityName) { arrayOf(Rect.Zero) }
                        LauncherAppIconTile(
                          app = app,
                          iconSize = uiState.settings.iconSizeDp.dp,
                          showLabel = true,
                          enableLiquidTouch = true,
                          onClick = {
                            keyboardController?.hide()
                            onLaunchApp(app, itemBounds[0])
                          },
                          onLongClick = { onLongPressApp(app, "drawer") },
                          onBoundsChanged = { itemBounds[0] = it },
                        )
                      }
                      item(
                        span = { GridItemSpan(maxLineSpan) },
                        key = "all_apps_header",
                        contentType = "header",
                      ) {
                        SortModeHeader(
                          sortMode = sortMode,
                          hasLaunchCounts = uiState.settings.appLaunchCounts.isNotEmpty(),
                          modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 2.dp),
                        )
                      }
                    } else if (hasStandaloneSortHeader) {
                      item(
                        span = { GridItemSpan(maxLineSpan) },
                        key = "standalone_sort_header",
                        contentType = "header",
                      ) {
                        SortModeHeader(
                          sortMode = sortMode,
                          hasLaunchCounts = uiState.settings.appLaunchCounts.isNotEmpty(),
                          modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 2.dp),
                        )
                      }
                    }

                    if (filteredApps.isEmpty()) {
                      item(
                        span = { GridItemSpan(maxLineSpan) },
                        key = "no_apps_empty",
                        contentType = "empty",
                      ) {
                        NoMatchingAppsCard(
                          modifier = Modifier.padding(horizontal = 12.dp, vertical = 32.dp),
                        )
                      }
                    } else {
                      items(
                        items = filteredApps,
                        key = { "${it.packageName}_${it.activityName}" },
                        contentType = { "app_tile" },
                      ) { app ->
                        val itemBounds = remember(app.packageName, app.activityName) { arrayOf(Rect.Zero) }
                        val launchCount = uiState.settings.appLaunchCounts[app.packageName] ?: 0
                        Box(
                          modifier =
                            Modifier.animateItem(
                              fadeInSpec = spring(dampingRatio = 0.82f, stiffness = 420f),
                              placementSpec = spring(dampingRatio = 0.76f, stiffness = 380f),
                              fadeOutSpec = spring(dampingRatio = 0.86f, stiffness = 480f),
                            ),
                        ) {
                          LauncherAppIconTile(
                            app = app,
                            iconSize = uiState.settings.iconSizeDp.dp,
                            showLabel = true,
                            enableLiquidTouch = true,
                            onClick = {
                              keyboardController?.hide()
                              onLaunchApp(app, itemBounds[0])
                            },
                            onLongClick = { onLongPressApp(app, "drawer") },
                            onBoundsChanged = { itemBounds[0] = it },
                            modifier = Modifier.fillMaxWidth(),
                          )
                          androidx.compose.animation.AnimatedVisibility(
                            visible = sortMode == DrawerSortMode.MOST_USED && launchCount > 0,
                            enter =
                              fadeIn(animationSpec = spring(dampingRatio = 0.82f, stiffness = 480f)) +
                                scaleIn(
                                  initialScale = 0.6f,
                                  animationSpec = spring(dampingRatio = 0.66f, stiffness = 440f),
                                ),
                            exit =
                              fadeOut(animationSpec = spring(dampingRatio = 0.88f, stiffness = 540f)) +
                                scaleOut(
                                  targetScale = 0.6f,
                                  animationSpec = spring(dampingRatio = 0.88f, stiffness = 540f),
                                ),
                            modifier = Modifier.align(Alignment.TopEnd).padding(top = 2.dp, end = 6.dp),
                          ) {
                            val badgeCd = stringResource(R.string.drawer_launch_count_cd, launchCount)
                            Box(
                              modifier =
                                Modifier.clip(CircleShape)
                                  .background(
                                    if (glass.isDark) Color(0xCC0D1B2A) else Color(0xD9FFFFFF),
                                  )
                                  .border(0.75.dp, glass.auroraBorderBrush, CircleShape)
                                  .padding(horizontal = 5.dp, vertical = 1.dp)
                                  .semantics { contentDescription = badgeCd }
                                  .testTag("drawer_frequency_badge_${app.packageName}"),
                            ) {
                              Text(
                                text = stringResource(R.string.drawer_launch_count_badge, launchCount),
                                style =
                                  MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                  ),
                                color = glass.accentCyan,
                                maxLines = 1,
                              )
                            }
                          }
                        }
                      }
                    }
                  }

                  // Right-edge vertical A–Z fast scroller bar with spring fade & scale on sort-mode switch.
                  val showAzScroller = trimmedQuery.isEmpty() && isAlphabeticalSort && filteredApps.size > 10
                  androidx.compose.animation.AnimatedVisibility(
                    visible = showAzScroller,
                    enter =
                      fadeIn(animationSpec = spring(dampingRatio = 0.84f, stiffness = 440f)) +
                        scaleIn(
                          initialScale = 0.88f,
                          animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                        ),
                    exit =
                      fadeOut(animationSpec = spring(dampingRatio = 0.88f, stiffness = 520f)) +
                        scaleOut(
                          targetScale = 0.88f,
                          animationSpec = spring(dampingRatio = 0.88f, stiffness = 520f),
                        ),
                    modifier = Modifier.align(Alignment.CenterEnd),
                  ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                    val scrollerCd = stringResource(R.string.drawer_fast_scroll_cd)
                    fun handleScrubY(localY: Float, barHeight: Float) {
                      val frac = (localY / barHeight.coerceAtLeast(1f)).coerceIn(0f, 1f)
                      val idx = (frac * activeLetters.lastIndex).roundToInt().coerceIn(0, activeLetters.lastIndex)
                      val letter = activeLetters[idx]
                      scrubbingFraction = frac
                      if (scrubbingLetter != letter) {
                        scrubbingLetter = letter
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val targetIdx =
                          letterIndexMap[letter]
                            ?: letterIndexMap.entries.firstOrNull { it.key >= letter }?.value
                            ?: sectionOffset
                        overscrollScope.launch {
                          gridState.scrollToItem(targetIdx.coerceAtLeast(0))
                        }
                      }
                    }

                    Box(
                      modifier =
                        Modifier.align(Alignment.CenterEnd)
                          .padding(end = 2.dp, top = 8.dp, bottom = 20.dp)
                          .width(24.dp)
                          .fillMaxSize(1f)
                          .clip(CircleShape)
                          .background(
                            if (scrubbingLetter != null) {
                              if (glass.isDark) Color.White.copy(alpha = 0.12f)
                              else Color.White.copy(alpha = 0.48f)
                            } else {
                              Color.Transparent
                            },
                          )
                          .semantics { contentDescription = scrollerCd }
                          .pointerInput(letterIndexMap) {
                            detectTapGestures { offset ->
                              handleScrubY(offset.y, size.height.toFloat())
                              overscrollScope.launch {
                                kotlinx.coroutines.delay(450L)
                                scrubbingLetter = null
                              }
                            }
                          }
                          .pointerInput(letterIndexMap) {
                            detectVerticalDragGestures(
                              onDragStart = { offset ->
                                keyboardController?.hide()
                                handleScrubY(offset.y, size.height.toFloat())
                              },
                              onDragEnd = { scrubbingLetter = null },
                              onDragCancel = { scrubbingLetter = null },
                              onVerticalDrag = { change, _ ->
                                change.consume()
                                handleScrubY(change.position.y, size.height.toFloat())
                              },
                            )
                          }
                          .testTag("drawer_az_scroller"),
                      contentAlignment = Alignment.Center,
                    ) {
                      Column(
                        modifier = Modifier.fillMaxSize().padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                      ) {
                        activeLetters.forEach { ch ->
                          val isSelected = scrubbingLetter == ch
                          val hasApps = ch in letterIndexMap
                          Text(
                            text = ch.toString(),
                            style =
                              MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (isSelected) 10.sp else 9.sp,
                                lineHeight = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                              ),
                            color =
                              when {
                                isSelected -> glass.accentCyan
                                hasApps -> glass.textSecondary.copy(alpha = 0.88f)
                                else -> glass.textMuted.copy(alpha = 0.36f)
                              },
                          )
                        }
                      }
                    }

                    // Floating frosted glass letter bubble beside thumb while scrubbing A–Z.
                    val bubbleChar = scrubbingLetter
                    if (bubbleChar != null) {
                      val maxBubbleTravelPx = (trackHeightPx - with(density) { 56.dp.toPx() }).coerceAtLeast(0f)
                      Box(
                        modifier =
                          Modifier.align(Alignment.TopEnd)
                            .padding(end = 36.dp, top = 8.dp)
                            .graphicsLayer {
                              translationY = scrubbingFraction * maxBubbleTravelPx
                            },
                      ) {
                        LiquidGlassSurface(
                          shape = CircleShape,
                          elevated = true,
                          strongAuroraBorder = true,
                          shadowElevation = 18.dp,
                          modifier = Modifier.size(56.dp).testTag("drawer_az_bubble"),
                        ) {
                          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                              text = bubbleChar.toString(),
                              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                              color = glass.accentCyan,
                            )
                          }
                        }
                      }
                    }
                    }
                  }
                }
              }
            }
          } else {
            // Interactive Frosted Widgets Gallery Tab.
            DrawerWidgetsTab(
              uiState = uiState,
              elasticNestedScroll = elasticNestedScroll,
              overscrollOffsetY = { liveOverscrollY },
              onToggleClock = onToggleClock,
              onToggleBattery = onToggleBattery,
              onToggleQuickStats = onToggleQuickStats,
              onToggleHealth = onToggleHealth,
              onToggleMusic = onToggleMusic,
              onSelectWeatherPlacement = onSelectWeatherPlacement,
              onSelectWeatherSize = onSelectWeatherSize,
              onRefreshWeather = onRefreshWeather,
              onOpenWeatherCityPicker = onOpenWeatherCityPicker,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun DrawerTabSwitcher(
  selectedTab: DrawerTab,
  onSelectTab: (DrawerTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  ScrubbableGlassTabPill(
    firstIcon = Icons.Rounded.Apps,
    firstLabel = stringResource(R.string.drawer_tab_apps),
    secondIcon = Icons.Outlined.Widgets,
    secondLabel = stringResource(R.string.drawer_tab_widgets),
    selectedIndex = if (selectedTab == DrawerTab.APPS) 0 else 1,
    onSelectIndex = { index ->
      onSelectTab(if (index == 0) DrawerTab.APPS else DrawerTab.WIDGETS)
    },
    modifier = modifier,
  )
}

@Composable
private fun DrawerSortBar(
  selectedMode: DrawerSortMode,
  onSelectMode: (DrawerSortMode) -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = stringResource(R.string.drawer_sort_label),
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
      color = glass.textMuted,
      modifier = Modifier.padding(start = 4.dp, end = 2.dp),
    )
    LiquidGlassSurface(
      shape = CircleShape,
      elevated = false,
      strongAuroraBorder = false,
      shadowElevation = 6.dp,
      liquidTiltMaxDegrees = 3.8f,
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        DrawerSortChip(
          icon = Icons.Rounded.SortByAlpha,
          label = stringResource(R.string.drawer_sort_az),
          selected = selectedMode == DrawerSortMode.ALPHABETICAL,
          onClick = { onSelectMode(DrawerSortMode.ALPHABETICAL) },
          modifier = Modifier.testTag("drawer_sort_az_button"),
        )
        DrawerSortChip(
          icon = Icons.AutoMirrored.Rounded.TrendingUp,
          label = stringResource(R.string.drawer_sort_most_used),
          selected = selectedMode == DrawerSortMode.MOST_USED,
          onClick = { onSelectMode(DrawerSortMode.MOST_USED) },
          modifier = Modifier.testTag("drawer_sort_most_used_button"),
        )
      }
    }
  }
}

@Composable
private fun SortModeHeader(
  sortMode: DrawerSortMode,
  hasLaunchCounts: Boolean,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  AnimatedContent(
    targetState = sortMode,
    transitionSpec = {
      (fadeIn(animationSpec = spring(dampingRatio = 0.82f, stiffness = 440f)) +
        scaleIn(
          initialScale = 0.94f,
          animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        ))
        .togetherWith(
          fadeOut(animationSpec = spring(dampingRatio = 0.88f, stiffness = 520f)) +
            scaleOut(
              targetScale = 0.94f,
              animationSpec = spring(dampingRatio = 0.88f, stiffness = 520f),
            ),
        )
    },
    label = "drawer_sort_header_transition",
    modifier = modifier,
  ) { mode ->
    Column {
      Text(
        text =
          stringResource(
            if (mode == DrawerSortMode.MOST_USED) R.string.drawer_most_used_header
            else R.string.drawer_all_apps_header,
          ),
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        color = glass.textSecondary,
      )
      if (mode == DrawerSortMode.MOST_USED) {
        Text(
          text =
            stringResource(
              if (!hasLaunchCounts) R.string.drawer_most_used_empty_hint
              else R.string.drawer_most_used_hint,
            ),
          style = MaterialTheme.typography.labelSmall,
          color = glass.textMuted,
        )
      }
    }
  }
}

@Composable
private fun DrawerSortChip(
  icon: ImageVector,
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val chipScale by
    animateFloatAsState(
      targetValue = if (selected) 1.0f else 0.955f,
      animationSpec = spring(dampingRatio = 0.68f, stiffness = 480f),
      label = "sort_chip_scale",
    )
  val bgStart by
    animateColorAsState(
      targetValue = if (selected) glass.accentCyan.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.06f),
      animationSpec = spring(dampingRatio = 0.84f, stiffness = 460f),
      label = "sort_chip_bg_start",
    )
  val bgEnd by
    animateColorAsState(
      targetValue = if (selected) glass.accentViolet.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
      animationSpec = spring(dampingRatio = 0.84f, stiffness = 460f),
      label = "sort_chip_bg_end",
    )
  val iconTint by
    animateColorAsState(
      targetValue = if (selected) glass.accentCyan else glass.textSecondary,
      animationSpec = spring(dampingRatio = 0.84f, stiffness = 460f),
      label = "sort_chip_icon_tint",
    )
  val textTint by
    animateColorAsState(
      targetValue = if (selected) glass.textPrimary else glass.textSecondary,
      animationSpec = spring(dampingRatio = 0.84f, stiffness = 460f),
      label = "sort_chip_text_tint",
    )
  Row(
    modifier =
      modifier
        .graphicsLayer {
          scaleX = chipScale
          scaleY = chipScale
        }
        .minimumInteractiveComponentSize()
        .clip(CircleShape)
        .background(Brush.linearGradient(listOf(bgStart, bgEnd)))
        .border(
          width = if (selected) 1.dp else 0.75.dp,
          brush = if (selected) glass.auroraBorderBrush else glass.subtleFrostBorderBrush,
          shape = CircleShape,
        )
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.28f)),
          onClick = onClick,
        )
        .padding(horizontal = 12.dp, vertical = 7.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = iconTint,
      modifier = Modifier.size(15.dp),
    )
    Text(
      text = label,
      style =
        MaterialTheme.typography.labelMedium.copy(
          fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        ),
      color = textTint,
      maxLines = 1,
    )
  }
}

@Composable
private fun DrawerTabOption(
  icon: ImageVector,
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  Row(
    modifier =
      modifier
        .fillMaxSize()
        .clip(CircleShape)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onClick,
        ),
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = if (selected) glass.textPrimary else glass.textSecondary,
      modifier = Modifier.size(17.dp),
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
      color = if (selected) glass.textPrimary else glass.textSecondary,
      maxLines = 1,
    )
  }
}

@Composable
private fun DrawerWidgetsTab(
  uiState: LauncherUiState,
  elasticNestedScroll: NestedScrollConnection,
  overscrollOffsetY: () -> Float,
  onToggleClock: (Boolean) -> Unit,
  onToggleBattery: (Boolean) -> Unit,
  onToggleQuickStats: (Boolean) -> Unit,
  onToggleHealth: (Boolean) -> Unit,
  onToggleMusic: (Boolean) -> Unit,
  onSelectWeatherPlacement: (WeatherPlacement) -> Unit,
  onSelectWeatherSize: (WeatherWidgetSize) -> Unit,
  onRefreshWeather: () -> Unit,
  onOpenWeatherCityPicker: () -> Unit,
) {
  val glass = MonoGlass
  val settings = uiState.settings

  LazyColumn(
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier =
      Modifier.fillMaxSize()
        .nestedScroll(elasticNestedScroll)
        .graphicsLayer { translationY = overscrollOffsetY() }
        .testTag("drawer_widgets_list"),
  ) {
    item(key = "widgets_header") {
      Text(
        text = stringResource(R.string.drawer_widgets_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = glass.textSecondary,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
      )
    }

    // Live Frosted Weather Widget card with interactive Compact/Wide & Placement picker.
    item(key = "weather_widget_card") {
      LiquidGlassSurface(
        shape = RoundedCornerShape(26.dp),
        shadowElevation = 12.dp,
        strongAuroraBorder = true,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.WbSunny,
              contentDescription = null,
              tint = Color(0xFFFCD34D),
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.widget_weather_title),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = glass.textPrimary,
              )
              Text(
                text = stringResource(R.string.widget_weather_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = glass.textSecondary,
              )
            }
          }

          Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment =
              if (settings.weatherWidgetSize == WeatherWidgetSize.COMPACT) Alignment.CenterStart
              else Alignment.Center,
          ) {
            WeatherGlassWidget(
              weather = uiState.weather,
              size = settings.weatherWidgetSize,
              onRefresh = onRefreshWeather,
              onOpenCityPicker = onOpenWeatherCityPicker,
              modifier =
                if (settings.weatherWidgetSize == WeatherWidgetSize.COMPACT) Modifier.fillMaxWidth(0.58f)
                else Modifier.fillMaxWidth(),
            )
          }

          Text(
            text = stringResource(R.string.widget_weather_size_label),
            style = MaterialTheme.typography.labelMedium,
            color = glass.textSecondary,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            WidgetChoicePill(
              label = stringResource(R.string.widget_weather_compact),
              selected = settings.weatherWidgetSize == WeatherWidgetSize.COMPACT,
              onClick = { onSelectWeatherSize(WeatherWidgetSize.COMPACT) },
              modifier = Modifier.weight(1f).testTag("widgets_weather_compact"),
            )
            WidgetChoicePill(
              label = stringResource(R.string.widget_weather_wide),
              selected = settings.weatherWidgetSize == WeatherWidgetSize.WIDE,
              onClick = { onSelectWeatherSize(WeatherWidgetSize.WIDE) },
              modifier = Modifier.weight(1f).testTag("widgets_weather_wide"),
            )
          }

          Text(
            text = stringResource(R.string.widget_weather_page_label),
            style = MaterialTheme.typography.labelMedium,
            color = glass.textSecondary,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            WidgetChoicePill(
              label = stringResource(R.string.widget_weather_place_hero),
              selected = settings.weatherPlacement == WeatherPlacement.HERO,
              onClick = { onSelectWeatherPlacement(WeatherPlacement.HERO) },
              modifier = Modifier.weight(1f),
            )
            WidgetChoicePill(
              label = stringResource(R.string.widget_weather_place_pinned),
              selected = settings.weatherPlacement == WeatherPlacement.PINNED,
              onClick = { onSelectWeatherPlacement(WeatherPlacement.PINNED) },
              modifier = Modifier.weight(1f),
            )
            WidgetChoicePill(
              label = stringResource(R.string.widget_weather_place_off),
              selected = settings.weatherPlacement == WeatherPlacement.HIDDEN,
              onClick = { onSelectWeatherPlacement(WeatherPlacement.HIDDEN) },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }

    item(key = "clock_toggle") {
      DrawerWidgetToggleCard(
        icon = Icons.Rounded.Schedule,
        title = stringResource(R.string.widget_clock_title),
        subtitle = stringResource(R.string.widget_clock_subtitle),
        checked = settings.showClockWidget,
        onCheckedChange = onToggleClock,
      )
    }
    item(key = "battery_toggle") {
      DrawerWidgetToggleCard(
        icon = Icons.Rounded.BatteryChargingFull,
        title = stringResource(R.string.widget_battery_title),
        subtitle = stringResource(R.string.widget_battery_subtitle),
        checked = settings.showBatteryWidget,
        onCheckedChange = onToggleBattery,
      )
    }
    item(key = "health_toggle") {
      DrawerWidgetToggleCard(
        icon = Icons.Outlined.DirectionsWalk,
        title = stringResource(R.string.widget_health_title),
        subtitle = stringResource(R.string.widget_health_subtitle),
        checked = settings.showHealthWidget,
        onCheckedChange = onToggleHealth,
      )
    }
    item(key = "music_toggle") {
      DrawerWidgetToggleCard(
        icon = Icons.Outlined.GraphicEq,
        title = stringResource(R.string.widget_music_title),
        subtitle = stringResource(R.string.widget_music_subtitle),
        checked = settings.showMusicWidget,
        onCheckedChange = onToggleMusic,
      )
    }
    item(key = "stats_toggle") {
      DrawerWidgetToggleCard(
        icon = Icons.Outlined.AutoAwesome,
        title = stringResource(R.string.widget_quick_stats_title),
        subtitle = stringResource(R.string.widget_quick_stats_subtitle),
        checked = settings.showQuickStatsWidget,
        onCheckedChange = onToggleQuickStats,
      )
    }
  }
}

@Composable
private fun WidgetChoicePill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  Box(
    modifier =
      modifier
        .height(44.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(
          if (selected) {
            Brush.linearGradient(
              listOf(glass.accentCyan.copy(alpha = 0.28f), glass.accentViolet.copy(alpha = 0.26f)),
            )
          } else {
            val muted =
              if (glass.isDark) Color.White.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.45f)
            Brush.linearGradient(listOf(muted, muted))
          },
        )
        .border(
          width = if (selected) 1.dp else 0.75.dp,
          brush = if (selected) glass.auroraBorderBrush else glass.subtleFrostBorderBrush,
          shape = RoundedCornerShape(14.dp),
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
      color = if (selected) glass.textPrimary else glass.textSecondary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun DrawerWidgetToggleCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  val glass = MonoGlass
  LiquidGlassSurface(
    shape = RoundedCornerShape(22.dp),
    shadowElevation = 8.dp,
    strongAuroraBorder = false,
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .clickable { onCheckedChange(!checked) }
          .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (checked) glass.accentCyan else glass.textSecondary,
        modifier = Modifier.size(22.dp),
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = glass.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors =
          SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = glass.accentCyan,
            uncheckedThumbColor = glass.textSecondary,
            uncheckedTrackColor = glass.dividerColor,
          ),
      )
    }
  }
}

@Composable
private fun WebSearchShortcutCard(
  query: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  LiquidGlassSurface(
    modifier = modifier.fillMaxWidth().testTag("drawer_web_search_shortcut"),
    shape = RoundedCornerShape(22.dp),
    elevated = true,
    strongAuroraBorder = true,
    shadowElevation = 8.dp,
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.25f)),
            onClick = onClick,
          )
          .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(40.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(
                listOf(glass.accentCyan.copy(alpha = 0.28f), glass.accentViolet.copy(alpha = 0.28f)),
              ),
            )
            .border(0.75.dp, glass.auroraBorderBrush, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Language,
          contentDescription = null,
          tint = glass.textPrimary,
          modifier = Modifier.size(20.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.drawer_search_web_format, query),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = stringResource(R.string.drawer_search_web_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = glass.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Icon(
        imageVector = Icons.Rounded.NorthEast,
        contentDescription = null,
        tint = glass.accentCyan,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
private fun NoMatchingAppsCard(modifier: Modifier = Modifier) {
  val glass = MonoGlass
  LiquidGlassSurface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(26.dp),
    strongAuroraBorder = false,
    shadowElevation = 6.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Icon(
        imageVector = Icons.Rounded.SearchOff,
        contentDescription = null,
        tint = glass.textSecondary,
        modifier = Modifier.size(34.dp),
      )
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = stringResource(R.string.drawer_no_apps_title),
        style = MaterialTheme.typography.titleMedium,
        color = glass.textPrimary,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = stringResource(R.string.drawer_no_apps_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = glass.textSecondary,
        textAlign = TextAlign.Center,
      )
    }
  }
}
