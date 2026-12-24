package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DoNotDisturbOff
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenLockRotation
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.model.OriginQuickActionEntry
import com.example.model.OriginQuickActionKind
import com.example.model.QuickActionSystemState
import com.example.model.QuickRingerMode
import com.example.ui.theme.MonoGlass

data class QuickActionVisualMeta(
  val icon: ImageVector,
  val label: String,
  val statusText: String,
  val isActive: Boolean,
  val accentColor: Color,
)

/** Shared visual resolver keeping Origin Island and Launcher Settings preview in exact sync. */
@Composable
fun resolveQuickActionMeta(
  kind: OriginQuickActionKind,
  state: QuickActionSystemState,
): QuickActionVisualMeta {
  val glass = MonoGlass
  return when (kind) {
    OriginQuickActionKind.FLASHLIGHT ->
      QuickActionVisualMeta(
        icon = if (state.isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
        label = stringResource(R.string.island_quick_action_flashlight),
        statusText =
          when {
            !state.hasFlashUnit -> stringResource(R.string.island_quick_state_no_flash)
            state.isTorchOn -> stringResource(R.string.island_quick_state_on)
            else -> stringResource(R.string.island_quick_state_off)
          },
        isActive = state.isTorchOn,
        accentColor = Color(0xFFFBBF24),
      )

    OriginQuickActionKind.DND ->
      QuickActionVisualMeta(
        icon = if (state.isDndActive) Icons.Rounded.DoNotDisturbOn else Icons.Rounded.DoNotDisturbOff,
        label = stringResource(R.string.island_quick_action_dnd),
        statusText =
          stringResource(
            if (state.isDndActive) R.string.island_quick_state_on else R.string.island_quick_state_off,
          ),
        isActive = state.isDndActive,
        accentColor = glass.accentViolet,
      )

    OriginQuickActionKind.WIFI ->
      QuickActionVisualMeta(
        icon = if (state.isWifiEnabled) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
        label = stringResource(R.string.island_quick_action_wifi),
        statusText =
          stringResource(
            when {
              state.isWifiConnected -> R.string.island_quick_state_connected
              state.isWifiEnabled -> R.string.island_quick_state_on
              else -> R.string.island_quick_state_panel
            },
          ),
        isActive = state.isWifiEnabled,
        accentColor = glass.accentCyan,
      )

    OriginQuickActionKind.BLUETOOTH ->
      QuickActionVisualMeta(
        icon = if (state.isBluetoothEnabled) Icons.Rounded.BluetoothConnected else Icons.Rounded.Bluetooth,
        label = stringResource(R.string.island_quick_action_bluetooth),
        statusText =
          stringResource(
            if (state.isBluetoothEnabled) R.string.island_quick_state_on else R.string.island_quick_state_panel,
          ),
        isActive = state.isBluetoothEnabled,
        accentColor = glass.accentViolet,
      )

    OriginQuickActionKind.RINGER -> {
      val (icon, statusRes, active, accent) =
        when (state.ringerMode) {
          QuickRingerMode.NORMAL ->
            Quad(Icons.Rounded.NotificationsActive, R.string.island_quick_state_normal, true, Color(0xFF6EE7B7))
          QuickRingerMode.VIBRATE ->
            Quad(Icons.Rounded.Vibration, R.string.island_quick_state_vibrate, true, glass.accentCyan)
          QuickRingerMode.SILENT ->
            Quad(Icons.Rounded.NotificationsOff, R.string.island_quick_state_silent, false, Color(0xFFFB7185))
        }
      QuickActionVisualMeta(
        icon = icon,
        label = stringResource(R.string.island_quick_action_ringer),
        statusText = stringResource(statusRes),
        isActive = active,
        accentColor = accent,
      )
    }

    OriginQuickActionKind.AUTO_ROTATE ->
      QuickActionVisualMeta(
        icon = if (state.isAutoRotateOn) Icons.Rounded.ScreenRotation else Icons.Rounded.ScreenLockRotation,
        label = stringResource(R.string.island_quick_action_rotate),
        statusText =
          stringResource(
            if (state.isAutoRotateOn) R.string.island_quick_state_on else R.string.island_quick_state_locked,
          ),
        isActive = state.isAutoRotateOn,
        accentColor = glass.accentCyan,
      )

    OriginQuickActionKind.MOBILE_DATA ->
      QuickActionVisualMeta(
        icon = Icons.Rounded.SignalCellularAlt,
        label = stringResource(R.string.island_quick_action_mobile_data),
        statusText =
          stringResource(
            if (state.isMobileDataConnected) R.string.island_quick_state_active else R.string.island_quick_state_panel,
          ),
        isActive = state.isMobileDataConnected,
        accentColor = glass.accentCyan,
      )
  }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

/**
 * Customizable Dark 3D Liquid Glass quick action toggle bar embedded inside the expanded
 * Origin Island hub, supporting instant live toggling and inline reorder/visibility editing.
 */
@Composable
fun OriginQuickActionSection(
  entries: List<OriginQuickActionEntry>,
  systemState: QuickActionSystemState,
  isEditing: Boolean,
  onToggleEditMode: () -> Unit,
  onPerformAction: (OriginQuickActionKind) -> Unit,
  onToggleVisibility: (OriginQuickActionKind, Boolean) -> Unit,
  onMoveAction: (fromIndex: Int, toIndex: Int) -> Unit,
  onResetDefaults: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val haptics = LocalHapticFeedback.current
  val normalized = remember(entries) { OriginQuickActionEntry.normalized(entries) }
  val visibleEntries = remember(normalized) { normalized.filter { it.enabled } }

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(R.string.island_quick_actions_title),
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = glass.textSecondary,
      )
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        if (isEditing) {
          Box(
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(CircleShape)
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.25f)),
                  onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onResetDefaults()
                  },
                )
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("island_quick_reset_button"),
            contentAlignment = Alignment.Center,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                tint = glass.textSecondary,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = stringResource(R.string.island_quick_actions_reset),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = glass.textSecondary,
              )
            }
          }
        }
        Row(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(CircleShape)
              .background(
                if (isEditing) glass.accentCyan.copy(alpha = 0.22f)
                else Color.White.copy(alpha = 0.08f),
              )
              .border(
                width = 0.75.dp,
                color = if (isEditing) glass.accentCyan.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.16f),
                shape = CircleShape,
              )
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.28f)),
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onToggleEditMode()
                },
              )
              .padding(horizontal = 10.dp, vertical = 5.dp)
              .testTag("island_quick_edit_button"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = if (isEditing) Icons.Rounded.Check else Icons.Rounded.Edit,
            contentDescription = null,
            tint = if (isEditing) glass.accentCyan else glass.textSecondary,
            modifier = Modifier.size(13.dp),
          )
          Text(
            text =
              stringResource(
                if (isEditing) R.string.island_quick_actions_done else R.string.island_quick_actions_edit,
              ),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (isEditing) glass.accentCyan else glass.textPrimary,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    AnimatedContent(
      targetState = isEditing,
      transitionSpec = {
        (fadeIn(MonoMotion.IslandSpring) + scaleIn(initialScale = 0.96f, animationSpec = MonoMotion.IslandSpring))
          .togetherWith(
            fadeOut(MonoMotion.IslandSpring) + scaleOut(targetScale = 0.96f, animationSpec = MonoMotion.IslandSpring),
          )
      },
      label = "island_quick_actions_mode",
    ) { editing ->
      if (!editing) {
        OriginQuickActionLiveGrid(
          visibleEntries = visibleEntries,
          systemState = systemState,
          onPerformAction = { kind ->
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onPerformAction(kind)
          },
        )
      } else {
        Column(
          modifier = Modifier.fillMaxWidth().testTag("island_quick_edit_list"),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          normalized.forEachIndexed { index, entry ->
            val meta = resolveQuickActionMeta(entry.kind, systemState)
            val canMoveUp = index > 0
            val canMoveDown = index < normalized.lastIndex
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(16.dp))
                  .background(
                    if (entry.enabled) Color.White.copy(alpha = 0.08f)
                    else Color.White.copy(alpha = 0.03f),
                  )
                  .border(
                    width = 0.75.dp,
                    brush = if (entry.enabled) glass.subtleFrostBorderBrush else Brush.linearGradient(
                      listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.06f)),
                    ),
                    shape = RoundedCornerShape(16.dp),
                  )
                  .padding(start = 10.dp, end = 6.dp, top = 2.dp, bottom = 2.dp)
                  .testTag("island_quick_edit_row_${entry.kind.key}"),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = meta.icon,
                contentDescription = null,
                tint = if (entry.enabled) meta.accentColor else glass.textMuted,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = meta.label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                color = if (entry.enabled) glass.textPrimary else glass.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
              IconButton(
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onMoveAction(index, index - 1)
                },
                enabled = canMoveUp,
                modifier = Modifier.testTag("island_quick_up_${entry.kind.key}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.KeyboardArrowUp,
                  contentDescription = stringResource(R.string.island_quick_move_up_cd, meta.label),
                  tint = if (canMoveUp) glass.textPrimary else glass.textMuted.copy(alpha = 0.35f),
                  modifier = Modifier.size(20.dp),
                )
              }
              IconButton(
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onMoveAction(index, index + 1)
                },
                enabled = canMoveDown,
                modifier = Modifier.testTag("island_quick_down_${entry.kind.key}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.KeyboardArrowDown,
                  contentDescription = stringResource(R.string.island_quick_move_down_cd, meta.label),
                  tint = if (canMoveDown) glass.textPrimary else glass.textMuted.copy(alpha = 0.35f),
                  modifier = Modifier.size(20.dp),
                )
              }
              val toggleCd = stringResource(R.string.island_quick_toggle_visibility_cd, meta.label)
              Switch(
                checked = entry.enabled,
                onCheckedChange = { checked ->
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onToggleVisibility(entry.kind, checked)
                },
                colors =
                  SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = glass.accentCyan.copy(alpha = 0.72f),
                    uncheckedThumbColor = glass.textSecondary,
                    uncheckedTrackColor = Color.White.copy(alpha = 0.12f),
                  ),
                modifier =
                  Modifier.semantics { contentDescription = toggleCd }
                    .testTag("island_quick_switch_${entry.kind.key}"),
              )
            }
          }
        }
      }
    }
  }
}

/** Shared live toggle grid rendered in both the expanded Origin Island hub and Settings preview. */
@Composable
fun OriginQuickActionLiveGrid(
  visibleEntries: List<OriginQuickActionEntry>,
  systemState: QuickActionSystemState,
  onPerformAction: (OriginQuickActionKind) -> Unit,
  interactive: Boolean = true,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  if (visibleEntries.isEmpty()) {
    Box(
      modifier =
        modifier.fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(Color.White.copy(alpha = 0.05f))
          .border(0.75.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(16.dp))
          .padding(horizontal = 14.dp, vertical = 14.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = stringResource(R.string.island_quick_actions_empty),
        style = MaterialTheme.typography.labelSmall,
        color = glass.textSecondary,
        maxLines = 2,
      )
    }
    return
  }

  val columns = if (visibleEntries.size >= 4) 4 else visibleEntries.size.coerceAtLeast(1)
  val rows = remember(visibleEntries, columns) { visibleEntries.chunked(columns) }

  Column(
    modifier = modifier.fillMaxWidth().testTag("island_quick_action_bar"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    rows.forEach { rowItems ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        for (idx in 0 until columns) {
          val entry = rowItems.getOrNull(idx)
          if (entry != null) {
            OriginQuickActionTile(
              kind = entry.kind,
              systemState = systemState,
              interactive = interactive,
              onClick = { onPerformAction(entry.kind) },
              modifier = Modifier.weight(1f),
            )
          } else {
            Spacer(modifier = Modifier.weight(1f))
          }
        }
      }
    }
  }
}

@Composable
private fun OriginQuickActionTile(
  kind: OriginQuickActionKind,
  systemState: QuickActionSystemState,
  interactive: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val meta = resolveQuickActionMeta(kind, systemState)
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scaleState =
    animateFloatAsState(
      targetValue = if (isPressed && interactive) 0.92f else 1.0f,
      animationSpec = MonoMotion.IconPressSpring,
      label = "island_quick_tile_scale",
    )

  val backgroundBrush =
    if (meta.isActive) {
      Brush.linearGradient(
        listOf(
          meta.accentColor.copy(alpha = 0.28f),
          meta.accentColor.copy(alpha = 0.14f),
        ),
      )
    } else {
      Brush.linearGradient(
        listOf(
          Color.White.copy(alpha = 0.08f),
          Color.White.copy(alpha = 0.04f),
        ),
      )
    }

  val borderBrush =
    if (meta.isActive) {
      Brush.linearGradient(
        listOf(
          meta.accentColor.copy(alpha = 0.78f),
          Color.White.copy(alpha = 0.36f),
          meta.accentColor.copy(alpha = 0.50f),
        ),
      )
    } else {
      glass.subtleFrostBorderBrush
    }

  Column(
    modifier =
      modifier
        .graphicsLayer {
          val s = scaleState.value
          scaleX = s
          scaleY = s
        }
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(18.dp))
        .background(backgroundBrush)
        .border(
          width = if (meta.isActive) 1.dp else 0.75.dp,
          brush = borderBrush,
          shape = RoundedCornerShape(18.dp),
        )
        .let { base ->
          if (interactive) {
            base.clickable(
              interactionSource = interactionSource,
              indication = ripple(bounded = true, color = meta.accentColor.copy(alpha = 0.32f)),
              onClick = onClick,
            )
          } else {
            base
          }
        }
        .padding(vertical = 10.dp, horizontal = 6.dp)
        .semantics { contentDescription = "${meta.label}: ${meta.statusText}" }
        .testTag("island_quick_tile_${kind.key}"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    Icon(
      imageVector = meta.icon,
      contentDescription = null,
      tint = if (meta.isActive) meta.accentColor else glass.textPrimary.copy(alpha = 0.85f),
      modifier = Modifier.size(20.dp),
    )
    Text(
      text = meta.label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
      color = glass.textPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Text(
      text = meta.statusText,
      style = MaterialTheme.typography.labelSmall,
      color = if (meta.isActive) meta.accentColor else glass.textMuted,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
