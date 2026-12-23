package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppEntry
import com.example.model.AppLibraryCategory
import com.example.ui.theme.MonoGlass

/**
 * Right-side auto-categorized "App Library" page displaying a top frosted "App library" search pill
 * and 2x2 rounded translucent glass category cards (Recent, Social, Entertainment, Games, Utilities,
 * Productivity), each with 3 large launchable icons and 1 mini 2x2 cluster to expand that category.
 */
@Composable
fun AppLibraryPage(
  categories: List<AppLibraryCategory>,
  allApps: List<AppEntry>,
  iconSizeDp: Float,
  onLaunchApp: (AppEntry, Rect) -> Unit,
  onSearchFocusedChanged: (Boolean) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  var query by remember { mutableStateOf("") }
  var expandedCategory by remember { mutableStateOf<AppLibraryCategory?>(null) }

  val trimmed = query.trim().lowercase()
  val filteredApps =
    remember(trimmed, allApps) {
      if (trimmed.isEmpty()) emptyList()
      else allApps.filter { it.searchKey.contains(trimmed) || it.packageName.contains(trimmed) }
    }

  Box(modifier = modifier.fillMaxSize().testTag("app_library_page")) {
    Column(
      modifier = Modifier.fillMaxSize().imePadding().padding(horizontal = 18.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Frosted top "App library" search pill.
      LiquidGlassSurface(
        shape = CircleShape,
        elevated = true,
        strongAuroraBorder = true,
        shadowElevation = 12.dp,
        modifier = Modifier.fillMaxWidth().height(50.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxSize().padding(start = 16.dp, end = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = stringResource(R.string.cd_search_icon),
            tint = glass.accentCyan,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
              Text(
                text = stringResource(R.string.app_library_search_hint),
                style = MaterialTheme.typography.bodyLarge,
                color = glass.textMuted,
                maxLines = 1,
              )
            }
              BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = glass.textPrimary),
                cursorBrush = SolidColor(glass.accentCyan),
                modifier =
                  Modifier.fillMaxWidth()
                    .onFocusChanged { focusState ->
                      onSearchFocusedChanged(focusState.isFocused)
                    }
                    .testTag("app_library_search_input"),
              )
          }
          if (query.isNotEmpty()) {
            IconButton(
              onClick = { query = "" },
              modifier = Modifier.size(48.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.cd_clear_search),
                tint = glass.textSecondary,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      if (trimmed.isNotEmpty()) {
        if (filteredApps.isEmpty()) {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
              text = stringResource(R.string.app_library_no_results),
              style = MaterialTheme.typography.bodyLarge,
              color = glass.textSecondary,
            )
          }
        } else {
          LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(top = 4.dp, bottom = 72.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier =
              Modifier.fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                .drawWithContent {
                  drawContent()
                  drawRect(
                    brush =
                      Brush.verticalGradient(
                        0.0f to Color.Black,
                        0.84f to Color.Black,
                        1.0f to Color.Transparent,
                      ),
                    blendMode = BlendMode.DstIn,
                  )
                },
          ) {
            items(filteredApps, key = { it.packageName }) { app ->
              var bounds by remember { mutableStateOf(Rect.Zero) }
              LauncherAppIconTile(
                app = app,
                iconSize = iconSizeDp.dp,
                showLabel = true,
                enableLongClick = false,
                onClick = { onLaunchApp(app, bounds) },
                onLongClick = {},
                onBoundsChanged = { bounds = it },
              )
            }
          }
        }
      } else {
        Column(
          modifier =
            Modifier.fillMaxSize()
              .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
              .drawWithContent {
                drawContent()
                // Smooth bottom fade mask so category cards melt cleanly above the page pill, Search pill & Dock.
                drawRect(
                  brush =
                    Brush.verticalGradient(
                      0.0f to Color.Black,
                      0.84f to Color.Black,
                      1.0f to Color.Transparent,
                    ),
                  blendMode = BlendMode.DstIn,
                )
              }
              .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          categories.chunked(2).forEach { pair ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              pair.forEach { category ->
                AppLibraryCategoryCard(
                  category = category,
                  onLaunchApp = onLaunchApp,
                  onExpandCategory = { expandedCategory = category },
                  modifier = Modifier.weight(1f),
                )
              }
              if (pair.size == 1) {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
          Spacer(modifier = Modifier.height(76.dp))
        }
      }
    }

    // Expanded Frosted Glass Category Sheet when tapping a category title or mini 2x2 cluster.
    AnimatedVisibility(
      visible = expandedCategory != null,
      enter = fadeIn(MonoMotion.AppSpring),
      exit = fadeOut(MonoMotion.AppSpring),
    ) {
      val cat = expandedCategory ?: return@AnimatedVisibility
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(glass.overlayScrimColor.copy(alpha = 0.72f))
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = { expandedCategory = null },
            ),
        contentAlignment = Alignment.Center,
      ) {
        LiquidGlassSurface(
          shape = RoundedCornerShape(30.dp),
          elevated = true,
          strongAuroraBorder = true,
          shadowElevation = 24.dp,
          modifier =
            Modifier.fillMaxWidth()
              .widthIn(max = 420.dp)
              .padding(horizontal = 20.dp, vertical = 24.dp)
              .animateEnterExit(
                enter = scaleIn(initialScale = 0.88f, animationSpec = MonoMotion.AppSpring),
                exit = scaleOut(targetScale = 0.90f, animationSpec = MonoMotion.AppSpring),
              )
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
              ),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = cat.name,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = glass.textPrimary,
                modifier = Modifier.weight(1f),
              )
              IconButton(
                onClick = { expandedCategory = null },
                modifier = Modifier.size(48.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = stringResource(R.string.cd_close_drawer),
                  tint = glass.textSecondary,
                )
              }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LazyVerticalGrid(
              columns = GridCells.Fixed(4),
              modifier = Modifier.fillMaxWidth().height(300.dp),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              items(cat.apps, key = { it.packageName }) { app ->
                var bounds by remember { mutableStateOf(Rect.Zero) }
                LauncherAppIconTile(
                  app = app,
                  iconSize = 48.dp,
                  showLabel = true,
                  enableLongClick = false,
                  onClick = {
                    expandedCategory = null
                    onLaunchApp(app, bounds)
                  },
                  onLongClick = {},
                  onBoundsChanged = { bounds = it },
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AppLibraryCategoryCard(
  category: AppLibraryCategory,
  onLaunchApp: (AppEntry, Rect) -> Unit,
  onExpandCategory: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val topThree = category.apps.take(3)
  val miniCluster = category.apps.drop(3).take(4)
  val cd = stringResource(R.string.app_library_open_category_cd, category.name)

  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    LiquidGlassSurface(
      shape = RoundedCornerShape(28.dp),
      shadowElevation = 14.dp,
      strongAuroraBorder = true,
      modifier =
        Modifier.fillMaxWidth()
          .aspectRatio(1f)
          .graphicsLayer {}
          .testTag("library_card_${category.name}"),
    ) {
      Column(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          LibraryLargeSlot(topThree.getOrNull(0), onLaunchApp, Modifier.weight(1f))
          LibraryLargeSlot(topThree.getOrNull(1), onLaunchApp, Modifier.weight(1f))
        }
        Row(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          LibraryLargeSlot(topThree.getOrNull(2), onLaunchApp, Modifier.weight(1f))
          // 4th quadrant: Mini 2x2 cluster to expand full category sheet.
          Box(
            modifier =
              Modifier.weight(1f)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(
                  if (glass.isDark) Color.White.copy(alpha = 0.06f)
                  else Color.White.copy(alpha = 0.36f),
                )
                .clickable(
                  enabled = miniCluster.isNotEmpty() || category.apps.size > 3,
                  interactionSource = remember { MutableInteractionSource() },
                  indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.2f)),
                  onClick = onExpandCategory,
                )
                .semantics { contentDescription = cd }
                .padding(5.dp),
            contentAlignment = Alignment.Center,
          ) {
            if (miniCluster.isNotEmpty()) {
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  MiniClusterDot(miniCluster.getOrNull(0), Modifier.weight(1f))
                  MiniClusterDot(miniCluster.getOrNull(1), Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  MiniClusterDot(miniCluster.getOrNull(2), Modifier.weight(1f))
                  MiniClusterDot(miniCluster.getOrNull(3), Modifier.weight(1f))
                }
              }
            }
          }
        }
      }
    }

    Text(
      text = category.name,
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
      color = glass.textPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
      modifier =
        Modifier.clip(RoundedCornerShape(12.dp))
          .clickable(onClick = onExpandCategory)
          .padding(horizontal = 8.dp, vertical = 2.dp),
    )
  }
}

@Composable
private fun LibraryLargeSlot(
  app: AppEntry?,
  onLaunchApp: (AppEntry, Rect) -> Unit,
  modifier: Modifier = Modifier,
) {
  var bounds by remember { mutableStateOf(Rect.Zero) }
  Box(
    modifier =
      modifier
        .aspectRatio(1f)
        .onGloballyPositioned { bounds = it.boundsInRoot() },
    contentAlignment = Alignment.Center,
  ) {
    if (app != null) {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = { onLaunchApp(app, bounds) }),
        contentAlignment = Alignment.Center,
      ) {
        StyledAppIconBadge(
          icon = app.icon,
          size = 52.dp,
          packageName = app.packageName,
          label = app.label,
          elevatedShadow = true,
        )
      }
    }
  }
}

@Composable
private fun MiniClusterDot(
  app: AppEntry?,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
    if (app != null) {
      StyledAppIconBadge(
        icon = app.icon,
        size = 22.dp,
        packageName = app.packageName,
        label = app.label,
        elevatedShadow = false,
      )
    }
  }
}
