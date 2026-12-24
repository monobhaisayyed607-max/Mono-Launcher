package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AuroraPreset
import com.example.ui.theme.MonoGlass
import kotlin.math.roundToInt

/**
 * 2x3 interactive gallery of the 6 curated animated Ambient Aurora themes rendered directly via
 * GPU gradient meshes (zero bundled bitmaps) with glowing active selection rings.
 */
@Composable
fun AuroraPresetGrid(
  selectedPreset: AuroraPreset,
  isAuroraActive: Boolean,
  glowIntensity: Float,
  onSelectPreset: (AuroraPreset) -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptics = LocalHapticFeedback.current
  val rows = remember { AuroraPreset.entries.chunked(3) }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    rows.forEach { rowPresets ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        rowPresets.forEach { preset ->
          val isSelected = isAuroraActive && selectedPreset == preset
          AuroraPresetSwatchTile(
            preset = preset,
            selected = isSelected,
            glowIntensity = glowIntensity,
            onClick = {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onSelectPreset(preset)
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun AuroraPresetSwatchTile(
  preset: AuroraPreset,
  selected: Boolean,
  glowIntensity: Float,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val label = stringResource(preset.labelRes)
  val scale by
    animateFloatAsState(
      targetValue = if (selected) 1.0f else 0.965f,
      animationSpec = spring(dampingRatio = 0.86f, stiffness = 3200f),
      label = "aurora_tile_scale_${preset.key}",
    )
  val shape = RoundedCornerShape(18.dp)
  val glowFactor = glowIntensity.coerceIn(0.45f, 1.35f)

  Box(
    modifier =
      modifier
        .height(86.dp)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .clip(shape)
        .border(
          width = if (selected) 2.dp else 0.9.dp,
          brush =
            if (selected) {
              Brush.linearGradient(listOf(Color.White.copy(alpha = 0.95f), preset.accentColor))
            } else {
              glass.subtleFrostBorderBrush
            },
          shape = shape,
        )
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = preset.accentColor.copy(alpha = 0.35f)),
          onClick = onClick,
        )
        .semantics { contentDescription = label }
        .testTag("aurora_preset_${preset.key}"),
  ) {
    // Live GPU mesh preview matching the actual backdrop palette.
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      drawRect(
        brush =
          Brush.verticalGradient(
            listOf(preset.baseTop, preset.baseUpperMid, preset.baseBottom),
          ),
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                preset.lobe1.copy(alpha = (0.62f * glowFactor).coerceIn(0f, 0.95f)),
                Color.Transparent,
              ),
            center = Offset(w * 0.24f, h * 0.26f),
            radius = w * 0.72f,
          ),
        radius = w * 0.72f,
        center = Offset(w * 0.24f, h * 0.26f),
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                preset.lobe2.copy(alpha = (0.60f * glowFactor).coerceIn(0f, 0.95f)),
                Color.Transparent,
              ),
            center = Offset(w * 0.78f, h * 0.50f),
            radius = w * 0.70f,
          ),
        radius = w * 0.70f,
        center = Offset(w * 0.78f, h * 0.50f),
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                preset.lobe3.copy(alpha = (0.42f * glowFactor).coerceIn(0f, 0.85f)),
                Color.Transparent,
              ),
            center = Offset(w * 0.38f, h * 0.82f),
            radius = w * 0.56f,
          ),
        radius = w * 0.56f,
        center = Offset(w * 0.38f, h * 0.82f),
      )
      // Bottom legibility scrim.
      drawRect(
        brush =
          Brush.verticalGradient(
            listOf(Color.Transparent, Color.Black.copy(alpha = 0.56f)),
            startY = h * 0.35f,
            endY = h,
          ),
      )
    }

    if (selected) {
      Icon(
        imageVector = Icons.Rounded.CheckCircle,
        contentDescription = null,
        tint = Color.White,
        modifier =
          Modifier.align(Alignment.TopEnd)
            .padding(7.dp)
            .size(18.dp),
      )
    }

    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
      color = Color.White,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier =
        Modifier.align(Alignment.BottomStart)
          .padding(horizontal = 8.dp, vertical = 6.dp),
    )
  }
}

/**
 * Live Speed, Glow Intensity, and Backdrop Blur glass slider group controlling the
 * active Ambient Aurora mesh wallpaper and frosted blur radius in real time.
 */
@Composable
fun AuroraDynamicControlsCard(
  speed: Float,
  glowIntensity: Float,
  blurIntensity: Float,
  onSpeedChange: (Float) -> Unit,
  onGlowIntensityChange: (Float) -> Unit,
  onBlurIntensityChange: (Float) -> Unit,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val staticLabel = stringResource(R.string.wallpapers_speed_static)
  val speedReadout =
    if (speed <= 0.04f) staticLabel
    else String.format(java.util.Locale.ENGLISH, "%.1fx", speed)
  val glowReadout = "${(glowIntensity * 100f).roundToInt()}%"
  val blurReadout = "${(blurIntensity * 100f).roundToInt()}%"

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .background(Color.White.copy(alpha = if (glass.isDark) 0.06f else 0.42f))
        .border(0.8.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(22.dp))
        .padding(horizontal = 14.dp, vertical = 10.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      AuroraControlSliderRow(
        icon = Icons.Rounded.Speed,
        label = stringResource(R.string.wallpapers_speed_label),
        valueText = speedReadout,
        value = speed,
        valueRange = AuroraPreset.MIN_SPEED..AuroraPreset.MAX_SPEED,
        accentColor = accentColor,
        onValueChange = onSpeedChange,
        testTag = "aurora_speed_slider",
      )
      AuroraControlSliderRow(
        icon = Icons.Rounded.AutoAwesome,
        label = stringResource(R.string.wallpapers_glow_label),
        valueText = glowReadout,
        value = glowIntensity,
        valueRange = AuroraPreset.MIN_GLOW_INTENSITY..AuroraPreset.MAX_GLOW_INTENSITY,
        accentColor = accentColor,
        onValueChange = onGlowIntensityChange,
        testTag = "aurora_glow_slider",
      )
      AuroraControlSliderRow(
        icon = Icons.Rounded.BlurOn,
        label = stringResource(R.string.wallpapers_blur_label),
        valueText = blurReadout,
        value = blurIntensity,
        valueRange = 0f..1f,
        accentColor = accentColor,
        onValueChange = onBlurIntensityChange,
        testTag = "aurora_blur_slider",
      )
    }
  }
}

@Composable
private fun AuroraControlSliderRow(
  icon: ImageVector,
  label: String,
  valueText: String,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  accentColor: Color,
  onValueChange: (Float) -> Unit,
  testTag: String,
) {
  val glass = MonoGlass
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
          color = glass.textPrimary,
        )
      }
      Box(
        modifier =
          Modifier.clip(CircleShape)
            .background(accentColor.copy(alpha = 0.16f))
            .padding(horizontal = 8.dp, vertical = 2.dp),
      ) {
        Text(
          text = valueText,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = glass.textPrimary,
        )
      }
    }
    Slider(
      value = value.coerceIn(valueRange.start, valueRange.endInclusive),
      onValueChange = onValueChange,
      valueRange = valueRange,
      colors =
        SliderDefaults.colors(
          thumbColor = Color.White,
          activeTrackColor = accentColor,
          inactiveTrackColor = Color.White.copy(alpha = 0.16f),
        ),
      modifier = Modifier.fillMaxWidth().height(34.dp).testTag(testTag),
    )
  }
}
