package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BuiltInWidgetCategory
import com.example.model.LauncherUiState
import com.example.model.WeatherConditionKind
import com.example.ui.theme.MonoGlass
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Distinct live Dark 3D Liquid Glass visual renderer shared between the OriginOS Widget Picker
 * carousel previews and placed widgets on the Today & Home pages.
 */
@Composable
fun BuiltInWidgetStyleVisual(
  category: BuiltInWidgetCategory,
  styleIndex: Int,
  uiState: LauncherUiState,
  modifier: Modifier = Modifier,
  isPreview: Boolean = false,
  noteText: String = "",
  onUpdateNote: (String) -> Unit = {},
  onOpenCalendar: () -> Unit = {},
  onRequestCalendarPermission: () -> Unit = {},
  onRequestBluetoothPermission: () -> Unit = {},
  onRequestNotificationAccess: () -> Unit = {},
  onOpenRecorder: () -> Unit = {},
  onToggleMediaPlayback: () -> Unit = {},
  onSkipNext: () -> Unit = {},
  onSkipPrevious: () -> Unit = {},
  onPickCollagePhotos: () -> Unit = {},
) {
  Box(modifier = modifier.fillMaxWidth()) {
    when (category) {
      BuiltInWidgetCategory.CLOCK ->
        when (styleIndex) {
          1 -> DualMinimalClockVisual(uiState)
          2 -> AnalogDialClockVisual(uiState)
          else -> DigitalGlassClockVisual(uiState)
        }
      BuiltInWidgetCategory.WEATHER ->
        when (styleIndex) {
          1 -> CompactTempWeatherVisual(uiState)
          2 -> AtmosphericBarWeatherVisual(uiState)
          else -> LiveForecastWeatherVisual(uiState)
        }
      BuiltInWidgetCategory.BATTERY ->
        when (styleIndex) {
          1 -> PowerRingBatteryVisual(uiState)
          else ->
            MultiDeviceBatteryVisual(
              uiState = uiState,
              isPreview = isPreview,
              onRequestBluetooth = onRequestBluetoothPermission,
            )
        }
      BuiltInWidgetCategory.CALENDAR ->
        when (styleIndex) {
          1 -> MonthGridCalendarVisual(onOpenCalendar = onOpenCalendar)
          else ->
            UpcomingScheduleCalendarVisual(
              uiState = uiState,
              isPreview = isPreview,
              onOpenCalendar = onOpenCalendar,
              onRequestCalendar = onRequestCalendarPermission,
            )
        }
      BuiltInWidgetCategory.NOTES -> {
        val quickNotesActions = LocalQuickNotesActions.current
        when (styleIndex) {
          1 -> PinnedChecklistVisual(isPreview = isPreview)
          2 ->
            QuickNotesCard2x2(
              state = uiState.quickNotesState,
              actions = quickNotesActions,
              isPreview = isPreview,
            )
          else ->
            QuickNotesCard4x2(
              state = uiState.quickNotesState,
              actions = quickNotesActions,
              isPreview = isPreview,
            )
        }
      }
      BuiltInWidgetCategory.RECORDER ->
        when (styleIndex) {
          1 -> VoiceMemoBarVisual(onOpenRecorder = onOpenRecorder)
          else -> QuickRecordPadVisual(onOpenRecorder = onOpenRecorder)
        }
      BuiltInWidgetCategory.MUSIC ->
        when (styleIndex) {
          1 ->
            CompactPlayerVisual(
              uiState = uiState,
              onTogglePlay = onToggleMediaPlayback,
            )
          else ->
            MediaHubVisual(
              uiState = uiState,
              isPreview = isPreview,
              onTogglePlay = onToggleMediaPlayback,
              onSkipNext = onSkipNext,
              onSkipPrevious = onSkipPrevious,
              onRequestMediaAccess = onRequestNotificationAccess,
            )
        }
      BuiltInWidgetCategory.ALBUMS ->
        when (styleIndex) {
          1 -> PhotoFrameVisual(uiState = uiState, onPickPhotos = onPickCollagePhotos)
          else -> MemoryCollageVisual(uiState = uiState, onPickPhotos = onPickCollagePhotos)
        }
    }
  }
}

@Composable
private fun DigitalGlassClockVisual(uiState: LauncherUiState) {
  val glass = MonoGlass
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
    verticalAlignment = Alignment.Bottom,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = uiState.systemStatus.timeText,
        style =
          MaterialTheme.typography.displayMedium.copy(
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum",
          ),
        color = glass.textPrimary,
      )
      if (uiState.systemStatus.periodText.isNotBlank()) {
        Text(
          text = uiState.systemStatus.periodText,
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          color = glass.accentViolet,
          modifier = Modifier.padding(bottom = 10.dp),
        )
      }
    }
    Column(horizontalAlignment = Alignment.End) {
      Text(
        text = uiState.systemStatus.dateText.ifBlank { "Today" },
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
        color = glass.textSecondary,
      )
      Text(
        text = "${uiState.systemStatus.batteryPercent}%",
        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
        color = glass.accentCyan,
      )
    }
  }
}

@Composable
private fun DualMinimalClockVisual(uiState: LauncherUiState) {
  val glass = MonoGlass
  val day = remember { SimpleDateFormat("EEE", Locale.getDefault()).format(Calendar.getInstance().time).uppercase() }
  val parts = uiState.systemStatus.timeText.split(":")
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(
      modifier =
        Modifier.weight(1f)
          .clip(RoundedCornerShape(18.dp))
          .background(glass.glassFillColor.copy(alpha = 0.65f))
          .padding(vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = parts.firstOrNull() ?: "12",
        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
        color = glass.textPrimary,
      )
      Text(
        text = day,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = glass.accentViolet,
      )
    }
    Column(
      modifier =
        Modifier.weight(1f)
          .clip(RoundedCornerShape(18.dp))
          .background(glass.accentViolet.copy(alpha = 0.16f))
          .padding(vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = parts.getOrNull(1) ?: "00",
        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
        color = glass.textPrimary,
      )
      Text(
        text = uiState.systemStatus.periodText.ifBlank { "24H" },
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = glass.textSecondary,
      )
    }
  }
}

@Composable
private fun AnalogDialClockVisual(uiState: LauncherUiState) {
  val glass = MonoGlass
  val cal = remember { Calendar.getInstance() }
  val hour = cal.get(Calendar.HOUR)
  val minute = cal.get(Calendar.MINUTE)
  val second = cal.get(Calendar.SECOND)

  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Box(modifier = Modifier.size(92.dp), contentAlignment = Alignment.Center) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val r = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0xFF1F2937), Color(0xFF0B1120))),
          radius = r,
          center = center,
        )
        drawCircle(
          color = Color.White.copy(alpha = 0.22f),
          radius = r - 1.dp.toPx(),
          center = center,
          style = Stroke(1.5.dp.toPx()),
        )
        for (i in 0 until 12) {
          val angle = (i * 30 - 90) * PI / 180.0
          val inner = if (i % 3 == 0) r * 0.72f else r * 0.80f
          val outer = r * 0.89f
          drawLine(
            color = if (i % 3 == 0) Color.White else Color.White.copy(alpha = 0.45f),
            start = Offset(center.x + (cos(angle) * inner).toFloat(), center.y + (sin(angle) * inner).toFloat()),
            end = Offset(center.x + (cos(angle) * outer).toFloat(), center.y + (sin(angle) * outer).toFloat()),
            strokeWidth = if (i % 3 == 0) 2.2.dp.toPx() else 1.2.dp.toPx(),
            cap = StrokeCap.Round,
          )
        }
        val hrAngle = (((hour + minute / 60f) * 30f) - 90f) * PI / 180.0
        val minAngle = ((minute * 6f) - 90f) * PI / 180.0
        val secAngle = ((second * 6f) - 90f) * PI / 180.0
        drawLine(
          color = Color.White,
          start = center,
          end = Offset(center.x + (cos(hrAngle) * r * 0.46f).toFloat(), center.y + (sin(hrAngle) * r * 0.46f).toFloat()),
          strokeWidth = 3.5.dp.toPx(),
          cap = StrokeCap.Round,
        )
        drawLine(
          color = Color.White.copy(alpha = 0.92f),
          start = center,
          end = Offset(center.x + (cos(minAngle) * r * 0.68f).toFloat(), center.y + (sin(minAngle) * r * 0.68f).toFloat()),
          strokeWidth = 2.4.dp.toPx(),
          cap = StrokeCap.Round,
        )
        drawLine(
          color = Color(0xFFF59E0B),
          start = center,
          end = Offset(center.x + (cos(secAngle) * r * 0.74f).toFloat(), center.y + (sin(secAngle) * r * 0.74f).toFloat()),
          strokeWidth = 1.4.dp.toPx(),
          cap = StrokeCap.Round,
        )
        drawCircle(color = Color(0xFFF59E0B), radius = 3.2.dp.toPx(), center = center)
      }
    }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = uiState.systemStatus.timeText,
        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
        color = glass.textPrimary,
      )
      Text(
        text = uiState.systemStatus.dateText.ifBlank { "Live Analog" },
        style = MaterialTheme.typography.bodySmall,
        color = glass.textSecondary,
      )
    }
  }
}

@Composable
private fun LiveForecastWeatherVisual(uiState: LauncherUiState) {
  val glass = MonoGlass
  val w = uiState.weather
  val tempText = w.temperatureC?.let { "$it°" } ?: "--°"
  Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(
          imageVector = visualWeatherIcon(w.conditionKind, w.isDay),
          contentDescription = w.conditionLabel,
          tint = visualWeatherTint(w.conditionKind, w.isDay),
          modifier = Modifier.size(36.dp),
        )
        Column {
          Text(
            text = w.cityName,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = glass.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = w.conditionLabel.ifBlank { stringResource(R.string.weather_loading) },
            style = MaterialTheme.typography.labelSmall,
            color = glass.textSecondary,
          )
        }
      }
      Text(
        text = tempText,
        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
        color = glass.textPrimary,
      )
    }
    val pts = w.hourlyItems.take(4)
    if (pts.isNotEmpty()) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        pts.forEach { pt ->
          Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(pt.hourLabel, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = glass.textMuted)
            Icon(
              imageVector = visualWeatherIcon(pt.conditionKind, pt.isDay),
              contentDescription = null,
              tint = visualWeatherTint(pt.conditionKind, pt.isDay),
              modifier = Modifier.size(16.dp),
            )
            Text("${pt.tempC}°", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"), color = glass.textPrimary)
          }
        }
      }
    }
  }
}

@Composable
private fun CompactTempWeatherVisual(uiState: LauncherUiState) {
  val glass = MonoGlass
  val w = uiState.weather
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = w.temperatureC?.let { "$it°C" } ?: "--°",
        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
        color = glass.textPrimary,
      )
      Text(
        text = w.cityName,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
        color = glass.textSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Box(
      modifier =
        Modifier.size(56.dp)
          .clip(RoundedCornerShape(18.dp))
          .background(glass.accentCyan.copy(alpha = 0.16f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = visualWeatherIcon(w.conditionKind, w.isDay),
        contentDescription = w.conditionLabel,
        tint = visualWeatherTint(w.conditionKind, w.isDay),
        modifier = Modifier.size(32.dp),
      )
    }
  }
}

@Composable
private fun AtmosphericBarWeatherVisual(uiState: LauncherUiState) {
  val glass = MonoGlass
  val w = uiState.weather
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(CircleShape)
        .background(glass.accentCyan.copy(alpha = 0.14f))
        .padding(horizontal = 14.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Icon(
        imageVector = visualWeatherIcon(w.conditionKind, w.isDay),
        contentDescription = null,
        tint = visualWeatherTint(w.conditionKind, w.isDay),
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = "${w.cityName} · ${w.conditionLabel.ifBlank { "Live" }}",
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
        color = glass.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Text(
      text = w.temperatureC?.let { "$it°" } ?: "--°",
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
      color = glass.accentCyan,
    )
  }
}

@Composable
private fun MultiDeviceBatteryVisual(
  uiState: LauncherUiState,
  isPreview: Boolean,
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
  val accessories = uiState.bluetoothAccessories

  Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
      MiniBatteryRing(
        label = stringResource(R.string.today_stack_battery_phone),
        value = "${status.batteryPercent}%",
        fraction = (status.batteryPercent / 100f).coerceIn(0f, 1f),
        color = phoneColor,
        icon = Icons.Rounded.PhoneAndroid,
        active = true,
      )
      val first = accessories.getOrNull(0)
      val second = accessories.getOrNull(1)
      MiniBatteryRing(
        label = first?.name?.take(8) ?: stringResource(R.string.today_stack_battery_watch),
        value =
          when {
            first?.batteryPercent != null -> "${first.batteryPercent}%"
            first?.isConnected == true -> stringResource(R.string.widget_bt_connected)
            first != null -> stringResource(R.string.widget_bt_paired)
            else -> stringResource(R.string.today_stack_battery_ready)
          },
        fraction = (first?.batteryPercent ?: 0) / 100f,
        color = glass.accentViolet,
        icon = if (first?.isWatch == true) Icons.Rounded.Watch else Icons.Rounded.Headphones,
        active = first != null,
      )
      MiniBatteryRing(
        label = second?.name?.take(8) ?: stringResource(R.string.today_stack_battery_buds),
        value =
          when {
            second?.batteryPercent != null -> "${second.batteryPercent}%"
            second?.isConnected == true -> stringResource(R.string.widget_bt_connected)
            second != null -> stringResource(R.string.widget_bt_paired)
            else -> stringResource(R.string.today_stack_battery_ready)
          },
        fraction = (second?.batteryPercent ?: 0) / 100f,
        color = glass.accentCyan,
        icon = if (second?.isWatch == true) Icons.Rounded.Watch else Icons.Rounded.Headphones,
        active = second != null,
      )
    }
    if (!uiState.hasBluetoothPermission && !isPreview) {
      Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        OptInActionChip(label = stringResource(R.string.widget_connect_devices), onClick = onRequestBluetooth)
      }
    }
  }
}

@Composable
private fun PowerRingBatteryVisual(uiState: LauncherUiState) {
  val glass = MonoGlass
  val status = uiState.systemStatus
  val color =
    when {
      status.isCharging -> glass.chargingColor
      status.batteryPercent <= 20 -> glass.destructiveColor
      else -> glass.accentCyan
    }
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    MiniBatteryRing(
      label = "",
      value = "",
      fraction = (status.batteryPercent / 100f).coerceIn(0f, 1f),
      color = color,
      icon = if (status.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.PhoneAndroid,
      active = true,
      ringSizeDp = 76,
    )
    Column {
      Text(
        text = "${status.batteryPercent}%",
        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
        color = glass.textPrimary,
      )
      Text(
        text = if (status.isCharging) stringResource(R.string.today_battery_charging) else stringResource(R.string.today_stack_battery_phone),
        style = MaterialTheme.typography.bodySmall,
        color = color,
      )
    }
  }
}

@Composable
private fun MiniBatteryRing(
  label: String,
  value: String,
  fraction: Float,
  color: Color,
  icon: ImageVector,
  active: Boolean,
  ringSizeDp: Int = 56,
) {
  val glass = MonoGlass
  Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Box(modifier = Modifier.size(ringSizeDp.dp), contentAlignment = Alignment.Center) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val stroke = 5.dp.toPx()
        val inset = stroke / 2f
        val s = Size(size.width - stroke, size.height - stroke)
        drawArc(
          color = glass.dividerColor.copy(alpha = 0.4f),
          startAngle = 0f,
          sweepAngle = 360f,
          useCenter = false,
          topLeft = Offset(inset, inset),
          size = s,
          style = Stroke(stroke, cap = StrokeCap.Round),
        )
        if (active && fraction > 0f) {
          drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360f * fraction.coerceIn(0f, 1f),
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = s,
            style = Stroke(stroke, cap = StrokeCap.Round),
          )
        }
      }
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = if (active) glass.textPrimary else glass.textMuted,
        modifier = Modifier.size(20.dp),
      )
    }
    if (label.isNotBlank()) {
      Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = glass.textPrimary, maxLines = 1)
    }
    if (value.isNotBlank()) {
      Text(value, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontFeatureSettings = "tnum"), color = if (active) color else glass.textMuted, maxLines = 1)
    }
  }
}

@Composable
private fun UpcomingScheduleCalendarVisual(
  uiState: LauncherUiState,
  isPreview: Boolean,
  onOpenCalendar: () -> Unit,
  onRequestCalendar: () -> Unit,
) {
  val glass = MonoGlass
  val cal = remember { Calendar.getInstance() }
  val headerDate = remember { SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(cal.time) }
  Column(
    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenCalendar),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = headerDate,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = glass.textPrimary,
      )
      if (!uiState.hasCalendarPermission && !isPreview) {
        OptInActionChip(label = stringResource(R.string.widget_connect_calendar), onClick = onRequestCalendar)
      }
    }

    val events = uiState.upcomingEvents
    if (events.isNotEmpty()) {
      events.take(2).forEach { ev ->
        val dotColor = if (ev.colorArgb != 0) Color(ev.colorArgb) else glass.destructiveColor
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(glass.glassFillColor.copy(alpha = 0.55f))
              .padding(horizontal = 10.dp, vertical = 7.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dotColor))
          Text(
            text = ev.title,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = glass.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Text(
            text = ev.timeLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontFeatureSettings = "tnum"),
            color = glass.textSecondary,
          )
        }
      }
    } else {
      Text(
        text =
          if (uiState.hasCalendarPermission) stringResource(R.string.today_stack_calendar_empty)
          else stringResource(R.string.today_stack_calendar_open),
        style = MaterialTheme.typography.bodySmall,
        color = glass.textSecondary,
      )
    }
  }
}

@Composable
private fun MonthGridCalendarVisual(onOpenCalendar: () -> Unit) {
  val glass = MonoGlass
  val cal = remember { Calendar.getInstance() }
  val today = remember { cal.get(Calendar.DAY_OF_MONTH) }
  val monthName = remember { SimpleDateFormat("MMMM", Locale.getDefault()).format(cal.time).uppercase() }
  val days = remember { (1..14).toList() }
  Column(
    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenCalendar),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Text(
      text = monthName,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = glass.destructiveColor,
    )
    days.chunked(7).forEach { week ->
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        week.forEach { d ->
          val sampleDay = ((today - 4).coerceAtLeast(1) + d - 1).coerceAtMost(31)
          val isToday = sampleDay == today
          Box(
            modifier =
              Modifier.size(26.dp)
                .clip(CircleShape)
                .background(if (isToday) glass.destructiveColor else Color.Transparent),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "$sampleDay",
              style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum", fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal),
              color = if (isToday) Color.White else glass.textPrimary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun QuickNoteVisual(
  noteText: String,
  isPreview: Boolean,
  onUpdateNote: (String) -> Unit,
) {
  val glass = MonoGlass
  if (isPreview) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(glass.glassFillColor.copy(alpha = 0.6f))
          .padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = "Quick note",
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = Color(0xFFFBBF24),
      )
      Text(
        text = stringResource(R.string.widget_notes_hint),
        style = MaterialTheme.typography.bodySmall,
        color = glass.textSecondary,
      )
    }
    return
  }

  var draft by remember { mutableStateOf(noteText) }
  LaunchedEffect(noteText) {
    if (noteText != draft) draft = noteText
  }
  BasicTextField(
    value = draft,
    onValueChange = {
      draft = it
      onUpdateNote(it)
    },
    textStyle = MaterialTheme.typography.bodyMedium.copy(color = glass.textPrimary),
    cursorBrush = SolidColor(Color(0xFFFBBF24)),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(glass.glassFillColor.copy(alpha = 0.55f))
        .padding(12.dp),
    decorationBox = { inner ->
      if (draft.isEmpty()) {
        Text(stringResource(R.string.widget_notes_hint), style = MaterialTheme.typography.bodyMedium, color = glass.textMuted)
      }
      inner()
    },
  )
}

@Composable
private fun PinnedChecklistVisual(isPreview: Boolean) {
  val glass = MonoGlass
  val defaults = listOf("Plan today's top goal", "Check messages", "Evening walk")
  val checked = remember { mutableStateListOf(false, true, false) }
  Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
    defaults.forEachIndexed { i, line ->
      val done = checked[i]
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = !isPreview) { checked[i] = !checked[i] }
            .padding(vertical = 3.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
          contentDescription = null,
          tint = if (done) Color(0xFFFBBF24) else glass.textMuted,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = line,
          style =
            MaterialTheme.typography.bodySmall.copy(
              textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
            ),
          color = if (done) glass.textMuted else glass.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun QuickRecordPadVisual(onOpenRecorder: () -> Unit) {
  val glass = MonoGlass
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .background(glass.destructiveColor.copy(alpha = 0.14f))
        .clickable(onClick = onOpenRecorder)
        .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column {
      Text(
        text = stringResource(R.string.widget_recorder_cta),
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = glass.textPrimary,
      )
      Text(
        text = stringResource(R.string.widget_recorder_ready),
        style = MaterialTheme.typography.labelSmall,
        color = glass.textSecondary,
      )
    }
    Box(
      modifier = Modifier.size(44.dp).clip(CircleShape).background(glass.destructiveColor),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.Mic,
        contentDescription = stringResource(R.string.widget_recorder_cta),
        tint = Color.White,
        modifier = Modifier.size(22.dp),
      )
    }
  }
}

@Composable
private fun VoiceMemoBarVisual(onOpenRecorder: () -> Unit) {
  val glass = MonoGlass
  val bars = remember { listOf(0.35f, 0.72f, 0.50f, 0.90f, 0.62f, 0.44f, 0.84f, 0.52f, 0.36f, 0.76f) }
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(CircleShape)
        .background(glass.destructiveColor.copy(alpha = 0.14f))
        .clickable(onClick = onOpenRecorder)
        .padding(horizontal = 14.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      bars.forEach { frac ->
        Box(
          modifier =
            Modifier.width(3.dp)
              .height((22f * frac).dp)
              .clip(CircleShape)
              .background(glass.destructiveColor.copy(alpha = 0.85f)),
        )
      }
    }
    Box(
      modifier = Modifier.size(34.dp).clip(CircleShape).background(glass.destructiveColor),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.Mic,
        contentDescription = stringResource(R.string.widget_recorder_cta),
        tint = Color.White,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
private fun MediaHubVisual(
  uiState: LauncherUiState,
  isPreview: Boolean,
  onTogglePlay: () -> Unit,
  onSkipNext: () -> Unit,
  onSkipPrevious: () -> Unit,
  onRequestMediaAccess: () -> Unit,
) {
  val glass = MonoGlass
  val media = uiState.activeMedia
  val isPlaying = media.isPlaying || uiState.originIsland.isMusicActive

  Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (media.albumArt != null) {
        Image(
          bitmap = media.albumArt,
          contentDescription = media.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.size(54.dp).clip(RoundedCornerShape(14.dp)),
        )
      } else {
        Box(
          modifier =
            Modifier.size(54.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(Brush.linearGradient(listOf(glass.accentCyan.copy(alpha = 0.3f), glass.accentViolet.copy(alpha = 0.3f)))),
          contentAlignment = Alignment.Center,
        ) {
          Icon(imageVector = Icons.Rounded.MusicNote, contentDescription = null, tint = glass.textPrimary, modifier = Modifier.size(26.dp))
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = media.title.ifBlank { stringResource(R.string.widget_media_idle) },
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = glass.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text =
            media.artist.ifBlank {
              if (isPlaying) stringResource(R.string.island_media_active)
              else stringResource(R.string.widget_music_subtitle)
            },
          style = MaterialTheme.typography.labelSmall,
          color = glass.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onSkipPrevious, modifier = Modifier.size(48.dp)) {
          Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = glass.textPrimary)
        }
        IconButton(
          onClick = onTogglePlay,
          modifier = Modifier.size(48.dp).clip(CircleShape).background(glass.accentCyan.copy(alpha = 0.2f)),
        ) {
          Icon(
            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = stringResource(R.string.widget_music_title),
            tint = glass.accentCyan,
          )
        }
        IconButton(onClick = onSkipNext, modifier = Modifier.size(48.dp)) {
          Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = glass.textPrimary)
        }
      }
      if (!uiState.isNotificationAccessEnabled && !isPreview) {
        OptInActionChip(label = stringResource(R.string.widget_connect_media), onClick = onRequestMediaAccess)
      }
    }
  }
}

@Composable
private fun CompactPlayerVisual(
  uiState: LauncherUiState,
  onTogglePlay: () -> Unit,
) {
  val glass = MonoGlass
  val media = uiState.activeMedia
  val isPlaying = media.isPlaying || uiState.originIsland.isMusicActive
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.weight(1f),
    ) {
      if (media.albumArt != null) {
        Image(
          bitmap = media.albumArt,
          contentDescription = media.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)),
        )
      } else {
        Box(
          modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(glass.accentCyan.copy(alpha = 0.18f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = glass.accentCyan, modifier = Modifier.size(22.dp))
        }
      }
      Text(
        text = media.title.ifBlank { stringResource(R.string.widget_music_title) },
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        color = glass.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    IconButton(
      onClick = onTogglePlay,
      modifier = Modifier.size(48.dp).clip(CircleShape).background(glass.accentCyan.copy(alpha = 0.2f)),
    ) {
      Icon(
        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
        contentDescription = stringResource(R.string.widget_music_title),
        tint = glass.accentCyan,
      )
    }
  }
}

@Composable
private fun MemoryCollageVisual(
  uiState: LauncherUiState,
  onPickPhotos: () -> Unit,
) {
  val glass = MonoGlass
  val thumbs: List<ImageBitmap> =
    remember(uiState.settings.collagePhotoFiles, uiState.collageBitmaps) {
      uiState.settings.collagePhotoFiles.mapNotNull { uiState.collageBitmaps[it] }.take(3)
    }
  if (thumbs.isEmpty()) {
    Row(
      modifier = Modifier.fillMaxWidth().height(76.dp).clickable(onClick = onPickPhotos),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      repeat(3) { idx ->
        Box(
          modifier =
            Modifier.weight(if (idx == 0) 1.4f else 1f)
              .fillMaxHeight()
              .clip(RoundedCornerShape(14.dp))
              .background(glass.accentViolet.copy(alpha = 0.12f + idx * 0.05f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = glass.accentViolet.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
        }
      }
    }
  } else {
    Row(
      modifier = Modifier.fillMaxWidth().height(88.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      thumbs.forEachIndexed { idx, bmp ->
        Image(
          bitmap = bmp,
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier =
            Modifier.weight(if (idx == 0) 1.35f else 1f)
              .fillMaxHeight()
              .clip(RoundedCornerShape(14.dp))
              .clickable(onClick = onPickPhotos),
        )
      }
    }
  }
}

@Composable
private fun PhotoFrameVisual(
  uiState: LauncherUiState,
  onPickPhotos: () -> Unit,
) {
  val glass = MonoGlass
  val first: ImageBitmap? =
    remember(uiState.settings.collagePhotoFiles, uiState.collageBitmaps) {
      uiState.settings.collagePhotoFiles.firstOrNull()?.let { uiState.collageBitmaps[it] }
    }
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(92.dp)
        .clip(RoundedCornerShape(18.dp))
        .background(glass.accentViolet.copy(alpha = 0.14f))
        .clickable(onClick = onPickPhotos),
    contentAlignment = Alignment.Center,
  ) {
    if (first != null) {
      Image(bitmap = first, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
    } else {
      Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = glass.accentViolet, modifier = Modifier.size(26.dp))
        Text(stringResource(R.string.today_photos_manage_cd), style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
      }
    }
  }
}

@Composable
private fun OptInActionChip(label: String, onClick: () -> Unit) {
  val glass = MonoGlass
  Surface(
    onClick = onClick,
    shape = CircleShape,
    color = glass.accentCyan.copy(alpha = 0.18f),
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .border(0.8.dp, glass.accentCyan.copy(alpha = 0.55f), CircleShape),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = glass.accentCyan,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
    )
  }
}

private fun visualWeatherIcon(kind: WeatherConditionKind, isDay: Boolean): ImageVector =
  when (kind) {
    WeatherConditionKind.CLEAR -> if (isDay) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay
    WeatherConditionKind.PARTLY_CLOUDY -> Icons.Rounded.WbCloudy
    WeatherConditionKind.CLOUDY -> Icons.Rounded.Cloud
    WeatherConditionKind.RAIN -> Icons.Rounded.Umbrella
    WeatherConditionKind.STORM -> Icons.Rounded.Thunderstorm
    WeatherConditionKind.SNOW -> Icons.Rounded.Grain
    WeatherConditionKind.FOG -> Icons.Rounded.Cloud
  }

private fun visualWeatherTint(kind: WeatherConditionKind, isDay: Boolean): Color =
  when (kind) {
    WeatherConditionKind.CLEAR -> if (isDay) Color(0xFFFFC94A) else Color(0xFF93C5FD)
    WeatherConditionKind.PARTLY_CLOUDY -> Color(0xFFBAE6FD)
    WeatherConditionKind.CLOUDY -> Color(0xFF94A3B8)
    WeatherConditionKind.RAIN -> Color(0xFF38BDF8)
    WeatherConditionKind.STORM -> Color(0xFFA78BFA)
    WeatherConditionKind.SNOW -> Color(0xFFE0F2FE)
    WeatherConditionKind.FOG -> Color(0xFFCBD5E1)
  }
