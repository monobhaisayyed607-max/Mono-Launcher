package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.HealthState
import com.example.model.OriginIslandState
import com.example.ui.theme.MonoGlass

/**
 * Real device Health Steps Glass Widget powered by Android's hardware step counter sensor, with
 * graceful permission prompt and unavailable-sensor fallback.
 */
@Composable
fun HealthGlassWidget(
  health: HealthState,
  onRequestPermission: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  LiquidGlassSurface(
    shape = RoundedCornerShape(24.dp),
    shadowElevation = 12.dp,
    strongAuroraBorder = true,
    modifier = modifier.fillMaxWidth().testTag("health_glass_widget"),
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .let { mod ->
            if (!health.hasSensor || !health.permissionGranted) mod.clickable(onClick = onRequestPermission)
            else mod
          }
          .padding(horizontal = 18.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(40.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(
                listOf(glass.chargingColor.copy(alpha = 0.24f), glass.accentCyan.copy(alpha = 0.22f)),
              ),
            )
            .border(0.75.dp, glass.auroraBorderBrush, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Outlined.DirectionsWalk,
          contentDescription = null,
          tint = glass.textPrimary,
          modifier = Modifier.size(20.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text =
            when {
              !health.hasSensor -> stringResource(R.string.widget_health_unavailable)
              !health.permissionGranted -> stringResource(R.string.widget_health_enable_prompt)
              else -> "${health.stepsToday} ${stringResource(R.string.widget_health_steps_label)}"
            },
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = stringResource(R.string.widget_health_title),
          style = MaterialTheme.typography.labelSmall,
          color = glass.textSecondary,
        )
      }
    }
  }
}

/**
 * Frosted Glass Music & Origin Player widget reading live device audio state with play/pause
 * control and quick access to the expanded Origin Island hub.
 */
@Composable
fun MusicOriginGlassWidget(
  island: OriginIslandState,
  onToggleMediaPlayback: () -> Unit,
  onOpenOriginIsland: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  LiquidGlassSurface(
    shape = RoundedCornerShape(24.dp),
    shadowElevation = 12.dp,
    strongAuroraBorder = true,
    modifier = modifier.fillMaxWidth().testTag("music_origin_glass_widget"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(40.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(
                listOf(glass.accentViolet.copy(alpha = 0.28f), glass.accentCyan.copy(alpha = 0.24f)),
              ),
            )
            .border(0.75.dp, glass.auroraBorderBrush, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = if (island.isMusicActive) Icons.Outlined.GraphicEq else Icons.Outlined.MusicNote,
          contentDescription = null,
          tint = glass.textPrimary,
          modifier = Modifier.size(20.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.widget_music_title),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text =
            stringResource(
              if (island.isMusicActive) R.string.island_media_active else R.string.island_media_idle,
            ),
          style = MaterialTheme.typography.labelSmall,
          color = glass.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Box(
        modifier =
          Modifier.clip(RoundedCornerShape(14.dp))
            .background(
              if (glass.isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.54f),
            )
            .border(0.75.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(14.dp))
            .clickable(onClick = onOpenOriginIsland)
            .padding(horizontal = 10.dp, vertical = 7.dp),
      ) {
        Text(
          text = stringResource(R.string.widget_music_open_island),
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
        )
      }
      IconButton(
        onClick = onToggleMediaPlayback,
        modifier = Modifier.size(48.dp).testTag("music_widget_toggle"),
      ) {
        Icon(
          imageVector = if (island.isMusicActive) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
          contentDescription = stringResource(R.string.island_media_toggle),
          tint = glass.textPrimary,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}
