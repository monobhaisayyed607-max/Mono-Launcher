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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.NotificationBadgeColor
import com.example.model.NotificationBadgeConfig
import com.example.model.NotificationBadgePosition
import com.example.model.NotificationBadgeSize
import com.example.model.NotificationBadgeStyle
import com.example.ui.theme.MonoGlass

/**
 * Settings card for customizing app icon & folder notification badges (style, color, size,
 * corner position) with a live spring pop-in preview tile, plus opt-in live data permissions.
 */
@Composable
fun BadgesAndLiveDataCard(
  badgeConfig: NotificationBadgeConfig,
  isNotificationAccessEnabled: Boolean,
  hasCalendarPermission: Boolean,
  hasBluetoothPermission: Boolean,
  onSelectBadgeStyle: (NotificationBadgeStyle) -> Unit,
  onSelectBadgeColor: (NotificationBadgeColor) -> Unit,
  onSelectBadgeSize: (NotificationBadgeSize) -> Unit,
  onSelectBadgePosition: (NotificationBadgePosition) -> Unit,
  onOpenNotificationAccess: () -> Unit,
  onRequestCalendarPermission: () -> Unit,
  onRequestBluetoothPermission: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  var previewCount by remember { mutableIntStateOf(3) }

  LiquidGlassSurface(
    shape = RoundedCornerShape(26.dp),
    shadowElevation = 12.dp,
    strongAuroraBorder = true,
    modifier = modifier.fillMaxWidth().testTag("badges_live_data_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Live spring pop-in preview row
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(glass.glassFillColor.copy(alpha = 0.6f))
            .border(0.8.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(modifier = Modifier.size(54.dp)) {
          Box(
            modifier =
              Modifier.size(54.dp)
                .clip(DefaultIosSquircleShape)
                .background(
                  Brush.linearGradient(
                    listOf(glass.accentCyan.copy(alpha = 0.35f), glass.accentViolet.copy(alpha = 0.35f)),
                  ),
                )
                .border(1.dp, glass.auroraBorderBrush, DefaultIosSquircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.ChatBubble,
              contentDescription = stringResource(R.string.settings_badge_preview_title),
              tint = Color.White,
              modifier = Modifier.size(26.dp),
            )
          }
          AnimatedNotificationBadge(
            count = previewCount,
            config = badgeConfig,
          )
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.settings_badge_preview_title),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = glass.textPrimary,
          )
          Text(
            text = stringResource(R.string.settings_badge_preview_hint),
            style = MaterialTheme.typography.labelSmall,
            color = glass.textSecondary,
          )
        }

        Surface(
          onClick = { previewCount = if (previewCount >= 12) 1 else previewCount + 1 },
          shape = CircleShape,
          color = glass.accentCyan.copy(alpha = 0.2f),
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .border(0.8.dp, glass.accentCyan.copy(alpha = 0.6f), CircleShape)
              .testTag("badge_preview_bump_button"),
        ) {
          Text(
            text = stringResource(R.string.settings_badge_preview_bump),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = glass.accentCyan,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
          )
        }
      }

      // 1. Style selector (Count / Dot / Off)
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = stringResource(R.string.settings_badge_style_label),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
        )
        SegmentedOptionRow(
          options = NotificationBadgeStyle.entries,
          selected = badgeConfig.style,
          labelFor = { option ->
            when (option) {
              NotificationBadgeStyle.COUNT -> stringResource(R.string.settings_badge_style_count)
              NotificationBadgeStyle.DOT -> stringResource(R.string.settings_badge_style_dot)
              NotificationBadgeStyle.OFF -> stringResource(R.string.settings_badge_style_off)
            }
          },
          tagPrefix = "badge_style_",
          keyFor = { it.key },
          onSelect = onSelectBadgeStyle,
        )
      }

      // 2. Color swatches
      if (badgeConfig.style != NotificationBadgeStyle.OFF) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = stringResource(R.string.settings_badge_color_label),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = glass.textPrimary,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            NotificationBadgeColor.entries.forEach { preset ->
              val selected = preset == badgeConfig.color
              val fill = Color(preset.fillArgb)
              val onFill = Color(preset.onFillArgb)
              val label =
                when (preset) {
                  NotificationBadgeColor.CRIMSON -> stringResource(R.string.settings_badge_color_crimson)
                  NotificationBadgeColor.CYAN -> stringResource(R.string.settings_badge_color_cyan)
                  NotificationBadgeColor.VIOLET -> stringResource(R.string.settings_badge_color_violet)
                  NotificationBadgeColor.AMBER -> stringResource(R.string.settings_badge_color_amber)
                  NotificationBadgeColor.EMERALD -> stringResource(R.string.settings_badge_color_emerald)
                  NotificationBadgeColor.MONO -> stringResource(R.string.settings_badge_color_mono)
                }
              Box(
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(fill)
                    .border(
                      width = if (selected) 2.5.dp else 1.dp,
                      color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                      shape = CircleShape,
                    )
                    .clickable { onSelectBadgeColor(preset) }
                    .semantics { contentDescription = label }
                    .testTag("badge_color_${preset.key}"),
                contentAlignment = Alignment.Center,
              ) {
                if (selected) {
                  Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = onFill,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
            }
          }
        }

        // 3. Size presets (S / M / L)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = stringResource(R.string.settings_badge_size_label),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = glass.textPrimary,
          )
          SegmentedOptionRow(
            options = NotificationBadgeSize.entries,
            selected = badgeConfig.size,
            labelFor = { it.label },
            tagPrefix = "badge_size_",
            keyFor = { it.key },
            onSelect = onSelectBadgeSize,
          )
        }

        // 4. Corner position presets
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = stringResource(R.string.settings_badge_position_label),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = glass.textPrimary,
          )
          SegmentedOptionRow(
            options = NotificationBadgePosition.entries,
            selected = badgeConfig.position,
            labelFor = { pos ->
              when (pos) {
                NotificationBadgePosition.TOP_END -> stringResource(R.string.settings_badge_pos_top_end)
                NotificationBadgePosition.TOP_START -> stringResource(R.string.settings_badge_pos_top_start)
                NotificationBadgePosition.BOTTOM_END -> stringResource(R.string.settings_badge_pos_bottom_end)
              }
            },
            tagPrefix = "badge_pos_",
            keyFor = { it.key },
            onSelect = onSelectBadgePosition,
          )
        }
      }

      HorizontalDivider(color = glass.dividerColor.copy(alpha = 0.35f))

      IntegrationAccessRow(
        icon = Icons.Rounded.NotificationsActive,
        title = stringResource(R.string.settings_notif_access_title),
        subtitle =
          stringResource(
            if (isNotificationAccessEnabled) R.string.settings_notif_access_on
            else R.string.settings_notif_access_off,
          ),
        isActive = isNotificationAccessEnabled,
        buttonLabel =
          stringResource(
            if (isNotificationAccessEnabled) R.string.settings_integration_manage
            else R.string.settings_integration_enable,
          ),
        onClick = onOpenNotificationAccess,
      )

      HorizontalDivider(color = glass.dividerColor.copy(alpha = 0.35f))

      IntegrationAccessRow(
        icon = Icons.Rounded.CalendarMonth,
        title = stringResource(R.string.settings_calendar_access_title),
        subtitle =
          stringResource(
            if (hasCalendarPermission) R.string.settings_calendar_access_on
            else R.string.settings_calendar_access_off,
          ),
        isActive = hasCalendarPermission,
        buttonLabel =
          stringResource(
            if (hasCalendarPermission) R.string.settings_integration_active
            else R.string.settings_integration_enable,
          ),
        onClick = onRequestCalendarPermission,
      )

      HorizontalDivider(color = glass.dividerColor.copy(alpha = 0.35f))

      IntegrationAccessRow(
        icon = Icons.Rounded.Bluetooth,
        title = stringResource(R.string.settings_bluetooth_access_title),
        subtitle =
          stringResource(
            if (hasBluetoothPermission) R.string.settings_bluetooth_access_on
            else R.string.settings_bluetooth_access_off,
          ),
        isActive = hasBluetoothPermission,
        buttonLabel =
          stringResource(
            if (hasBluetoothPermission) R.string.settings_integration_active
            else R.string.settings_integration_enable,
          ),
        onClick = onRequestBluetoothPermission,
      )
    }
  }
}

@Composable
private fun <T> SegmentedOptionRow(
  options: List<T>,
  selected: T,
  labelFor: @Composable (T) -> String,
  tagPrefix: String,
  keyFor: (T) -> String,
  onSelect: (T) -> Unit,
) {
  val glass = MonoGlass
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(CircleShape)
        .background(glass.glassFillColor.copy(alpha = 0.7f))
        .border(0.8.dp, glass.subtleFrostBorderBrush, CircleShape)
        .padding(4.dp),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    options.forEach { option ->
      val isSelected = option == selected
      Box(
        modifier =
          Modifier.weight(1f)
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(if (isSelected) glass.accentCyan.copy(alpha = 0.24f) else Color.Transparent)
            .border(
              width = if (isSelected) 0.8.dp else 0.dp,
              color = if (isSelected) glass.accentCyan.copy(alpha = 0.65f) else Color.Transparent,
              shape = CircleShape,
            )
            .clickable { onSelect(option) }
            .padding(vertical = 8.dp, horizontal = 4.dp)
            .testTag("$tagPrefix${keyFor(option)}"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = labelFor(option),
          style =
            MaterialTheme.typography.labelMedium.copy(
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            ),
          color = if (isSelected) glass.textPrimary else glass.textSecondary,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun IntegrationAccessRow(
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
