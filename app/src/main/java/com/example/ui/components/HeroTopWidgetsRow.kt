package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.model.LauncherUiState
import com.example.model.SystemStatus
import com.example.model.WeatherConditionKind
import com.example.model.WeatherState
import com.example.ui.theme.MonoGlass
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.absoluteValue

/**
 * Top Dark 3D Liquid Glass widgets row for the Mono Launcher Hero Home Screen.
 * Combines a sleek Clock & Weather frosted glass card on the left with a swipeable
 * compact Today Widget Stack (Battery ring, Quick Notes, Calendar) on the right.
 */
@Composable
fun HeroTopWidgetsRow(
  uiState: LauncherUiState,
  onRefreshWeather: () -> Unit,
  onOpenWeatherCityPicker: () -> Unit,
  onOpenCalendar: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val quickNotesActions = LocalQuickNotesActions.current

  Row(
    modifier = modifier.fillMaxWidth().height(154.dp).testTag("hero_top_widgets_row"),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    HeroWeatherClockGlassCard(
      status = uiState.systemStatus,
      weather = uiState.weather,
      showClock = uiState.settings.showClockWidget,
      showBatteryPill = uiState.settings.showBatteryWidget,
      onRefreshWeather = onRefreshWeather,
      onOpenWeatherCityPicker = onOpenWeatherCityPicker,
      modifier = Modifier.weight(1.16f).fillMaxHeight(),
    )

    HeroCompactTodayStackCard(
      uiState = uiState,
      onOpenQuickNotes = quickNotesActions.onOpenExpandedEditor,
      onOpenCalendar = onOpenCalendar,
      modifier = Modifier.weight(0.84f).fillMaxHeight(),
    )
  }
}

@Composable
private fun HeroWeatherClockGlassCard(
  status: SystemStatus,
  weather: WeatherState,
  showClock: Boolean,
  showBatteryPill: Boolean,
  onRefreshWeather: () -> Unit,
  onOpenWeatherCityPicker: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val weatherIcon = resolveWeatherIcon(weather.conditionKind, weather.isDay)
  val weatherTint = resolveWeatherTint(weather.conditionKind, weather.isDay)
  val cardShape = RoundedCornerShape(28.dp)

  LiquidGlassSurface(
    shape = cardShape,
    elevated = false,
    strongAuroraBorder = true,
    shadowElevation = 18.dp,
    modifier = modifier.testTag("hero_clock_widget"),
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.linearGradient(
              colors =
                if (glass.isDark) {
                  listOf(
                    Color(0xFF132A5C).copy(alpha = 0.28f),
                    Color(0xFF0A1430).copy(alpha = 0.14f),
                    Color(0xFF281754).copy(alpha = 0.24f),
                  )
                } else {
                  listOf(
                    Color(0xFFBAE6FD).copy(alpha = 0.24f),
                    Color.Transparent,
                  )
                },
            ),
          )
          .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top row: Time + glowing animated Weather condition badge.
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        if (showClock) {
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.Bottom) {
              Text(
                text = status.timeText,
                style =
                  MaterialTheme.typography.displaySmall.copy(
                    fontSize = 36.sp,
                    lineHeight = 38.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1.0).sp,
                  ),
                color = glass.textPrimary,
                maxLines = 1,
              )
              if (status.periodText.isNotEmpty()) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = status.periodText,
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                  color = glass.accentCyan,
                  modifier = Modifier.padding(bottom = 5.dp),
                )
              }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = status.dateText,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
              color = glass.textSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Box(
          modifier =
            Modifier.size(38.dp)
              .clip(CircleShape)
              .background(weatherTint.copy(alpha = 0.16f))
              .border(0.9.dp, Color.White.copy(alpha = 0.28f), CircleShape)
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.28f)),
                onClick = onRefreshWeather,
              ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = weatherIcon,
            contentDescription = weather.conditionLabel.ifEmpty { "Weather" },
            tint = weatherTint,
            modifier = Modifier.size(21.dp),
          )
        }
      }

      // Bottom frosted weather & city pill (tap temperature to refresh, city to switch).
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = if (glass.isDark) 0.08f else 0.42f))
            .border(0.75.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier =
            Modifier.weight(1f)
              .clip(RoundedCornerShape(10.dp))
              .clickable(onClick = onOpenWeatherCityPicker),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.LocationOn,
            contentDescription = "Choose city",
            tint = glass.accentCyan,
            modifier = Modifier.size(13.dp),
          )
          Text(
            text = weather.cityName.ifEmpty { "City" },
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = glass.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Spacer(modifier = Modifier.width(6.dp))

        Row(
          modifier =
            Modifier.clip(RoundedCornerShape(10.dp))
              .clickable(onClick = onRefreshWeather)
              .padding(horizontal = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          val tempText = weather.temperatureC?.let { "${it}°" } ?: "--°"
          Text(
            text = tempText,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = glass.textPrimary,
            maxLines = 1,
          )
          if (showBatteryPill && weather.temperatureC == null) {
            Text(
              text = "${status.batteryPercent}%",
              style = MaterialTheme.typography.labelSmall,
              color = glass.accentCyan,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HeroCompactTodayStackCard(
  uiState: LauncherUiState,
  onOpenQuickNotes: () -> Unit,
  onOpenCalendar: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })
  val flingBehavior =
    PagerDefaults.flingBehavior(
      state = pagerState,
      snapAnimationSpec = MonoMotion.SpotlightSpring,
    )

  LiquidGlassSurface(
    shape = RoundedCornerShape(28.dp),
    elevated = false,
    strongAuroraBorder = true,
    shadowElevation = 18.dp,
    modifier = modifier.testTag("hero_compact_today_stack"),
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.linearGradient(
              colors =
                if (glass.isDark) {
                  listOf(
                    Color(0xFF28195A).copy(alpha = 0.28f),
                    Color(0xFF0B142E).copy(alpha = 0.14f),
                    Color(0xFF0A274A).copy(alpha = 0.26f),
                  )
                } else {
                  listOf(
                    Color(0xFFE0E7FF).copy(alpha = 0.28f),
                    Color.Transparent,
                  )
                },
            ),
          ),
    ) {
      HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = 1,
        flingBehavior = flingBehavior,
        modifier = Modifier.fillMaxSize(),
      ) { page ->
        Box(
          modifier =
            Modifier.fillMaxSize().graphicsLayer {
              val offset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
              val scale = lerp(1f, 0.90f, offset)
              scaleX = scale
              scaleY = scale
              alpha = lerp(1f, 0.45f, offset)
            },
        ) {
          when (page) {
            0 -> CompactStackQuickNoteFace(uiState = uiState, onClick = onOpenQuickNotes)
            1 -> CompactStackBatteryFace(status = uiState.systemStatus)
            else -> CompactStackCalendarFace(eventCount = uiState.upcomingEvents.size, onClick = onOpenCalendar)
          }
        }
      }

      // Slim frosted page dots floating at the bottom of the compact stack card.
      Row(
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        repeat(3) { idx ->
          val active = pagerState.currentPage == idx
          val dotWidth by
            animateDpAsState(
              targetValue = if (active) 14.dp else 5.dp,
              animationSpec =
                androidx.compose.animation.core.spring(
                  dampingRatio = 0.86f,
                  stiffness = 3200f,
                ),
              label = "hero_stack_dot_$idx",
            )
          Box(
            modifier =
              Modifier.height(5.dp)
                .width(dotWidth)
                .clip(CircleShape)
                .background(
                  if (active) glass.accentCyan else Color.White.copy(alpha = 0.30f),
                ),
          )
        }
      }
    }
  }
}

@Composable
private fun CompactStackQuickNoteFace(
  uiState: LauncherUiState,
  onClick: () -> Unit,
) {
  val glass = MonoGlass
  val note = uiState.quickNotesState.activeNote
  val snippet =
    note.content.trim().ifEmpty { "Tap to jot a quick note…" }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.24f)),
          onClick = onClick,
        )
        .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 22.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.EditNote,
          contentDescription = "Quick Notes",
          tint = Color(0xFFFBBF24),
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = "Quick Note",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = Color(0xFFFBBF24),
          maxLines = 1,
        )
      }
      if (note.isPinned) {
        Icon(
          imageVector = Icons.Rounded.PushPin,
          contentDescription = "Pinned",
          tint = glass.accentCyan,
          modifier = Modifier.size(13.dp),
        )
      }
    }

    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
      Text(
        text = note.displayTitle,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = glass.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = snippet,
        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 15.sp),
        color = glass.textSecondary.copy(alpha = 0.86f),
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Spacer(modifier = Modifier.height(2.dp))
  }
}

@Composable
private fun CompactStackBatteryFace(status: SystemStatus) {
  val glass = MonoGlass
  val accentColor =
    when {
      status.isCharging -> glass.chargingColor
      status.batteryPercent <= 15 -> glass.destructiveColor
      else -> glass.accentCyan
    }
  val sweep = (status.batteryPercent.coerceIn(0, 100) / 100f) * 360f

  Column(
    modifier = Modifier.fillMaxSize().padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 22.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = if (status.isCharging) "Charging" else "Battery",
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = accentColor,
      maxLines = 1,
    )

    Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val stroke = 7.dp.toPx()
        val inset = stroke * 0.5f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        drawArc(
          color = Color.White.copy(alpha = 0.14f),
          startAngle = 0f,
          sweepAngle = 360f,
          useCenter = false,
          topLeft = Offset(inset, inset),
          size = arcSize,
          style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        drawArc(
          brush = Brush.sweepGradient(listOf(accentColor, glass.accentViolet, accentColor)),
          startAngle = -90f,
          sweepAngle = sweep,
          useCenter = false,
          topLeft = Offset(inset, inset),
          size = arcSize,
          style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
      }
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
          imageVector = if (status.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = "${status.batteryPercent}%",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = glass.textPrimary,
        )
      }
    }

    Text(
      text = "Phone Power",
      style = MaterialTheme.typography.labelSmall,
      color = glass.textSecondary,
      maxLines = 1,
    )
  }
}

@Composable
private fun CompactStackCalendarFace(
  eventCount: Int,
  onClick: () -> Unit,
) {
  val glass = MonoGlass
  val now = remember { Calendar.getInstance() }
  val dayOfWeek = remember(now) { SimpleDateFormat("EEEE", Locale.ENGLISH).format(now.time).uppercase(Locale.ENGLISH) }
  val dayNum = remember(now) { now.get(Calendar.DAY_OF_MONTH).toString() }
  val monthName = remember(now) { SimpleDateFormat("MMMM", Locale.ENGLISH).format(now.time) }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.24f)),
          onClick = onClick,
        )
        .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 22.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.CalendarMonth,
        contentDescription = "Calendar",
        tint = Color(0xFFF472B6),
        modifier = Modifier.size(15.dp),
      )
      Text(
        text = dayOfWeek.take(9),
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
        color = Color(0xFFF472B6),
        maxLines = 1,
      )
    }

    Column {
      Text(
        text = dayNum,
        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 38.sp),
        color = glass.textPrimary,
      )
      Text(
        text = monthName,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
        color = glass.textSecondary,
        maxLines = 1,
      )
    }

    Text(
      text = if (eventCount > 0) "$eventCount upcoming today" else "Tap to open Calendar",
      style = MaterialTheme.typography.labelSmall,
      color = glass.accentCyan,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

private fun resolveWeatherIcon(kind: WeatherConditionKind, isDay: Boolean): ImageVector =
  when (kind) {
    WeatherConditionKind.CLEAR -> if (isDay) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay
    WeatherConditionKind.PARTLY_CLOUDY -> if (isDay) Icons.Rounded.WbCloudy else Icons.Rounded.NightsStay
    WeatherConditionKind.CLOUDY -> Icons.Rounded.Cloud
    WeatherConditionKind.RAIN -> Icons.Rounded.Grain
    WeatherConditionKind.STORM -> Icons.Rounded.Thunderstorm
    WeatherConditionKind.SNOW -> Icons.Rounded.AcUnit
    WeatherConditionKind.FOG -> Icons.Rounded.Cloud
  }

private fun resolveWeatherTint(kind: WeatherConditionKind, isDay: Boolean): Color =
  when (kind) {
    WeatherConditionKind.CLEAR -> if (isDay) Color(0xFFFBBF24) else Color(0xFF93C5FD)
    WeatherConditionKind.PARTLY_CLOUDY -> Color(0xFF38BDF8)
    WeatherConditionKind.CLOUDY -> Color(0xFFCBD5E1)
    WeatherConditionKind.RAIN -> Color(0xFF38BDF8)
    WeatherConditionKind.STORM -> Color(0xFFC084FC)
    WeatherConditionKind.SNOW -> Color(0xFFE0F2FE)
    WeatherConditionKind.FOG -> Color(0xFF94A3B8)
  }
