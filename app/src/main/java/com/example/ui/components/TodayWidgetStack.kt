package com.example.ui.components

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetProviderInfo
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.ViewDay
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.BuiltInWidgetCategory
import com.example.model.LauncherUiState
import com.example.model.PlacedAppWidget
import com.example.model.PlacedBuiltInWidget
import com.example.model.TodayStackCardKind
import com.example.model.TodayStackEntry
import com.example.model.WeatherConditionKind
import com.example.model.WeatherState
import com.example.model.WidgetPlacementTarget
import com.example.model.WidgetSizePreset
import com.example.ui.theme.MonoGlass
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.absoluteValue

/**
 * Swipeable & customizable Today Widget Stack combining live Weather, Battery (multi-device
 * Bluetooth rings), and Calendar Events with opt-in progressive permissions and Edit Stack dialog.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TodayWidgetStackSection(
  uiState: LauncherUiState,
  onRefreshWeather: () -> Unit,
  onOpenWeatherCityPicker: () -> Unit,
  onOpenCalendar: () -> Unit,
  onRequestCalendarPermission: () -> Unit,
  onRequestBluetoothPermission: () -> Unit,
  onToggleStackCard: (TodayStackCardKind, Boolean) -> Unit,
  onMoveStackCard: (Int, Int) -> Unit,
  onOpenWidgetPicker: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val haptics = LocalHapticFeedback.current
  val stackEntries = uiState.settings.todayStack
  val enabledEntries = remember(stackEntries) { stackEntries.filter { it.enabled } }
  var showEditDialog by remember { mutableStateOf(false) }

  Column(
    modifier = modifier.fillMaxWidth().testTag("today_widget_stack_section"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Layers,
          contentDescription = null,
          tint = glass.accentCyan,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = stringResource(R.string.today_stack_title),
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
        )
      }

      Surface(
        onClick = { showEditDialog = true },
        shape = CircleShape,
        color = glass.glassElevatedFillColor,
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .border(0.8.dp, glass.subtleFrostBorderBrush, CircleShape)
            .testTag("today_stack_edit_button"),
      ) {
        Text(
          text = stringResource(R.string.today_stack_edit),
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
      }
    }

    if (enabledEntries.isEmpty()) {
      LiquidGlassSurface(
        shape = RoundedCornerShape(26.dp),
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth().clickable { showEditDialog = true },
      ) {
        Text(
          text = stringResource(R.string.today_stack_empty_hint),
          style = MaterialTheme.typography.bodySmall,
          color = glass.textSecondary,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 28.dp),
        )
      }
    } else {
      val pagerState = rememberPagerState(initialPage = 0, pageCount = { enabledEntries.size })
      val flingBehavior =
        PagerDefaults.flingBehavior(
          state = pagerState,
          snapAnimationSpec = MonoMotion.SpotlightSpring,
        )

      HorizontalPager(
        state = pagerState,
        pageSpacing = 12.dp,
        beyondViewportPageCount = 1,
        flingBehavior = flingBehavior,
        modifier =
          Modifier.fillMaxWidth()
            .combinedClickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {},
              onLongClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                showEditDialog = true
              },
            )
            .testTag("today_widget_stack_pager"),
      ) { page ->
        val entry = enabledEntries[page]
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .graphicsLayer {
                val rawOffset =
                  (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                val absOffset = rawOffset.absoluteValue.coerceIn(0f, 1f)
                val smooth = absOffset * absOffset * (3f - 2f * absOffset)
                val scale = lerp(1f, 0.92f, smooth)
                scaleX = scale
                scaleY = scale
                alpha = lerp(1f, 0.62f, smooth)
                translationY = smooth * (10f * density)
              },
        ) {
          when (entry.kind) {
            TodayStackCardKind.WEATHER ->
              StackWeatherCard(
                weather = uiState.weather,
                onRefresh = onRefreshWeather,
                onOpenCityPicker = onOpenWeatherCityPicker,
              )
            TodayStackCardKind.BATTERY ->
              StackBatteryDevicesCard(
                uiState = uiState,
                onRequestBluetooth = onRequestBluetoothPermission,
              )
            TodayStackCardKind.CALENDAR ->
              StackCalendarEventsCard(
                uiState = uiState,
                onOpenCalendar = onOpenCalendar,
                onRequestCalendar = onRequestCalendarPermission,
              )
            TodayStackCardKind.QUICK_NOTES ->
              StackQuickNotesCard(uiState = uiState)
          }
        }
      }

      if (enabledEntries.size > 1) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          enabledEntries.forEachIndexed { idx, _ ->
            Box(
              modifier =
                Modifier.padding(horizontal = 4.dp)
                  .height(6.dp)
                  .graphicsLayer {
                    val distance =
                      ((pagerState.currentPage - idx) + pagerState.currentPageOffsetFraction)
                        .absoluteValue
                        .coerceIn(0f, 1f)
                    scaleX = lerp(2.2f, 1f, distance)
                    alpha = lerp(1f, 0.36f, distance)
                  }
                  .width(6.dp)
                  .clip(CircleShape)
                  .background(glass.textPrimary),
            )
          }
        }
      }
    }
  }

  if (showEditDialog) {
    EditTodayStackDialog(
      entries = stackEntries,
      onToggle = onToggleStackCard,
      onMove = onMoveStackCard,
      onOpenWidgetPicker = {
        showEditDialog = false
        onOpenWidgetPicker()
      },
      onDismiss = { showEditDialog = false },
    )
  }
}

@Composable
private fun StackWeatherCard(
  weather: WeatherState,
  onRefresh: () -> Unit,
  onOpenCityPicker: () -> Unit,
) {
  val glass = MonoGlass
  val tempText = weather.temperatureC?.let { "$it°" } ?: "--°"
  val conditionText =
    weather.conditionLabel.ifBlank {
      weather.errorMessage ?: stringResource(R.string.weather_loading)
    }

  LiquidGlassSurface(
    shape = RoundedCornerShape(28.dp),
    shadowElevation = 14.dp,
    modifier = Modifier.fillMaxWidth().height(172.dp).testTag("stack_card_weather"),
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .background(Brush.verticalGradient(listOf(glass.accentCyan.copy(alpha = 0.16f), Color.Transparent)))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.22f)),
            onClick = onRefresh,
          )
          .padding(horizontal = 18.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f).clip(CircleShape).clickable(onClick = onOpenCityPicker).padding(vertical = 2.dp),
        ) {
          Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = glass.accentCyan, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = weather.cityName,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = glass.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        IconButton(onClick = onRefresh, modifier = Modifier.size(48.dp)) {
          Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.weather_refresh_cd), tint = glass.textSecondary, modifier = Modifier.size(18.dp))
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Icon(
            imageVector = stackWeatherIcon(weather.conditionKind, weather.isDay),
            contentDescription = conditionText,
            tint = stackWeatherTint(weather.conditionKind, weather.isDay),
            modifier = Modifier.size(38.dp),
          )
          Column {
            Text(
              text = tempText,
              style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
              color = glass.textPrimary,
            )
            Text(text = conditionText, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
        if (weather.highTempC != null && weather.lowTempC != null) {
          Text(
            text = "H:${weather.highTempC}°  L:${weather.lowTempC}°",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
            color = glass.textPrimary,
          )
        }
      }

      val hours = weather.hourlyItems.take(4)
      if (hours.isNotEmpty()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          hours.forEach { pt ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(pt.hourLabel, style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), color = glass.textMuted)
              Text("${pt.tempC}°", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"), color = glass.textPrimary)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StackBatteryDevicesCard(
  uiState: LauncherUiState,
  onRequestBluetooth: () -> Unit,
) {
  val glass = MonoGlass
  val status = uiState.systemStatus
  val phoneColor =
    when {
      status.isCharging -> glass.chargingColor
      status.batteryPercent <= 20 -> glass.destructiveColor
      else -> glass.accentCyan
    }
  val bt = uiState.bluetoothAccessories

  LiquidGlassSurface(
    shape = RoundedCornerShape(28.dp),
    shadowElevation = 14.dp,
    modifier = Modifier.fillMaxWidth().height(172.dp).testTag("stack_card_battery"),
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .background(Brush.verticalGradient(listOf(phoneColor.copy(alpha = 0.14f), Color.Transparent)))
          .padding(horizontal = 18.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.today_stack_battery_label),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
        )
        if (!uiState.hasBluetoothPermission) {
          Surface(
            onClick = onRequestBluetooth,
            shape = CircleShape,
            color = glass.accentCyan.copy(alpha = 0.18f),
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .border(0.8.dp, glass.accentCyan.copy(alpha = 0.55f), CircleShape),
          ) {
            Text(
              text = stringResource(R.string.widget_connect_devices),
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = glass.accentCyan,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        } else if (status.isCharging) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, tint = glass.chargingColor, modifier = Modifier.size(16.dp))
            Text(stringResource(R.string.today_battery_charging), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = glass.chargingColor)
          }
        }
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
        BatteryDeviceRingSlot(
          label = stringResource(R.string.today_stack_battery_phone),
          valueText = "${status.batteryPercent}%",
          fraction = (status.batteryPercent / 100f).coerceIn(0f, 1f),
          ringColor = phoneColor,
          icon = Icons.Rounded.PhoneAndroid,
          isConnected = true,
        )
        val first = bt.getOrNull(0)
        BatteryDeviceRingSlot(
          label = first?.name?.take(8) ?: stringResource(R.string.today_stack_battery_watch),
          valueText =
            when {
              first?.batteryPercent != null -> "${first.batteryPercent}%"
              first?.isConnected == true -> stringResource(R.string.widget_bt_connected)
              first != null -> stringResource(R.string.widget_bt_paired)
              else -> stringResource(R.string.today_stack_battery_ready)
            },
          fraction = (first?.batteryPercent ?: 0) / 100f,
          ringColor = glass.accentViolet,
          icon = if (first?.isWatch == true) Icons.Rounded.Watch else Icons.Rounded.Headphones,
          isConnected = first != null,
        )
        val second = bt.getOrNull(1)
        BatteryDeviceRingSlot(
          label = second?.name?.take(8) ?: stringResource(R.string.today_stack_battery_buds),
          valueText =
            when {
              second?.batteryPercent != null -> "${second.batteryPercent}%"
              second?.isConnected == true -> stringResource(R.string.widget_bt_connected)
              second != null -> stringResource(R.string.widget_bt_paired)
              else -> stringResource(R.string.today_stack_battery_ready)
            },
          fraction = (second?.batteryPercent ?: 0) / 100f,
          ringColor = glass.accentCyan,
          icon = if (second?.isWatch == true) Icons.Rounded.Watch else Icons.Rounded.Headphones,
          isConnected = second != null,
        )
      }
    }
  }
}

@Composable
private fun BatteryDeviceRingSlot(
  label: String,
  valueText: String,
  fraction: Float,
  ringColor: Color,
  icon: ImageVector,
  isConnected: Boolean,
) {
  val glass = MonoGlass
  Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
    Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val strokePx = 6.dp.toPx()
        val inset = strokePx / 2f
        val arcSize = Size(size.width - strokePx, size.height - strokePx)
        drawArc(
          color = glass.dividerColor.copy(alpha = 0.45f),
          startAngle = 0f,
          sweepAngle = 360f,
          useCenter = false,
          topLeft = Offset(inset, inset),
          size = arcSize,
          style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
        if (isConnected && fraction > 0f) {
          drawArc(
            color = ringColor,
            startAngle = -90f,
            sweepAngle = 360f * fraction.coerceIn(0f, 1f),
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
          )
        }
      }
      Icon(icon, contentDescription = label, tint = if (isConnected) glass.textPrimary else glass.textMuted, modifier = Modifier.size(21.dp))
    }
    Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = glass.textPrimary, maxLines = 1)
    Text(valueText, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontFeatureSettings = "tnum"), color = if (isConnected) ringColor else glass.textMuted, maxLines = 1)
  }
}

@Composable
private fun StackCalendarEventsCard(
  uiState: LauncherUiState,
  onOpenCalendar: () -> Unit,
  onRequestCalendar: () -> Unit,
) {
  val glass = MonoGlass
  val cal = remember { Calendar.getInstance() }
  val dayNumber = remember { cal.get(Calendar.DAY_OF_MONTH) }
  val monthTitle = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time) }
  val weekdayLabel = remember { SimpleDateFormat("EEEE", Locale.getDefault()).format(cal.time) }
  val weekDays =
    remember {
      val base = Calendar.getInstance()
      base.add(Calendar.DAY_OF_YEAR, -2)
      val fmt = SimpleDateFormat("EEE", Locale.getDefault())
      List(7) { offset ->
        val c = (base.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
        Triple(fmt.format(c.time).take(1).uppercase(Locale.getDefault()), c.get(Calendar.DAY_OF_MONTH), offset == 2)
      }
    }

  LiquidGlassSurface(
    shape = RoundedCornerShape(28.dp),
    shadowElevation = 14.dp,
    modifier =
      Modifier.fillMaxWidth()
        .height(172.dp)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = glass.destructiveColor.copy(alpha = 0.2f)),
          onClick = onOpenCalendar,
        )
        .testTag("stack_card_calendar"),
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .background(Brush.verticalGradient(listOf(glass.destructiveColor.copy(alpha = 0.14f), Color.Transparent)))
          .padding(horizontal = 18.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
          Text(weekdayLabel.uppercase(Locale.getDefault()), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = glass.destructiveColor)
          Text(
            text = "$monthTitle • $dayNumber",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
            color = glass.textPrimary,
          )
        }
        if (!uiState.hasCalendarPermission) {
          Surface(
            onClick = onRequestCalendar,
            shape = CircleShape,
            color = glass.destructiveColor.copy(alpha = 0.20f),
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .border(0.8.dp, glass.destructiveColor.copy(alpha = 0.55f), CircleShape),
          ) {
            Text(
              text = stringResource(R.string.widget_connect_calendar),
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = glass.textPrimary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        } else {
          Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = glass.destructiveColor, modifier = Modifier.size(22.dp))
        }
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        weekDays.forEach { (letter, num, isToday) ->
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier =
              Modifier.clip(RoundedCornerShape(12.dp))
                .background(if (isToday) glass.destructiveColor else Color.Transparent)
                .padding(horizontal = 8.dp, vertical = 4.dp),
          ) {
            Text(letter, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = if (isToday) Color.White else glass.textMuted)
            Text(
              text = "$num",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium, fontFeatureSettings = "tnum"),
              color = if (isToday) Color.White else glass.textPrimary,
            )
          }
        }
      }

      val nextEvent = uiState.upcomingEvents.firstOrNull()
      Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
          text = nextEvent?.let { "${it.title} · ${it.timeLabel}" } ?: stringResource(R.string.today_stack_calendar_empty),
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (nextEvent != null) FontWeight.SemiBold else FontWeight.Normal),
          color = if (nextEvent != null) glass.textPrimary else glass.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Text(
          text = stringResource(R.string.today_stack_calendar_open),
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = glass.accentCyan,
        )
      }
    }
  }
}

@Composable
private fun StackQuickNotesCard(uiState: LauncherUiState) {
  val actions = LocalQuickNotesActions.current
  LiquidGlassSurface(
    shape = RoundedCornerShape(26.dp),
    shadowElevation = 14.dp,
    strongAuroraBorder = true,
    modifier = Modifier.fillMaxWidth().testTag("stack_quick_notes_card"),
  ) {
    Box(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
      QuickNotesCard4x2(
        state = uiState.quickNotesState,
        actions = actions,
        isPreview = false,
      )
    }
  }
}

@Composable
private fun EditTodayStackDialog(
  entries: List<TodayStackEntry>,
  onToggle: (TodayStackCardKind, Boolean) -> Unit,
  onMove: (Int, Int) -> Unit,
  onOpenWidgetPicker: () -> Unit,
  onDismiss: () -> Unit,
) {
  val glass = MonoGlass

  Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
    LiquidGlassSurface(
      shape = RoundedCornerShape(30.dp),
      elevated = true,
      shadowElevation = 24.dp,
      modifier = Modifier.fillMaxWidth(0.92f).padding(vertical = 24.dp).testTag("edit_today_stack_dialog"),
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
          Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.today_stack_edit_title), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary)
            Text(stringResource(R.string.today_stack_edit_subtitle), style = MaterialTheme.typography.bodySmall, color = glass.textSecondary)
          }
          IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close_drawer), tint = glass.textPrimary)
          }
        }

        entries.forEachIndexed { idx, entry ->
          val label =
            when (entry.kind) {
              TodayStackCardKind.WEATHER -> stringResource(R.string.today_stack_weather_label)
              TodayStackCardKind.BATTERY -> stringResource(R.string.today_stack_battery_label)
              TodayStackCardKind.CALENDAR -> stringResource(R.string.today_stack_calendar_label)
              TodayStackCardKind.QUICK_NOTES -> stringResource(R.string.today_stack_quick_notes_label)
            }
          val icon =
            when (entry.kind) {
              TodayStackCardKind.WEATHER -> Icons.Rounded.WbSunny
              TodayStackCardKind.BATTERY -> Icons.Rounded.BatteryChargingFull
              TodayStackCardKind.CALENDAR -> Icons.Rounded.CalendarMonth
              TodayStackCardKind.QUICK_NOTES -> Icons.Rounded.EditNote
            }
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(glass.glassFillColor.copy(alpha = 0.65f))
                .border(0.8.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(18.dp))
                .padding(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(icon, contentDescription = null, tint = glass.accentCyan, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = glass.textPrimary, modifier = Modifier.weight(1f))
            IconButton(onClick = { onMove(idx, idx - 1) }, enabled = idx > 0, modifier = Modifier.size(48.dp)) {
              Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = stringResource(R.string.today_stack_move_up_cd), tint = if (idx > 0) glass.textPrimary else glass.textMuted.copy(alpha = 0.4f))
            }
            IconButton(onClick = { onMove(idx, idx + 1) }, enabled = idx < entries.lastIndex, modifier = Modifier.size(48.dp)) {
              Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = stringResource(R.string.today_stack_move_down_cd), tint = if (idx < entries.lastIndex) glass.textPrimary else glass.textMuted.copy(alpha = 0.4f))
            }
            Switch(
              checked = entry.enabled,
              onCheckedChange = { onToggle(entry.kind, it) },
              colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = glass.accentCyan),
            )
          }
        }

        Button(
          onClick = onOpenWidgetPicker,
          shape = CircleShape,
          colors = ButtonDefaults.buttonColors(containerColor = glass.accentCyan),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("edit_stack_add_widget_button"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFF04141F), modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.today_stack_add_widget), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color(0xFF04141F))
        }
      }
    }
  }
}

/**
 * Renders user-added built-in Dark 3D Liquid Glass widgets & bound third-party AppWidgets
 * filtered for either the Today page or the main Hero Home page, with S/M/L resize and move controls.
 */
@Composable
fun PlacedWidgetsSection(
  uiState: LauncherUiState,
  placementFilter: WidgetPlacementTarget,
  appWidgetHost: AppWidgetHost,
  getAppWidgetInfo: (Int) -> AppWidgetProviderInfo?,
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
  onPickCollagePhotos: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val builtIns =
    remember(uiState.settings.placedBuiltInWidgets, placementFilter) {
      uiState.settings.placedBuiltInWidgets.filter { it.placementTarget == placementFilter }
    }
  val externals =
    remember(uiState.settings.placedAppWidgets, placementFilter) {
      uiState.settings.placedAppWidgets.filter { it.placementTarget == placementFilter }
    }
  if (builtIns.isEmpty() && externals.isEmpty()) return

  Column(
    modifier = modifier.fillMaxWidth().testTag("placed_widgets_${placementFilter.key}"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    builtIns.forEach { widget ->
      PlacedBuiltInWidgetCard(
        widget = widget,
        uiState = uiState,
        onRemove = { onRemoveBuiltInWidget(widget.id) },
        onResize = { size -> onResizeBuiltInWidget(widget.id, size) },
        onMoveTarget = {
          val next = if (widget.placementTarget == WidgetPlacementTarget.TODAY) WidgetPlacementTarget.HOME else WidgetPlacementTarget.TODAY
          onMoveBuiltInWidget(widget.id, next)
        },
        onUpdateNote = { text -> onUpdateBuiltInNote(widget.id, text) },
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
    }

    externals.forEach { placed ->
      val info = remember(placed.appWidgetId) { getAppWidgetInfo(placed.appWidgetId) }
      PlacedThirdPartyAppWidgetCard(
        placed = placed,
        info = info,
        appWidgetHost = appWidgetHost,
        onRemove = { onRemoveAppWidget(placed.appWidgetId) },
        onResize = { size -> onResizeAppWidget(placed.appWidgetId, size) },
        onMoveTarget = {
          val next = if (placed.placementTarget == WidgetPlacementTarget.TODAY) WidgetPlacementTarget.HOME else WidgetPlacementTarget.TODAY
          onMoveAppWidget(placed.appWidgetId, next)
        },
      )
    }
  }
}

@Composable
private fun PlacedBuiltInWidgetCard(
  widget: PlacedBuiltInWidget,
  uiState: LauncherUiState,
  onRemove: () -> Unit,
  onResize: (WidgetSizePreset) -> Unit,
  onMoveTarget: () -> Unit,
  onUpdateNote: (String) -> Unit,
  onOpenCalendar: () -> Unit,
  onRequestCalendarPermission: () -> Unit,
  onRequestBluetoothPermission: () -> Unit,
  onRequestNotificationAccess: () -> Unit,
  onOpenRecorder: () -> Unit,
  onToggleMediaPlayback: () -> Unit,
  onSkipNext: () -> Unit,
  onSkipPrevious: () -> Unit,
  onPickCollagePhotos: () -> Unit,
) {
  val glass = MonoGlass
  val categoryIcon =
    when (widget.category) {
      BuiltInWidgetCategory.CLOCK -> Icons.Rounded.Schedule
      BuiltInWidgetCategory.WEATHER -> Icons.Rounded.WbSunny
      BuiltInWidgetCategory.BATTERY -> Icons.Rounded.BatteryChargingFull
      BuiltInWidgetCategory.CALENDAR -> Icons.Rounded.CalendarMonth
      BuiltInWidgetCategory.NOTES -> Icons.Rounded.EditNote
      BuiltInWidgetCategory.RECORDER -> Icons.Rounded.Mic
      BuiltInWidgetCategory.MUSIC -> Icons.Rounded.MusicNote
      BuiltInWidgetCategory.ALBUMS -> Icons.Rounded.PhotoLibrary
    }

  val minHeightDp =
    when (widget.sizePreset) {
      WidgetSizePreset.COMPACT -> 84.dp
      WidgetSizePreset.MEDIUM -> 128.dp
      WidgetSizePreset.LARGE -> 184.dp
    }

  LiquidGlassSurface(
    shape = RoundedCornerShape(26.dp),
    shadowElevation = 12.dp,
    modifier =
      Modifier.fillMaxWidth()
        .animateContentSize(animationSpec = MonoMotion.SpotlightSizeSpring)
        .testTag("placed_builtin_${widget.category.key}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      WidgetControlHeader(
        title = "${widget.category.title} · ${widget.styleTitle}",
        icon = categoryIcon,
        currentSize = widget.sizePreset,
        currentTarget = widget.placementTarget,
        onResize = onResize,
        onMoveTarget = onMoveTarget,
        onRemove = onRemove,
      )

      Box(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = minHeightDp)
            .padding(end = 10.dp),
        contentAlignment = Alignment.CenterStart,
      ) {
        BuiltInWidgetStyleVisual(
          category = widget.category,
          styleIndex = widget.styleIndex,
          uiState = uiState,
          isPreview = false,
          noteText = widget.noteText,
          onUpdateNote = onUpdateNote,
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
      }
    }
  }
}

@Composable
private fun PlacedThirdPartyAppWidgetCard(
  placed: PlacedAppWidget,
  info: AppWidgetProviderInfo?,
  appWidgetHost: AppWidgetHost,
  onRemove: () -> Unit,
  onResize: (WidgetSizePreset) -> Unit,
  onMoveTarget: () -> Unit,
) {
  val glass = MonoGlass
  val resolvedHeightDp =
    when (placed.sizePreset) {
      WidgetSizePreset.COMPACT -> placed.minHeightDp.coerceIn(96, 132)
      WidgetSizePreset.MEDIUM -> placed.minHeightDp.coerceIn(148, 220)
      WidgetSizePreset.LARGE -> maxOf(placed.minHeightDp, 240).coerceAtMost(340)
    }

  LiquidGlassSurface(
    shape = RoundedCornerShape(26.dp),
    shadowElevation = 12.dp,
    modifier =
      Modifier.fillMaxWidth()
        .animateContentSize(animationSpec = MonoMotion.SpotlightSizeSpring)
        .testTag("placed_appwidget_${placed.appWidgetId}"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
      Box(modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 2.dp)) {
        WidgetControlHeader(
          title = placed.label,
          icon = null,
          currentSize = placed.sizePreset,
          currentTarget = placed.placementTarget,
          onResize = onResize,
          onMoveTarget = onMoveTarget,
          onRemove = onRemove,
        )
      }

      if (info != null) {
        AndroidView(
          factory = { ctx ->
            appWidgetHost.createView(ctx.applicationContext, placed.appWidgetId, info).apply {
              setAppWidget(placed.appWidgetId, info)
            }
          },
          modifier =
            Modifier.fillMaxWidth()
              .height(resolvedHeightDp.dp)
              .padding(horizontal = 10.dp),
        )
      } else {
        Text(
          text = stringResource(R.string.widget_picker_third_party_empty),
          style = MaterialTheme.typography.bodySmall,
          color = glass.textMuted,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        )
      }
    }
  }
}

@Composable
private fun WidgetControlHeader(
  title: String,
  icon: ImageVector?,
  currentSize: WidgetSizePreset,
  currentTarget: WidgetPlacementTarget,
  onResize: (WidgetSizePreset) -> Unit,
  onMoveTarget: () -> Unit,
  onRemove: () -> Unit,
) {
  val glass = MonoGlass
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier.weight(1f),
    ) {
      if (icon != null) {
        Icon(icon, contentDescription = null, tint = glass.accentCyan, modifier = Modifier.size(16.dp))
      }
      Text(
        text = title,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = glass.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
      Row(
        modifier =
          Modifier.clip(CircleShape)
            .background(glass.glassFillColor.copy(alpha = 0.7f))
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(1.dp),
      ) {
        WidgetSizePreset.entries.forEach { preset ->
          val active = preset == currentSize
          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .size(28.dp)
                .clip(CircleShape)
                .background(if (active) glass.accentCyan.copy(alpha = 0.28f) else Color.Transparent)
                .clickable { onResize(preset) },
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = preset.label,
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium),
              color = if (active) glass.accentCyan else glass.textMuted,
            )
          }
        }
      }

      IconButton(onClick = onMoveTarget, modifier = Modifier.size(48.dp)) {
        Icon(
          imageVector = if (currentTarget == WidgetPlacementTarget.TODAY) Icons.Rounded.Home else Icons.Rounded.ViewDay,
          contentDescription =
            stringResource(
              if (currentTarget == WidgetPlacementTarget.TODAY) R.string.widget_move_to_home_cd
              else R.string.widget_move_to_today_cd,
            ),
          tint = glass.textSecondary,
          modifier = Modifier.size(18.dp),
        )
      }

      IconButton(onClick = onRemove, modifier = Modifier.size(48.dp)) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = stringResource(R.string.widget_picker_remove_cd),
          tint = glass.textMuted,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

private fun stackWeatherIcon(kind: WeatherConditionKind, isDay: Boolean): ImageVector =
  when (kind) {
    WeatherConditionKind.CLEAR -> if (isDay) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay
    WeatherConditionKind.PARTLY_CLOUDY -> Icons.Rounded.WbCloudy
    WeatherConditionKind.CLOUDY -> Icons.Rounded.Cloud
    WeatherConditionKind.RAIN -> Icons.Rounded.Umbrella
    WeatherConditionKind.STORM -> Icons.Rounded.Thunderstorm
    WeatherConditionKind.SNOW -> Icons.Rounded.Grain
    WeatherConditionKind.FOG -> Icons.Rounded.Cloud
  }

private fun stackWeatherTint(kind: WeatherConditionKind, isDay: Boolean): Color =
  when (kind) {
    WeatherConditionKind.CLEAR -> if (isDay) Color(0xFFFFC94A) else Color(0xFF93C5FD)
    WeatherConditionKind.PARTLY_CLOUDY -> Color(0xFFBAE6FD)
    WeatherConditionKind.CLOUDY -> Color(0xFF94A3B8)
    WeatherConditionKind.RAIN -> Color(0xFF38BDF8)
    WeatherConditionKind.STORM -> Color(0xFFA78BFA)
    WeatherConditionKind.SNOW -> Color(0xFFE0F2FE)
    WeatherConditionKind.FOG -> Color(0xFFCBD5E1)
  }
