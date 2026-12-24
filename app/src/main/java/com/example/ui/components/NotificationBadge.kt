package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.NotificationBadgeConfig
import com.example.model.NotificationBadgePosition
import com.example.model.NotificationBadgeStyle

val LocalNotificationBadgeConfig = staticCompositionLocalOf { NotificationBadgeConfig() }

private val BadgePopSpring =
  spring<Float>(
    dampingRatio = 0.56f,
    stiffness = 700f,
  )

private val BadgePulseSpring =
  spring<Float>(
    dampingRatio = 0.48f,
    stiffness = 900f,
  )

/**
 * Hardware-accelerated notification dot or unread count badge with bouncy spring pop-in/pop-out
 * transitions and a crisp scale pulse whenever the unread count increases.
 */
@Composable
fun BoxScope.AnimatedNotificationBadge(
  count: Int,
  config: NotificationBadgeConfig = LocalNotificationBadgeConfig.current,
  modifier: Modifier = Modifier,
) {
  val visible = count > 0 && config.style != NotificationBadgeStyle.OFF
  val pulseScale = remember { Animatable(1f) }
  var previousCount by remember { mutableIntStateOf(count) }
  var lastPositiveCount by remember { mutableIntStateOf(count.coerceAtLeast(1)) }

  LaunchedEffect(count, config.style, config.size) {
    if (count > 0) {
      lastPositiveCount = count
    }
    if (count > 0 && count != previousCount && config.style != NotificationBadgeStyle.OFF) {
      pulseScale.snapTo(if (count > previousCount) 1.30f else 0.88f)
      pulseScale.animateTo(targetValue = 1f, animationSpec = BadgePulseSpring)
    }
    previousCount = count
  }

  val badgeAlignment =
    when (config.position) {
      NotificationBadgePosition.TOP_END -> Alignment.TopEnd
      NotificationBadgePosition.TOP_START -> Alignment.TopStart
      NotificationBadgePosition.BOTTOM_END -> Alignment.BottomEnd
    }

  val offsetX =
    when (config.position) {
      NotificationBadgePosition.TOP_END, NotificationBadgePosition.BOTTOM_END -> 4.dp
      NotificationBadgePosition.TOP_START -> (-4).dp
    }
  val offsetY =
    when (config.position) {
      NotificationBadgePosition.TOP_END, NotificationBadgePosition.TOP_START -> (-3).dp
      NotificationBadgePosition.BOTTOM_END -> 3.dp
    }

  val fillColor = Color(config.color.fillArgb)
  val onFillColor = Color(config.color.onFillArgb)
  val ringColor = Color(0xFF0A0F1A)

  AnimatedVisibility(
    visible = visible,
    enter =
      scaleIn(
        initialScale = 0.15f,
        animationSpec = BadgePopSpring,
      ) + fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMedium)),
    exit =
      scaleOut(
        targetScale = 0.2f,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 900f),
      ) + fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMedium)),
    modifier =
      modifier
        .align(badgeAlignment)
        .offset(x = offsetX, y = offsetY),
  ) {
    if (config.style == NotificationBadgeStyle.DOT) {
      val dotSize = config.size.dotDp.dp
      Box(
        modifier =
          Modifier
            .graphicsLayer {
              val s = pulseScale.value
              scaleX = s
              scaleY = s
            }
            .shadow(elevation = 4.dp, shape = CircleShape, clip = false, spotColor = fillColor)
            .size(dotSize)
            .clip(CircleShape)
            .background(fillColor)
            .border(1.5.dp, ringColor, CircleShape),
      )
    } else {
      val pillHeight = config.size.pillHeightDp.dp
      val displayedCount = if (count > 0) count else lastPositiveCount
      val labelText = if (displayedCount > 99) "99+" else displayedCount.toString()
      Box(
        modifier =
          Modifier
            .graphicsLayer {
              val s = pulseScale.value
              scaleX = s
              scaleY = s
            }
            .shadow(elevation = 5.dp, shape = CircleShape, clip = false, spotColor = fillColor)
            .height(pillHeight)
            .widthIn(min = pillHeight)
            .clip(CircleShape)
            .background(fillColor)
            .border(1.3.dp, ringColor, CircleShape)
            .padding(horizontal = 5.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = labelText,
          style =
            MaterialTheme.typography.labelSmall.copy(
              fontSize = config.size.fontSp.sp,
              fontWeight = FontWeight.Bold,
              lineHeight = config.size.fontSp.sp,
              fontFeatureSettings = "tnum",
            ),
          color = onFillColor,
          maxLines = 1,
        )
      }
    }
  }
}
