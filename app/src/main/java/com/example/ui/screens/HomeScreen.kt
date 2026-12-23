package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.model.AppEntry
import com.example.model.EditableHomePage
import com.example.model.GridPreset
import com.example.model.HomeFolder
import com.example.model.HomeQuickActionRequest
import com.example.model.HomeWidgetKind
import com.example.model.LauncherUiState
import com.example.model.MonoCompanionApps
import com.example.model.QuickActionSource
import com.example.model.SystemStatus
import com.example.model.WeatherPlacement
import com.example.model.WeatherState
import com.example.model.WeatherWidgetSize
import com.example.ui.components.AppLibraryPage
import com.example.ui.components.FloatingLiquidGlassPagePill
import com.example.ui.components.FolderPreviewTile
import com.example.ui.components.HealthGlassWidget
import com.example.ui.components.LauncherAppIconTile
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MonoMotion
import com.example.ui.components.MusicOriginGlassWidget
import com.example.ui.components.StyledAppIconBadge
import com.example.ui.components.TodayWidgetsPage
import com.example.ui.components.WeatherGlassWidget
import com.example.ui.theme.MonoGlass
import kotlin.math.absoluteValue
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Source tracking for an active floating drag-and-drop operation across Home & Dock. */
private sealed interface ActiveDragItem {
  val originRect: Rect

  data class App(
    val app: AppEntry,
    val fromDock: Boolean,
    val originEditablePageIndex: Int,
    val originLocalIndex: Int,
    override val originRect: Rect,
  ) : ActiveDragItem

  data class Folder(
    val folder: HomeFolder,
    val previewApps: List<AppEntry>,
    val originEditablePageIndex: Int,
    val originLocalIndex: Int,
    override val originRect: Rect,
  ) : ActiveDragItem

  data class Widget(
    val kind: HomeWidgetKind,
    val originPageIndex: Int,
    override val originRect: Rect,
  ) : ActiveDragItem
}

/**
 * Primary Home Screen featuring:
 * - Fluid 3D perspective HorizontalPager with elastic edge overscroll
 * - Floating Liquid Glass Pill Indicator (tap + finger-drag scrubbing) above Search
 * - Long-press empty space to enter Home Screen Edit Mode
 * - Full root-level fluid drag-and-drop for app icons (Home grid & Dock) and widgets
 *   with translucent empty-slot highlights, page-edge auto-scrolling, and magnetic spring settle
 * - Compact floating frosted-glass Quick Action Pill on stationary long-press
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
  uiState: LauncherUiState,
  onLaunchApp: (AppEntry, Rect) -> Unit,
  onShowQuickAction: (HomeQuickActionRequest) -> Unit,
  onMoveWorkspaceItemBetweenPages: (token: String, targetPageIndex: Int, targetLocalIndex: Int, announcePageNumber: Int?) -> Unit,
  onMergeAppsIntoFolder: (draggedApp: AppEntry, targetApp: AppEntry, fromDock: Boolean) -> Unit,
  onDropAppIntoFolder: (folderId: String, app: AppEntry, fromDock: Boolean) -> Unit,
  onOpenFolder: (folderId: String) -> Unit,
  onPickCollagePhotos: () -> Unit,
  onRemoveCollagePhoto: (String) -> Unit,
  onReorderDockApp: (pkg: String, targetDockIndex: Int) -> Unit,
  onMoveDockAppToPinnedPage: (app: AppEntry, targetPageIndex: Int, targetLocalIndex: Int, announcePageNumber: Int) -> Unit,
  onMovePinnedAppToDock: (app: AppEntry, targetDockIndex: Int) -> Unit,
  onReorderHeroWidgets: (List<HomeWidgetKind>) -> Unit,
  onOpenSearchSpotlight: () -> Unit,
  onSearchDragDelta: (Float) -> Unit,
  onSearchDragEnd: () -> Unit,
  onOpenDrawer: (focusSearch: Boolean) -> Unit,
  onOpenSettings: () -> Unit,
  onEnterEditMode: () -> Unit,
  onCurrentPageChanged: (Int) -> Unit,
  onRefreshWeather: () -> Unit,
  onOpenWeatherCityPicker: () -> Unit,
  onMoveWeatherPlacement: (WeatherPlacement) -> Unit,
  onRequestHealthPermission: () -> Unit,
  onToggleMediaPlayback: () -> Unit,
  onOpenOriginIsland: () -> Unit,
  onRequestedPageHandled: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val density = LocalDensity.current
  val haptics = LocalHapticFeedback.current
  val scope = rememberCoroutineScope()

  val editablePages = uiState.resolvedEditablePages
  val heroPagerIdx = uiState.heroHomePagerIndex       // 1
  val libraryPagerIdx = uiState.appLibraryPagerIndex  // 2 + editablePages.size
  val totalPages = uiState.totalHomePagerPages        // 3 + editablePages.size
  val pagerState = rememberPagerState(initialPage = heroPagerIdx, pageCount = { totalPages })
  val pagerFlingBehavior =
    PagerDefaults.flingBehavior(
      state = pagerState,
      snapAnimationSpec = MonoMotion.PagerSpring,
    )

  var isAppLibrarySearchFocused by remember { mutableStateOf(false) }
  val isImeVisible = WindowInsets.ime.getBottom(density) > 0
  val isAppLibraryImeLocked =
    pagerState.currentPage == libraryPagerIdx && (isAppLibrarySearchFocused || isImeVisible)

  LaunchedEffect(pagerState.currentPage, totalPages) {
    val safePage = pagerState.currentPage.coerceIn(0, (totalPages - 1).coerceAtLeast(0))
    if (safePage != libraryPagerIdx) {
      isAppLibrarySearchFocused = false
    }
    onCurrentPageChanged(safePage)
  }

  // Track root coordinates for floating drag overlay, Dock drop zone, and grid slot hit-testing.
  var rootWidthPx by remember { mutableFloatStateOf(0f) }
  var rootHeightPx by remember { mutableFloatStateOf(0f) }
  var dockBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
  val dockSlotBounds = remember { mutableStateMapOf<Int, Rect>() }
  val gridSlotBounds = remember { mutableStateMapOf<Int, MutableMap<Int, Rect>>() }
  val heroWidgetBounds = remember { mutableStateMapOf<HomeWidgetKind, Rect>() }

  // Floating drag-and-drop state.
  var activeDrag by remember { mutableStateOf<ActiveDragItem?>(null) }
  var isSettlingDrop by remember { mutableStateOf(false) }
  var dragPointerRoot by remember { mutableStateOf(Offset.Zero) }
  var dragGrabOffset by remember { mutableStateOf(Offset.Zero) }
  var dragMovedDistance by remember { mutableFloatStateOf(0f) }
  var hoveredDockIndex by remember { mutableIntStateOf(-1) }
  var hoveredGridSlot by remember { mutableIntStateOf(-1) }
  var hoveredMergeSlot by remember { mutableIntStateOf(-1) }
  val settleTopLeft = remember { Animatable(Offset.Zero, Offset.VectorConverter) }

  val isDraggingActive = activeDrag != null && !isSettlingDrop
  val activeDragApp = activeDrag as? ActiveDragItem.App
  val activeDragFolder = activeDrag as? ActiveDragItem.Folder
  val activeDragWidget = activeDrag as? ActiveDragItem.Widget

  val liftScale by
    animateFloatAsState(
      targetValue =
        when {
          !isDraggingActive -> 1.0f
          activeDragApp != null || activeDragFolder != null -> 1.15f
          else -> 1.05f
        },
      animationSpec = MonoMotion.DragLiftSpring,
      label = "global_drag_lift_scale",
    )

  // Compute nearest magnetic drop target & folder merge target while dragging.
  fun updateHoverTargets(pointerRoot: Offset, currentPage: Int) {
    val dragging = activeDrag
    if (dragging == null || dragging is ActiveDragItem.Widget) {
      hoveredDockIndex = -1
      hoveredGridSlot = -1
      hoveredMergeSlot = -1
      return
    }
    if (dragging is ActiveDragItem.App &&
      dockBoundsInRoot.height > 0f &&
      dockBoundsInRoot.inflate(with(density) { 18.dp.toPx() }).contains(pointerRoot)
    ) {
      hoveredGridSlot = -1
      hoveredMergeSlot = -1
      val dockCount = uiState.dockApps.size
      if (dockCount == 0) {
        hoveredDockIndex = 0
      } else {
        val nearestDock =
          dockSlotBounds.entries
            .filter { it.key in 0 until dockCount }
            .minByOrNull { (_, r) -> (r.center.x - pointerRoot.x).absoluteValue }
        hoveredDockIndex = nearestDock?.key ?: dockCount.coerceAtMost(MonoCompanionApps.MAX_DOCK_ITEMS - 1)
      }
      return
    }
    hoveredDockIndex = -1
    if (currentPage in (heroPagerIdx + 1) until libraryPagerIdx) {
      val editableIdx = currentPage - (heroPagerIdx + 1)
      val pageSlots = gridSlotBounds[editableIdx].orEmpty()
      val nearestCell =
        pageSlots.entries.minByOrNull { (_, r) -> (r.center - pointerRoot).getDistanceSquared() }
      hoveredGridSlot = nearestCell?.key ?: -1

      // Detect direct center-overlap merge target when dragging an app onto another app or folder!
      val mergeThresholdPx = with(density) { 28.dp.toPx() }
      val mergeCandidate =
        if (dragging is ActiveDragItem.App && nearestCell != null) {
          val dist = (nearestCell.value.center - pointerRoot).getDistance()
          val token = editablePages.getOrNull(editableIdx)?.resolvedItems?.getOrNull(nearestCell.key)
          val selfToken = EditableHomePage.appToken(dragging.app.packageName)
          if (dist <= mergeThresholdPx && token != null && token != selfToken) {
            nearestCell.key
          } else -1
        } else -1
      hoveredMergeSlot = mergeCandidate
    } else {
      hoveredGridSlot = -1
      hoveredMergeSlot = -1
    }
  }

  // Smooth elastic page-edge auto-scroll while dragging an icon or widget near left/right edges.
  val edgeZonePx = with(density) { 58.dp.toPx() }
  val minDragPage = heroPagerIdx
  val maxDragPage = (libraryPagerIdx - 1).coerceAtLeast(heroPagerIdx)
  val edgeDirection =
    when {
      !isDraggingActive || rootWidthPx <= 0f -> 0
      dragPointerRoot.x < edgeZonePx && pagerState.currentPage > minDragPage -> -1
      dragPointerRoot.x > (rootWidthPx - edgeZonePx) && pagerState.currentPage < maxDragPage -> 1
      else -> 0
    }

  LaunchedEffect(edgeDirection, isDraggingActive) {
    if (edgeDirection == 0 || !isDraggingActive) return@LaunchedEffect
    while (isDraggingActive && edgeDirection != 0) {
      delay(420L)
      val nextPage = (pagerState.currentPage + edgeDirection).coerceIn(minDragPage, maxDragPage)
      if (nextPage != pagerState.currentPage) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        pagerState.animateScrollToPage(
          page = nextPage,
          animationSpec = MonoMotion.PagerSpring,
        )
        updateHoverTargets(dragPointerRoot, nextPage)
      } else {
        break
      }
    }
  }

  // Finish drag with quick-action pill (if stationary) or magnetic spring settle to target/origin.
  fun finishDrag() {
    val item = activeDrag ?: return
    val releaseTopLeft = dragPointerRoot - dragGrabOffset
    val moved = dragMovedDistance
    val currentPage = pagerState.currentPage

    // Stationary long-press → pop up floating Quick Action Pill right beside item.
    if (moved < 20f) {
      activeDrag = null
      isSettlingDrop = false
      hoveredDockIndex = -1
      hoveredGridSlot = -1
      hoveredMergeSlot = -1
      when (item) {
        is ActiveDragItem.App -> {
          onShowQuickAction(
            HomeQuickActionRequest(
              source = if (item.fromDock) QuickActionSource.DOCK else QuickActionSource.HOME_GRID,
              anchorRect = item.originRect,
              app = item.app,
            ),
          )
        }
        is ActiveDragItem.Folder -> {
          onOpenFolder(item.folder.id)
        }
        is ActiveDragItem.Widget -> {
          onShowQuickAction(
            HomeQuickActionRequest(
              source = QuickActionSource.WIDGET,
              anchorRect = item.originRect,
              widgetKind = item.kind,
            ),
          )
        }
      }
      return
    }

    var settleTargetTopLeft = item.originRect.topLeft

    when (item) {
      is ActiveDragItem.App -> {
        val overDock = hoveredDockIndex >= 0
        if (overDock) {
          val destSlot = hoveredDockIndex.coerceIn(0, MonoCompanionApps.MAX_DOCK_ITEMS - 1)
          val destRect = dockSlotBounds[destSlot]
          if (destRect != null) settleTargetTopLeft = destRect.topLeft
          if (item.fromDock) {
            onReorderDockApp(item.app.packageName, destSlot)
          } else {
            onMovePinnedAppToDock(item.app, destSlot)
          }
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        } else if (currentPage in (heroPagerIdx + 1) until libraryPagerIdx) {
          val destEditableIdx = currentPage - (heroPagerIdx + 1)
          val itemsOnDest = editablePages.getOrNull(destEditableIdx)?.resolvedItems.orEmpty()
          val mergeIdx = hoveredMergeSlot
          if (mergeIdx >= 0 && mergeIdx in itemsOnDest.indices) {
            val targetToken = itemsOnDest[mergeIdx]
            val targetFolderId = EditableHomePage.unwrapFolder(targetToken)
            val targetAppPkg = EditableHomePage.unwrapApp(targetToken)
            val targetRect = gridSlotBounds[destEditableIdx]?.get(mergeIdx)
            if (targetRect != null) settleTargetTopLeft = targetRect.topLeft
            if (targetFolderId != null) {
              onDropAppIntoFolder(targetFolderId, item.app, item.fromDock)
              haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            } else if (targetAppPkg != null && targetAppPkg != item.app.packageName) {
              val targetApp = uiState.appsByPackage[targetAppPkg]
              if (targetApp != null) {
                onMergeAppsIntoFolder(item.app, targetApp, item.fromDock)
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
              }
            }
          } else {
            val rawSlot = if (hoveredGridSlot >= 0) hoveredGridSlot else itemsOnDest.size
            val destLocalIdx =
              if (!item.fromDock && item.originEditablePageIndex == destEditableIdx) {
                rawSlot.coerceIn(0, (itemsOnDest.size - 1).coerceAtLeast(0))
              } else {
                rawSlot.coerceIn(0, itemsOnDest.size)
              }
            val destRect = gridSlotBounds[destEditableIdx]?.get(rawSlot)
            if (destRect != null) settleTargetTopLeft = destRect.topLeft

            if (item.fromDock) {
              onMoveDockAppToPinnedPage(
                item.app,
                destEditableIdx,
                destLocalIdx,
                destEditableIdx + 2,
              )
            } else {
              val changedPage = item.originEditablePageIndex != destEditableIdx
              onMoveWorkspaceItemBetweenPages(
                EditableHomePage.appToken(item.app.packageName),
                destEditableIdx,
                destLocalIdx,
                if (changedPage) destEditableIdx + 2 else null,
              )
            }
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          }
        }
      }

      is ActiveDragItem.Folder -> {
        if (currentPage in (heroPagerIdx + 1) until libraryPagerIdx) {
          val destEditableIdx = currentPage - (heroPagerIdx + 1)
          val itemsOnDest = editablePages.getOrNull(destEditableIdx)?.resolvedItems.orEmpty()
          val rawSlot = if (hoveredGridSlot >= 0) hoveredGridSlot else itemsOnDest.size
          val destLocalIdx =
            if (item.originEditablePageIndex == destEditableIdx) {
              rawSlot.coerceIn(0, (itemsOnDest.size - 1).coerceAtLeast(0))
            } else {
              rawSlot.coerceIn(0, itemsOnDest.size)
            }
          val destRect = gridSlotBounds[destEditableIdx]?.get(rawSlot)
          if (destRect != null) settleTargetTopLeft = destRect.topLeft
          val changedPage = item.originEditablePageIndex != destEditableIdx
          onMoveWorkspaceItemBetweenPages(
            EditableHomePage.folderToken(item.folder.id),
            destEditableIdx,
            destLocalIdx,
            if (changedPage) destEditableIdx + 2 else null,
          )
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
      }

      is ActiveDragItem.Widget -> {
        if (item.kind == HomeWidgetKind.WEATHER) {
          if (item.originPageIndex == heroPagerIdx && currentPage in (heroPagerIdx + 1) until libraryPagerIdx) {
            onMoveWeatherPlacement(WeatherPlacement.PINNED)
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          } else if (item.originPageIndex > heroPagerIdx && currentPage == heroPagerIdx) {
            onMoveWeatherPlacement(WeatherPlacement.HERO)
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          }
        }
        if (currentPage == heroPagerIdx && item.originPageIndex == heroPagerIdx) {
          val activeOrder =
            uiState.settings.heroWidgetOrder.filter { kind ->
              when (kind) {
                HomeWidgetKind.CLOCK -> uiState.settings.showClockWidget || uiState.settings.showBatteryWidget
                HomeWidgetKind.WEATHER -> uiState.settings.weatherPlacement == WeatherPlacement.HERO
                HomeWidgetKind.HEALTH -> uiState.settings.showHealthWidget
                HomeWidgetKind.MUSIC -> uiState.settings.showMusicWidget
                HomeWidgetKind.QUICK_STATS -> uiState.settings.showQuickStatsWidget
              }
            }
          val targetWidget =
            activeOrder
              .mapNotNull { kind -> heroWidgetBounds[kind]?.let { kind to it } }
              .minByOrNull { (_, r) -> (r.center.y - dragPointerRoot.y).absoluteValue }
          if (targetWidget != null && targetWidget.first != item.kind) {
            val updated = uiState.settings.heroWidgetOrder.toMutableList()
            val fromIdx = updated.indexOf(item.kind)
            val toIdx = updated.indexOf(targetWidget.first)
            if (fromIdx >= 0 && toIdx >= 0) {
              updated.removeAt(fromIdx)
              updated.add(toIdx, item.kind)
              onReorderHeroWidgets(updated)
              settleTargetTopLeft = targetWidget.second.topLeft
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
          }
        }
      }
    }

    isSettlingDrop = true
    hoveredDockIndex = -1
    hoveredGridSlot = -1
    hoveredMergeSlot = -1
    scope.launch {
      settleTopLeft.snapTo(releaseTopLeft)
      settleTopLeft.animateTo(
        targetValue = settleTargetTopLeft,
        animationSpec = MonoMotion.DragSettleSpring,
      )
      activeDrag = null
      isSettlingDrop = false
    }
  }

  // Elastic horizontal edge overscroll feedback (smooth on 60/90/120Hz via graphicsLayer only).
  val edgeOverscrollX = remember { Animatable(0f) }
  val pagerOverscrollConnection =
    remember {
      object : NestedScrollConnection {
        override fun onPostScroll(
          consumed: Offset,
          available: Offset,
          source: NestedScrollSource,
        ): Offset {
          if (source == NestedScrollSource.UserInput && available.x != 0f && !isDraggingActive) {
            val damped = (edgeOverscrollX.value + available.x * 0.24f).coerceIn(-96f, 96f)
            scope.launch { edgeOverscrollX.snapTo(damped) }
            return Offset(available.x * 0.45f, 0f)
          }
          return Offset.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
          if (edgeOverscrollX.value != 0f) {
            edgeOverscrollX.animateTo(
              targetValue = 0f,
              initialVelocity = (available.x * 0.14f).coerceIn(-800f, 800f),
              animationSpec = MonoMotion.PagerSpring,
            )
          }
          return super.onPostFling(consumed, available)
        }
      }
    }

  LaunchedEffect(uiState.requestedHomePage, totalPages) {
    val target = uiState.requestedHomePage ?: return@LaunchedEffect
    val safeTarget = target.coerceIn(0, (totalPages - 1).coerceAtLeast(0))
    pagerState.animateScrollToPage(
      page = safeTarget,
      animationSpec = MonoMotion.PagerSpring,
    )
    onRequestedPageHandled()
  }

  var accumulatedSwipeUp by remember { mutableFloatStateOf(0f) }
  var isDraggingDownForSearch by remember { mutableStateOf(false) }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .onGloballyPositioned { coords ->
          rootWidthPx = coords.size.width.toFloat()
          rootHeightPx = coords.size.height.toFloat()
        }
        .pointerInput(isDraggingActive) {
          if (isDraggingActive) return@pointerInput
          detectVerticalDragGestures(
            onDragStart = {
              accumulatedSwipeUp = 0f
              isDraggingDownForSearch = false
            },
            onDragEnd = {
              when {
                isDraggingDownForSearch -> onSearchDragEnd()
                accumulatedSwipeUp < -80f -> {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onOpenDrawer(false)
                }
              }
              accumulatedSwipeUp = 0f
              isDraggingDownForSearch = false
            },
            onDragCancel = {
              if (isDraggingDownForSearch) onSearchDragEnd()
              accumulatedSwipeUp = 0f
              isDraggingDownForSearch = false
            },
            onVerticalDrag = { _, dragAmount ->
              if (dragAmount > 0f || isDraggingDownForSearch) {
                isDraggingDownForSearch = true
                onSearchDragDelta(dragAmount)
              } else {
                accumulatedSwipeUp += dragAmount
              }
            },
          )
        },
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(WindowInsets.statusBars)
          .windowInsetsPadding(WindowInsets.navigationBars)
          .padding(bottom = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Clean top clearance reserved strictly for the centered Origin Island capsule (no flanking buttons).
      Spacer(modifier = Modifier.height(60.dp))

      // Main 3D perspective HorizontalPager with elastic edge overscroll.
      // Locks horizontal paging when App Library search keyboard is active so the page never shifts off-screen.
      HorizontalPager(
        state = pagerState,
        userScrollEnabled = !isDraggingActive && !isAppLibraryImeLocked,
        flingBehavior = pagerFlingBehavior,
        beyondViewportPageCount = 1,
        modifier =
          Modifier.weight(1f)
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .nestedScroll(pagerOverscrollConnection)
            .graphicsLayer { translationX = edgeOverscrollX.value },
      ) { pageIndex ->
        Box(
          modifier =
            Modifier.fillMaxSize().graphicsLayer {
              val signedOffset =
                ((pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction)
                  .coerceIn(-1f, 1f)
              val absOffset = signedOffset.absoluteValue
              val pageScale = lerp(1.0f, 0.90f, absOffset)
              cameraDistance = 14f * density.density
              rotationY = signedOffset * -8f
              scaleX = pageScale
              scaleY = pageScale
              alpha = lerp(1.0f, 0.50f, absOffset)
              translationX = signedOffset * -20f
              translationY = absOffset * 10f
            },
        ) {
          when {
            pageIndex == 0 -> {
              TodayWidgetsPage(
                uiState = uiState,
                onLaunchApp = onLaunchApp,
                onRefreshWeather = onRefreshWeather,
                onOpenWeatherCityPicker = onOpenWeatherCityPicker,
                onPickCollagePhotos = onPickCollagePhotos,
                onRemoveCollagePhoto = onRemoveCollagePhoto,
                onEnterEditMode = onEnterEditMode,
              )
            }
            pageIndex == heroPagerIdx -> {
              HeroHomePage(
                uiState = uiState,
                draggingWidgetKind = activeDragWidget?.takeIf { it.originPageIndex == heroPagerIdx }?.kind,
                onWidgetBoundsChanged = { kind, rect -> heroWidgetBounds[kind] = rect },
                onStartWidgetDrag = { kind, rect, localOffset ->
                  haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                  dragMovedDistance = 0f
                  dragGrabOffset = localOffset
                  dragPointerRoot = rect.topLeft + localOffset
                  activeDrag = ActiveDragItem.Widget(kind = kind, originPageIndex = heroPagerIdx, originRect = rect)
                },
                onWidgetDrag = { dragAmount ->
                  dragPointerRoot += dragAmount
                  dragMovedDistance += dragAmount.getDistance()
                },
                onWidgetDragEnd = { finishDrag() },
                onEnterEditMode = onEnterEditMode,
                onOpenDrawer = { onOpenDrawer(false) },
                onOpenSettings = onOpenSettings,
                onRefreshWeather = onRefreshWeather,
                onOpenWeatherCityPicker = onOpenWeatherCityPicker,
                onRequestHealthPermission = onRequestHealthPermission,
                onToggleMediaPlayback = onToggleMediaPlayback,
                onOpenOriginIsland = onOpenOriginIsland,
              )
            }
            pageIndex == libraryPagerIdx -> {
              AppLibraryPage(
                categories = uiState.appLibraryCategories,
                allApps = uiState.allApps,
                iconSizeDp = uiState.settings.iconSizeDp.coerceIn(48f, 56f),
                onLaunchApp = onLaunchApp,
                onSearchFocusedChanged = { focused -> isAppLibrarySearchFocused = focused },
              )
            }
            else -> {
              val editableIdx = pageIndex - (heroPagerIdx + 1)
              val pageObj = editablePages.getOrNull(editableIdx)
              val pageTokens = pageObj?.resolvedItems.orEmpty()
              val showWeatherHere =
                editableIdx == 0 && uiState.settings.weatherPlacement == WeatherPlacement.PINNED
              val pageSlotMap =
                remember(editableIdx) {
                  gridSlotBounds.getOrPut(editableIdx) { mutableStateMapOf() }
                }

              PinnedAppsHomePage(
                tokens = pageTokens,
                appsByPackage = uiState.appsByPackage,
                foldersById = uiState.foldersById,
                gridPreset = uiState.settings.gridPreset,
                iconSizeDp = uiState.settings.iconSizeDp,
                showWeatherWidget = showWeatherHere,
                weatherState = uiState.weather,
                weatherSize = uiState.settings.weatherWidgetSize,
                draggingAppPackage = activeDragApp?.app?.packageName,
                draggingFolderId = activeDragFolder?.folder?.id,
                showDropSlots = (activeDragApp != null || activeDragFolder != null) && pagerState.currentPage == pageIndex,
                hoveredSlotIndex = if (pagerState.currentPage == pageIndex) hoveredGridSlot else -1,
                hoveredMergeSlotIndex = if (pagerState.currentPage == pageIndex) hoveredMergeSlot else -1,
                draggingPinnedWeather =
                  activeDragWidget?.kind == HomeWidgetKind.WEATHER &&
                    activeDragWidget.originPageIndex == pageIndex,
                onSlotBoundsChanged = { slotIdx, rect -> pageSlotMap[slotIdx] = rect },
                onStartAppDrag = { app, localIdx, rect, localOffset ->
                  haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                  dragMovedDistance = 0f
                  dragGrabOffset = localOffset
                  dragPointerRoot = rect.topLeft + localOffset
                  activeDrag =
                    ActiveDragItem.App(
                      app = app,
                      fromDock = false,
                      originEditablePageIndex = editableIdx,
                      originLocalIndex = localIdx,
                      originRect = rect,
                    )
                  updateHoverTargets(dragPointerRoot, pagerState.currentPage)
                },
                onStartFolderDrag = { folder, previewApps, localIdx, rect, localOffset ->
                  haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                  dragMovedDistance = 0f
                  dragGrabOffset = localOffset
                  dragPointerRoot = rect.topLeft + localOffset
                  activeDrag =
                    ActiveDragItem.Folder(
                      folder = folder,
                      previewApps = previewApps,
                      originEditablePageIndex = editableIdx,
                      originLocalIndex = localIdx,
                      originRect = rect,
                    )
                  updateHoverTargets(dragPointerRoot, pagerState.currentPage)
                },
                onItemDrag = { dragAmount ->
                  dragPointerRoot += dragAmount
                  dragMovedDistance += dragAmount.getDistance()
                  updateHoverTargets(dragPointerRoot, pagerState.currentPage)
                },
                onItemDragEnd = { finishDrag() },
                onOpenFolder = onOpenFolder,
                onStartWeatherDrag = { rect, localOffset ->
                  haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                  dragMovedDistance = 0f
                  dragGrabOffset = localOffset
                  dragPointerRoot = rect.topLeft + localOffset
                  activeDrag =
                    ActiveDragItem.Widget(
                      kind = HomeWidgetKind.WEATHER,
                      originPageIndex = pageIndex,
                      originRect = rect,
                    )
                },
                onWeatherDrag = { dragAmount ->
                  dragPointerRoot += dragAmount
                  dragMovedDistance += dragAmount.getDistance()
                },
                onWeatherDragEnd = { finishDrag() },
                onRefreshWeather = onRefreshWeather,
                onOpenWeatherCityPicker = onOpenWeatherCityPicker,
                onLaunchApp = onLaunchApp,
                onEnterEditMode = onEnterEditMode,
                onBrowseApps = { onOpenDrawer(false) },
              )
            }
          }
        }
      }

      // Smoothly collapse Home bottom chrome while typing in App Library search so the keyboard never crowds cards.
      AnimatedVisibility(
        visible = !isAppLibraryImeLocked,
        enter = fadeIn(MonoMotion.SheetSpring) + expandVertically(MonoMotion.LayoutReflowSpring),
        exit = fadeOut(MonoMotion.SheetSpring) + shrinkVertically(MonoMotion.LayoutReflowSpring),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          // Compact glowing scrubbable Floating Liquid Glass Pill Indicator above Search.
          FloatingLiquidGlassPagePill(
            pageCount = totalPages,
            currentPage = pagerState.currentPage,
            currentPageOffsetFraction = pagerState.currentPageOffsetFraction,
            onSelectPage = { index ->
              scope.launch {
                pagerState.animateScrollToPage(
                  page = index,
                  animationSpec = MonoMotion.PagerSpring,
                )
              }
            },
            onScrubPageFraction = { pageFloat ->
              val targetPage = pageFloat.roundToInt().coerceIn(0, (totalPages - 1).coerceAtLeast(0))
              val frac = (pageFloat - targetPage).coerceIn(-0.5f, 0.5f)
              scope.launch {
                pagerState.scrollToPage(page = targetPage, pageOffsetFraction = frac)
              }
            },
          )

          // Subtle swipe-up drawer handle.
          Row(
            modifier =
              Modifier.clip(RoundedCornerShape(16.dp))
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.25f)),
                  onClick = { onOpenDrawer(false) },
                )
                .padding(horizontal = 14.dp, vertical = 4.dp)
                .testTag("home_drawer_handle"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.KeyboardArrowUp,
              contentDescription = stringResource(R.string.cd_open_drawer),
              tint = glass.textSecondary.copy(alpha = 0.72f),
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = stringResource(R.string.home_swipe_up_hint),
              style = MaterialTheme.typography.labelSmall,
              color = glass.textSecondary.copy(alpha = 0.72f),
            )
          }

          Spacer(modifier = Modifier.height(6.dp))

          // Compact centered frosted "Search" capsule pill above the dock.
          CompactSearchCapsule(
            onTapSearch = onOpenSearchSpotlight,
            modifier = Modifier.align(Alignment.CenterHorizontally),
          )

          Spacer(modifier = Modifier.height(10.dp))

          // Floating 3D Liquid Glass Translucent Dock supporting long-press drag & drop!
          LiquidGlassDock(
            dockApps = uiState.dockApps,
            iconSizeDp = uiState.settings.iconSizeDp.coerceIn(46f, 58f),
            draggingAppPackage = activeDragApp?.app?.packageName,
            isDropHighlighted = hoveredDockIndex >= 0,
            hoveredDockSlot = hoveredDockIndex,
            onDockBoundsChanged = { dockBoundsInRoot = it },
            onSlotBoundsChanged = { idx, rect -> dockSlotBounds[idx] = rect },
            onLaunchApp = onLaunchApp,
            onStartDockDrag = { app, dockIdx, rect, localOffset ->
              haptics.performHapticFeedback(HapticFeedbackType.LongPress)
              dragMovedDistance = 0f
              dragGrabOffset = localOffset
              dragPointerRoot = rect.topLeft + localOffset
              activeDrag =
                ActiveDragItem.App(
                  app = app,
                  fromDock = true,
                  originEditablePageIndex = -1,
                  originLocalIndex = dockIdx,
                  originRect = rect,
                )
              updateHoverTargets(dragPointerRoot, pagerState.currentPage)
            },
            onDockDrag = { dragAmount ->
              dragPointerRoot += dragAmount
              dragMovedDistance += dragAmount.getDistance()
              updateHoverTargets(dragPointerRoot, pagerState.currentPage)
            },
            onDockDragEnd = { finishDrag() },
            onOpenDrawer = { onOpenDrawer(false) },
            modifier =
              Modifier.fillMaxWidth()
                .widthIn(max = 520.dp)
                .padding(horizontal = 16.dp),
          )
        }
      }
    }

    // Soft glowing edge-scroll indicator bars while dragging near left/right screen edge.
    if (edgeDirection != 0 && isDraggingActive) {
      Box(
        modifier =
          Modifier.align(if (edgeDirection < 0) Alignment.CenterStart else Alignment.CenterEnd)
            .width(6.dp)
            .height(140.dp)
            .clip(CircleShape)
            .background(
              Brush.verticalGradient(
                listOf(Color.Transparent, glass.accentCyan.copy(alpha = 0.72f), glass.accentViolet.copy(alpha = 0.65f), Color.Transparent),
              ),
            ),
      )
    }

    // Root-level hardware-accelerated floating drag overlay (never clipped by Dock or Pager!).
    val floatingItem = activeDrag
    if (floatingItem != null) {
      val drawTopLeft =
        if (isSettlingDrop) settleTopLeft.value
        else dragPointerRoot - dragGrabOffset
      when (floatingItem) {
        is ActiveDragItem.App -> {
          val iconDp = uiState.settings.iconSizeDp.coerceIn(48f, 60f).dp
          Box(
            modifier =
              Modifier.offset { IntOffset(drawTopLeft.x.roundToInt(), drawTopLeft.y.roundToInt()) }
                .graphicsLayer {
                  scaleX = liftScale
                  scaleY = liftScale
                }
                .shadow(
                  elevation = 22.dp,
                  shape = RoundedCornerShape(18.dp),
                  ambientColor = glass.accentCyan.copy(alpha = 0.50f),
                  spotColor = glass.accentViolet.copy(alpha = 0.55f),
                )
                .zIndex(99f),
          ) {
            StyledAppIconBadge(
              icon = floatingItem.app.icon,
              size = iconDp,
              packageName = floatingItem.app.packageName,
              label = floatingItem.app.label,
              elevatedShadow = true,
            )
          }
        }
        is ActiveDragItem.Folder -> {
          val iconDp = uiState.settings.iconSizeDp.coerceIn(48f, 60f).dp
          Box(
            modifier =
              Modifier.offset { IntOffset(drawTopLeft.x.roundToInt(), drawTopLeft.y.roundToInt()) }
                .graphicsLayer {
                  scaleX = liftScale
                  scaleY = liftScale
                }
                .zIndex(99f),
          ) {
            FolderPreviewTile(
              folder = floatingItem.folder,
              apps = floatingItem.previewApps,
              iconSize = iconDp,
              isMergeHighlighted = true,
              onClick = {},
            )
          }
        }
        is ActiveDragItem.Widget -> {
          val wDp = with(density) { floatingItem.originRect.width.toDp() }
          val hDp = with(density) { floatingItem.originRect.height.toDp() }
          Box(
            modifier =
              Modifier.offset { IntOffset(drawTopLeft.x.roundToInt(), drawTopLeft.y.roundToInt()) }
                .size(width = wDp, height = hDp)
                .graphicsLayer {
                  scaleX = liftScale
                  scaleY = liftScale
                  alpha = 0.94f
                }
                .shadow(
                  elevation = 24.dp,
                  shape = RoundedCornerShape(28.dp),
                  ambientColor = glass.accentCyan.copy(alpha = 0.48f),
                  spotColor = glass.accentViolet.copy(alpha = 0.50f),
                )
                .border(1.4.dp, glass.auroraBorderBrush, RoundedCornerShape(28.dp))
                .zIndex(99f),
          ) {
            FloatingWidgetGhostContent(
              kind = floatingItem.kind,
              uiState = uiState,
              onRefreshWeather = onRefreshWeather,
              onOpenWeatherCityPicker = onOpenWeatherCityPicker,
              onRequestHealthPermission = onRequestHealthPermission,
              onToggleMediaPlayback = onToggleMediaPlayback,
              onOpenOriginIsland = onOpenOriginIsland,
              onOpenDrawer = { onOpenDrawer(false) },
              onOpenSettings = onOpenSettings,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun FloatingWidgetGhostContent(
  kind: HomeWidgetKind,
  uiState: LauncherUiState,
  onRefreshWeather: () -> Unit,
  onOpenWeatherCityPicker: () -> Unit,
  onRequestHealthPermission: () -> Unit,
  onToggleMediaPlayback: () -> Unit,
  onOpenOriginIsland: () -> Unit,
  onOpenDrawer: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  when (kind) {
    HomeWidgetKind.CLOCK ->
      ClockBatteryGlassWidget(
        status = uiState.systemStatus,
        showClock = uiState.settings.showClockWidget,
        showBattery = uiState.settings.showBatteryWidget,
        modifier = Modifier.fillMaxSize(),
      )
    HomeWidgetKind.WEATHER ->
      WeatherGlassWidget(
        weather = uiState.weather,
        size = uiState.settings.weatherWidgetSize,
        onRefresh = onRefreshWeather,
        onOpenCityPicker = onOpenWeatherCityPicker,
        modifier = Modifier.fillMaxSize(),
      )
    HomeWidgetKind.HEALTH ->
      HealthGlassWidget(
        health = uiState.health,
        onRequestPermission = onRequestHealthPermission,
      )
    HomeWidgetKind.MUSIC ->
      MusicOriginGlassWidget(
        island = uiState.originIsland,
        onToggleMediaPlayback = onToggleMediaPlayback,
        onOpenOriginIsland = onOpenOriginIsland,
      )
    HomeWidgetKind.QUICK_STATS ->
      QuickStatsGlassWidget(
        appCount = uiState.allApps.size,
        pinnedCount = uiState.pinnedApps.size,
        onOpenDrawer = onOpenDrawer,
        onOpenSettings = onOpenSettings,
      )
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HeroHomePage(
  uiState: LauncherUiState,
  draggingWidgetKind: HomeWidgetKind?,
  onWidgetBoundsChanged: (HomeWidgetKind, Rect) -> Unit,
  onStartWidgetDrag: (HomeWidgetKind, Rect, Offset) -> Unit,
  onWidgetDrag: (Offset) -> Unit,
  onWidgetDragEnd: () -> Unit,
  onEnterEditMode: () -> Unit,
  onOpenDrawer: () -> Unit,
  onOpenSettings: () -> Unit,
  onRefreshWeather: () -> Unit,
  onOpenWeatherCityPicker: () -> Unit,
  onRequestHealthPermission: () -> Unit,
  onToggleMediaPlayback: () -> Unit,
  onOpenOriginIsland: () -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  val settings = uiState.settings
  val status = uiState.systemStatus

  Column(
    modifier =
      Modifier.fillMaxSize()
        .verticalScroll(rememberScrollState())
        .combinedClickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = {},
          onLongClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onEnterEditMode()
          },
        )
        .animateContentSize(animationSpec = MonoMotion.LayoutReflowSpring)
        .padding(horizontal = 20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Spacer(modifier = Modifier.height(4.dp))

    settings.heroWidgetOrder.forEach { kind ->
      val visible =
        when (kind) {
          HomeWidgetKind.CLOCK -> settings.showClockWidget || settings.showBatteryWidget
          HomeWidgetKind.WEATHER -> settings.weatherPlacement == WeatherPlacement.HERO
          HomeWidgetKind.HEALTH -> settings.showHealthWidget
          HomeWidgetKind.MUSIC -> settings.showMusicWidget
          HomeWidgetKind.QUICK_STATS -> settings.showQuickStatsWidget
        }

      AnimatedVisibility(
        visible = visible,
        enter = fadeIn(MonoMotion.SheetSpring) + scaleIn(initialScale = 0.92f, animationSpec = MonoMotion.SheetSpring),
        exit = fadeOut(MonoMotion.SheetSpring) + scaleOut(targetScale = 0.84f, animationSpec = MonoMotion.SheetSpring),
      ) {
        var latestBounds by remember { mutableStateOf(Rect.Zero) }
        val isBeingDragged = draggingWidgetKind == kind

        val widthModifier =
          if (kind == HomeWidgetKind.WEATHER && settings.weatherWidgetSize == WeatherWidgetSize.COMPACT) {
            Modifier.fillMaxWidth(0.54f)
          } else {
            Modifier.fillMaxWidth()
          }

        Box(
          modifier = Modifier.fillMaxWidth(),
          contentAlignment =
            if (kind == HomeWidgetKind.WEATHER && settings.weatherWidgetSize == WeatherWidgetSize.COMPACT) {
              Alignment.CenterStart
            } else {
              Alignment.Center
            },
        ) {
          Box(
            modifier =
              widthModifier
                .onGloballyPositioned { coords ->
                  val r = coords.boundsInRoot()
                  latestBounds = r
                  onWidgetBoundsChanged(kind, r)
                }
                .graphicsLayer {
                  alpha = if (isBeingDragged) 0.22f else 1.0f
                }
                .pointerInput(kind) {
                  detectDragGesturesAfterLongPress(
                    onDragStart = { startOffset ->
                      onStartWidgetDrag(kind, latestBounds, startOffset)
                    },
                    onDragEnd = { onWidgetDragEnd() },
                    onDragCancel = { onWidgetDragEnd() },
                    onDrag = { change, dragAmount ->
                      change.consume()
                      onWidgetDrag(dragAmount)
                    },
                  )
                },
          ) {
            when (kind) {
              HomeWidgetKind.CLOCK ->
                ClockBatteryGlassWidget(
                  status = status,
                  showClock = settings.showClockWidget,
                  showBattery = settings.showBatteryWidget,
                  modifier = Modifier.fillMaxWidth(),
                )
              HomeWidgetKind.WEATHER ->
                WeatherGlassWidget(
                  weather = uiState.weather,
                  size = settings.weatherWidgetSize,
                  onRefresh = onRefreshWeather,
                  onOpenCityPicker = onOpenWeatherCityPicker,
                  modifier = Modifier.fillMaxWidth(),
                )
              HomeWidgetKind.HEALTH ->
                HealthGlassWidget(
                  health = uiState.health,
                  onRequestPermission = onRequestHealthPermission,
                )
              HomeWidgetKind.MUSIC ->
                MusicOriginGlassWidget(
                  island = uiState.originIsland,
                  onToggleMediaPlayback = onToggleMediaPlayback,
                  onOpenOriginIsland = onOpenOriginIsland,
                )
              HomeWidgetKind.QUICK_STATS ->
                QuickStatsGlassWidget(
                  appCount = uiState.allApps.size,
                  pinnedCount = uiState.pinnedApps.size,
                  onOpenDrawer = onOpenDrawer,
                  onOpenSettings = onOpenSettings,
                )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(64.dp))
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PinnedAppsHomePage(
  tokens: List<String>,
  appsByPackage: Map<String, AppEntry>,
  foldersById: Map<String, HomeFolder>,
  gridPreset: GridPreset,
  iconSizeDp: Float,
  showWeatherWidget: Boolean,
  weatherState: WeatherState,
  weatherSize: WeatherWidgetSize,
  draggingAppPackage: String?,
  draggingFolderId: String?,
  showDropSlots: Boolean,
  hoveredSlotIndex: Int,
  hoveredMergeSlotIndex: Int,
  draggingPinnedWeather: Boolean,
  onSlotBoundsChanged: (slotIndex: Int, Rect) -> Unit,
  onStartAppDrag: (AppEntry, localIdx: Int, Rect, Offset) -> Unit,
  onStartFolderDrag: (HomeFolder, List<AppEntry>, localIdx: Int, Rect, Offset) -> Unit,
  onItemDrag: (Offset) -> Unit,
  onItemDragEnd: () -> Unit,
  onOpenFolder: (String) -> Unit,
  onStartWeatherDrag: (Rect, Offset) -> Unit,
  onWeatherDrag: (Offset) -> Unit,
  onWeatherDragEnd: () -> Unit,
  onRefreshWeather: () -> Unit,
  onOpenWeatherCityPicker: () -> Unit,
  onLaunchApp: (AppEntry, Rect) -> Unit,
  onEnterEditMode: () -> Unit,
  onBrowseApps: () -> Unit,
) {
  val glass = MonoGlass
  val haptics = LocalHapticFeedback.current
  val cols = gridPreset.columns
  val rows = gridPreset.rows
  val visibleSlotCount = maxOf(tokens.size, if (showDropSlots) minOf(cols * rows, tokens.size + cols) else tokens.size)

  Box(
    modifier =
      Modifier.fillMaxSize()
        .combinedClickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = {},
          onLongClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onEnterEditMode()
          },
        ),
  ) {
    if (tokens.isEmpty() && !showWeatherWidget && !showDropSlots) {
      Box(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
      ) {
        LiquidGlassSurface(
          shape = RoundedCornerShape(28.dp),
          shadowElevation = 14.dp,
          strongAuroraBorder = true,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Box(
              modifier =
                Modifier.size(56.dp)
                  .clip(CircleShape)
                  .background(
                    Brush.linearGradient(
                      listOf(glass.accentCyan.copy(alpha = 0.24f), glass.accentViolet.copy(alpha = 0.24f)),
                    ),
                  )
                  .border(1.dp, glass.auroraBorderBrush, CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Outlined.GridView,
                contentDescription = null,
                tint = glass.textPrimary,
                modifier = Modifier.size(26.dp),
              )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
              text = stringResource(R.string.home_pinned_empty_title),
              style = MaterialTheme.typography.headlineSmall,
              color = glass.textPrimary,
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = stringResource(R.string.home_pinned_empty_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = glass.textSecondary,
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
              modifier =
                Modifier.clip(RoundedCornerShape(22.dp))
                  .background(
                    Brush.linearGradient(
                      listOf(glass.accentCyan.copy(alpha = 0.28f), glass.accentViolet.copy(alpha = 0.26f)),
                    ),
                  )
                  .border(1.dp, glass.auroraBorderBrush, RoundedCornerShape(22.dp))
                  .clickable(onClick = onBrowseApps)
                  .padding(horizontal = 20.dp, vertical = 12.dp)
                  .testTag("empty_pinned_browse_button"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Apps,
                contentDescription = null,
                tint = glass.textPrimary,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = stringResource(R.string.home_open_drawer_action),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = glass.textPrimary,
              )
            }
          }
        }
      }
    } else {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
      ) {
        if (showWeatherWidget) {
          var weatherBounds by remember { mutableStateOf(Rect.Zero) }
          Box(
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
            contentAlignment =
              if (weatherSize == WeatherWidgetSize.COMPACT) Alignment.CenterStart
              else Alignment.Center,
          ) {
            WeatherGlassWidget(
              weather = weatherState,
              size = weatherSize,
              onRefresh = onRefreshWeather,
              onOpenCityPicker = onOpenWeatherCityPicker,
              modifier =
                (if (weatherSize == WeatherWidgetSize.COMPACT) Modifier.fillMaxWidth(0.54f)
                else Modifier.fillMaxWidth())
                  .onGloballyPositioned { coords -> weatherBounds = coords.boundsInRoot() }
                  .graphicsLayer { alpha = if (draggingPinnedWeather) 0.22f else 1.0f }
                  .pointerInput(Unit) {
                    detectDragGesturesAfterLongPress(
                      onDragStart = { startOffset -> onStartWeatherDrag(weatherBounds, startOffset) },
                      onDragEnd = { onWeatherDragEnd() },
                      onDragCancel = { onWeatherDragEnd() },
                      onDrag = { change, dragAmount ->
                        change.consume()
                        onWeatherDrag(dragAmount)
                      },
                    )
                  },
            )
          }
        }

        val numRows = ((visibleSlotCount + cols - 1) / cols).coerceAtLeast(if (showDropSlots) 2 else 0)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          for (r in 0 until numRows) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              for (c in 0 until cols) {
                val slotIndex = r * cols + c
                val token = tokens.getOrNull(slotIndex)
                val folderId = token?.let { EditableHomePage.unwrapFolder(it) }
                val folder = folderId?.let { foldersById[it] }
                val appPkg = if (folderId == null) token?.let { EditableHomePage.unwrapApp(it) } else null
                val app = appPkg?.let { appsByPackage[it] }
                val isHovered = showDropSlots && hoveredSlotIndex == slotIndex
                val isMergeTarget = showDropSlots && hoveredMergeSlotIndex == slotIndex
                var slotBounds by remember { mutableStateOf(Rect.Zero) }
                val mergeScale by
                  animateFloatAsState(
                    targetValue = if (isMergeTarget) 1.08f else 1.0f,
                    animationSpec = MonoMotion.LiquidPillSpring,
                    label = "merge_target_scale",
                  )

                Box(
                  modifier =
                    Modifier.weight(1f)
                      .height((iconSizeDp + 38f).dp)
                      .onGloballyPositioned { coords ->
                        val rect = coords.boundsInRoot()
                        slotBounds = rect
                        if (slotIndex < visibleSlotCount) {
                          onSlotBoundsChanged(slotIndex, rect)
                        }
                      },
                  contentAlignment = Alignment.Center,
                ) {
                  if (showDropSlots && slotIndex < visibleSlotCount) {
                    Box(
                      modifier =
                        Modifier.fillMaxSize()
                          .padding(horizontal = 4.dp, vertical = 2.dp)
                          .clip(RoundedCornerShape(20.dp))
                          .background(
                            when {
                              isMergeTarget -> glass.accentViolet.copy(alpha = if (glass.isDark) 0.30f else 0.22f)
                              isHovered -> glass.accentCyan.copy(alpha = if (glass.isDark) 0.24f else 0.18f)
                              else -> {
                                if (glass.isDark) Color.White.copy(alpha = 0.06f)
                                else Color.White.copy(alpha = 0.34f)
                              }
                            },
                          )
                          .border(
                            width = if (isHovered || isMergeTarget) 1.6.dp else 0.9.dp,
                            brush =
                              if (isHovered || isMergeTarget) glass.auroraBorderBrush
                              else glass.subtleFrostBorderBrush,
                            shape = RoundedCornerShape(20.dp),
                          ),
                    )
                  }

                  when {
                    folder != null -> {
                      val previewApps = remember(folder.packages, appsByPackage) {
                        folder.packages.mapNotNull { appsByPackage[it] }
                      }
                      val isDraggingThis = draggingFolderId == folder.id
                      Box(
                        modifier =
                          Modifier.fillMaxSize()
                            .graphicsLayer {
                              alpha = if (isDraggingThis) 0.18f else 1.0f
                              scaleX = mergeScale
                              scaleY = mergeScale
                            }
                            .pointerInput(folder.id, slotIndex) {
                              detectDragGesturesAfterLongPress(
                                onDragStart = { startOffset ->
                                  onStartFolderDrag(folder, previewApps, slotIndex, slotBounds, startOffset)
                                },
                                onDragEnd = { onItemDragEnd() },
                                onDragCancel = { onItemDragEnd() },
                                onDrag = { change, dragAmount ->
                                  change.consume()
                                  onItemDrag(dragAmount)
                                },
                              )
                            },
                        contentAlignment = Alignment.Center,
                      ) {
                        FolderPreviewTile(
                          folder = folder,
                          apps = previewApps,
                          iconSize = iconSizeDp.dp,
                          isMergeHighlighted = isMergeTarget,
                          onClick = { onOpenFolder(folder.id) },
                          modifier = Modifier.fillMaxSize(),
                        )
                      }
                    }

                    app != null -> {
                      val isDraggingThis = draggingAppPackage == app.packageName
                      var iconBounds by remember { mutableStateOf(Rect.Zero) }
                      Box(
                        modifier =
                          Modifier.fillMaxSize()
                            .graphicsLayer {
                              alpha = if (isDraggingThis) 0.18f else 1.0f
                              scaleX = mergeScale
                              scaleY = mergeScale
                            }
                            .pointerInput(app.packageName, slotIndex) {
                              detectDragGesturesAfterLongPress(
                                onDragStart = { startOffset ->
                                  onStartAppDrag(app, slotIndex, slotBounds, startOffset)
                                },
                                onDragEnd = { onItemDragEnd() },
                                onDragCancel = { onItemDragEnd() },
                                onDrag = { change, dragAmount ->
                                  change.consume()
                                  onItemDrag(dragAmount)
                                },
                              )
                            },
                      ) {
                        LauncherAppIconTile(
                          app = app,
                          iconSize = iconSizeDp.dp,
                          showLabel = true,
                          enableLongClick = false,
                          onClick = { onLaunchApp(app, iconBounds) },
                          onLongClick = {},
                          onBoundsChanged = { iconBounds = it },
                          modifier = Modifier.fillMaxSize(),
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(36.dp))
      }
    }
  }
}

@Composable
private fun ClockBatteryGlassWidget(
  status: SystemStatus,
  showClock: Boolean,
  showBattery: Boolean,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  LiquidGlassSurface(
    modifier = modifier.testTag("hero_clock_widget"),
    shape = RoundedCornerShape(30.dp),
    shadowElevation = 18.dp,
    strongAuroraBorder = true,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 22.dp),
      horizontalArrangement =
        if (showClock && showBattery) Arrangement.SpaceBetween else Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (showClock) {
        Column(
          modifier = if (showBattery) Modifier.weight(1f) else Modifier,
          horizontalAlignment = if (showBattery) Alignment.Start else Alignment.CenterHorizontally,
        ) {
          Row(verticalAlignment = Alignment.Bottom) {
            Text(
              text = status.timeText,
              style = MaterialTheme.typography.displayLarge.copy(fontSize = 58.sp, lineHeight = 62.sp),
              color = glass.textPrimary,
              maxLines = 1,
            )
            if (status.periodText.isNotEmpty()) {
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = status.periodText,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = glass.accentCyan,
                modifier = Modifier.padding(bottom = 10.dp),
              )
            }
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = status.dateText,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
            color = glass.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      if (showBattery) {
        val batteryColor =
          when {
            status.isCharging -> glass.chargingColor
            status.batteryPercent <= 15 -> glass.destructiveColor
            else -> glass.accentCyan
          }
        Box(
          modifier =
            Modifier.clip(RoundedCornerShape(20.dp))
              .background(
                if (glass.isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.56f),
              )
              .border(width = 0.75.dp, brush = glass.subtleFrostBorderBrush, shape = RoundedCornerShape(20.dp))
              .padding(horizontal = 16.dp, vertical = 10.dp)
              .semantics { contentDescription = "${status.batteryPercent}% battery" },
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector =
                if (status.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
              contentDescription =
                stringResource(
                  if (status.isCharging) R.string.cd_charging else R.string.cd_battery_status,
                ),
              tint = batteryColor,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "${status.batteryPercent}%",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              color = glass.textPrimary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun QuickStatsGlassWidget(
  appCount: Int,
  pinnedCount: Int,
  onOpenDrawer: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  val glass = MonoGlass
  LiquidGlassSurface(
    shape = RoundedCornerShape(24.dp),
    shadowElevation = 14.dp,
    strongAuroraBorder = true,
    modifier = Modifier.fillMaxWidth().testTag("hero_quick_stats_widget"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f).clickable(onClick = onOpenDrawer),
      ) {
        Icon(
          imageVector = Icons.Outlined.AutoAwesome,
          contentDescription = null,
          tint = glass.accentCyan,
          modifier = Modifier.size(20.dp),
        )
        Column {
          Text(
            text = stringResource(R.string.widget_stats_apps_format, appCount),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = glass.textPrimary,
          )
          Text(
            text = stringResource(R.string.widget_stats_pinned_format, pinnedCount),
            style = MaterialTheme.typography.labelSmall,
            color = glass.textSecondary,
          )
        }
      }
      Box(
        modifier =
          Modifier.clip(RoundedCornerShape(14.dp))
            .background(
              Brush.linearGradient(
                listOf(glass.accentCyan.copy(alpha = 0.22f), glass.accentViolet.copy(alpha = 0.22f)),
              ),
            )
            .border(0.75.dp, glass.auroraBorderBrush, RoundedCornerShape(14.dp))
            .clickable(onClick = onOpenSettings)
            .padding(horizontal = 12.dp, vertical = 8.dp),
      ) {
        Text(
          text = stringResource(R.string.settings_title).substringBefore(" "),
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
        )
      }
    }
  }
}

@Composable
private fun CompactSearchCapsule(
  onTapSearch: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  Box(
    modifier =
      modifier
        .height(48.dp)
        .clip(CircleShape)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onTapSearch,
        )
        .testTag("home_search_pill"),
    contentAlignment = Alignment.Center,
  ) {
    LiquidGlassSurface(
      shape = CircleShape,
      elevated = false,
      strongAuroraBorder = true,
      shadowElevation = 10.dp,
    ) {
      Row(
        modifier = Modifier.height(34.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = stringResource(R.string.cd_search_icon),
          tint = glass.textPrimary.copy(alpha = 0.90f),
          modifier = Modifier.size(15.dp),
        )
        Text(
          text = stringResource(R.string.home_search_hint),
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
          color = glass.textPrimary.copy(alpha = 0.92f),
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun LiquidGlassDock(
  dockApps: List<AppEntry>,
  iconSizeDp: Float,
  draggingAppPackage: String?,
  isDropHighlighted: Boolean,
  hoveredDockSlot: Int,
  onDockBoundsChanged: (Rect) -> Unit,
  onSlotBoundsChanged: (Int, Rect) -> Unit,
  onLaunchApp: (AppEntry, Rect) -> Unit,
  onStartDockDrag: (AppEntry, dockIdx: Int, Rect, Offset) -> Unit,
  onDockDrag: (Offset) -> Unit,
  onDockDragEnd: () -> Unit,
  onOpenDrawer: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  LiquidGlassSurface(
    modifier =
      modifier
        .onGloballyPositioned { coords -> onDockBoundsChanged(coords.boundsInRoot()) }
        .let { m ->
          if (isDropHighlighted) {
            m.border(1.6.dp, glass.auroraBorderBrush, RoundedCornerShape(32.dp))
          } else {
            m
          }
        }
        .testTag("home_glass_dock"),
    shape = RoundedCornerShape(32.dp),
    elevated = true,
    strongAuroraBorder = true,
    shadowElevation = if (isDropHighlighted) 26.dp else 20.dp,
  ) {
    if (dockApps.isEmpty()) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clickable(onClick = onOpenDrawer)
            .padding(vertical = 18.dp, horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.Apps,
          contentDescription = null,
          tint = glass.accentCyan,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.home_open_drawer_action),
          style = MaterialTheme.typography.labelLarge,
          color = glass.textPrimary,
        )
      }
    } else {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        dockApps.forEachIndexed { index, app ->
          var slotBounds by remember { mutableStateOf(Rect.Zero) }
          var iconBounds by remember { mutableStateOf(Rect.Zero) }
          val isDraggingThis = draggingAppPackage == app.packageName
          val slotHovered = hoveredDockSlot == index

          Box(
            modifier =
              Modifier.weight(1f)
                .onGloballyPositioned { coords ->
                  val r = coords.boundsInRoot()
                  slotBounds = r
                  onSlotBoundsChanged(index, r)
                }
                .let { m ->
                  if (slotHovered) {
                    m.clip(RoundedCornerShape(18.dp))
                      .background(glass.accentCyan.copy(alpha = 0.22f))
                      .border(1.dp, glass.auroraBorderBrush, RoundedCornerShape(18.dp))
                  } else {
                    m
                  }
                }
                .graphicsLayer { alpha = if (isDraggingThis) 0.18f else 1.0f }
                .pointerInput(app.packageName, index) {
                  detectDragGesturesAfterLongPress(
                    onDragStart = { startOffset ->
                      onStartDockDrag(app, index, slotBounds, startOffset)
                    },
                    onDragEnd = { onDockDragEnd() },
                    onDragCancel = { onDockDragEnd() },
                    onDrag = { change, dragAmount ->
                      change.consume()
                      onDockDrag(dragAmount)
                    },
                  )
                },
            contentAlignment = Alignment.Center,
          ) {
            LauncherAppIconTile(
              app = app,
              iconSize = iconSizeDp.dp,
              showLabel = false,
              inDock = true,
              enableLongClick = false,
              onClick = { onLaunchApp(app, iconBounds) },
              onLongClick = {},
              onBoundsChanged = { iconBounds = it },
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }
    }
  }
}
