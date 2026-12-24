package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.OriginIslandState
import com.example.model.OriginQuickActionEntry
import com.example.model.OriginQuickActionKind
import com.example.model.QuickActionSystemState
import com.example.model.SystemStatus
import com.example.ui.theme.MonoGlass

/**
 * Interactive top-center "Origin Island" (Dynamic Island-style floating hub) below the status bar
 * and camera cutout. Morphs smoothly between a sleek Compact Pill and an Expanded 3D Liquid Glass
 * Hub Card using `Spring.StiffnessMedium` and `dampingRatio = 0.8f`.
 */
@Composable
fun OriginIslandHost(
  island: OriginIslandState,
  systemStatus: SystemStatus,
  visible: Boolean,
  onExpand: () -> Unit,
  onCollapse: () -> Unit,
  onOpenMonoAi: () -> Unit,
  onOpenCamera: () -> Unit,
  onOpenSettings: () -> Unit,
  onStartTimer: (Int) -> Unit,
  onToggleTimerPause: () -> Unit,
  onResetTimer: () -> Unit,
  onToggleMediaPlayback: () -> Unit,
  quickActions: List<OriginQuickActionEntry> = OriginQuickActionEntry.DEFAULT_LIST,
  quickActionState: QuickActionSystemState = QuickActionSystemState(),
  onPerformQuickAction: (OriginQuickActionKind) -> Unit = {},
  onToggleQuickActionVisibility: (OriginQuickActionKind, Boolean) -> Unit = { _, _ -> },
  onMoveQuickAction: (fromIndex: Int, toIndex: Int) -> Unit = { _, _ -> },
  onResetQuickActions: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  if (!visible) return

  val glass = MonoGlass
  val haptics = LocalHapticFeedback.current
  val topInsets = WindowInsets.statusBars.union(WindowInsets.displayCutout)

  // Subtle dimming scrim only when expanded so tapping outside collapses smoothly.
  Box(modifier = modifier.fillMaxSize()) {
    AnimatedVisibility(
      visible = island.isExpanded,
      enter = fadeIn(animationSpec = MonoMotion.IslandSpring),
      exit = fadeOut(animationSpec = MonoMotion.IslandSpring),
    ) {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(Color.Black.copy(alpha = if (glass.isDark) 0.36f else 0.18f))
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = onCollapse,
            ),
      )
    }

    var dragAccumulatedY by remember { mutableFloatStateOf(0f) }

    Box(
      modifier =
        Modifier.fillMaxWidth()
          .windowInsetsPadding(topInsets)
          .padding(top = 8.dp, start = 16.dp, end = 16.dp),
      contentAlignment = Alignment.TopCenter,
    ) {
      val containerShape = RoundedCornerShape(if (island.isExpanded) 30.dp else 999.dp)
      val surfaceFill =
        if (island.isExpanded) {
          glass.glassElevatedFillColor
        } else {
          if (glass.isDark) {
            val pillAlpha = (glass.backdropOpacity * 0.82f + glass.blurIntensity * 0.10f).coerceIn(0.38f, 0.94f)
            Color(0xFF080D18).copy(alpha = pillAlpha)
          } else {
            Color(0xFF101725).copy(alpha = 0.46f)
          }
        }

      val islandTouchState =
        rememberLiquidTouchGlassState(
          maxTiltDegrees = if (island.isExpanded) 2.6f else 5.0f,
        )

      Box(
        modifier =
          Modifier
            .widthIn(max = 440.dp)
            .animateContentSize(
              animationSpec =
                spring(
                  dampingRatio = 0.8f,
                  stiffness = Spring.StiffnessMedium,
                ),
            )
            .liquidTouchPointerObserver(islandTouchState)
            .liquidTouchTiltTransform(
              state = islandTouchState,
              scale = { islandTouchState.pressScale.value },
              translationYDp = { 0f },
            )
            .liquidTouchOuterGlow(
              state = islandTouchState,
              glass = glass,
              cornerRadiusRatio = if (island.isExpanded) 0.16f else 0.50f,
            )
            .shadow(
              elevation = if (island.isExpanded) 24.dp else 14.dp,
              shape = containerShape,
              clip = false,
              ambientColor = Color.Black.copy(alpha = 0.50f),
              spotColor = glass.accentCyan.copy(alpha = 0.22f),
            )
            .clip(containerShape)
            .background(surfaceFill)
            .background(
              Brush.verticalGradient(
                0.0f to Color.White.copy(alpha = if (island.isExpanded) 0.24f else 0.26f),
                0.28f to Color.White.copy(alpha = 0.05f),
                1.0f to Color.Black.copy(alpha = 0.16f),
              ),
            )
            .drawWithContent {
              drawContent()
              val rimStart = size.width * 0.18f
              val rimEnd = size.width * 0.82f
              drawLine(
                brush =
                  Brush.horizontalGradient(
                    0.0f to Color.Transparent,
                    0.5f to Color.White.copy(alpha = if (island.isExpanded) 0.56f else 0.62f),
                    1.0f to Color.Transparent,
                    startX = rimStart,
                    endX = rimEnd,
                  ),
                start = Offset(rimStart, 1f),
                end = Offset(rimEnd, 1f),
                strokeWidth = 1.dp.toPx(),
              )
              if (island.isExpanded && size.height > 64.dp.toPx()) {
                val sideStart = size.height * 0.16f
                val sideEnd = size.height * 0.72f
                val edgeInset = 0.9.dp.toPx()
                drawLine(
                  brush =
                    Brush.verticalGradient(
                      0.0f to Color.Transparent,
                      0.45f to Color.White.copy(alpha = 0.28f),
                      1.0f to Color.Transparent,
                      startY = sideStart,
                      endY = sideEnd,
                    ),
                  start = Offset(edgeInset, sideStart),
                  end = Offset(edgeInset, sideEnd),
                  strokeWidth = 0.95.dp.toPx(),
                )
                drawLine(
                  brush =
                    Brush.verticalGradient(
                      0.0f to Color.Transparent,
                      0.45f to glass.accentViolet.copy(alpha = 0.26f),
                      1.0f to Color.Transparent,
                      startY = sideStart,
                      endY = sideEnd,
                    ),
                  start = Offset(size.width - edgeInset, sideStart),
                  end = Offset(size.width - edgeInset, sideEnd),
                  strokeWidth = 0.95.dp.toPx(),
                )
              }
            }
            .liquidTouchGlassOverlay(
              state = islandTouchState,
              glass = glass,
              shape = containerShape,
            )
            .border(
              width = 1.dp,
              brush =
                Brush.linearGradient(
                  colors =
                    listOf(
                      Color.White.copy(alpha = if (island.isExpanded) 0.62f else 0.52f),
                      glass.accentCyan.copy(alpha = if (island.isMusicActive || island.isTimerRunning) 0.68f else 0.34f),
                      Color.White.copy(alpha = 0.18f),
                      glass.accentViolet.copy(alpha = 0.34f),
                    ),
                ),
              shape = containerShape,
            )
            .pointerInput(island.isExpanded) {
              detectVerticalDragGestures(
                onDragStart = { dragAccumulatedY = 0f },
                onDragEnd = {
                  if (!island.isExpanded && dragAccumulatedY > 26f) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onExpand()
                  } else if (island.isExpanded && dragAccumulatedY < -30f) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCollapse()
                  }
                  dragAccumulatedY = 0f
                },
                onDragCancel = { dragAccumulatedY = 0f },
                onVerticalDrag = { _, dragAmount -> dragAccumulatedY += dragAmount },
              )
            }
            .testTag("origin_island_container"),
      ) {
        AnimatedContent(
          targetState = island.isExpanded,
          transitionSpec = {
            (fadeIn(MonoMotion.IslandSpring) +
              scaleIn(initialScale = 0.90f, animationSpec = MonoMotion.IslandSpring))
              .togetherWith(
                fadeOut(MonoMotion.IslandSpring) +
                  scaleOut(targetScale = 0.94f, animationSpec = MonoMotion.IslandSpring),
              )
          },
          label = "origin_island_morph",
        ) { expanded ->
          if (!expanded) {
            OriginIslandCompactPill(
              island = island,
              systemStatus = systemStatus,
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onExpand()
              },
            )
          } else {
            OriginIslandExpandedHub(
              island = island,
              systemStatus = systemStatus,
              quickActions = quickActions,
              quickActionState = quickActionState,
              onCollapse = onCollapse,
              onOpenMonoAi = onOpenMonoAi,
              onOpenCamera = onOpenCamera,
              onOpenSettings = onOpenSettings,
              onStartTimer = onStartTimer,
              onToggleTimerPause = onToggleTimerPause,
              onResetTimer = onResetTimer,
              onToggleMediaPlayback = onToggleMediaPlayback,
              onPerformQuickAction = onPerformQuickAction,
              onToggleQuickActionVisibility = onToggleQuickActionVisibility,
              onMoveQuickAction = onMoveQuickAction,
              onResetQuickActions = onResetQuickActions,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun OriginIslandCompactPill(
  island: OriginIslandState,
  systemStatus: SystemStatus,
  onClick: () -> Unit,
) {
  val glass = MonoGlass
  val pillLabel = stringResource(R.string.cd_origin_island)

  // Subtle GPU-only pulse for active audio or running timer indicator.
  val pulseAlpha =
    if (island.isMusicActive || island.isTimerRunning || island.timerCompletedBadge) {
      val transition = rememberInfiniteTransition(label = "island_pulse")
      val anim by
        transition.animateFloat(
          initialValue = 0.48f,
          targetValue = 1.0f,
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = 820),
              repeatMode = RepeatMode.Reverse,
            ),
          label = "island_pulse_alpha",
        )
      anim
    } else {
      1f
    }

  val statusText =
    when {
      island.timerCompletedBadge -> stringResource(R.string.island_status_timer_done)
      island.isTimerRunning || island.timerRemainingSeconds > 0 -> island.formattedTimer
      systemStatus.isCharging -> stringResource(R.string.island_status_charging, systemStatus.batteryPercent)
      island.isMusicActive -> stringResource(R.string.island_status_music)
      else -> stringResource(R.string.island_status_battery, systemStatus.batteryPercent)
    }

  val accentDotColor =
    when {
      island.timerCompletedBadge -> Color(0xFFFCD34D)
      island.isTimerRunning -> glass.accentCyan
      systemStatus.isCharging -> Color(0xFF6EE7B7)
      island.isMusicActive -> glass.accentViolet
      else -> glass.accentCyan
    }

  Row(
    modifier =
      Modifier.height(48.dp)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onClick,
        )
        .padding(horizontal = 16.dp)
        .semantics { contentDescription = pillLabel }
        .testTag("origin_island_compact"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Left live indicator icon / glowing pulse dot.
    when {
      island.isTimerRunning || island.timerRemainingSeconds > 0 -> {
        Icon(
          imageVector = Icons.Rounded.Timer,
          contentDescription = null,
          tint = accentDotColor,
          modifier = Modifier.size(16.dp).graphicsLayer { alpha = pulseAlpha },
        )
      }
      island.isMusicActive -> {
        Icon(
          imageVector = Icons.Outlined.GraphicEq,
          contentDescription = null,
          tint = accentDotColor,
          modifier = Modifier.size(16.dp).graphicsLayer { alpha = pulseAlpha },
        )
      }
      systemStatus.isCharging -> {
        Icon(
          imageVector = Icons.Rounded.BatteryChargingFull,
          contentDescription = null,
          tint = accentDotColor,
          modifier = Modifier.size(16.dp),
        )
      }
      island.timerCompletedBadge -> {
        Icon(
          imageVector = Icons.Outlined.NotificationsActive,
          contentDescription = null,
          tint = accentDotColor,
          modifier = Modifier.size(16.dp).graphicsLayer { alpha = pulseAlpha },
        )
      }
      else -> {
        Box(
          modifier =
            Modifier.size(8.dp)
              .clip(CircleShape)
              .background(accentDotColor),
        )
      }
    }

    Text(
      text = statusText,
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
      color = Color(0xFFF3F7FF),
      maxLines = 1,
    )

    // Subtle right badge dot if a notification/alert or audio stream is active alongside another state.
    if (island.isMusicActive && (island.isTimerRunning || systemStatus.isCharging)) {
      Box(
        modifier =
          Modifier.size(7.dp)
            .graphicsLayer { alpha = pulseAlpha }
            .clip(CircleShape)
            .background(glass.accentViolet),
      )
    } else if (!systemStatus.isDefaultLauncher) {
      Box(
        modifier =
          Modifier.size(6.dp)
            .clip(CircleShape)
            .background(glass.accentCyan.copy(alpha = 0.85f)),
      )
    }
  }
}

@Composable
private fun OriginIslandExpandedHub(
  island: OriginIslandState,
  systemStatus: SystemStatus,
  quickActions: List<OriginQuickActionEntry>,
  quickActionState: QuickActionSystemState,
  onCollapse: () -> Unit,
  onOpenMonoAi: () -> Unit,
  onOpenCamera: () -> Unit,
  onOpenSettings: () -> Unit,
  onStartTimer: (Int) -> Unit,
  onToggleTimerPause: () -> Unit,
  onResetTimer: () -> Unit,
  onToggleMediaPlayback: () -> Unit,
  onPerformQuickAction: (OriginQuickActionKind) -> Unit,
  onToggleQuickActionVisibility: (OriginQuickActionKind, Boolean) -> Unit,
  onMoveQuickAction: (fromIndex: Int, toIndex: Int) -> Unit,
  onResetQuickActions: () -> Unit,
) {
  val glass = MonoGlass
  var isEditingQuickActions by remember(island.isExpanded) { mutableStateOf(false) }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 14.dp)
        .testTag("origin_island_expanded"),
  ) {
    // Header row.
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(28.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(
                listOf(glass.accentCyan.copy(alpha = 0.30f), glass.accentViolet.copy(alpha = 0.30f)),
              ),
            )
            .border(0.75.dp, glass.auroraBorderBrush, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Outlined.AutoAwesome,
          contentDescription = null,
          tint = glass.textPrimary,
          modifier = Modifier.size(15.dp),
        )
      }
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = stringResource(R.string.island_title),
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        color = glass.textPrimary,
        modifier = Modifier.weight(1f),
      )
      // Live battery badge inside header.
      Row(
        modifier =
          Modifier.clip(RoundedCornerShape(12.dp))
            .background(
              if (glass.isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.56f),
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Icon(
          imageVector =
            if (systemStatus.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
          contentDescription = null,
          tint = if (systemStatus.isCharging) glass.chargingColor else glass.accentCyan,
          modifier = Modifier.size(14.dp),
        )
        Text(
          text = "${systemStatus.batteryPercent}%",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
        )
      }
      IconButton(
        onClick = onCollapse,
        modifier = Modifier.size(48.dp).testTag("island_close_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = stringResource(R.string.cd_close_drawer),
          tint = glass.textSecondary,
          modifier = Modifier.size(18.dp),
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Customizable Quick Action Toggle Bar (Torch, DND, Wi-Fi, Bluetooth, Ringer, Rotate, Data).
    OriginQuickActionSection(
      entries = quickActions,
      systemState = quickActionState,
      isEditing = isEditingQuickActions,
      onToggleEditMode = { isEditingQuickActions = !isEditingQuickActions },
      onPerformAction = onPerformQuickAction,
      onToggleVisibility = onToggleQuickActionVisibility,
      onMoveAction = onMoveQuickAction,
      onResetDefaults = onResetQuickActions,
    )

    Spacer(modifier = Modifier.height(10.dp))
    HorizontalDivider(color = glass.dividerColor, thickness = 0.75.dp)
    Spacer(modifier = Modifier.height(10.dp))

    // Quick App Shortcuts (Mono AI Chat, Camera, Settings).
    Text(
      text = stringResource(R.string.island_shortcuts_title),
      style = MaterialTheme.typography.labelMedium,
      color = glass.textSecondary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      IslandShortcutTile(
        icon = Icons.Outlined.AutoAwesome,
        label = stringResource(R.string.island_shortcut_ai),
        onClick = onOpenMonoAi,
        modifier = Modifier.weight(1f).testTag("island_shortcut_mono_ai"),
      )
      IslandShortcutTile(
        icon = Icons.Outlined.CameraAlt,
        label = stringResource(R.string.island_shortcut_camera),
        onClick = onOpenCamera,
        modifier = Modifier.weight(1f).testTag("island_shortcut_camera"),
      )
      IslandShortcutTile(
        icon = Icons.Outlined.Settings,
        label = stringResource(R.string.island_shortcut_settings),
        onClick = onOpenSettings,
        modifier = Modifier.weight(1f).testTag("island_shortcut_settings"),
      )
    }

    Spacer(modifier = Modifier.height(12.dp))
    HorizontalDivider(color = glass.dividerColor, thickness = 0.75.dp)
    Spacer(modifier = Modifier.height(10.dp))

    // Built-in Live Focus Timer control bar.
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Timer,
          contentDescription = null,
          tint = glass.accentCyan,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text =
            if (island.timerRemainingSeconds > 0) island.formattedTimer
            else stringResource(R.string.island_timer_title),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
        )
      }
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (island.timerRemainingSeconds == 0) {
          TimerPresetPill(label = "1m", onClick = { onStartTimer(60) })
          TimerPresetPill(label = "5m", onClick = { onStartTimer(300) })
          TimerPresetPill(label = "15m", onClick = { onStartTimer(900) })
        } else {
          IconButton(
            onClick = onToggleTimerPause,
            modifier = Modifier.size(48.dp).testTag("island_timer_toggle"),
          ) {
            Icon(
              imageVector = if (island.isTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
              contentDescription =
                stringResource(if (island.isTimerRunning) R.string.island_timer_pause else R.string.island_timer_start),
              tint = glass.accentCyan,
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(
            onClick = onResetTimer,
            modifier = Modifier.size(48.dp).testTag("island_timer_reset"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = stringResource(R.string.island_timer_reset),
              tint = glass.textSecondary,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Real device Media Playback control row.
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(
            if (glass.isDark) Color.White.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.45f),
          )
          .border(0.75.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(16.dp))
          .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = if (island.isMusicActive) Icons.Outlined.GraphicEq else Icons.Outlined.MusicNote,
        contentDescription = null,
        tint = if (island.isMusicActive) glass.accentViolet else glass.textSecondary,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.island_media_title),
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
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
      IconButton(
        onClick = onToggleMediaPlayback,
        modifier = Modifier.size(48.dp).testTag("island_media_toggle"),
      ) {
        Icon(
          imageVector = if (island.isMusicActive) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
          contentDescription = stringResource(R.string.island_media_toggle),
          tint = glass.textPrimary,
          modifier = Modifier.size(20.dp),
        )
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Live launcher status strip.
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector =
          if (systemStatus.isDefaultLauncher) Icons.Rounded.CheckCircle
          else Icons.Outlined.NotificationsActive,
        contentDescription = null,
        tint = if (systemStatus.isDefaultLauncher) glass.chargingColor else glass.accentCyan,
        modifier = Modifier.size(15.dp),
      )
      Text(
        text =
          stringResource(
            if (systemStatus.isDefaultLauncher) R.string.island_alert_default_home
            else R.string.island_alert_set_home,
          ),
        style = MaterialTheme.typography.labelSmall,
        color = glass.textSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Spacer(modifier = Modifier.height(10.dp))
    Box(
      modifier =
        Modifier.align(Alignment.CenterHorizontally)
          .width(38.dp)
          .height(3.5.dp)
          .clip(CircleShape)
          .background(glass.textSecondary.copy(alpha = 0.4f)),
    )
  }
}

@Composable
private fun IslandShortcutTile(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(18.dp))
        .background(
          Brush.linearGradient(
            listOf(
              glass.accentCyan.copy(alpha = if (glass.isDark) 0.16f else 0.14f),
              glass.accentViolet.copy(alpha = if (glass.isDark) 0.14f else 0.12f),
            ),
          ),
        )
        .border(0.75.dp, glass.auroraBorderBrush, RoundedCornerShape(18.dp))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.28f)),
          onClick = onClick,
        )
        .padding(vertical = 12.dp, horizontal = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = glass.textPrimary,
      modifier = Modifier.size(20.dp),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
      color = glass.textPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun TimerPresetPill(
  label: String,
  onClick: () -> Unit,
) {
  val glass = MonoGlass
  Box(
    modifier =
      Modifier.height(48.dp)
        .clip(CircleShape)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = false, radius = 24.dp, color = glass.accentCyan.copy(alpha = 0.24f)),
          onClick = onClick,
        ),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.height(34.dp)
          .clip(CircleShape)
          .background(
            if (glass.isDark) Color.White.copy(alpha = 0.09f) else Color.White.copy(alpha = 0.62f),
          )
          .border(0.75.dp, glass.subtleFrostBorderBrush, CircleShape)
          .padding(horizontal = 12.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = glass.textPrimary,
      )
    }
  }
}
