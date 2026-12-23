package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.model.AppEntry
import com.example.model.EditableHomePage
import com.example.model.LauncherUiState
import com.example.model.MonoCompanionApps
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MonoMotion
import com.example.ui.components.StyledAppIconBadge
import com.example.ui.theme.MonoGlass

/**
 * Home Screen Edit Mode overlay entered by long-pressing empty space on the Home screen.
 * Displays a floating top `1 / N` page counter + Done pill, a swipeable horizontal thumbnail
 * strip (fixed Hero Home + up to 6 reorderable/removable editable pages + Add Page card), and
 * a floating frosted-glass 4-action bottom toolbar ("Wallpapers", "System style", "Widgets", "Settings").
 */
@Composable
fun HomeEditModeOverlay(
  visible: Boolean,
  uiState: LauncherUiState,
  currentHomePage: Int,
  onSelectPageAndExit: (pageIndex: Int) -> Unit,
  onDone: () -> Unit,
  onAddPage: () -> Unit,
  onRemovePage: (pageId: String) -> Unit,
  onReorderPage: (fromIndex: Int, toIndex: Int) -> Unit,
  onOpenWallpapers: () -> Unit,
  onOpenSystemStyle: () -> Unit,
  onOpenWidgets: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  val glass = MonoGlass
  val density = LocalDensity.current
  val haptics = LocalHapticFeedback.current

  val editablePages = uiState.resolvedEditablePages
  val totalPages = 1 + editablePages.size
  val appsByPackage = uiState.appsByPackage
  val heroOffset = uiState.heroHomePagerIndex // 1 (Today sits at 0)
  val focusedStripIndex = (currentHomePage - heroOffset).coerceIn(0, (totalPages - 1).coerceAtLeast(0))
  val displayPageNumber = focusedStripIndex + 1
  val canAddMore = editablePages.size < MonoCompanionApps.MAX_EDITABLE_PAGES
  val listState = rememberLazyListState()
  val snapFling = rememberSnapFlingBehavior(lazyListState = listState)

  LaunchedEffect(visible) {
    if (visible) {
      listState.scrollToItem(focusedStripIndex)
    }
  }

  val visibleCenterPage by remember(totalPages) {
    derivedStateOf {
      val layout = listState.layoutInfo
      if (layout.visibleItemsInfo.isEmpty()) {
        displayPageNumber
      } else {
        val viewportCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2
        val closest =
          layout.visibleItemsInfo
            .filter { it.index < totalPages }
            .minByOrNull { info ->
              kotlin.math.abs((info.offset + info.size / 2) - viewportCenter)
            }
        ((closest?.index ?: focusedStripIndex) + 1).coerceIn(1, totalPages)
      }
    }
  }

  var draggingPageId by remember { mutableStateOf<String?>(null) }
  var draggingEditableIdx by remember { mutableIntStateOf(-1) }
  var dragOffsetX by remember { mutableFloatStateOf(0f) }

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(animationSpec = MonoMotion.EditModeSpring),
    exit = fadeOut(animationSpec = MonoMotion.EditModeSpring),
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            if (glass.isDark) Color(0xFF040812).copy(alpha = 0.58f)
            else Color(0xFFE5EEFC).copy(alpha = 0.48f),
          )
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {},
          )
          .testTag("home_edit_mode_overlay"),
    ) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Top Bar: page counter pill (1/N) + Done button.
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .widthIn(max = 600.dp)
              .padding(horizontal = 18.dp, vertical = 12.dp)
              .animateEnterExit(
                enter =
                  slideInVertically(
                    initialOffsetY = { -it / 2 },
                    animationSpec = MonoMotion.EditModeSlideSpring,
                  ) + fadeIn(animationSpec = MonoMotion.EditModeSpring),
                exit =
                  slideOutVertically(
                    targetOffsetY = { -it / 2 },
                    animationSpec = MonoMotion.EditModeSlideSpring,
                  ) + fadeOut(animationSpec = MonoMotion.EditModeSpring),
              ),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          LiquidGlassSurface(
            shape = CircleShape,
            elevated = true,
            strongAuroraBorder = true,
            shadowElevation = 10.dp,
          ) {
            Text(
              text = stringResource(R.string.edit_mode_page_counter, visibleCenterPage, totalPages),
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
              color = glass.textPrimary,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            )
          }

          LiquidGlassSurface(
            shape = CircleShape,
            elevated = true,
            strongAuroraBorder = true,
            shadowElevation = 10.dp,
            modifier = Modifier.height(48.dp),
          ) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .background(
                    Brush.linearGradient(
                      listOf(
                        glass.accentCyan.copy(alpha = 0.28f),
                        glass.accentViolet.copy(alpha = 0.26f),
                      ),
                    ),
                  )
                  .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.28f)),
                    onClick = onDone,
                  )
                  .padding(horizontal = 20.dp)
                  .testTag("edit_mode_done_button"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(R.string.edit_mode_done),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = glass.textPrimary,
              )
            }
          }
        }

        Text(
          text = stringResource(R.string.edit_mode_reorder_hint),
          style = MaterialTheme.typography.labelMedium,
          color = glass.textSecondary,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
        )

        Spacer(modifier = Modifier.weight(1f))

        // Swipeable thumbnail strip showing Hero Home + editable pages + Add Page (+).
        val cardStepPx = with(density) { (168.dp + 16.dp).toPx() }
        LazyRow(
          state = listState,
          flingBehavior = snapFling,
          contentPadding = PaddingValues(horizontal = 28.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier =
            Modifier.fillMaxWidth()
              .animateEnterExit(
                enter =
                  scaleIn(
                    initialScale = 0.88f,
                    animationSpec = MonoMotion.EditModeSpring,
                  ) + fadeIn(animationSpec = MonoMotion.EditModeSpring),
                exit =
                  scaleOut(
                    targetScale = 0.90f,
                    animationSpec = MonoMotion.EditModeSpring,
                  ) + fadeOut(animationSpec = MonoMotion.EditModeSpring),
              )
              .testTag("edit_mode_thumbnail_strip"),
        ) {
          // Fixed Hero Home thumbnail (pager index 1, non-removable / non-draggable).
          item(key = "hero_home_thumb") {
            HeroThumbnailCard(
              timeText = uiState.systemStatus.timeText,
              temperatureC = uiState.weather.temperatureC,
              isActive = focusedStripIndex == 0,
              onClick = { onSelectPageAndExit(heroOffset) },
            )
          }

          // Editable page thumbnails (pager indices 2..N+1).
          itemsIndexed(items = editablePages, key = { _, page -> page.id }) { editableIdx, page ->
            val isDragging = draggingPageId == page.id
            val liftScale by
              animateFloatAsState(
                targetValue = if (isDragging) 1.06f else 1.0f,
                animationSpec = MonoMotion.DragLiftSpring,
                label = "edit_thumb_lift",
              )
            val pageApps =
              page.resolvedItems.flatMap { token ->
                val fId = EditableHomePage.unwrapFolder(token)
                if (fId != null) {
                  uiState.foldersById[fId]?.packages?.mapNotNull { appsByPackage[it] }.orEmpty()
                } else {
                  EditableHomePage.unwrapApp(token)?.let { appsByPackage[it] }?.let { listOf(it) }.orEmpty()
                }
              }

            EditablePageThumbnailCard(
              page = page,
              pageNumber = editableIdx + 2,
              apps = pageApps,
              isActive = focusedStripIndex == editableIdx + 1,
              isDragging = isDragging,
              onClick = { onSelectPageAndExit(heroOffset + editableIdx + 1) },
              onRemove = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onRemovePage(page.id)
              },
              modifier =
                Modifier.animateItem(placementSpec = MonoMotion.EditModeSlideSpring)
                  .zIndex(if (isDragging) 12f else 0f)
                  .graphicsLayer {
                    scaleX = liftScale
                    scaleY = liftScale
                    if (isDragging) {
                      translationX = dragOffsetX
                      shadowElevation = 24f
                    }
                  }
                  .pointerInput(page.id, editablePages.size) {
                    detectDragGesturesAfterLongPress(
                      onDragStart = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        draggingPageId = page.id
                        draggingEditableIdx = editableIdx
                        dragOffsetX = 0f
                      },
                      onDragEnd = {
                        draggingPageId = null
                        draggingEditableIdx = -1
                        dragOffsetX = 0f
                      },
                      onDragCancel = {
                        draggingPageId = null
                        draggingEditableIdx = -1
                        dragOffsetX = 0f
                      },
                      onDrag = { change, dragAmount ->
                        change.consume()
                        dragOffsetX += dragAmount.x
                        if (dragOffsetX > cardStepPx * 0.55f && draggingEditableIdx < editablePages.lastIndex) {
                          val nextIdx = draggingEditableIdx + 1
                          onReorderPage(draggingEditableIdx, nextIdx)
                          draggingEditableIdx = nextIdx
                          dragOffsetX -= cardStepPx
                          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        } else if (dragOffsetX < -cardStepPx * 0.55f && draggingEditableIdx > 0) {
                          val prevIdx = draggingEditableIdx - 1
                          onReorderPage(draggingEditableIdx, prevIdx)
                          draggingEditableIdx = prevIdx
                          dragOffsetX += cardStepPx
                          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                      },
                    )
                  },
            )
          }

          // Add Page (+) card when fewer than 6 editable pages (7 total max).
          if (canAddMore) {
            item(key = "add_page_card") {
              AddPageThumbnailCard(
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onAddPage()
                },
              )
            }
          }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Floating Frosted-Glass Bottom Toolbar with 4 actions.
        LiquidGlassSurface(
          shape = RoundedCornerShape(30.dp),
          elevated = true,
          strongAuroraBorder = true,
          shadowElevation = 22.dp,
          modifier =
            Modifier.fillMaxWidth()
              .widthIn(max = 520.dp)
              .padding(horizontal = 16.dp, vertical = 16.dp)
              .animateEnterExit(
                enter =
                  slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = MonoMotion.EditModeSlideSpring,
                  ) + fadeIn(animationSpec = MonoMotion.EditModeSpring),
                exit =
                  slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = MonoMotion.EditModeSlideSpring,
                  ) + fadeOut(animationSpec = MonoMotion.EditModeSpring),
              )
              .testTag("edit_mode_bottom_toolbar"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            EditToolbarButton(
              icon = Icons.Rounded.Wallpaper,
              label = stringResource(R.string.edit_mode_toolbar_wallpapers),
              onClick = onOpenWallpapers,
              modifier = Modifier.weight(1f).testTag("edit_toolbar_wallpapers"),
            )
            EditToolbarButton(
              icon = Icons.Outlined.AutoAwesome,
              label = stringResource(R.string.edit_mode_toolbar_style),
              onClick = onOpenSystemStyle,
              modifier = Modifier.weight(1f).testTag("edit_toolbar_style"),
            )
            EditToolbarButton(
              icon = Icons.Outlined.Widgets,
              label = stringResource(R.string.edit_mode_toolbar_widgets),
              onClick = onOpenWidgets,
              modifier = Modifier.weight(1f).testTag("edit_toolbar_widgets"),
            )
            EditToolbarButton(
              icon = Icons.Outlined.Settings,
              label = stringResource(R.string.edit_mode_toolbar_settings),
              onClick = onOpenSettings,
              modifier = Modifier.weight(1f).testTag("edit_toolbar_settings"),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HeroThumbnailCard(
  timeText: String,
  temperatureC: Int?,
  isActive: Boolean,
  onClick: () -> Unit,
) {
  val glass = MonoGlass
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    LiquidGlassSurface(
      shape = RoundedCornerShape(26.dp),
      elevated = isActive,
      strongAuroraBorder = true,
      shadowElevation = if (isActive) 18.dp else 12.dp,
      modifier =
        Modifier.width(168.dp)
          .height(286.dp)
          .clickable(onClick = onClick)
          .testTag("edit_thumb_hero"),
    ) {
      Column(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.Home,
            contentDescription = null,
            tint = glass.accentCyan,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = stringResource(R.string.edit_mode_hero_fixed),
            style = MaterialTheme.typography.labelSmall,
            color = glass.textSecondary,
            maxLines = 1,
          )
        }

        // Mini Clock glass block.
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(64.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(
                if (glass.isDark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.62f),
              )
              .border(0.75.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(16.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = timeText,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = glass.textPrimary,
          )
        }

        // Mini Weather card block.
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(54.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(
                Brush.linearGradient(
                  listOf(glass.accentCyan.copy(alpha = 0.22f), glass.accentViolet.copy(alpha = 0.18f)),
                ),
              )
              .border(0.75.dp, glass.auroraBorderBrush, RoundedCornerShape(16.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = temperatureC?.let { "$it°" } ?: "--°",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = glass.textPrimary,
          )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Mini Dock strip.
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(28.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(
                if (glass.isDark) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.56f),
              ),
        )
      }
    }
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = stringResource(R.string.home_page_label_hero),
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium),
      color = if (isActive) glass.accentCyan else glass.textSecondary,
    )
  }
}

@Composable
private fun EditablePageThumbnailCard(
  page: EditableHomePage,
  pageNumber: Int,
  apps: List<AppEntry>,
  isActive: Boolean,
  isDragging: Boolean,
  onClick: () -> Unit,
  onRemove: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(modifier = Modifier.width(168.dp).height(286.dp)) {
      LiquidGlassSurface(
        shape = RoundedCornerShape(26.dp),
        elevated = isActive || isDragging,
        strongAuroraBorder = true,
        shadowElevation = if (isDragging) 20.dp else if (isActive) 16.dp else 12.dp,
        modifier =
          Modifier.fillMaxSize()
            .clickable(onClick = onClick)
            .testTag("edit_thumb_${page.id}"),
      ) {
        if (apps.isEmpty()) {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
              text = stringResource(R.string.edit_mode_empty_page),
              style = MaterialTheme.typography.labelMedium,
              color = glass.textMuted,
              textAlign = TextAlign.Center,
            )
          }
        } else {
          Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            apps.take(12).chunked(3).forEach { rowApps ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
              ) {
                rowApps.forEach { app ->
                  StyledAppIconBadge(
                    icon = app.icon,
                    size = 38.dp,
                    packageName = app.packageName,
                    label = app.label,
                    elevatedShadow = false,
                  )
                }
              }
            }
          }
        }
      }

      // Top-right 48.dp remove touch target button.
      IconButton(
        onClick = onRemove,
        modifier =
          Modifier.align(Alignment.TopEnd)
            .size(48.dp)
            .testTag("edit_remove_${page.id}"),
      ) {
        Box(
          modifier =
            Modifier.size(28.dp)
              .clip(CircleShape)
              .background(glass.destructiveColor.copy(alpha = 0.88f))
              .border(1.dp, Color.White.copy(alpha = 0.72f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.edit_mode_remove_page_cd, pageNumber),
            tint = Color.White,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = stringResource(R.string.home_page_label_pinned, pageNumber),
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium),
      color = if (isActive) glass.accentCyan else glass.textSecondary,
    )
  }
}

@Composable
private fun AddPageThumbnailCard(
  onClick: () -> Unit,
) {
  val glass = MonoGlass
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    LiquidGlassSurface(
      shape = RoundedCornerShape(26.dp),
      elevated = false,
      strongAuroraBorder = true,
      shadowElevation = 12.dp,
      modifier =
        Modifier.width(138.dp)
          .height(286.dp)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.25f)),
            onClick = onClick,
          )
          .testTag("edit_mode_add_page_card"),
    ) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
        Box(
          modifier =
            Modifier.size(48.dp)
              .clip(CircleShape)
              .background(
                Brush.linearGradient(
                  listOf(glass.accentCyan.copy(alpha = 0.30f), glass.accentViolet.copy(alpha = 0.28f)),
                ),
              )
              .border(1.dp, glass.auroraBorderBrush, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = stringResource(R.string.edit_mode_add_page),
            tint = glass.textPrimary,
            modifier = Modifier.size(26.dp),
          )
        }
        Text(
          text = stringResource(R.string.edit_mode_add_page),
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
        )
      }
      }
    }
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = " ",
      style = MaterialTheme.typography.labelMedium,
    )
  }
}

@Composable
private fun EditToolbarButton(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  Column(
    modifier =
      modifier
        .height(58.dp)
        .clip(RoundedCornerShape(18.dp))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.24f)),
          onClick = onClick,
        )
        .padding(horizontal = 4.dp, vertical = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = glass.textPrimary,
      modifier = Modifier.size(22.dp),
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
      color = glass.textPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
    )
  }
}
