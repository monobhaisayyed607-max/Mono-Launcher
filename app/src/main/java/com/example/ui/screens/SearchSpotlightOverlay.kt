package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TipsAndUpdates
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.example.R
import com.example.model.AppEntry
import com.example.model.LauncherUiState
import com.example.ui.components.AppHighlightsGlassCard
import com.example.ui.components.IosSystemIconKind
import com.example.ui.components.IosSystemIconMapper
import com.example.ui.components.LauncherAppIconTile
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MonoAiAskCard
import com.example.ui.components.MonoAiFallbackBanner
import com.example.ui.components.MonoMotion
import com.example.ui.theme.MonoGlass

private val PRIORITY_SUGGESTED_KINDS =
  listOf(
    IosSystemIconKind.SETTINGS,
    IosSystemIconKind.PHONE,
    IosSystemIconKind.PHOTOS,
    IosSystemIconKind.CAMERA,
  )

/**
 * Super-fast iOS 27-style Dark 3D Liquid Glass swipe-down "Search or Ask" overlay.
 * Synchronizes smoothly with finger drag progress and opens/dismisses the IME in sync with
 * [MonoMotion.SpotlightSpring] using GPU-only `graphicsLayer` transforms.
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun SearchSpotlightOverlay(
  progress: Float,
  isSettledOpen: Boolean,
  isOpening: Boolean,
  uiState: LauncherUiState,
  onQueryChange: (String) -> Unit,
  onVoiceSearchClick: () -> Unit,
  onAskMonoAi: (String) -> Unit,
  onDismissMonoAiFallback: () -> Unit,
  onWebSearch: (String) -> Unit,
  onLaunchApp: (AppEntry, Rect) -> Unit,
  onLongPressApp: (AppEntry, String) -> Unit,
  onOpenAllApps: () -> Unit,
  onOpenSettings: () -> Unit,
  onDismissDragDelta: (Float) -> Unit,
  onDismissDragEnd: (velocityY: Float) -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (progress <= 0.004f) return

  val glass = MonoGlass
  val density = LocalDensity.current
  val statusBarTopPx = with(density) { WindowInsets.statusBars.asPaddingValues().calculateTopPadding().toPx() }
  val focusRequester = remember { FocusRequester() }
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current
  var measuredCardHeightPx by remember { mutableFloatStateOf(0f) }

  val clampedProgress = progress.coerceIn(0f, 1f)
  val trimmedQuery = uiState.searchQuery.trim()
  val recentApps = uiState.recentApps
  val matchingApps = remember(uiState.filteredDrawerApps, trimmedQuery) {
    if (trimmedQuery.isEmpty()) emptyList() else uiState.filteredDrawerApps.take(8)
  }
  val hotApps =
    remember(uiState.allApps, uiState.settings.appLaunchCounts, uiState.recentApps) {
      val counts = uiState.settings.appLaunchCounts
      val recentRank = uiState.settings.recentPackages.withIndex().associate { it.value to it.index }
      uiState.allApps
        .sortedWith(
          compareByDescending<AppEntry> { counts[it.packageName] ?: 0 }
            .thenBy { recentRank[it.packageName] ?: Int.MAX_VALUE }
            .thenBy { it.searchKey },
        )
        .take(8)
    }
  val gameApps =
    remember(uiState.appLibraryCategories) {
      uiState.appLibraryCategories
        .firstOrNull { it.name.equals("Games", ignoreCase = true) }
        ?.apps
        .orEmpty()
    }

  // Prioritize Settings, Phone, Photos, Camera for the top 4 full-color 3D iOS squircle row.
  val suggestedTopFour =
    remember(uiState.allApps, uiState.recentApps, uiState.dockApps) {
      val resolved = LinkedHashMap<String, AppEntry>(4)
      for (kind in PRIORITY_SUGGESTED_KINDS) {
        val match =
          uiState.allApps.firstOrNull { app ->
            app.packageName !in resolved &&
              IosSystemIconMapper.resolve(app.packageName, app.label) == kind
          }
        if (match != null) {
          resolved[match.packageName] = match
        }
      }
      if (resolved.size < 4) {
        for (candidate in uiState.recentApps + uiState.dockApps + uiState.allApps) {
          if (resolved.size >= 4) break
          if (candidate.packageName !in resolved) {
            resolved[candidate.packageName] = candidate
          }
        }
      }
      resolved.values.toList()
    }

  val dismissKeyboardNow: () -> Unit = {
    focusManager.clearFocus(force = true)
    keyboardController?.hide()
  }

  // Rise keyboard smoothly in sync when opening starts or settles open; hide immediately otherwise.
  LaunchedEffect(isOpening, isSettledOpen) {
    if (isOpening || isSettledOpen) {
      withFrameNanos { }
      val focused = runCatching { focusRequester.requestFocus() }.isSuccess
      if (!focused) {
        withFrameNanos { }
        runCatching { focusRequester.requestFocus() }
      }
      keyboardController?.show()
    } else {
      dismissKeyboardNow()
    }
  }

  // Full-screen dark smoked translucent scrim faded strictly via GPU alpha.
  Box(
    modifier =
      modifier
        .fillMaxSize()
        .graphicsLayer { alpha = clampedProgress }
        .background(glass.overlayScrimColor)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = {
            dismissKeyboardNow()
            onClose()
          },
        )
        .pointerInput(Unit) {
          val velocityTracker = VelocityTracker()
          detectVerticalDragGestures(
            onDragStart = { velocityTracker.resetTracking() },
            onDragEnd = {
              val vy = velocityTracker.calculateVelocity().y
              onDismissDragEnd(vy)
            },
            onDragCancel = { onDismissDragEnd(0f) },
            onVerticalDrag = { change, dragAmount ->
              velocityTracker.addPosition(change.uptimeMillis, change.position)
              if (dragAmount < -3f) {
                dismissKeyboardNow()
              }
              if (dragAmount < 0f || progress < 1f) {
                onDismissDragDelta(dragAmount)
              }
            },
          )
        }
        .testTag("search_spotlight_overlay"),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 560.dp)
          .align(Alignment.TopCenter)
          .windowInsetsPadding(WindowInsets.statusBars)
          .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
          .padding(horizontal = 16.dp, vertical = 10.dp)
          .animateContentSize(animationSpec = MonoMotion.SpotlightSizeSpring)
          .onSizeChanged { size ->
            if (size.height > 0) measuredCardHeightPx = size.height.toFloat()
          }
          .graphicsLayer {
            val hiddenOffsetPx = -(measuredCardHeightPx.takeIf { it > 0f } ?: 720f) - statusBarTopPx - 36f
            translationY = lerp(hiddenOffsetPx, 0f, progress)
            val cardScale = lerp(0.95f, 1.0f, clampedProgress)
            scaleX = cardScale
            scaleY = cardScale
            alpha = (clampedProgress * 1.45f).coerceIn(0f, 1f)
          }
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {},
          ),
    ) {
      // Top frosted pill: "Search or Ask" with microphone icon (system voice input, no mic permission).
      val pillShape = RoundedCornerShape(30.dp)
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(58.dp)
            .clip(pillShape)
            .background(glass.glassElevatedFillColor)
            .background(
              Brush.verticalGradient(
                0.0f to Color.White.copy(alpha = 0.16f),
                0.26f to Color.White.copy(alpha = 0.04f),
                1.0f to Color.Black.copy(alpha = 0.12f),
              ),
            )
            .drawWithContent {
              drawContent()
              val rimStart = size.width * 0.14f
              val rimEnd = size.width * 0.86f
              drawLine(
                brush =
                  Brush.horizontalGradient(
                    0.0f to Color.Transparent,
                    0.5f to Color.White.copy(alpha = 0.56f),
                    1.0f to Color.Transparent,
                    startX = rimStart,
                    endX = rimEnd,
                  ),
                start = Offset(rimStart, 1f),
                end = Offset(rimEnd, 1f),
                strokeWidth = 1.5f,
              )
            }
            .border(1.dp, glass.auroraBorderBrush, pillShape)
            .padding(start = 18.dp, end = 6.dp),
        contentAlignment = Alignment.CenterStart,
      ) {
        Row(
          modifier = Modifier.fillMaxSize(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = stringResource(R.string.cd_search_icon),
            tint = glass.accentCyan,
            modifier = Modifier.size(21.dp),
          )
          Spacer(modifier = Modifier.width(11.dp))
          Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (uiState.searchQuery.isEmpty()) {
              Text(
                text = stringResource(R.string.spotlight_input_hint),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                color = Color.White.copy(alpha = 0.62f),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
              )
            }
            BasicTextField(
              value = uiState.searchQuery,
              onValueChange = onQueryChange,
              singleLine = true,
              textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = Color.White,
                fontWeight = FontWeight.Medium,
              ),
              cursorBrush = SolidColor(glass.accentCyan),
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
              keyboardActions =
                KeyboardActions(
                  onSearch = {
                    if (trimmedQuery.isNotEmpty()) {
                      val first = matchingApps.firstOrNull()
                      dismissKeyboardNow()
                      if (first != null) {
                        onLaunchApp(first, Rect.Zero)
                      } else {
                        onAskMonoAi(trimmedQuery)
                      }
                    }
                  },
                ),
              modifier =
                Modifier.fillMaxWidth()
                  .focusRequester(focusRequester)
                  .testTag("spotlight_search_input"),
            )
          }

          if (uiState.searchQuery.isNotEmpty()) {
            IconButton(
              onClick = { onQueryChange("") },
              modifier = Modifier.size(48.dp).testTag("spotlight_clear_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.cd_clear_search),
                tint = Color.White.copy(alpha = 0.78f),
                modifier = Modifier.size(19.dp),
              )
            }
          }

          IconButton(
            onClick = {
              dismissKeyboardNow()
              onVoiceSearchClick()
            },
            modifier = Modifier.size(48.dp).testTag("spotlight_voice_button"),
          ) {
            Box(
              modifier =
                Modifier.size(34.dp)
                  .clip(CircleShape)
                  .background(Color.White.copy(alpha = 0.11f))
                  .border(0.75.dp, Color.White.copy(alpha = 0.22f), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Mic,
                contentDescription = stringResource(R.string.spotlight_voice_cd),
                tint = glass.accentCyan,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Smoked 3D Liquid Glass results panel (Suggested 4 icons + Frosted Recents card / Search results).
      LiquidGlassSurface(
        shape = RoundedCornerShape(30.dp),
        elevated = true,
        strongAuroraBorder = true,
        shadowElevation = 24.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .verticalScroll(rememberScrollState())
              .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
        ) {
          if (trimmedQuery.isEmpty()) {
            // 1. Row of 4 full-color 3D iOS squircle suggested apps (Settings, Phone, Photos, Camera).
            if (suggestedTopFour.isNotEmpty()) {
              Text(
                text = stringResource(R.string.spotlight_suggestions),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White.copy(alpha = 0.72f),
                modifier = Modifier.padding(horizontal = 4.dp),
              )
              Spacer(modifier = Modifier.height(10.dp))
              Row(
                modifier = Modifier.fillMaxWidth().testTag("spotlight_suggested_row"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
              ) {
                suggestedTopFour.forEach { app ->
                  var itemBounds by remember(app.packageName) { mutableStateOf(Rect.Zero) }
                  Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                  ) {
                    LauncherAppIconTile(
                      app = app,
                      iconSize = 54.dp,
                      showLabel = true,
                      labelColor = Color.White.copy(alpha = 0.94f),
                      onClick = {
                        dismissKeyboardNow()
                        onLaunchApp(app, itemBounds)
                      },
                      onLongClick = { onLongPressApp(app, "spotlight") },
                      onBoundsChanged = { itemBounds = it },
                      modifier = Modifier.fillMaxWidth(),
                    )
                  }
                }
              }
              Spacer(modifier = Modifier.height(14.dp))
            }

            // 2. Frosted "Recents" card displaying recent apps + quick actions.
            val recentsShape = RoundedCornerShape(22.dp)
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(recentsShape)
                  .background(Color.White.copy(alpha = 0.06f))
                  .border(0.85.dp, glass.subtleFrostBorderBrush, recentsShape)
                  .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 14.dp)
                  .testTag("spotlight_recents_card"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.History,
                  contentDescription = null,
                  tint = glass.accentCyan,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = stringResource(R.string.spotlight_recent_apps),
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                  color = Color.White.copy(alpha = 0.88f),
                )
              }

              if (recentApps.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                  contentPadding = PaddingValues(horizontal = 0.dp),
                  modifier = Modifier.fillMaxWidth().testTag("spotlight_recent_apps_row"),
                ) {
                  items(items = recentApps.take(6), key = { it.packageName }) { app ->
                    var itemBounds by remember(app.packageName) { mutableStateOf(Rect.Zero) }
                    LauncherAppIconTile(
                      app = app,
                      iconSize = 46.dp,
                      showLabel = true,
                      labelColor = Color.White.copy(alpha = 0.86f),
                      onClick = {
                        dismissKeyboardNow()
                        onLaunchApp(app, itemBounds)
                      },
                      onLongClick = { onLongPressApp(app, "spotlight") },
                      onBoundsChanged = { itemBounds = it },
                      modifier = Modifier.width(70.dp),
                    )
                  }
                }
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.10f), thickness = 0.75.dp)
                Spacer(modifier = Modifier.height(10.dp))
              } else {
                Spacer(modifier = Modifier.height(10.dp))
              }

              val weatherQuery = stringResource(R.string.spotlight_chip_weather)
              val newsQuery = stringResource(R.string.spotlight_chip_news)
              val tipsQuery = stringResource(R.string.spotlight_chip_tips)

              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                SpotlightSuggestionChip(
                  icon = Icons.Rounded.Apps,
                  label = stringResource(R.string.spotlight_chip_all_apps),
                  onClick = {
                    dismissKeyboardNow()
                    onOpenAllApps()
                  },
                )
                SpotlightSuggestionChip(
                  icon = Icons.Outlined.Settings,
                  label = stringResource(R.string.spotlight_chip_settings),
                  onClick = {
                    dismissKeyboardNow()
                    onOpenSettings()
                  },
                )
                SpotlightSuggestionChip(
                  icon = Icons.Outlined.WbSunny,
                  label = weatherQuery,
                  onClick = {
                    dismissKeyboardNow()
                    onWebSearch(weatherQuery)
                  },
                )
                SpotlightSuggestionChip(
                  icon = Icons.Rounded.Newspaper,
                  label = newsQuery,
                  onClick = {
                    dismissKeyboardNow()
                    onWebSearch(newsQuery)
                  },
                )
                SpotlightSuggestionChip(
                  icon = Icons.Outlined.TipsAndUpdates,
                  label = tipsQuery,
                  onClick = {
                    dismissKeyboardNow()
                    onAskMonoAi(tipsQuery)
                  },
                )
              }
            }

            // Missing Mono AI Chat fallback banner (toast + web search option).
            Spacer(modifier = Modifier.height(12.dp))
            MonoAiFallbackBanner(
              query = uiState.pendingMonoAiFallbackQuery,
              onSearchWeb = { query ->
                dismissKeyboardNow()
                onWebSearch(query)
              },
              onDismiss = onDismissMonoAiFallback,
            )

            // Mono AI Chat — Ask AI tabbed card (Ask AI | Hot Apps | Mini Games).
            MonoAiAskCard(
              hotApps = hotApps,
              gameApps = gameApps,
              onAskPrompt = { prompt ->
                dismissKeyboardNow()
                onAskMonoAi(prompt)
              },
              onLaunchApp = { app, bounds ->
                dismissKeyboardNow()
                onLaunchApp(app, bounds)
              },
              onLongPressApp = onLongPressApp,
              onOpenAllApps = {
                dismissKeyboardNow()
                onOpenAllApps()
              },
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Expandable "App highlights" (Generated by AI) card directly below Ask AI.
            AppHighlightsGlassCard()
          } else {
            // Live matching apps while typing.
            if (matchingApps.isNotEmpty()) {
              Text(
                text = stringResource(R.string.spotlight_matching_apps),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White.copy(alpha = 0.72f),
                modifier = Modifier.padding(horizontal = 4.dp),
              )
              Spacer(modifier = Modifier.height(8.dp))
              LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                items(items = matchingApps, key = { it.packageName }) { app ->
                  var itemBounds by remember(app.packageName) { mutableStateOf(Rect.Zero) }
                  LauncherAppIconTile(
                    app = app,
                    iconSize = 52.dp,
                    showLabel = true,
                    labelColor = Color.White.copy(alpha = 0.94f),
                    onClick = {
                      dismissKeyboardNow()
                      onLaunchApp(app, itemBounds)
                    },
                    onLongClick = { onLongPressApp(app, "spotlight") },
                    onBoundsChanged = { itemBounds = it },
                    modifier = Modifier.width(72.dp),
                  )
                }
              }
              Spacer(modifier = Modifier.height(14.dp))
            }

            // Highlighted "Ask or search" Mono AI Chat handoff row.
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(20.dp))
                  .background(
                    Brush.linearGradient(
                      listOf(
                        glass.accentCyan.copy(alpha = 0.26f),
                        glass.accentViolet.copy(alpha = 0.26f),
                      ),
                    ),
                  )
                  .border(1.dp, glass.auroraBorderBrush, RoundedCornerShape(20.dp))
                  .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.3f)),
                    onClick = {
                      dismissKeyboardNow()
                      onAskMonoAi(trimmedQuery)
                    },
                  )
                  .padding(horizontal = 14.dp, vertical = 14.dp)
                  .testTag("spotlight_ask_web_action"),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = stringResource(R.string.spotlight_ask_web_format, trimmedQuery),
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = Color.White,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = stringResource(R.string.spotlight_ask_mono_ai_subtitle),
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White.copy(alpha = 0.72f),
                  maxLines = 1,
                )
              }
              Icon(
                imageVector = Icons.Rounded.NorthEast,
                contentDescription = null,
                tint = glass.accentCyan,
                modifier = Modifier.size(18.dp),
              )
            }

            Spacer(modifier = Modifier.height(10.dp))
            MonoAiFallbackBanner(
              query = uiState.pendingMonoAiFallbackQuery,
              onSearchWeb = { query ->
                dismissKeyboardNow()
                onWebSearch(query)
              },
              onDismiss = onDismissMonoAiFallback,
            )
          }

          Spacer(modifier = Modifier.height(12.dp))
          Box(
            modifier =
              Modifier.align(Alignment.CenterHorizontally)
                .width(42.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.34f)),
          )
        }
      }
    }
  }
}

@Composable
private fun SpotlightSuggestionChip(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
) {
  val glass = MonoGlass
  Row(
    modifier =
      Modifier.clip(RoundedCornerShape(18.dp))
        .background(Color.White.copy(alpha = 0.08f))
        .border(0.75.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(18.dp))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.24f)),
          onClick = onClick,
        )
        .padding(horizontal = 12.dp, vertical = 9.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = glass.accentCyan,
      modifier = Modifier.size(15.dp),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
      color = Color.White.copy(alpha = 0.92f),
      maxLines = 1,
    )
  }
}
