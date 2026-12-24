package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwipeUp
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GestureAction
import com.example.ui.theme.MonoGlass

/** Identifies which gesture slot is currently open in the action picker modal. */
enum class GestureSlot {
  DOUBLE_TAP,
  SWIPE_UP,
}

@Composable
fun GestureSettingsCard(
  doubleTapAction: GestureAction,
  swipeUpAction: GestureAction,
  isGestureServiceEnabled: Boolean,
  onClickDoubleTap: () -> Unit,
  onClickSwipeUp: () -> Unit,
  onResetDefaults: () -> Unit,
  onOpenAccessibilitySettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val haptics = LocalHapticFeedback.current
  val needsSystemService =
    doubleTapAction.requiresSystemService || swipeUpAction.requiresSystemService
  val showReset =
    doubleTapAction != GestureAction.DEFAULT_DOUBLE_TAP ||
      swipeUpAction != GestureAction.DEFAULT_SWIPE_UP

  LiquidGlassSurface(
    shape = RoundedCornerShape(26.dp),
    shadowElevation = 12.dp,
    strongAuroraBorder = true,
    modifier = modifier.fillMaxWidth().testTag("settings_gestures_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      GestureMappingRow(
        icon = Icons.Outlined.TouchApp,
        accentColor = glass.accentCyan,
        title = stringResource(R.string.settings_gesture_double_tap_title),
        subtitle = stringResource(R.string.settings_gesture_double_tap_subtitle),
        selectedAction = doubleTapAction,
        onClick = onClickDoubleTap,
        testTag = "settings_gesture_double_tap",
      )

      HorizontalDivider(color = glass.dividerColor, thickness = 0.75.dp)

      GestureMappingRow(
        icon = Icons.Outlined.SwipeUp,
        accentColor = glass.accentViolet,
        title = stringResource(R.string.settings_gesture_swipe_up_title),
        subtitle = stringResource(R.string.settings_gesture_swipe_up_subtitle),
        selectedAction = swipeUpAction,
        onClick = onClickSwipeUp,
        testTag = "settings_gesture_swipe_up",
      )

      if (needsSystemService || isGestureServiceEnabled) {
        HorizontalDivider(color = glass.dividerColor, thickness = 0.75.dp)
        GestureServiceStatusBanner(
          isEnabled = isGestureServiceEnabled,
          onEnableClick = onOpenAccessibilitySettings,
        )
      }

      if (showReset) {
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
                .testTag("settings_gesture_reset_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = stringResource(R.string.settings_gesture_reset),
              tint = glass.accentCyan,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = stringResource(R.string.settings_gesture_reset),
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = glass.accentCyan,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun GestureMappingRow(
  icon: ImageVector,
  accentColor: Color,
  title: String,
  subtitle: String,
  selectedAction: GestureAction,
  onClick: () -> Unit,
  testTag: String,
) {
  val glass = MonoGlass
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(18.dp))
        .background(Color.White.copy(alpha = 0.04f))
        .border(0.75.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(18.dp))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = accentColor.copy(alpha = 0.24f)),
          onClick = onClick,
        )
        .padding(horizontal = 12.dp, vertical = 12.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier.size(42.dp)
          .clip(RoundedCornerShape(13.dp))
          .background(accentColor.copy(alpha = 0.16f))
          .border(0.9.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(13.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = accentColor,
        modifier = Modifier.size(21.dp),
      )
    }
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = glass.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = glass.textMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Box(
        modifier =
          Modifier.clip(CircleShape)
            .background(accentColor.copy(alpha = 0.16f))
            .border(0.7.dp, accentColor.copy(alpha = 0.42f), CircleShape)
            .padding(horizontal = 9.dp, vertical = 3.dp),
      ) {
        Text(
          text = stringResource(selectedAction.labelRes()),
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    Spacer(modifier = Modifier.width(6.dp))
    Icon(
      imageVector = Icons.Rounded.ChevronRight,
      contentDescription = null,
      tint = glass.textMuted,
      modifier = Modifier.size(22.dp),
    )
  }
}

@Composable
private fun GestureServiceStatusBanner(
  isEnabled: Boolean,
  onEnableClick: () -> Unit,
) {
  val glass = MonoGlass
  val tint = if (isEnabled) glass.chargingColor else glass.accentCyan

  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .background(tint.copy(alpha = if (isEnabled) 0.12f else 0.10f))
        .border(0.8.dp, tint.copy(alpha = 0.42f), RoundedCornerShape(18.dp))
        .padding(horizontal = 12.dp, vertical = 11.dp)
        .testTag("settings_gesture_service_banner"),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = if (isEnabled) Icons.Rounded.CheckCircle else Icons.Outlined.Lock,
      contentDescription = null,
      tint = tint,
      modifier = Modifier.size(20.dp),
    )
    Spacer(modifier = Modifier.width(10.dp))
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text =
          stringResource(
            if (isEnabled) R.string.gesture_service_active_title
            else R.string.gesture_service_required_title,
          ),
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        color = glass.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text =
          stringResource(
            if (isEnabled) R.string.gesture_service_active_subtitle
            else R.string.gesture_service_required_subtitle,
          ),
        style = MaterialTheme.typography.labelSmall,
        color = glass.textSecondary,
        maxLines = 3,
      )
    }
    if (!isEnabled) {
      Spacer(modifier = Modifier.width(8.dp))
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(
              Brush.linearGradient(
                listOf(glass.accentCyan.copy(alpha = 0.34f), glass.accentViolet.copy(alpha = 0.32f)),
              ),
            )
            .border(0.9.dp, glass.auroraBorderBrush, CircleShape)
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.25f)),
              onClick = onEnableClick,
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("settings_gesture_service_button"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(R.string.gesture_service_enable_button),
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
fun GestureActionPickerDialog(
  slot: GestureSlot?,
  selectedAction: GestureAction,
  onSelectAction: (GestureAction) -> Unit,
  onDismiss: () -> Unit,
) {
  val glass = MonoGlass
  val haptics = LocalHapticFeedback.current

  AnimatedVisibility(
    visible = slot != null,
    enter = fadeIn(MonoMotion.SheetSpring),
    exit = fadeOut(MonoMotion.SheetSpring),
  ) {
    val activeSlot = slot ?: return@AnimatedVisibility
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(Color.Black.copy(alpha = 0.66f))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
          ),
      contentAlignment = Alignment.Center,
    ) {
      LiquidGlassSurface(
        shape = RoundedCornerShape(28.dp),
        elevated = true,
        strongAuroraBorder = true,
        shadowElevation = 24.dp,
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 390.dp)
            .padding(horizontal = 20.dp, vertical = 28.dp)
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {},
            )
            .testTag("settings_gesture_picker_dialog"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(20.dp),
        ) {
          Text(
            text =
              stringResource(
                if (activeSlot == GestureSlot.DOUBLE_TAP) {
                  R.string.settings_gesture_picker_double_tap_title
                } else {
                  R.string.settings_gesture_picker_swipe_up_title
                },
              ),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = glass.textPrimary,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.settings_gesture_picker_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = glass.textSecondary,
          )
          Spacer(modifier = Modifier.height(14.dp))

          Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            GestureAction.entries.forEach { action ->
              val isSelected = action == selectedAction
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                      if (isSelected) glass.accentCyan.copy(alpha = 0.20f)
                      else Color.White.copy(alpha = 0.05f),
                    )
                    .border(
                      width = if (isSelected) 1.dp else 0.7.dp,
                      brush = if (isSelected) glass.auroraBorderBrush else glass.subtleFrostBorderBrush,
                      shape = RoundedCornerShape(16.dp),
                    )
                    .clickable(
                      interactionSource = remember { MutableInteractionSource() },
                      indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.24f)),
                      onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectAction(action)
                        onDismiss()
                      },
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("settings_gesture_option_${action.key}"),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier =
                    Modifier.size(36.dp)
                      .clip(RoundedCornerShape(11.dp))
                      .background(
                        if (isSelected) glass.accentCyan.copy(alpha = 0.24f)
                        else Color.White.copy(alpha = 0.08f),
                      ),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = action.icon(),
                    contentDescription = null,
                    tint = if (isSelected) glass.accentCyan else glass.textSecondary,
                    modifier = Modifier.size(19.dp),
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Text(
                      text = stringResource(action.labelRes()),
                      style =
                        MaterialTheme.typography.titleSmall.copy(
                          fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        ),
                      color = glass.textPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    if (action.requiresSystemService) {
                      Box(
                        modifier =
                          Modifier.clip(CircleShape)
                            .background(glass.accentViolet.copy(alpha = 0.18f))
                            .border(0.6.dp, glass.accentViolet.copy(alpha = 0.45f), CircleShape)
                            .padding(horizontal = 6.dp, vertical = 1.dp),
                      ) {
                        Text(
                          text = stringResource(R.string.gesture_action_requires_service_badge),
                          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                          color = glass.accentViolet,
                          maxLines = 1,
                        )
                      }
                    }
                  }
                  Text(
                    text = stringResource(action.descRes()),
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textMuted,
                    maxLines = 2,
                  )
                }
                if (isSelected) {
                  Spacer(modifier = Modifier.width(6.dp))
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = glass.accentCyan,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

private fun GestureAction.labelRes(): Int =
  when (this) {
    GestureAction.NONE -> R.string.gesture_action_none
    GestureAction.OPEN_APP_DRAWER -> R.string.gesture_action_open_drawer
    GestureAction.OPEN_SEARCH -> R.string.gesture_action_open_search
    GestureAction.EXPAND_NOTIFICATIONS -> R.string.gesture_action_expand_notifications
    GestureAction.LOCK_SCREEN -> R.string.gesture_action_lock_screen
    GestureAction.OPEN_SETTINGS -> R.string.gesture_action_open_settings
    GestureAction.OPEN_CONTROL_SHEET -> R.string.gesture_action_open_controls
    GestureAction.OPEN_RECENTS -> R.string.gesture_action_open_recents
  }

private fun GestureAction.descRes(): Int =
  when (this) {
    GestureAction.NONE -> R.string.gesture_action_none_desc
    GestureAction.OPEN_APP_DRAWER -> R.string.gesture_action_open_drawer_desc
    GestureAction.OPEN_SEARCH -> R.string.gesture_action_open_search_desc
    GestureAction.EXPAND_NOTIFICATIONS -> R.string.gesture_action_expand_notifications_desc
    GestureAction.LOCK_SCREEN -> R.string.gesture_action_lock_screen_desc
    GestureAction.OPEN_SETTINGS -> R.string.gesture_action_open_settings_desc
    GestureAction.OPEN_CONTROL_SHEET -> R.string.gesture_action_open_controls_desc
    GestureAction.OPEN_RECENTS -> R.string.gesture_action_open_recents_desc
  }

private fun GestureAction.icon(): ImageVector =
  when (this) {
    GestureAction.NONE -> Icons.Outlined.Block
    GestureAction.OPEN_APP_DRAWER -> Icons.Outlined.Apps
    GestureAction.OPEN_SEARCH -> Icons.Outlined.Search
    GestureAction.EXPAND_NOTIFICATIONS -> Icons.Outlined.Notifications
    GestureAction.LOCK_SCREEN -> Icons.Outlined.Lock
    GestureAction.OPEN_SETTINGS -> Icons.Outlined.Settings
    GestureAction.OPEN_CONTROL_SHEET -> Icons.Outlined.Tune
    GestureAction.OPEN_RECENTS -> Icons.Outlined.ViewCarousel
  }
