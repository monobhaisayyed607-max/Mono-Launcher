package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppEntry
import com.example.model.HomeQuickActionRequest
import com.example.model.HomeWidgetKind
import com.example.model.QuickActionSource
import com.example.ui.theme.MonoGlass
import kotlin.math.roundToInt

/**
 * Compact floating frosted Liquid Glass Quick Action Pill popped up right beside a long-pressed
 * Home icon, Dock icon, or widget card (e.g., "Remove", "App Info", "Open", or "Resize").
 * Enforces 48.dp touch targets and smartly positions itself above or below the anchor bounds.
 */
@Composable
fun HomeQuickActionPillOverlay(
  request: HomeQuickActionRequest?,
  onDismiss: () -> Unit,
  onRemove: (HomeQuickActionRequest) -> Unit,
  onAppInfo: (AppEntry) -> Unit,
  onOpenApp: (AppEntry, androidx.compose.ui.geometry.Rect) -> Unit,
  onAddToFolder: (AppEntry) -> Unit,
  onResizeWeather: () -> Unit,
  onOpenWeatherCityPicker: () -> Unit,
) {
  val glass = MonoGlass
  val density = LocalDensity.current
  val haptics = LocalHapticFeedback.current

  AnimatedVisibility(
    visible = request != null,
    enter = fadeIn(animationSpec = MonoMotion.QuickPillSpring),
    exit = fadeOut(animationSpec = MonoMotion.QuickPillSpring),
  ) {
    val active = request ?: return@AnimatedVisibility
    BoxWithConstraints(
      modifier =
        Modifier.fillMaxSize()
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
          )
          .testTag("home_quick_action_overlay"),
    ) {
      val containerWPx = with(density) { maxWidth.toPx() }
      val containerHPx = with(density) { maxHeight.toPx() }
      val pillEstWPx =
        with(density) {
          when {
            active.source == QuickActionSource.WIDGET && active.widgetKind == HomeWidgetKind.WEATHER -> 296.dp.toPx()
            active.source == QuickActionSource.WIDGET -> 148.dp.toPx()
            else -> 344.dp.toPx()
          }
        }
      val pillHeightPx = with(density) { 52.dp.toPx() }
      val gapPx = with(density) { 10.dp.toPx() }
      val edgePadPx = with(density) { 14.dp.toPx() }
      val topSafePx = with(density) { 58.dp.toPx() }
      val bottomSafePx = with(density) { 36.dp.toPx() }

      val anchor = active.anchorRect
      val rawX = anchor.center.x - (pillEstWPx / 2f)
      val clampedX =
        rawX.coerceIn(edgePadPx, (containerWPx - pillEstWPx - edgePadPx).coerceAtLeast(edgePadPx))

      val preferAbove = anchor.top > (topSafePx + pillHeightPx + gapPx)
      val rawY =
        if (preferAbove) {
          anchor.top - pillHeightPx - gapPx
        } else {
          anchor.bottom + gapPx
        }
      val clampedY =
        rawY.coerceIn(
          topSafePx,
          (containerHPx - pillHeightPx - bottomSafePx).coerceAtLeast(topSafePx),
        )

      Box(
        modifier =
          Modifier.offset { IntOffset(clampedX.roundToInt(), clampedY.roundToInt()) }
            .animateEnterExit(
              enter =
                scaleIn(
                  initialScale = 0.82f,
                  animationSpec = MonoMotion.QuickPillSpring,
                ) + fadeIn(animationSpec = MonoMotion.QuickPillSpring),
              exit =
                scaleOut(
                  targetScale = 0.84f,
                  animationSpec = MonoMotion.QuickPillSpring,
                ) + fadeOut(animationSpec = MonoMotion.QuickPillSpring),
            ),
      ) {
        LiquidGlassSurface(
          shape = CircleShape,
          elevated = true,
          strongAuroraBorder = true,
          shadowElevation = 20.dp,
          modifier = Modifier.testTag("home_quick_action_pill"),
        ) {
          Row(
            modifier =
              Modifier.height(50.dp)
                .background(
                  Brush.horizontalGradient(
                    listOf(
                      glass.accentCyan.copy(alpha = if (glass.isDark) 0.14f else 0.10f),
                      Color.Transparent,
                      glass.accentViolet.copy(alpha = if (glass.isDark) 0.14f else 0.10f),
                    ),
                  ),
                )
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            if (active.source == QuickActionSource.WIDGET) {
              if (active.widgetKind == HomeWidgetKind.WEATHER) {
                QuickPillActionButton(
                  icon = Icons.Outlined.AspectRatio,
                  label = stringResource(R.string.quick_action_resize),
                  tint = glass.accentCyan,
                  onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onResizeWeather()
                  },
                  testTag = "quick_pill_resize",
                )
                QuickPillDivider()
                QuickPillActionButton(
                  icon = Icons.Outlined.LocationOn,
                  label = stringResource(R.string.quick_action_city),
                  tint = glass.textPrimary,
                  onClick = {
                    onDismiss()
                    onOpenWeatherCityPicker()
                  },
                  testTag = "quick_pill_city",
                )
                QuickPillDivider()
              }
              QuickPillActionButton(
                icon = Icons.Outlined.DeleteOutline,
                label = stringResource(R.string.quick_action_remove),
                tint = glass.destructiveColor,
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onRemove(active)
                },
                testTag = "quick_pill_remove",
              )
            } else {
              val app = active.app
              if (app != null) {
                QuickPillActionButton(
                  icon = Icons.Rounded.OpenInNew,
                  label = stringResource(R.string.quick_action_open),
                  tint = glass.accentCyan,
                  onClick = {
                    onDismiss()
                    onOpenApp(app, active.anchorRect)
                  },
                  testTag = "quick_pill_open",
                )
                QuickPillDivider()
                QuickPillActionButton(
                  icon = Icons.Outlined.CreateNewFolder,
                  label = stringResource(R.string.quick_action_folder),
                  tint = glass.textPrimary,
                  onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onAddToFolder(app)
                  },
                  testTag = "quick_pill_folder",
                )
                QuickPillDivider()
                QuickPillActionButton(
                  icon = Icons.Outlined.Info,
                  label = stringResource(R.string.quick_action_app_info),
                  tint = glass.textPrimary,
                  onClick = {
                    onDismiss()
                    onAppInfo(app)
                  },
                  testTag = "quick_pill_info",
                )
                QuickPillDivider()
                QuickPillActionButton(
                  icon = Icons.Outlined.DeleteOutline,
                  label = stringResource(R.string.quick_action_remove),
                  tint = glass.destructiveColor,
                  onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onRemove(active)
                  },
                  testTag = "quick_pill_remove",
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun QuickPillActionButton(
  icon: ImageVector,
  label: String,
  tint: Color,
  onClick: () -> Unit,
  testTag: String,
) {
  Row(
    modifier =
      Modifier.height(48.dp)
        .clip(CircleShape)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = tint.copy(alpha = 0.25f)),
          onClick = onClick,
        )
        .padding(horizontal = 12.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = tint,
      modifier = Modifier.size(16.dp),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
      color = tint,
      maxLines = 1,
    )
  }
}

@Composable
private fun QuickPillDivider() {
  Box(
    modifier =
      Modifier.size(width = 1.dp, height = 20.dp)
        .border(0.5.dp, MonoGlass.dividerColor),
  )
}
