package com.example.ui.components

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetProviderInfo
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppEntry
import com.example.model.HourlyForecastPoint
import com.example.model.LauncherUiState
import com.example.model.SystemStatus
import com.example.model.TodayStackCardKind
import com.example.model.WeatherConditionKind
import com.example.model.WeatherState
import com.example.model.WidgetPlacementTarget
import com.example.model.WidgetSizePreset
import com.example.ui.theme.MonoGlass
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

/**
 * Dedicated left "Today" OS-Style Widgets Collection page featuring crisp high-contrast rounded
 * cards and hardware-accelerated graphicsLayer rendering:
 * - Weather Card (city, bold temp, weather icon, condition, H/L range, 6-hour forecast row)
 * - Suggested Apps Card (2x4 grid of uniformly locked iOS squircle icons)
 * - Calendar Month Grid Card (today highlighted in a red circular pill)
 * - Battery Ring Card (circular mint progress ring with device icon & %)
 * - Analog Clock Card (white dial, bold dark numbers, amber second hand inside dark rounded frame)
 * - Photo Memories Collage Card (white-framed 3-photo asymmetric rounded grid collage)
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TodayWidgetsPage(
  uiState: LauncherUiState,
  appWidgetHost: AppWidgetHost,
  getAppWidgetInfo: (Int) -> AppWidgetProviderInfo?,
  onLaunchApp: (AppEntry, Rect) -> Unit,
  onRefreshWeather: () -> Unit,
  onOpenWeatherCityPicker: () -> Unit,
  onPickCollagePhotos: () -> Unit,
  onRemoveCollagePhoto: (String) -> Unit,
  onEnterEditMode: () -> Unit,
  onOpenWidgetPicker: () -> Unit,
  onToggleTodayStackCard: (TodayStackCardKind, Boolean) -> Unit,
  onMoveTodayStackCard: (Int, Int) -> Unit,
  onRemoveBuiltInWidget: (String) -> Unit,
  onResizeBuiltInWidget: (String, WidgetSizePreset) -> Unit,
  onMoveBuiltInWidget: (String, WidgetPlacementTarget) -> Unit,
  onUpdateBuiltInNote: (String, String) -> Unit,
  onRemoveAppWidget: (Int) -> Unit,
  onResizeAppWidget: (Int, WidgetSizePreset) -> Unit,
  onMoveAppWidget: (Int, WidgetPlacementTarget) -> Unit,
  onOpenCalendar: () -> Unit,
  onRequestCalendarPermission: () -> Unit,
  onRequestBluetoothPermission: () -> Unit,
  onRequestNotificationAccess: () -> Unit,
  onOpenRecorder: () -> Unit,
  onToggleMediaPlayback: () -> Unit,
  onSkipNext: () -> Unit,
  onSkipPrevious: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val haptics = LocalHapticFeedback.current

  Column(
    modifier =
      modifier
        .fillMaxSize()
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
        .padding(horizontal = 18.dp, vertical = 6.dp)
        .testTag("today_widgets_page"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(R.string.today_page_title),
        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
        color = glass.textPrimary,
      )
      Surface(
        onClick = onOpenWidgetPicker,
        shape = CircleShape,
        color = glass.glassElevatedFillColor,
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .border(0.8.dp, glass.auroraBorderBrush, CircleShape)
            .testTag("today_add_widget_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            tint = glass.accentCyan,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = stringResource(R.string.today_stack_add_widget),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = glass.textPrimary,
          )
        }
      }
    }

    // 1. Customizable Swipeable Today Widget Stack (Weather, Battery Devices, Calendar Events)
    TodayWidgetStackSection(
      uiState = uiState,
      onRefreshWeather = onRefreshWeather,
      onOpenWeatherCityPicker = onOpenWeatherCityPicker,
      onOpenCalendar = onOpenCalendar,
      onRequestCalendarPermission = onRequestCalendarPermission,
      onRequestBluetoothPermission = onRequestBluetoothPermission,
      onToggleStackCard = onToggleTodayStackCard,
      onMoveStackCard = onMoveTodayStackCard,
      onOpenWidgetPicker = onOpenWidgetPicker,
    )

    // 2. Suggested Apps 2x4 Locked Squircle Card
    SuggestedAppsGlassCard(
      apps = uiState.suggestedApps8,
      iconSizeDp = uiState.settings.iconSizeDp.coerceIn(48f, 56f),
      onLaunchApp = onLaunchApp,
    )

    // 3. Calendar Month Grid + Battery Ring side-by-side
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      MinimalCalendarGlassWidget(modifier = Modifier.weight(1f))
      BatteryRingGlassWidget(
        status = uiState.systemStatus,
        modifier = Modifier.weight(1f),
      )
    }

    // 4. White-Dial Analog Clock + 3-Photo Memories Collage side-by-side
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      AnalogClockGlassWidget(modifier = Modifier.weight(1f))
      PhotoCollageMemoryWidget(
        photoFiles = uiState.settings.collagePhotoFiles,
        bitmaps = uiState.collageBitmaps,
        onPickPhotos = onPickCollagePhotos,
        onRemovePhoto = onRemoveCollagePhoto,
        modifier = Modifier.weight(1f),
      )
    }

    // 5. User-added Built-in Dark 3D Liquid Glass Widgets & Third-Party AppWidgets placed on Today
    PlacedWidgetsSection(
      uiState = uiState,
      placementFilter = WidgetPlacementTarget.TODAY,
      appWidgetHost = appWidgetHost,
      getAppWidgetInfo = getAppWidgetInfo,
      onRemoveBuiltInWidget = onRemoveBuiltInWidget,
      onResizeBuiltInWidget = onResizeBuiltInWidget,
      onMoveBuiltInWidget = onMoveBuiltInWidget,
      onUpdateBuiltInNote = onUpdateBuiltInNote,
      onRemoveAppWidget = onRemoveAppWidget,
      onResizeAppWidget = onResizeAppWidget,
      onMoveAppWidget = onMoveAppWidget,
      onOpenCalendar = onOpenCalendar,
      onRequestCalendarPermission = onRequestCalendarPermission,
      onRequestBluetoothPermission = onRequestBluetoothPermission,
      onRequestNotificationAccess = onRequestNotificationAccess,
      onOpenRecorder = onOpenRecorder,
      onToggleMediaPlayback = onToggleMediaPlayback,
      onSkipNext = onSkipNext,
      onSkipPrevious = onSkipPrevious,
      onPickCollagePhotos = onPickCollagePhotos,
    )

    Spacer(modifier = Modifier.height(108.dp))
  }
}

@Composable
private fun HourlyWeatherGlassWidget(
  weather: WeatherState,
  onRefresh: () -> Unit,
  onOpenCityPicker: () -> Unit,
) {
  val glass = MonoGlass
  val isDark = glass.isDark
  val cardShape = RoundedCornerShape(28.dp)
  val tempText = weather.temperatureC?.let { "$it°C" } ?: "--°"
  val conditionText =
    weather.conditionLabel.ifBlank {
      weather.errorMessage ?: stringResource(R.string.weather_loading)
    }
  val primaryInk = glass.textPrimary
  val secondaryInk = glass.textSecondary
  val skyTintBrush =
    if (isDark) {
      Brush.verticalGradient(
        listOf(
          Color(0xFF0C1A30).copy(alpha = 0.42f),
          Color(0xFF080D16).copy(alpha = 0.24f),
        ),
      )
    } else {
      Brush.verticalGradient(
        listOf(
          Color(0xFFBAE6FD).copy(alpha = 0.22f),
          Color.Transparent,
        ),
      )
    }

  LiquidGlassSurface(
    shape = cardShape,
    elevated = false,
    strongAuroraBorder = true,
    shadowElevation = 16.dp,
    modifier =
      Modifier.fillMaxWidth()
        .testTag("today_hourly_weather_widget"),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .background(skyTintBrush)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.22f)),
            onClick = onRefresh,
          )
          .padding(horizontal = 18.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(
            modifier =
              Modifier.clip(RoundedCornerShape(12.dp))
                .background(
                  if (isDark) Color.White.copy(alpha = 0.10f)
                  else Color(0xFF0F172A).copy(alpha = 0.06f),
                )
                .border(0.65.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(12.dp))
                .clickable(onClick = onOpenCityPicker)
                .padding(horizontal = 9.dp, vertical = 4.dp)
                .testTag("today_weather_city_chip"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.LocationOn,
              contentDescription = null,
              tint = if (isDark) Color(0xFF7DD3FC) else Color(0xFF0284C7),
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = weather.cityName,
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              color = primaryInk,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Spacer(modifier = Modifier.height(6.dp))

          Text(
            text = tempText,
            style =
              MaterialTheme.typography.displayLarge.copy(
                fontSize = 42.sp,
                lineHeight = 44.sp,
                fontWeight = FontWeight.Bold,
              ),
            color = primaryInk,
            maxLines = 1,
          )

          Spacer(modifier = Modifier.height(2.dp))

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = conditionText,
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              color = primaryInk.copy(alpha = 0.92f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (weather.lowTempC != null && weather.highTempC != null) {
              Text(
                text =
                  stringResource(
                    R.string.today_weather_range_format,
                    weather.lowTempC,
                    weather.highTempC,
                  ),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = secondaryInk,
                maxLines = 1,
              )
            }
          }
        }

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          AnimatedWeatherGlyph(
            kind = weather.conditionKind,
            isDay = weather.isDay,
            size = 52.dp,
          )
          IconButton(
            onClick = onRefresh,
            modifier = Modifier.size(48.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = stringResource(R.string.weather_refresh_cd),
              tint = secondaryInk,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      // 6-hour forecast row.
      val forecastItems =
        if (weather.hourlyItems.isNotEmpty()) weather.hourlyItems
        else {
          List(6) { idx ->
            HourlyForecastPoint(
              hourLabel = if (idx == 0) "Now" else "+${idx}h",
              tempC = weather.temperatureC ?: 0,
              weatherCode = 0,
              isDay = weather.isDay,
              conditionKind = weather.conditionKind,
            )
          }
        }

      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
              if (isDark) Color.White.copy(alpha = 0.08f)
              else Color(0xFF0F172A).copy(alpha = 0.05f),
            )
            .padding(horizontal = 8.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        forecastItems.take(6).forEach { point ->
          Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = point.hourLabel,
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
              color =
                if (point.hourLabel == "Now") {
                  if (isDark) Color(0xFF7DD3FC) else Color(0xFF0284C7)
                } else secondaryInk,
              maxLines = 1,
            )
            val (glyph, tint) = forecastIconFor(point.conditionKind, point.isDay, isDark)
            Icon(
              imageVector = glyph,
              contentDescription = null,
              tint = tint,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = if (weather.temperatureC != null || weather.hourlyItems.isNotEmpty()) "${point.tempC}°" else "--°",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = primaryInk,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

private fun forecastIconFor(
  kind: WeatherConditionKind,
  isDay: Boolean,
  isDark: Boolean,
): Pair<ImageVector, Color> =
  when (kind) {
    WeatherConditionKind.CLEAR ->
      if (isDay) Icons.Rounded.WbSunny to Color(0xFFF59E0B)
      else Icons.Rounded.NightsStay to if (isDark) Color(0xFFE2E8F0) else Color(0xFF475569)
    WeatherConditionKind.PARTLY_CLOUDY ->
      Icons.Rounded.WbCloudy to if (isDark) Color(0xFFE2E8F0) else Color(0xFF64748B)
    WeatherConditionKind.CLOUDY,
    WeatherConditionKind.FOG ->
      Icons.Rounded.Cloud to if (isDark) Color(0xFFCBD5E1) else Color(0xFF64748B)
    WeatherConditionKind.RAIN ->
      Icons.Rounded.Umbrella to if (isDark) Color(0xFF7DD3FC) else Color(0xFF0284C7)
    WeatherConditionKind.STORM ->
      Icons.Rounded.Thunderstorm to Color(0xFFEAB308)
    WeatherConditionKind.SNOW ->
      Icons.Rounded.Grain to if (isDark) Color.White else Color(0xFF64748B)
  }

/**
 * Sleek high-contrast dark/frosted rounded container housing a 2x4 grid of uniformly locked
 * iOS-style squircle icons.
 */
@Composable
private fun SuggestedAppsGlassCard(
  apps: List<AppEntry>,
  iconSizeDp: Float,
  onLaunchApp: (AppEntry, Rect) -> Unit,
) {
  val glass = MonoGlass
  val cardShape = RoundedCornerShape(28.dp)

  LiquidGlassSurface(
    shape = cardShape,
    elevated = false,
    strongAuroraBorder = true,
    shadowElevation = 16.dp,
    modifier =
      Modifier.fillMaxWidth()
        .testTag("today_suggested_apps_widget"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      val rows = apps.take(8).chunked(4)
      rows.forEach { rowApps ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          for (i in 0 until 4) {
            val app = rowApps.getOrNull(i)
            Box(
              modifier = Modifier.weight(1f),
              contentAlignment = Alignment.Center,
            ) {
              if (app != null) {
                var bounds by remember { mutableStateOf(Rect.Zero) }
                LauncherAppIconTile(
                  app = app,
                  iconSize = iconSizeDp.dp,
                  showLabel = false,
                  enableLongClick = false,
                  onClick = { onLaunchApp(app, bounds) },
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

/**
 * Clean OS-style Calendar month grid card with uppercase month header, weekday initials, and
 * today's date highlighted inside a vivid red circular pill. Zero calendar permissions needed.
 */
@Composable
private fun MinimalCalendarGlassWidget(modifier: Modifier = Modifier) {
  val glass = MonoGlass
  val isDark = glass.isDark
  val cardShape = RoundedCornerShape(26.dp)
  val primaryInk = glass.textPrimary
  val weekdayInk = glass.textSecondary.copy(alpha = 0.86f)

  val calendarData =
    remember {
      val cal = Calendar.getInstance()
      val monthTitle = SimpleDateFormat("MMMM", Locale.ENGLISH).format(cal.time).uppercase(Locale.ENGLISH)
      val todayDay = cal.get(Calendar.DAY_OF_MONTH)
      val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
      cal.set(Calendar.DAY_OF_MONTH, 1)
      val firstDayOffset = cal.get(Calendar.DAY_OF_WEEK) - 1 // Sunday = 0
      val cells = buildList<Int?> {
        repeat(firstDayOffset) { add(null) }
        for (d in 1..daysInMonth) add(d)
        while (size % 7 != 0) add(null)
      }
      Triple(monthTitle, todayDay, cells.chunked(7))
    }

  val (monthTitle, todayDay, weekRows) = calendarData
  val weekdays = remember { listOf("S", "M", "T", "W", "T", "F", "S") }

  LiquidGlassSurface(
    shape = cardShape,
    elevated = false,
    strongAuroraBorder = true,
    shadowElevation = 14.dp,
    modifier =
      modifier
        .aspectRatio(1f)
        .testTag("today_calendar_widget"),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = monthTitle,
        style =
          MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
            fontSize = 11.5.sp,
          ),
        color = if (isDark) Color.White else Color(0xFFEF4444),
        maxLines = 1,
        modifier = Modifier.padding(start = 3.dp),
      )

      // Weekday row.
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        weekdays.forEach { day ->
          Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Text(
              text = day,
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold),
              color = weekdayInk,
            )
          }
        }
      }

      // Dynamic month day rows with red circular pill on today's date.
      Column(
        modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 2.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
      ) {
        weekRows.forEach { week ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            week.forEach { dayNum ->
              Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center,
              ) {
                if (dayNum != null) {
                  val isToday = dayNum == todayDay
                  Box(
                    modifier =
                      if (isToday) {
                        Modifier.size(20.dp).clip(CircleShape).background(Color(0xFFFF3B30))
                      } else {
                        Modifier.size(20.dp)
                      },
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = dayNum.toString(),
                      style =
                        MaterialTheme.typography.labelSmall.copy(
                          fontSize = 10.sp,
                          fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                        ),
                      color = if (isToday) Color.White else primaryInk.copy(alpha = 0.90f),
                      maxLines = 1,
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
}

@Composable
private fun BatteryRingGlassWidget(
  status: SystemStatus,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val percent = status.batteryPercent.coerceIn(0, 100)
  val ringColor =
    when {
      percent <= 15 && !status.isCharging -> glass.destructiveColor
      else -> Color(0xFF34D399)
    }
  val trackColor =
    if (glass.isDark) Color.White.copy(alpha = 0.14f)
    else Color(0xFF0F172A).copy(alpha = 0.10f)

  LiquidGlassSurface(
    shape = RoundedCornerShape(26.dp),
    shadowElevation = 14.dp,
    strongAuroraBorder = true,
    modifier = modifier.aspectRatio(1f).testTag("today_battery_ring_widget"),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(R.string.today_battery_title),
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = glass.textSecondary,
        modifier = Modifier.align(Alignment.Start),
      )

      Box(
        modifier = Modifier.size(76.dp),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val strokePx = 7.dp.toPx()
          val inset = strokePx / 2f
          val arcSize = Size(size.width - strokePx, size.height - strokePx)
          drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
          )
          drawArc(
            color = ringColor,
            startAngle = -90f,
            sweepAngle = (percent / 100f) * 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
          )
        }
        Icon(
          imageVector = Icons.Rounded.PhoneAndroid,
          contentDescription = null,
          tint = glass.textPrimary,
          modifier = Modifier.size(26.dp),
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Text(
          text = "$percent%",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = glass.textPrimary,
        )
        Text(
          text =
            if (status.isCharging) stringResource(R.string.today_battery_charging)
            else stringResource(R.string.today_battery_device),
          style = MaterialTheme.typography.labelSmall,
          color = if (status.isCharging) ringColor else glass.textMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

/**
 * OS-style Analog Clock Card featuring a crisp white circular dial with bold dark numerals,
 * fine minute ticks, dark hour/minute hands, and a thin amber second hand inside a dark rounded frame.
 */
@Composable
private fun AnalogClockGlassWidget(modifier: Modifier = Modifier) {
  val glass = MonoGlass
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
  LaunchedEffect(Unit) {
    while (true) {
      nowMillis = System.currentTimeMillis()
      delay(1000L)
    }
  }
  val cal = remember(nowMillis) { Calendar.getInstance().apply { timeInMillis = nowMillis } }
  val sec = cal.get(Calendar.SECOND)
  val min = cal.get(Calendar.MINUTE)
  val hr = cal.get(Calendar.HOUR)

  val frameShape = RoundedCornerShape(26.dp)
  val isDark = glass.isDark
  val numberColor =
    if (isDark) android.graphics.Color.rgb(248, 250, 252)
    else android.graphics.Color.rgb(17, 24, 39)
  val numberPaint =
    remember(isDark) {
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = numberColor
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
    }

  LiquidGlassSurface(
    shape = frameShape,
    elevated = false,
    strongAuroraBorder = true,
    shadowElevation = 14.dp,
    modifier =
      modifier
        .aspectRatio(1f)
        .testTag("today_analog_clock_widget"),
  ) {
    Box(
      modifier = Modifier.fillMaxSize().padding(9.dp),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val r = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Deep smoked translucent glass dial (zero flat opaque white circle).
        drawCircle(
          brush =
            Brush.radialGradient(
              colors =
                if (isDark) {
                  val dialTop = (glass.backdropOpacity * 0.96f).coerceIn(0.46f, 0.94f)
                  val dialBot = (glass.backdropOpacity + 0.08f).coerceIn(0.52f, 0.98f)
                  listOf(Color(0xFF151E2E).copy(alpha = dialTop), Color(0xFF070B13).copy(alpha = dialBot))
                } else {
                  listOf(Color.White.copy(alpha = 0.72f), Color(0xFFE2E8F0).copy(alpha = 0.56f))
                },
              center = Offset(center.x, center.y - r * 0.25f),
              radius = r * 1.25f,
            ),
          radius = r,
          center = center,
        )
        drawCircle(
          brush =
            Brush.verticalGradient(
              colors =
                listOf(
                  Color.White.copy(alpha = if (isDark) 0.42f else 0.78f),
                  Color.White.copy(alpha = if (isDark) 0.12f else 0.26f),
                ),
            ),
          radius = r - 0.6.dp.toPx(),
          center = center,
          style = Stroke(width = 1.dp.toPx()),
        )

        // 60 fine minute/hour ticks.
        val hourTickColor = if (isDark) Color.White.copy(alpha = 0.90f) else Color(0xFF0F172A)
        val minTickColor = if (isDark) Color.White.copy(alpha = 0.32f) else Color(0xFF94A3B8)
        for (i in 0 until 60) {
          val angle = (i * 6.0 - 90.0) * (PI / 180.0)
          val isHour = i % 5 == 0
          val inner = r * (if (isHour) 0.85f else 0.89f)
          val outer = r * 0.95f
          drawLine(
            color = if (isHour) hourTickColor else minTickColor,
            start = Offset(center.x + (cos(angle) * inner).toFloat(), center.y + (sin(angle) * inner).toFloat()),
            end = Offset(center.x + (cos(angle) * outer).toFloat(), center.y + (sin(angle) * outer).toFloat()),
            strokeWidth = (if (isHour) 1.6.dp else 0.9.dp).toPx(),
            cap = StrokeCap.Round,
          )
        }

        // Crisp bold numerals 1..12.
        numberPaint.textSize = r * 0.23f
        val fontMetrics = numberPaint.fontMetrics
        val verticalCenterAdjust = -(fontMetrics.ascent + fontMetrics.descent) / 2f
        val numRadius = r * 0.69f
        val native = drawContext.canvas.nativeCanvas
        for (n in 1..12) {
          val angle = (n * 30.0 - 90.0) * (PI / 180.0)
          val nx = center.x + (cos(angle) * numRadius).toFloat()
          val ny = center.y + (sin(angle) * numRadius).toFloat() + verticalCenterAdjust
          native.drawText(n.toString(), nx, ny, numberPaint)
        }

        val handColor = if (isDark) Color.White else Color(0xFF0F172A)

        // Hour hand.
        val hrAngle = (((hr + min / 60f) * 30.0) - 90.0) * (PI / 180.0)
        drawLine(
          color = handColor,
          start = center,
          end = Offset(center.x + (cos(hrAngle) * r * 0.44f).toFloat(), center.y + (sin(hrAngle) * r * 0.44f).toFloat()),
          strokeWidth = 3.8.dp.toPx(),
          cap = StrokeCap.Round,
        )

        // Minute hand.
        val minAngle = (((min + sec / 60f) * 6.0) - 90.0) * (PI / 180.0)
        drawLine(
          color = handColor.copy(alpha = 0.92f),
          start = center,
          end = Offset(center.x + (cos(minAngle) * r * 0.66f).toFloat(), center.y + (sin(minAngle) * r * 0.66f).toFloat()),
          strokeWidth = 2.6.dp.toPx(),
          cap = StrokeCap.Round,
        )

        // Thin warm amber accent second hand.
        val secAngle = ((sec * 6.0) - 90.0) * (PI / 180.0)
        val accentOrange = Color(0xFFF59E0B)
        drawLine(
          color = accentOrange,
          start = Offset(center.x - (cos(secAngle) * r * 0.14f).toFloat(), center.y - (sin(secAngle) * r * 0.14f).toFloat()),
          end = Offset(center.x + (cos(secAngle) * r * 0.80f).toFloat(), center.y + (sin(secAngle) * r * 0.80f).toFloat()),
          strokeWidth = 1.4.dp.toPx(),
          cap = StrokeCap.Round,
        )

        drawCircle(color = handColor, radius = 3.8.dp.toPx(), center = center)
        drawCircle(color = accentOrange, radius = 1.9.dp.toPx(), center = center)
      }
    }
  }
}

/**
 * White-bordered rounded Photo Memories Collage Card featuring the crisp 3-photo asymmetric grid
 * (1 large portrait on the left + 2 stacked square cells on the right). Zero storage permissions.
 */
@Composable
private fun PhotoCollageMemoryWidget(
  photoFiles: List<String>,
  bitmaps: Map<String, ImageBitmap>,
  onPickPhotos: () -> Unit,
  onRemovePhoto: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val isDark = glass.isDark
  val activeEntries = photoFiles.mapNotNull { name -> bitmaps[name]?.let { name to it } }
  val cardShape = RoundedCornerShape(26.dp)

  LiquidGlassSurface(
    shape = cardShape,
    elevated = false,
    strongAuroraBorder = true,
    shadowElevation = 14.dp,
    modifier =
      modifier
        .aspectRatio(1f)
        .testTag("today_photo_collage_widget"),
  ) {
    Box(modifier = Modifier.fillMaxSize().padding(4.dp)) {
    if (activeEntries.isEmpty()) {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.24f)),
              onClick = onPickPhotos,
            ),
        contentAlignment = Alignment.Center,
      ) {
        // Subtle 3-photo translucent glass silhouette behind prompt.
        Row(
          modifier = Modifier.fillMaxSize(),
          horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Box(
            modifier =
              Modifier.weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(topStart = 21.dp, bottomStart = 21.dp, topEnd = 6.dp, bottomEnd = 6.dp))
                .background(
                  if (isDark) Brush.verticalGradient(listOf(Color.White.copy(0.11f), Color.White.copy(0.04f)))
                  else Brush.verticalGradient(listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1))),
                ),
          )
          Column(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Box(
              modifier =
                Modifier.weight(1f)
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 21.dp, bottomStart = 6.dp, bottomEnd = 6.dp))
                  .background(if (isDark) Color(0xFF7CE8FF).copy(alpha = 0.12f) else Color(0xFFDBEAFE)),
            )
            Box(
              modifier =
                Modifier.weight(1f)
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 6.dp, bottomEnd = 21.dp))
                  .background(if (isDark) Color(0xFFA78BFA).copy(alpha = 0.12f) else Color(0xFFF1F5F9)),
            )
          }
        }
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(4.dp),
          modifier =
            Modifier.clip(RoundedCornerShape(16.dp))
              .background(
                if (isDark) Color(0xFF090E18).copy(alpha = 0.86f)
                else Color.White.copy(alpha = 0.88f),
              )
              .border(0.75.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(16.dp))
              .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.AddPhotoAlternate,
            contentDescription = stringResource(R.string.today_photos_manage_cd),
            tint = glass.textPrimary,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = stringResource(R.string.today_photos_empty_title),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = glass.textPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
          )
          Text(
            text = stringResource(R.string.today_photos_empty_cta),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = glass.textSecondary,
            textAlign = TextAlign.Center,
            maxLines = 1,
          )
        }
      }
    } else {
      Box(modifier = Modifier.fillMaxSize()) {
        when (activeEntries.size) {
          1 -> {
            CollageCell(
              filename = activeEntries[0].first,
              bitmap = activeEntries[0].second,
              onRemove = onRemovePhoto,
              shape = RoundedCornerShape(21.dp),
              modifier = Modifier.fillMaxSize(),
            )
          }
          2 -> {
            Row(
              modifier = Modifier.fillMaxSize(),
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              CollageCell(
                filename = activeEntries[0].first,
                bitmap = activeEntries[0].second,
                onRemove = onRemovePhoto,
                shape = RoundedCornerShape(topStart = 21.dp, bottomStart = 21.dp, topEnd = 6.dp, bottomEnd = 6.dp),
                modifier = Modifier.weight(1f).fillMaxHeight(),
              )
              CollageCell(
                filename = activeEntries[1].first,
                bitmap = activeEntries[1].second,
                onRemove = onRemovePhoto,
                shape = RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 21.dp, bottomEnd = 21.dp),
                modifier = Modifier.weight(1f).fillMaxHeight(),
              )
            }
          }
          3 -> {
            // Iconic 3-photo rounded asymmetric grid collage.
            Row(
              modifier = Modifier.fillMaxSize(),
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              CollageCell(
                filename = activeEntries[0].first,
                bitmap = activeEntries[0].second,
                onRemove = onRemovePhoto,
                shape = RoundedCornerShape(topStart = 21.dp, bottomStart = 21.dp, topEnd = 6.dp, bottomEnd = 6.dp),
                modifier = Modifier.weight(1f).fillMaxHeight(),
              )
              Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                CollageCell(
                  filename = activeEntries[1].first,
                  bitmap = activeEntries[1].second,
                  onRemove = onRemovePhoto,
                  shape = RoundedCornerShape(topStart = 6.dp, topEnd = 21.dp, bottomStart = 6.dp, bottomEnd = 6.dp),
                  modifier = Modifier.weight(1f).fillMaxWidth(),
                )
                CollageCell(
                  filename = activeEntries[2].first,
                  bitmap = activeEntries[2].second,
                  onRemove = onRemovePhoto,
                  shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 6.dp, bottomEnd = 21.dp),
                  modifier = Modifier.weight(1f).fillMaxWidth(),
                )
              }
            }
          }
          else -> {
            Column(
              modifier = Modifier.fillMaxSize(),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                CollageCell(
                  activeEntries[0].first,
                  activeEntries[0].second,
                  onRemovePhoto,
                  RoundedCornerShape(topStart = 21.dp, topEnd = 6.dp, bottomStart = 6.dp, bottomEnd = 6.dp),
                  Modifier.weight(1f).fillMaxHeight(),
                )
                CollageCell(
                  activeEntries[1].first,
                  activeEntries[1].second,
                  onRemovePhoto,
                  RoundedCornerShape(topStart = 6.dp, topEnd = 21.dp, bottomStart = 6.dp, bottomEnd = 6.dp),
                  Modifier.weight(1f).fillMaxHeight(),
                )
              }
              Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                CollageCell(
                  activeEntries[2].first,
                  activeEntries[2].second,
                  onRemovePhoto,
                  RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 21.dp, bottomEnd = 6.dp),
                  Modifier.weight(1f).fillMaxHeight(),
                )
                CollageCell(
                  activeEntries[3].first,
                  activeEntries[3].second,
                  onRemovePhoto,
                  RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 6.dp, bottomEnd = 21.dp),
                  Modifier.weight(1f).fillMaxHeight(),
                )
              }
            }
          }
        }

        Box(
          modifier =
            Modifier.align(Alignment.BottomStart)
              .padding(6.dp)
              .clip(CircleShape)
              .background(Color.Black.copy(alpha = 0.56f))
              .clickable(onClick = onPickPhotos)
              .padding(horizontal = 9.dp, vertical = 4.dp),
        ) {
          Text(
            text = stringResource(R.string.today_photos_title),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
          )
        }
        if (activeEntries.size < 4) {
          Box(
            modifier =
              Modifier.align(Alignment.BottomEnd)
                .padding(5.dp)
                .size(28.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.56f))
                .border(0.75.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                .clickable(onClick = onPickPhotos),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Outlined.AddPhotoAlternate,
              contentDescription = stringResource(R.string.today_photos_manage_cd),
              tint = Color.White,
              modifier = Modifier.size(15.dp),
            )
          }
        }
      }
    }
  }
  }
}

@Composable
private fun CollageCell(
  filename: String,
  bitmap: ImageBitmap,
  onRemove: (String) -> Unit,
  shape: RoundedCornerShape,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.clip(shape)) {
    Image(
      bitmap = bitmap,
      contentDescription = stringResource(R.string.today_photos_title),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier =
        Modifier.align(Alignment.TopEnd)
          .padding(4.dp)
          .size(20.dp)
          .clip(CircleShape)
          .background(Color.Black.copy(alpha = 0.56f))
          .clickable { onRemove(filename) },
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.Close,
        contentDescription = stringResource(R.string.today_photos_remove_cd),
        tint = Color.White,
        modifier = Modifier.size(12.dp),
      )
    }
  }
}
