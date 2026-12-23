package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CityResult
import com.example.model.WeatherConditionKind
import com.example.model.WeatherState
import com.example.model.WeatherWidgetSize
import com.example.ui.theme.MonoGlass
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Frosted 3D Liquid Glass Live Weather Widget card supporting both Wide (4x2) and Compact (2x2)
 * layouts with gentle, battery-friendly animated forecast icons, live Open-Meteo metrics,
 * tap-to-refresh, and an interactive city picker.
 */
@Composable
fun WeatherGlassWidget(
  weather: WeatherState,
  size: WeatherWidgetSize,
  onRefresh: () -> Unit,
  onOpenCityPicker: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass

  val spinTransition = rememberInfiniteTransition(label = "weather_refresh_spin")
  val refreshAngle by
    spinTransition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
      label = "weather_refresh_angle",
    )

  val isDark = glass.isDark
  val cardShape = RoundedCornerShape(28.dp)
  val skyTintBrush =
    if (isDark) {
      Brush.verticalGradient(
        listOf(
          Color(0xFF0E2240).copy(alpha = 0.24f),
          Color(0xFF091322).copy(alpha = 0.10f),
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
    modifier = modifier.graphicsLayer {}.testTag("weather_glass_widget"),
  ) {
    val contentModifier =
      Modifier.fillMaxWidth()
        .background(skyTintBrush)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.22f)),
          onClick = onRefresh,
        )

    if (size == WeatherWidgetSize.COMPACT) {
      WeatherCompactContent(
        weather = weather,
        refreshAngle = if (weather.isLoading) refreshAngle else 0f,
        onOpenCityPicker = onOpenCityPicker,
        onRefresh = onRefresh,
        modifier = contentModifier,
      )
    } else {
      WeatherWideContent(
        weather = weather,
        refreshAngle = if (weather.isLoading) refreshAngle else 0f,
        onOpenCityPicker = onOpenCityPicker,
        onRefresh = onRefresh,
        modifier = contentModifier,
      )
    }
  }
}

@Composable
private fun WeatherWideContent(
  weather: WeatherState,
  refreshAngle: Float,
  onOpenCityPicker: () -> Unit,
  onRefresh: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val tempDisplay = weather.temperatureC?.let { "$it°" } ?: "--°"
  val conditionText =
    when {
      weather.conditionLabel.isNotBlank() -> weather.conditionLabel
      weather.isLoading -> stringResource(R.string.weather_loading)
      weather.errorMessage != null -> weather.errorMessage
      else -> stringResource(R.string.weather_loading)
    }

  Column(
    modifier = modifier.padding(start = 20.dp, end = 12.dp, top = 14.dp, bottom = 14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Top row: City selector + animated forecast glyph + bold temperature + refresh.
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        // City pill (tap to search cities or use current location).
        Row(
          modifier =
            Modifier.clip(RoundedCornerShape(14.dp))
              .background(
                if (glass.isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.56f),
              )
              .border(0.75.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(14.dp))
              .clickable(onClick = onOpenCityPicker)
              .padding(horizontal = 10.dp, vertical = 5.dp)
              .testTag("weather_city_chip"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Outlined.LocationOn,
            contentDescription = null,
            tint = glass.accentCyan,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = weather.cityName,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = glass.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(verticalAlignment = Alignment.Bottom) {
          Text(
            text = tempDisplay,
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 46.sp, lineHeight = 48.sp),
            color = glass.textPrimary,
            maxLines = 1,
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column(modifier = Modifier.padding(bottom = 6.dp)) {
            Text(
              text = conditionText,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
              color = glass.textPrimary,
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
                color = glass.textSecondary,
                maxLines = 1,
              )
            } else if (weather.updatedTimeText.isNotBlank() && weather.errorMessage == null) {
              Text(
                text = stringResource(R.string.weather_updated_format, weather.updatedTimeText),
                style = MaterialTheme.typography.labelSmall,
                color = glass.textMuted,
                maxLines = 1,
              )
            } else if (weather.errorMessage != null) {
              Text(
                text = weather.errorMessage,
                style = MaterialTheme.typography.labelSmall,
                color = glass.accentCyan,
                maxLines = 1,
              )
            }
          }
        }
      }

      AnimatedWeatherGlyph(
        kind = weather.conditionKind,
        isDay = weather.isDay,
        size = 58.dp,
      )

      IconButton(
        onClick = onRefresh,
        modifier = Modifier.size(48.dp).testTag("weather_refresh_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Refresh,
          contentDescription = stringResource(R.string.weather_refresh_cd),
          tint = glass.textSecondary,
          modifier = Modifier.size(20.dp).graphicsLayer { rotationZ = refreshAngle },
        )
      }
    }

    // Bottom metric chips row: Precip, Humidity, Wind, Sunrise & Sunset.
    Row(
      modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      WeatherMetricPill(
        icon = Icons.Rounded.Umbrella,
        label = stringResource(R.string.weather_precipitation),
        value = "${weather.precipitationPercent}%",
        modifier = Modifier.weight(1f),
      )
      WeatherMetricPill(
        icon = Icons.Outlined.WaterDrop,
        label = stringResource(R.string.weather_humidity),
        value = "${weather.humidityPercent}%",
        modifier = Modifier.weight(1f),
      )
      WeatherMetricPill(
        icon = Icons.Outlined.Air,
        label = stringResource(R.string.weather_wind),
        value = "${weather.windSpeedKmh} km/h",
        modifier = Modifier.weight(1f),
      )
    }

    // Sunrise / Sunset ribbon.
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .padding(end = 8.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(
            if (glass.isDark) Color.White.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.42f),
          )
          .padding(horizontal = 12.dp, vertical = 7.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.WbSunny,
          contentDescription = null,
          tint = Color(0xFFFCD34D),
          modifier = Modifier.size(14.dp),
        )
        Text(
          text =
            "${stringResource(R.string.weather_sunrise)} ${weather.sunriseText.ifBlank { "--:--" }}",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
          color = glass.textSecondary,
        )
      }
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.WbTwilight,
          contentDescription = null,
          tint = Color(0xFFFB923C),
          modifier = Modifier.size(14.dp),
        )
        Text(
          text =
            "${stringResource(R.string.weather_sunset)} ${weather.sunsetText.ifBlank { "--:--" }}",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
          color = glass.textSecondary,
        )
      }
    }
  }
}

@Composable
private fun WeatherCompactContent(
  weather: WeatherState,
  refreshAngle: Float,
  onOpenCityPicker: () -> Unit,
  onRefresh: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val tempDisplay = weather.temperatureC?.let { "$it°" } ?: "--°"

  Column(
    modifier = modifier.padding(horizontal = 14.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier =
          Modifier.weight(1f, fill = false)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onOpenCityPicker)
            .padding(vertical = 2.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.LocationOn,
          contentDescription = null,
          tint = glass.accentCyan,
          modifier = Modifier.size(13.dp),
        )
        Text(
          text = weather.cityName,
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      IconButton(
        onClick = onRefresh,
        modifier = Modifier.size(48.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Refresh,
          contentDescription = stringResource(R.string.weather_refresh_cd),
          tint = glass.textSecondary,
          modifier = Modifier.size(16.dp).graphicsLayer { rotationZ = refreshAngle },
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = tempDisplay,
        style = MaterialTheme.typography.displayLarge.copy(fontSize = 38.sp, lineHeight = 40.sp),
        color = glass.textPrimary,
        maxLines = 1,
      )
      AnimatedWeatherGlyph(
        kind = weather.conditionKind,
        isDay = weather.isDay,
        size = 44.dp,
      )
    }

    Text(
      text =
        weather.conditionLabel.ifBlank {
          weather.errorMessage ?: stringResource(R.string.weather_loading)
        },
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
      color = glass.textSecondary,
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
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
        color = glass.textSecondary,
        maxLines = 1,
      )
    } else {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Humidity ${weather.humidityPercent}%",
          style = MaterialTheme.typography.labelSmall,
          color = glass.textMuted,
        )
        Text(
          text = "${weather.windSpeedKmh} km/h",
          style = MaterialTheme.typography.labelSmall,
          color = glass.textMuted,
        )
      }
    }
  }
}

@Composable
private fun WeatherMetricPill(
  icon: ImageVector,
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(14.dp))
        .background(
          if (glass.isDark) Color.White.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.48f),
        )
        .border(0.75.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(14.dp))
        .padding(horizontal = 8.dp, vertical = 7.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = glass.accentCyan,
        modifier = Modifier.size(12.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = glass.textMuted,
        maxLines = 1,
      )
    }
    Text(
      text = value,
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
      color = glass.textPrimary,
      maxLines = 1,
    )
  }
}

/**
 * Gentle, battery-friendly animated weather icon rendered directly on GPU Canvas with smooth
 * slow motion (rotating sun rays, drifting clouds, subtle falling rain drops or snow flakes).
 */
@Composable
fun AnimatedWeatherGlyph(
  kind: WeatherConditionKind,
  isDay: Boolean,
  size: Dp,
  modifier: Modifier = Modifier,
) {
  val transition = rememberInfiniteTransition(label = "weather_glyph_anim")
  val rotation by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(tween(18_000, easing = LinearEasing)),
      label = "sun_ray_rotation",
    )
  val drift by
    transition.animateFloat(
      initialValue = -1f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(3_800, easing = LinearEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "cloud_drift",
    )
  val dropPhase by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(1_600, easing = LinearEasing)),
      label = "precip_drop_phase",
    )

  val sunColor = if (isDay) Color(0xFFFCD34D) else Color(0xFFCBD5E1)
  val sunGlow = if (isDay) Color(0xFFF59E0B) else Color(0xFF94A3B8)
  val cloudFront = Color(0xFFF1F5F9)
  val cloudBack = Color(0xFFCBD5E1)
  val rainColor = Color(0xFF7CE8FF)

  Canvas(modifier = modifier.size(size)) {
    val w = this.size.width
    val h = this.size.height
    val cx = w * 0.5f
    val cy = h * 0.5f

    fun drawSun(center: Offset, radius: Float, withRays: Boolean) {
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(sunGlow.copy(alpha = 0.42f), Color.Transparent),
            center = center,
            radius = radius * 2.1f,
          ),
        radius = radius * 2.1f,
        center = center,
      )
      if (withRays && isDay) {
        rotate(degrees = rotation, pivot = center) {
          for (i in 0 until 8) {
            val angle = (i * 45.0) * (PI / 180.0)
            val start =
              Offset(
                x = center.x + (cos(angle) * radius * 1.28f).toFloat(),
                y = center.y + (sin(angle) * radius * 1.28f).toFloat(),
              )
            val end =
              Offset(
                x = center.x + (cos(angle) * radius * 1.66f).toFloat(),
                y = center.y + (sin(angle) * radius * 1.66f).toFloat(),
              )
            drawLine(
              color = sunColor.copy(alpha = 0.85f),
              start = start,
              end = end,
              strokeWidth = w * 0.045f,
              cap = StrokeCap.Round,
            )
          }
        }
      }
      drawCircle(color = sunColor, radius = radius, center = center)
    }

    fun drawCloud(offsetX: Float, baseY: Float, scale: Float, tint: Color) {
      val cw = w * 0.66f * scale
      val ch = h * 0.28f * scale
      val left = cx - cw * 0.5f + offsetX
      drawRoundRect(
        color = tint,
        topLeft = Offset(left, baseY - ch * 0.4f),
        size = Size(cw, ch),
        cornerRadius = CornerRadius(ch * 0.5f, ch * 0.5f),
      )
      drawCircle(
        color = tint,
        radius = ch * 0.56f,
        center = Offset(left + cw * 0.34f, baseY - ch * 0.34f),
      )
      drawCircle(
        color = tint,
        radius = ch * 0.72f,
        center = Offset(left + cw * 0.60f, baseY - ch * 0.48f),
      )
    }

    when (kind) {
      WeatherConditionKind.CLEAR -> {
        drawSun(Offset(cx, cy), w * 0.24f, withRays = true)
      }
      WeatherConditionKind.PARTLY_CLOUDY -> {
        drawSun(Offset(cx + w * 0.14f, cy - h * 0.14f), w * 0.17f, withRays = true)
        drawCloud(offsetX = drift * w * 0.045f, baseY = cy + h * 0.16f, scale = 0.94f, tint = cloudFront)
      }
      WeatherConditionKind.CLOUDY,
      WeatherConditionKind.FOG -> {
        drawCloud(offsetX = -drift * w * 0.04f, baseY = cy - h * 0.02f, scale = 0.80f, tint = cloudBack.copy(alpha = 0.85f))
        drawCloud(offsetX = drift * w * 0.05f, baseY = cy + h * 0.16f, scale = 0.98f, tint = cloudFront)
      }
      WeatherConditionKind.RAIN -> {
        drawCloud(offsetX = drift * w * 0.03f, baseY = cy + h * 0.02f, scale = 0.95f, tint = cloudFront)
        val dropYBase = cy + h * 0.16f
        for (i in 0 until 3) {
          val phase = (dropPhase + i * 0.33f) % 1f
          val x = cx + (i - 1) * (w * 0.18f)
          val y = dropYBase + phase * h * 0.22f
          val alpha = (1f - phase).coerceIn(0f, 1f)
          drawLine(
            color = rainColor.copy(alpha = alpha),
            start = Offset(x, y),
            end = Offset(x - w * 0.03f, y + h * 0.10f),
            strokeWidth = w * 0.045f,
            cap = StrokeCap.Round,
          )
        }
      }
      WeatherConditionKind.SNOW -> {
        drawCloud(offsetX = drift * w * 0.03f, baseY = cy + h * 0.02f, scale = 0.95f, tint = cloudFront)
        val base = cy + h * 0.16f
        for (i in 0 until 3) {
          val phase = (dropPhase + i * 0.33f) % 1f
          val x = cx + (i - 1) * (w * 0.18f) + sin(phase * PI * 2).toFloat() * w * 0.025f
          val y = base + phase * h * 0.22f
          drawCircle(
            color = Color.White.copy(alpha = (1f - phase).coerceIn(0f, 1f)),
            radius = w * 0.036f,
            center = Offset(x, y),
          )
        }
      }
      WeatherConditionKind.STORM -> {
        drawCloud(offsetX = drift * w * 0.03f, baseY = cy + h * 0.02f, scale = 0.95f, tint = cloudBack)
        val flashAlpha = if (dropPhase in 0.12f..0.28f) 1f else 0.35f
        drawLine(
          color = Color(0xFFFDE047).copy(alpha = flashAlpha),
          start = Offset(cx + w * 0.04f, cy + h * 0.12f),
          end = Offset(cx - w * 0.07f, cy + h * 0.28f),
          strokeWidth = w * 0.06f,
          cap = StrokeCap.Round,
        )
        drawLine(
          color = Color(0xFFFDE047).copy(alpha = flashAlpha),
          start = Offset(cx - w * 0.07f, cy + h * 0.28f),
          end = Offset(cx + w * 0.05f, cy + h * 0.42f),
          strokeWidth = w * 0.05f,
          cap = StrokeCap.Round,
        )
      }
    }
  }
}

/**
 * Spring pop-up Liquid Glass City Picker allowing users to search any global city via Open-Meteo
 * Geocoding or tap "Use Current Location" for live coarse-location weather.
 */
@Composable
fun WeatherCityPickerOverlay(
  weather: WeatherState,
  onDismiss: () -> Unit,
  onQueryChange: (String) -> Unit,
  onSelectCity: (CityResult) -> Unit,
  onUseCurrentLocation: () -> Unit,
) {
  val glass = MonoGlass

  AnimatedVisibility(
    visible = weather.showCityPicker,
    enter = fadeIn(MonoMotion.SheetSpring),
    exit = fadeOut(MonoMotion.SheetSpring),
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(glass.overlayScrimColor.copy(alpha = (glass.overlayScrimColor.alpha * 0.85f).coerceIn(0.32f, 0.72f)))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
          )
          .testTag("weather_city_picker_overlay"),
      contentAlignment = Alignment.Center,
    ) {
      LiquidGlassSurface(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 460.dp)
            .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
            .padding(horizontal = 20.dp, vertical = 24.dp)
            .animateEnterExit(
              enter = scaleIn(initialScale = 0.90f, animationSpec = MonoMotion.SheetSpring),
              exit = scaleOut(targetScale = 0.94f, animationSpec = MonoMotion.SheetSpring),
            )
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {},
            ),
        shape = RoundedCornerShape(30.dp),
        elevated = true,
        strongAuroraBorder = true,
        shadowElevation = 24.dp,
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.weather_city_picker_title),
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
              color = glass.textPrimary,
              modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.cd_close_drawer),
                tint = glass.textSecondary,
                modifier = Modifier.size(20.dp),
              )
            }
          }

          // Use current location button.
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                  Brush.linearGradient(
                    listOf(glass.accentCyan.copy(alpha = 0.24f), glass.accentViolet.copy(alpha = 0.22f)),
                  ),
                )
                .border(0.75.dp, glass.auroraBorderBrush, RoundedCornerShape(18.dp))
                .clickable(onClick = onUseCurrentLocation)
                .padding(horizontal = 14.dp)
                .testTag("weather_use_location_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.MyLocation,
              contentDescription = null,
              tint = glass.textPrimary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = stringResource(R.string.weather_use_location),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              color = glass.textPrimary,
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          // City search box.
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(25.dp))
                .background(
                  if (glass.isDark) Color.White.copy(alpha = 0.09f)
                  else Color.White.copy(alpha = 0.72f),
                )
                .border(1.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(25.dp))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = null,
              tint = glass.accentCyan,
              modifier = Modifier.size(19.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
              if (weather.cityQuery.isEmpty()) {
                Text(
                  text = stringResource(R.string.weather_city_search_hint),
                  style = MaterialTheme.typography.bodyMedium,
                  color = glass.textMuted,
                  maxLines = 1,
                )
              }
              BasicTextField(
                value = weather.cityQuery,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = glass.textPrimary),
                cursorBrush = SolidColor(glass.accentCyan),
                modifier = Modifier.fillMaxWidth().testTag("weather_city_search_input"),
              )
            }
            if (weather.isSearchingCities) {
              CircularProgressIndicator(
                color = glass.accentCyan,
                strokeWidth = 2.dp,
                modifier = Modifier.size(16.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          if (weather.cityResults.isNotEmpty()) {
            LazyColumn(
              modifier = Modifier.fillMaxWidth().height(210.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              items(weather.cityResults) { city ->
                Row(
                  modifier =
                    Modifier.fillMaxWidth()
                      .clip(RoundedCornerShape(14.dp))
                      .clickable { onSelectCity(city) }
                      .padding(horizontal = 10.dp, vertical = 11.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = glass.accentCyan,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = city.name,
                      style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                      color = glass.textPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    if (city.subtitle.isNotBlank()) {
                      Text(
                        text = city.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                }
                HorizontalDivider(color = glass.dividerColor, thickness = 0.5.dp)
              }
            }
          } else if (weather.cityQuery.trim().length >= 2 && !weather.isSearchingCities) {
            Text(
              text = stringResource(R.string.weather_no_cities),
              style = MaterialTheme.typography.bodyMedium,
              color = glass.textMuted,
              modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            )
          }
        }
      }
    }
  }
}
