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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.MonoGlass

/**
 * Launcher Settings card for customizing the expanded Origin Island quick action toggle bar:
 * live preview, reorder up/down controls, visibility switches, DND & Write Settings access rows,
 * and reset-to-default order.
 */
@Composable
fun OriginQuickActionsSettingsCard(
  entries: List<OriginQuickActionEntry>,
  systemState: QuickActionSystemState,
  onPerformAction: (OriginQuickActionKind) -> Unit,
  onToggleVisibility: (OriginQuickActionKind, Boolean) -> Unit,
  onMoveAction: (fromIndex: Int, toIndex: Int) -> Unit,
  onResetDefaults: () -> Unit,
  onOpenDndAccess: () -> Unit,
  onOpenWriteSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val haptics = LocalHapticFeedback.current
  val normalized = remember(entries) { OriginQuickActionEntry.normalized(entries) }
  val visibleEntries = remember(normalized) { normalized.filter { it.enabled } }

  LiquidGlassSurface(
    shape = RoundedCornerShape(26.dp),
    shadowElevation = 12.dp,
    strongAuroraBorder = true,
    modifier = modifier.fillMaxWidth().testTag("settings_quick_actions_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = stringResource(R.string.settings_quick_actions_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = glass.textSecondary,
      )

      // Live preview matching the expanded Origin Island capsule.
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(0.8.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(20.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = stringResource(R.string.settings_quick_actions_preview),
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textMuted,
        )
        OriginQuickActionLiveGrid(
          visibleEntries = visibleEntries,
          systemState = systemState,
          onPerformAction = onPerformAction,
          interactive = true,
        )
      }

      // Reorder & visibility controls for all 7 quick actions.
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        normalized.forEachIndexed { index, entry ->
          val meta = resolveQuickActionMeta(entry.kind, systemState)
          val canMoveUp = index > 0
          val canMoveDown = index < normalized.lastIndex
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                  if (entry.enabled) Color.White.copy(alpha = 0.07f)
                  else Color.White.copy(alpha = 0.03f),
                )
                .border(0.75.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(16.dp))
                .padding(start = 12.dp, end = 6.dp, top = 2.dp, bottom = 2.dp)
                .testTag("settings_quick_row_${entry.kind.key}"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = meta.icon,
              contentDescription = null,
              tint = if (entry.enabled) meta.accentColor else glass.textMuted,
              modifier = Modifier.size(19.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = meta.label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (entry.enabled) glass.textPrimary else glass.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = meta.statusText,
                style = MaterialTheme.typography.labelSmall,
                color = if (entry.enabled && meta.isActive) meta.accentColor else glass.textMuted,
                maxLines = 1,
              )
            }
            IconButton(
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onMoveAction(index, index - 1)
              },
              enabled = canMoveUp,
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
            ) {
              Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = stringResource(R.string.island_quick_move_down_cd, meta.label),
                tint = if (canMoveDown) glass.textPrimary else glass.textMuted.copy(alpha = 0.35f),
                modifier = Modifier.size(20.dp),
              )
            }
            val switchCd = stringResource(R.string.island_quick_toggle_visibility_cd, meta.label)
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
                Modifier.semantics { contentDescription = switchCd }
                  .testTag("settings_quick_switch_${entry.kind.key}"),
            )
          }
        }
      }

      // Reset default order button.
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
      ) {
        Row(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(CircleShape)
              .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onResetDefaults()
              }
              .padding(horizontal = 10.dp, vertical = 6.dp)
              .testTag("settings_quick_actions_reset"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = null,
            tint = glass.accentCyan,
            modifier = Modifier.size(15.dp),
          )
          Text(
            text = stringResource(R.string.settings_quick_actions_reset_button),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = glass.accentCyan,
          )
        }
      }

      HorizontalDivider(color = glass.dividerColor.copy(alpha = 0.4f))

      // Optional system access status rows (DND Access & Modify System Settings).
      QuickActionAccessRow(
        icon = Icons.Rounded.DoNotDisturbOn,
        title = stringResource(R.string.settings_quick_actions_dnd_title),
        subtitle =
          stringResource(
            if (systemState.hasDndAccess) R.string.settings_quick_actions_dnd_on
            else R.string.settings_quick_actions_dnd_off,
          ),
        isActive = systemState.hasDndAccess,
        buttonLabel =
          stringResource(
            if (systemState.hasDndAccess) R.string.settings_integration_manage
            else R.string.settings_integration_enable,
          ),
        onClick = onOpenDndAccess,
      )

      HorizontalDivider(color = glass.dividerColor.copy(alpha = 0.4f))

      QuickActionAccessRow(
        icon = Icons.Rounded.ScreenRotation,
        title = stringResource(R.string.settings_quick_actions_write_title),
        subtitle =
          stringResource(
            if (systemState.canWriteSystemSettings) R.string.settings_quick_actions_write_on
            else R.string.settings_quick_actions_write_off,
          ),
        isActive = systemState.canWriteSystemSettings,
        buttonLabel =
          stringResource(
            if (systemState.canWriteSystemSettings) R.string.settings_integration_manage
            else R.string.settings_integration_enable,
          ),
        onClick = onOpenWriteSettings,
      )
    }
  }
}

@Composable
private fun QuickActionAccessRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  isActive: Boolean,
  buttonLabel: String,
  onClick: () -> Unit,
) {
  val glass = MonoGlass
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier =
        Modifier.size(38.dp)
          .clip(RoundedCornerShape(12.dp))
          .background((if (isActive) glass.chargingColor else glass.accentCyan).copy(alpha = 0.16f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = if (isActive) glass.chargingColor else glass.accentCyan,
        modifier = Modifier.size(20.dp),
      )
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
        color = glass.textPrimary,
      )
      Spacer(modifier = Modifier.height(1.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = glass.textSecondary,
      )
    }
    Surface(
      onClick = onClick,
      shape = CircleShape,
      color = (if (isActive) glass.chargingColor else glass.accentCyan).copy(alpha = 0.18f),
      modifier =
        Modifier.minimumInteractiveComponentSize()
          .border(
            width = 0.8.dp,
            color = (if (isActive) glass.chargingColor else glass.accentCyan).copy(alpha = 0.55f),
            shape = CircleShape,
          ),
    ) {
      Text(
        text = buttonLabel,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = if (isActive) glass.chargingColor else glass.accentCyan,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      )
    }
  }
}
