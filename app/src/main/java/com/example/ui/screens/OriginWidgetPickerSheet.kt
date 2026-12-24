package com.example.ui.screens

import android.appwidget.AppWidgetProviderInfo
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.R
import com.example.model.BuiltInWidgetCategory
import com.example.model.BuiltInWidgetStyleSpec
import com.example.model.ExternalWidgetAppGroup
import com.example.model.ExternalWidgetProvider
import com.example.model.LauncherUiState
import com.example.model.WidgetPlacementTarget
import com.example.ui.components.BuiltInWidgetStyleVisual
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MonoMotion
import com.example.ui.theme.MonoGlass
import kotlin.math.absoluteValue

private sealed interface PickerDetailTarget {
  data class BuiltIn(val category: BuiltInWidgetCategory) : PickerDetailTarget
  data class External(val group: ExternalWidgetAppGroup) : PickerDetailTarget
}

/**
 * OriginOS-style Dark 3D Liquid Glass Widget Picker sheet with:
 * - Top "Apps | Widgets" frosted segmented switch
 * - Live "Search widgets" filter bar
 * - 2-column grid of 8 built-in Liquid Glass widget categories with counts
 * - Installed third-party Android AppWidget provider list below
 * - Horizontal carousel preview screen with hardware-accelerated graphicsLayer physics and "Add" button
 */
@Composable
fun OriginWidgetPickerSheet(
  visible: Boolean,
  uiState: LauncherUiState,
  onDismiss: () -> Unit,
  onSwitchToApps: () -> Unit,
  onAddBuiltInWidget: (BuiltInWidgetCategory, Int, String, WidgetPlacementTarget) -> Unit,
  onAddExternalWidget: (ExternalWidgetProvider, WidgetPlacementTarget) -> Unit,
  onLoadExternalPreview: suspend (AppWidgetProviderInfo) -> ImageBitmap?,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  var query by remember { mutableStateOf("") }
  var detailTarget by remember { mutableStateOf<PickerDetailTarget?>(null) }

  LaunchedEffect(visible) {
    if (!visible) {
      query = ""
      detailTarget = null
    }
  }

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 10 }),
    exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 10 }),
    modifier = modifier.fillMaxSize(),
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(glass.overlayScrimColor)
          .windowInsetsPadding(WindowInsets.statusBars)
          .windowInsetsPadding(WindowInsets.navigationBars)
          .testTag("origin_widget_picker_sheet"),
    ) {
      val activeDetail = detailTarget
      if (activeDetail != null) {
        WidgetCarouselPreviewScreen(
          target = activeDetail,
          uiState = uiState,
          onBack = { detailTarget = null },
          onClose = onDismiss,
          onAddBuiltIn = onAddBuiltInWidget,
          onAddExternal = onAddExternalWidget,
          onLoadExternalPreview = onLoadExternalPreview,
        )
      } else {
        WidgetPickerBrowseContent(
          uiState = uiState,
          query = query,
          onQueryChange = { query = it },
          onDismiss = onDismiss,
          onSwitchToApps = onSwitchToApps,
          onOpenBuiltIn = { detailTarget = PickerDetailTarget.BuiltIn(it) },
          onOpenExternal = { detailTarget = PickerDetailTarget.External(it) },
        )
      }
    }
  }
}

@Composable
private fun WidgetPickerBrowseContent(
  uiState: LauncherUiState,
  query: String,
  onQueryChange: (String) -> Unit,
  onDismiss: () -> Unit,
  onSwitchToApps: () -> Unit,
  onOpenBuiltIn: (BuiltInWidgetCategory) -> Unit,
  onOpenExternal: (ExternalWidgetAppGroup) -> Unit,
) {
  val glass = MonoGlass
  val trimmed = query.trim().lowercase()

  val filteredBuiltIns =
    remember(trimmed) {
      if (trimmed.isEmpty()) BuiltInWidgetCategory.entries
      else {
        BuiltInWidgetCategory.entries.filter { cat ->
          cat.title.lowercase().contains(trimmed) ||
            cat.styles.any { it.title.lowercase().contains(trimmed) }
        }
      }
    }

  val filteredExternals =
    remember(uiState.externalWidgetGroups, trimmed) {
      if (trimmed.isEmpty()) uiState.externalWidgetGroups
      else {
        uiState.externalWidgetGroups.filter { group ->
          group.appLabel.lowercase().contains(trimmed) ||
            group.packageName.lowercase().contains(trimmed) ||
            group.providers.any { it.widgetLabel.lowercase().contains(trimmed) }
        }
      }
    }

  val builtInRows = remember(filteredBuiltIns) { filteredBuiltIns.chunked(2) }

  Column(
    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Top bar: Apps | Widgets segmented toggle + Close button
    Row(
      modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Spacer(modifier = Modifier.size(48.dp))

      Row(
        modifier =
          Modifier.clip(CircleShape)
            .background(glass.glassElevatedFillColor)
            .border(0.8.dp, glass.auroraBorderBrush, CircleShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Surface(
          onClick = onSwitchToApps,
          shape = CircleShape,
          color = Color.Transparent,
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .testTag("widget_picker_tab_apps"),
        ) {
          Text(
            text = stringResource(R.string.widget_picker_tab_apps),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
            color = glass.textSecondary,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
          )
        }
        Surface(
          onClick = {},
          shape = CircleShape,
          color = glass.accentCyan.copy(alpha = 0.22f),
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .border(0.8.dp, glass.accentCyan.copy(alpha = 0.65f), CircleShape)
              .testTag("widget_picker_tab_widgets"),
        ) {
          Text(
            text = stringResource(R.string.widget_picker_tab_widgets),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = glass.textPrimary,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
          )
        }
      }

      IconButton(
        onClick = onDismiss,
        modifier = Modifier.size(48.dp).testTag("widget_picker_close_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = stringResource(R.string.cd_close_drawer),
          tint = glass.textPrimary,
        )
      }
    }

    // Search widgets frosted bar
    LiquidGlassSurface(
      shape = CircleShape,
      shadowElevation = 6.dp,
      modifier = Modifier.fillMaxWidth().height(48.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = null,
          tint = glass.textMuted,
          modifier = Modifier.size(20.dp),
        )
        Box(modifier = Modifier.weight(1f)) {
          if (query.isEmpty()) {
            Text(
              text = stringResource(R.string.widget_picker_search_hint),
              style = MaterialTheme.typography.bodyMedium,
              color = glass.textMuted,
            )
          }
          BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = glass.textPrimary),
            cursorBrush = SolidColor(glass.accentCyan),
            modifier = Modifier.fillMaxWidth().testTag("widget_picker_search_input"),
          )
        }
        if (query.isNotEmpty()) {
          IconButton(
            onClick = { onQueryChange("") },
            modifier = Modifier.size(48.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.cd_clear_search),
              tint = glass.textSecondary,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }
    }

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentPadding = PaddingValues(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (filteredBuiltIns.isNotEmpty()) {
        item(key = "builtin_header") {
          Text(
            text = stringResource(R.string.widget_picker_builtin_section),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = glass.textPrimary,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
          )
        }

        items(items = builtInRows, key = { row -> row.joinToString("_") { it.key } }) { row ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            row.forEach { category ->
              BuiltInCategoryTile(
                category = category,
                onClick = { onOpenBuiltIn(category) },
                modifier = Modifier.weight(1f),
              )
            }
            if (row.size == 1) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }

      item(key = "third_party_header") {
        Text(
          text = stringResource(R.string.widget_picker_third_party_section),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = glass.textPrimary,
          modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp),
        )
      }

      if (uiState.isLoadingExternalWidgets && uiState.externalWidgetGroups.isEmpty()) {
        item(key = "third_party_loading") {
          Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            CircularProgressIndicator(
              color = glass.accentCyan,
              strokeWidth = 2.5.dp,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = stringResource(R.string.widget_picker_third_party_loading),
              style = MaterialTheme.typography.bodySmall,
              color = glass.textSecondary,
            )
          }
        }
      } else if (filteredExternals.isEmpty() && filteredBuiltIns.isEmpty()) {
        item(key = "no_results") {
          Text(
            text = stringResource(R.string.widget_no_search_results),
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
          )
        }
      } else if (filteredExternals.isEmpty()) {
        item(key = "third_party_empty") {
          Text(
            text = stringResource(R.string.widget_picker_third_party_empty),
            style = MaterialTheme.typography.bodySmall,
            color = glass.textMuted,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
          )
        }
      } else {
        items(items = filteredExternals, key = { it.packageName }) { group ->
          ExternalWidgetAppRow(
            group = group,
            onClick = { onOpenExternal(group) },
          )
        }
      }
    }
  }
}

@Composable
private fun BuiltInCategoryTile(
  category: BuiltInWidgetCategory,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val accent = categoryAccentColor(category, glass.accentCyan, glass.accentViolet, glass.destructiveColor, glass.chargingColor)
  val icon = categoryIcon(category)

  LiquidGlassSurface(
    shape = RoundedCornerShape(24.dp),
    shadowElevation = 10.dp,
    modifier =
      modifier.height(126.dp)
        .clickable(onClick = onClick)
        .testTag("widget_category_${category.key}"),
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              listOf(accent.copy(alpha = 0.20f), Color.Transparent),
            ),
          )
          .padding(14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Box(
          modifier =
            Modifier.size(40.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(accent.copy(alpha = 0.22f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = category.title,
            tint = accent,
            modifier = Modifier.size(22.dp),
          )
        }
        Text(
          text = category.count.toString(),
          style =
            MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              fontFeatureSettings = "tnum",
            ),
          color = glass.textPrimary,
          modifier =
            Modifier.clip(CircleShape)
              .background(glass.glassElevatedFillColor)
              .padding(horizontal = 8.dp, vertical = 3.dp),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = category.title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = glass.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text =
            if (category.count == 1) stringResource(R.string.widget_picker_count_single)
            else stringResource(R.string.widget_picker_count_format, category.count),
          style = MaterialTheme.typography.labelSmall,
          color = glass.textSecondary,
        )
      }
    }
  }
}

@Composable
private fun ExternalWidgetAppRow(
  group: ExternalWidgetAppGroup,
  onClick: () -> Unit,
) {
  val glass = MonoGlass
  val count = group.providers.size

  LiquidGlassSurface(
    shape = RoundedCornerShape(22.dp),
    shadowElevation = 6.dp,
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .testTag("external_widget_group_${group.packageName}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (group.appIcon != null) {
        Image(
          bitmap = group.appIcon,
          contentDescription = group.appLabel,
          contentScale = ContentScale.Crop,
          modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)),
        )
      } else {
        Box(
          modifier =
            Modifier.size(42.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(glass.glassElevatedFillColor),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Widgets,
            contentDescription = group.appLabel,
            tint = glass.accentCyan,
            modifier = Modifier.size(22.dp),
          )
        }
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = group.appLabel,
          style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text =
            if (count == 1) stringResource(R.string.widget_picker_count_single)
            else stringResource(R.string.widget_picker_count_format, count),
          style = MaterialTheme.typography.labelSmall,
          color = glass.textSecondary,
        )
      }

      Box(
        modifier =
          Modifier.clip(CircleShape)
            .background(glass.accentCyan.copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
      ) {
        Text(
          text = count.toString(),
          style =
            MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              fontFeatureSettings = "tnum",
            ),
          color = glass.accentCyan,
        )
      }
    }
  }
}

@Composable
private fun WidgetCarouselPreviewScreen(
  target: PickerDetailTarget,
  uiState: LauncherUiState,
  onBack: () -> Unit,
  onClose: () -> Unit,
  onAddBuiltIn: (BuiltInWidgetCategory, Int, String, WidgetPlacementTarget) -> Unit,
  onAddExternal: (ExternalWidgetProvider, WidgetPlacementTarget) -> Unit,
  onLoadExternalPreview: suspend (AppWidgetProviderInfo) -> ImageBitmap?,
) {
  val glass = MonoGlass
  var targetPage by remember { mutableStateOf(WidgetPlacementTarget.TODAY) }
  val pageCount =
    when (target) {
      is PickerDetailTarget.BuiltIn -> target.category.styles.size
      is PickerDetailTarget.External -> target.group.providers.size
    }
  val title =
    when (target) {
      is PickerDetailTarget.BuiltIn -> target.category.title
      is PickerDetailTarget.External -> target.group.appLabel
    }

  val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount.coerceAtLeast(1) })
  val flingBehavior =
    PagerDefaults.flingBehavior(
      state = pagerState,
      snapAnimationSpec = MonoMotion.SpotlightSpring,
    )

  Column(
    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier.size(48.dp).testTag("widget_carousel_back"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = stringResource(R.string.cd_navigate_back),
          tint = glass.textPrimary,
        )
      }

      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = glass.textPrimary,
        )
        Text(
          text = "${pagerState.currentPage + 1} / $pageCount",
          style =
            MaterialTheme.typography.labelSmall.copy(
              fontFeatureSettings = "tnum",
            ),
          color = glass.textSecondary,
        )
      }

      IconButton(
        onClick = onClose,
        modifier = Modifier.size(48.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = stringResource(R.string.cd_close_drawer),
          tint = glass.textPrimary,
        )
      }
    }

    HorizontalPager(
      state = pagerState,
      contentPadding = PaddingValues(horizontal = 24.dp),
      pageSpacing = 14.dp,
      beyondViewportPageCount = 1,
      flingBehavior = flingBehavior,
      modifier = Modifier.weight(1f).fillMaxWidth(),
    ) { page ->
      Box(
        modifier =
          Modifier.fillMaxSize()
            .graphicsLayer {
              val offset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
              val absOffset = offset.absoluteValue.coerceIn(0f, 1f)
              val scale = lerp(1f, 0.88f, absOffset)
              scaleX = scale
              scaleY = scale
              alpha = lerp(1f, 0.55f, absOffset)
              rotationY = offset * -8f
            },
        contentAlignment = Alignment.Center,
      ) {
        when (target) {
          is PickerDetailTarget.BuiltIn ->
            BuiltInCarouselPreviewCard(
              category = target.category,
              style = target.category.styles[page],
              uiState = uiState,
            )
          is PickerDetailTarget.External ->
            ExternalCarouselPreviewCard(
              provider = target.group.providers[page],
              onLoadPreview = onLoadExternalPreview,
            )
        }
      }
    }

    Column(
      modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      if (pageCount > 1) {
        Row(horizontalArrangement = Arrangement.Center) {
          repeat(pageCount) { idx ->
            val selected = pagerState.currentPage == idx
            Box(
              modifier =
                Modifier.padding(horizontal = 4.dp)
                  .height(6.dp)
                  .width(if (selected) 18.dp else 6.dp)
                  .clip(CircleShape)
                  .background(if (selected) glass.accentCyan else glass.textMuted.copy(alpha = 0.4f)),
            )
          }
        }
      }

      Row(
        modifier =
          Modifier.clip(CircleShape)
            .background(glass.glassElevatedFillColor)
            .border(0.8.dp, glass.subtleFrostBorderBrush, CircleShape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        WidgetPlacementTarget.entries.forEach { targetOption ->
          val selected = targetPage == targetOption
          Surface(
            onClick = { targetPage = targetOption },
            shape = CircleShape,
            color = if (selected) glass.accentCyan.copy(alpha = 0.22f) else Color.Transparent,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .border(
                  width = if (selected) 0.8.dp else 0.dp,
                  color = if (selected) glass.accentCyan.copy(alpha = 0.6f) else Color.Transparent,
                  shape = CircleShape,
                )
                .testTag("widget_target_${targetOption.key}"),
          ) {
            Text(
              text =
                stringResource(
                  if (targetOption == WidgetPlacementTarget.TODAY) R.string.widget_place_today
                  else R.string.widget_place_home,
                ),
              style =
                MaterialTheme.typography.labelMedium.copy(
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
              color = if (selected) glass.textPrimary else glass.textSecondary,
              modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp),
            )
          }
        }
      }

      Button(
        onClick = {
          when (target) {
            is PickerDetailTarget.BuiltIn -> {
              val style = target.category.styles[pagerState.currentPage]
              onAddBuiltIn(target.category, style.index, style.title, targetPage)
            }
            is PickerDetailTarget.External -> {
              val provider = target.group.providers[pagerState.currentPage]
              onAddExternal(provider, targetPage)
            }
          }
        },
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = glass.accentCyan),
        modifier =
          Modifier.fillMaxWidth()
            .height(52.dp)
            .testTag("widget_picker_add_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = null,
          tint = Color(0xFF04141F),
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = stringResource(R.string.widget_picker_add_button),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = Color(0xFF04141F),
        )
      }
    }
  }
}

@Composable
private fun BuiltInCarouselPreviewCard(
  category: BuiltInWidgetCategory,
  style: BuiltInWidgetStyleSpec,
  uiState: LauncherUiState,
) {
  val glass = MonoGlass
  val accent = categoryAccentColor(category, glass.accentCyan, glass.accentViolet, glass.destructiveColor, glass.chargingColor)

  LiquidGlassSurface(
    shape = RoundedCornerShape(30.dp),
    elevated = true,
    shadowElevation = 20.dp,
    modifier = Modifier.fillMaxWidth().height(260.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(listOf(accent.copy(alpha = 0.22f), Color.Transparent)),
          )
          .padding(22.dp),
      verticalArrangement = Arrangement.SpaceBetween,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = style.title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = glass.textPrimary,
        )
        Text(
          text = style.sizeLabel,
          style =
            MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              fontFeatureSettings = "tnum",
            ),
          color = accent,
          modifier =
            Modifier.clip(CircleShape)
              .background(accent.copy(alpha = 0.16f))
              .padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }

      Box(
        modifier = Modifier.fillMaxWidth().weight(1f),
        contentAlignment = Alignment.Center,
      ) {
        BuiltInWidgetStyleVisual(
          category = category,
          styleIndex = style.index,
          uiState = uiState,
          isPreview = true,
        )
      }

      Text(
        text = style.subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = glass.textSecondary,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
private fun ExternalCarouselPreviewCard(
  provider: ExternalWidgetProvider,
  onLoadPreview: suspend (AppWidgetProviderInfo) -> ImageBitmap?,
) {
  val glass = MonoGlass
  var previewBitmap by remember(provider.component) { mutableStateOf<ImageBitmap?>(null) }

  LaunchedEffect(provider.component) {
    previewBitmap = onLoadPreview(provider.info)
  }

  LiquidGlassSurface(
    shape = RoundedCornerShape(30.dp),
    elevated = true,
    shadowElevation = 20.dp,
    modifier = Modifier.fillMaxWidth().height(260.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(20.dp),
      verticalArrangement = Arrangement.SpaceBetween,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = provider.widgetLabel,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = glass.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Text(
          text = "${provider.minWidthDp}×${provider.minHeightDp}",
          style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
          color = glass.accentCyan,
        )
      }

      Box(
        modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
      ) {
        val bmp = previewBitmap
        if (bmp != null) {
          Image(
            bitmap = bmp,
            contentDescription = provider.widgetLabel,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
          )
        } else if (provider.appIcon != null) {
          Image(
            bitmap = provider.appIcon,
            contentDescription = provider.widgetLabel,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(72.dp).clip(RoundedCornerShape(18.dp)),
          )
        } else {
          Icon(
            imageVector = Icons.Rounded.Widgets,
            contentDescription = provider.widgetLabel,
            tint = glass.accentCyan,
            modifier = Modifier.size(56.dp),
          )
        }
      }

      Text(
        text = provider.appLabel,
        style = MaterialTheme.typography.labelMedium,
        color = glass.textSecondary,
      )
    }
  }
}

private fun categoryIcon(category: BuiltInWidgetCategory): ImageVector =
  when (category) {
    BuiltInWidgetCategory.CLOCK -> Icons.Rounded.Schedule
    BuiltInWidgetCategory.WEATHER -> Icons.Rounded.WbSunny
    BuiltInWidgetCategory.BATTERY -> Icons.Rounded.BatteryChargingFull
    BuiltInWidgetCategory.CALENDAR -> Icons.Rounded.CalendarMonth
    BuiltInWidgetCategory.NOTES -> Icons.Rounded.EditNote
    BuiltInWidgetCategory.RECORDER -> Icons.Rounded.Mic
    BuiltInWidgetCategory.MUSIC -> Icons.Rounded.MusicNote
    BuiltInWidgetCategory.ALBUMS -> Icons.Rounded.PhotoLibrary
  }

private fun categoryAccentColor(
  category: BuiltInWidgetCategory,
  cyan: Color,
  violet: Color,
  destructive: Color,
  charging: Color,
): Color =
  when (category) {
    BuiltInWidgetCategory.CLOCK -> violet
    BuiltInWidgetCategory.WEATHER -> cyan
    BuiltInWidgetCategory.BATTERY -> charging
    BuiltInWidgetCategory.CALENDAR -> destructive
    BuiltInWidgetCategory.NOTES -> Color(0xFFFBBF24)
    BuiltInWidgetCategory.RECORDER -> destructive
    BuiltInWidgetCategory.MUSIC -> cyan
    BuiltInWidgetCategory.ALBUMS -> violet
  }
