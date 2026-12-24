package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.MonoGlass
import kotlin.math.roundToInt

/**
 * Compact glowing frosted Liquid Glass capsule page indicator sitting directly above the Search
 * pill on Home Screen. Supports both tap-to-slide and finger-drag scrubbing with elastic spring
 * physics (stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.80f), specular glint, and
 * haptic ticks per page boundary.
 */
@Composable
fun FloatingLiquidGlassPagePill(
  pageCount: Int,
  currentPage: Int,
  pageFractionProvider: () -> Float,
  onSelectPage: (Int) -> Unit,
  onScrubPageFraction: (pageFloat: Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (pageCount <= 0) return
  val glass = MonoGlass
  val density = LocalDensity.current
  val haptics = LocalHapticFeedback.current
  val cdLabel = stringResource(R.string.cd_page_indicator)

  var isScrubbing by remember { mutableStateOf(false) }
  var scrubFloat by remember { mutableFloatStateOf(currentPage.toFloat()) }
  var lastHapticPage by remember { mutableIntStateOf(currentPage) }

  val pillScale by
    animateFloatAsState(
      targetValue = if (isScrubbing) 1.07f else 1.0f,
      animationSpec = MonoMotion.LiquidPillSpring,
      label = "liquid_page_pill_scale",
    )

  val dotStepDp = 16.dp
  val beadWidthDp = 24.dp
  val horizontalPaddingDp = 8.dp
  val trackWidthDp =
    if (pageCount <= 1) beadWidthDp + horizontalPaddingDp * 2
    else beadWidthDp + (dotStepDp * (pageCount - 1)) + horizontalPaddingDp * 2

  Box(
    modifier =
      modifier
        .height(48.dp)
        .width(trackWidthDp.coerceAtLeast(64.dp))
        .graphicsLayer {
          scaleX = pillScale
          scaleY = pillScale
        }
        .semantics { contentDescription = cdLabel }
        .pointerInput(pageCount) {
          if (pageCount <= 1) return@pointerInput
          val maxTravelPx = (size.width - with(density) { (beadWidthDp + horizontalPaddingDp * 2).toPx() })
            .coerceAtLeast(1f)
          detectTapGestures { offset ->
            val padPx = with(density) { (horizontalPaddingDp + beadWidthDp / 2).toPx() }
            val fraction = ((offset.x - padPx) / maxTravelPx).coerceIn(0f, 1f)
            val targetIdx = (fraction * (pageCount - 1)).roundToInt().coerceIn(0, pageCount - 1)
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onSelectPage(targetIdx)
          }
        }
        .pointerInput(pageCount) {
          if (pageCount <= 1) return@pointerInput
          val padPx = with(density) { (horizontalPaddingDp + beadWidthDp / 2).toPx() }
          val maxTravelPx = (size.width - with(density) { (beadWidthDp + horizontalPaddingDp * 2).toPx() })
            .coerceAtLeast(1f)
          detectHorizontalDragGestures(
            onDragStart = { startOffset ->
              isScrubbing = true
              lastHapticPage = currentPage
              val fraction = ((startOffset.x - padPx) / maxTravelPx).coerceIn(0f, 1f)
              scrubFloat = fraction * (pageCount - 1)
              onScrubPageFraction(scrubFloat)
            },
            onDragEnd = {
              val settled = scrubFloat.roundToInt().coerceIn(0, pageCount - 1)
              isScrubbing = false
              onSelectPage(settled)
            },
            onDragCancel = {
              val settled = scrubFloat.roundToInt().coerceIn(0, pageCount - 1)
              isScrubbing = false
              onSelectPage(settled)
            },
            onHorizontalDrag = { change, _ ->
              change.consume()
              val fraction = ((change.position.x - padPx) / maxTravelPx).coerceIn(0f, 1f)
              scrubFloat = fraction * (pageCount - 1)
              val nearest = scrubFloat.roundToInt().coerceIn(0, pageCount - 1)
              if (nearest != lastHapticPage) {
                lastHapticPage = nearest
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              }
              onScrubPageFraction(scrubFloat)
            },
          )
        }
        .testTag("home_liquid_page_pill"),
    contentAlignment = Alignment.Center,
  ) {
    // Outer translucent frosted capsule track.
    Box(
      modifier =
        Modifier.width(trackWidthDp)
          .height(26.dp)
          .shadow(
            elevation = if (isScrubbing) 14.dp else 8.dp,
            shape = CircleShape,
            clip = false,
            ambientColor = glass.shadowAmbient,
            spotColor = if (isScrubbing) glass.accentCyan.copy(alpha = 0.45f) else glass.shadowSpot,
          )
          .clip(CircleShape)
          .background(
            if (glass.isDark) {
              val pillAlpha = (glass.backdropOpacity * 0.80f + glass.blurIntensity * 0.10f).coerceIn(0.36f, 0.92f)
              Color(0xFF080D18).copy(alpha = pillAlpha)
            } else {
              Color.White.copy(alpha = 0.52f)
            },
          )
          .background(
            Brush.verticalGradient(
              0.0f to Color.White.copy(alpha = if (glass.isDark) 0.24f else 0.54f),
              0.35f to Color.White.copy(alpha = 0.04f),
              1.0f to Color.Black.copy(alpha = if (glass.isDark) 0.14f else 0.02f),
            ),
          )
          .border(
            width = if (isScrubbing) 1.15.dp else 0.9.dp,
            brush = glass.auroraBorderBrush,
            shape = CircleShape,
          ),
      contentAlignment = Alignment.CenterStart,
    ) {
      // Subtle recessed dots marking each page slot.
      Row(
        modifier = Modifier.padding(horizontal = horizontalPaddingDp + 9.dp),
        horizontalArrangement = Arrangement.spacedBy(dotStepDp - 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        repeat(pageCount) {
          Box(
            modifier =
              Modifier.size(6.dp)
                .clip(CircleShape)
                .background(
                  glass.textSecondary.copy(alpha = if (glass.isDark) 0.34f else 0.28f),
                ),
          )
        }
      }

      // Luminous glowing moving Liquid Glass bead (1:1 draw-phase tracking, zero recomposition per frame).
      val padStartPx = with(density) { horizontalPaddingDp.toPx() }
      val dotStepPx = with(density) { dotStepDp.toPx() }
      val maxPageIndex = (pageCount - 1).coerceAtLeast(0).toFloat()
      Box(
        modifier =
          Modifier.graphicsLayer {
            val activePos =
              if (isScrubbing) scrubFloat else pageFractionProvider().coerceIn(0f, maxPageIndex)
            translationX = padStartPx + dotStepPx * activePos
            scaleY = if (isScrubbing) 1.12f else 1.0f
          }
            .width(beadWidthDp)
            .height(14.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(
                listOf(
                  glass.accentCyan.copy(alpha = if (isScrubbing) 0.92f else 0.78f),
                  glass.accentViolet.copy(alpha = if (isScrubbing) 0.84f else 0.68f),
                ),
              ),
            )
            .background(
              Brush.verticalGradient(
                listOf(
                  Color.White.copy(alpha = 0.62f),
                  Color.Transparent,
                ),
              ),
            )
            .border(
              width = 0.8.dp,
              color = Color.White.copy(alpha = 0.78f),
              shape = CircleShape,
            ),
      )
    }
  }
}

/**
 * Shared reusable scrubbable Liquid Glass segmented tab capsule for the Smart App Drawer
 * ("Apps" / "Widgets"). Supports tap-to-slide and finger-drag scrubbing with elastic 0.80f spring.
 */
@Composable
fun ScrubbableGlassTabPill(
  firstIcon: ImageVector,
  firstLabel: String,
  secondIcon: ImageVector,
  secondLabel: String,
  selectedIndex: Int,
  onSelectIndex: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val density = LocalDensity.current
  val haptics = LocalHapticFeedback.current

  var isDragging by remember { mutableStateOf(false) }
  var dragFraction by remember { mutableFloatStateOf(selectedIndex.toFloat()) }
  var lastHapticIndex by remember { mutableIntStateOf(selectedIndex) }

  val targetFraction = if (isDragging) dragFraction else selectedIndex.toFloat()
  val animatedFraction by
    animateFloatAsState(
      targetValue = targetFraction.coerceIn(0f, 1f),
      animationSpec = MonoMotion.LiquidPillSpring,
      label = "scrubbable_tab_bead",
    )
  val pillScale by
    animateFloatAsState(
      targetValue = if (isDragging) 1.03f else 1.0f,
      animationSpec = MonoMotion.LiquidPillSpring,
      label = "scrubbable_tab_scale",
    )

  BoxWithConstraints(
    modifier =
      modifier
        .height(48.dp)
        .graphicsLayer {
          scaleX = pillScale
          scaleY = pillScale
        }
        .shadow(
          elevation = if (isDragging) 12.dp else 6.dp,
          shape = CircleShape,
          clip = false,
          ambientColor = glass.shadowAmbient,
          spotColor = glass.shadowSpot,
        )
        .clip(CircleShape)
        .background(
          if (glass.isDark) Color.White.copy(alpha = 0.09f) else Color.White.copy(alpha = 0.60f),
        )
        .border(
          width = if (isDragging) 1.1.dp else 0.9.dp,
          brush = if (isDragging) glass.auroraBorderBrush else glass.subtleFrostBorderBrush,
          shape = CircleShape,
        )
        .padding(4.dp)
        .pointerInput(Unit) {
          detectHorizontalDragGestures(
            onDragStart = { startOffset ->
              isDragging = true
              lastHapticIndex = selectedIndex
              val f = (startOffset.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
              dragFraction = f
            },
            onDragEnd = {
              val chosen = if (dragFraction >= 0.5f) 1 else 0
              isDragging = false
              if (chosen != selectedIndex) onSelectIndex(chosen)
            },
            onDragCancel = {
              isDragging = false
            },
            onHorizontalDrag = { change, _ ->
              change.consume()
              val f = (change.position.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
              dragFraction = f
              val candidate = if (f >= 0.5f) 1 else 0
              if (candidate != lastHapticIndex) {
                lastHapticIndex = candidate
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              }
            },
          )
        }
        .testTag("drawer_tab_switcher"),
  ) {
    val tabWidthPx = with(density) { (maxWidth / 2).toPx() }
    val tabWidthDp = maxWidth / 2

    // Sliding luminous Liquid Glass capsule bead with specular glint.
    Box(
      modifier =
        Modifier.width(tabWidthDp)
          .fillMaxHeight()
          .graphicsLayer {
            translationX = tabWidthPx * animatedFraction
          }
          .clip(CircleShape)
          .background(
            Brush.linearGradient(
              listOf(
                glass.accentCyan.copy(alpha = if (isDragging) 0.42f else 0.30f),
                glass.accentViolet.copy(alpha = if (isDragging) 0.38f else 0.28f),
              ),
            ),
          )
          .background(
            Brush.verticalGradient(
              listOf(
                Color.White.copy(alpha = if (glass.isDark) 0.22f else 0.55f),
                Color.Transparent,
              ),
            ),
          )
          .border(0.9.dp, glass.auroraBorderBrush, CircleShape),
    )

    Row(modifier = Modifier.fillMaxSize()) {
      ScrubbableTabSegment(
        icon = firstIcon,
        label = firstLabel,
        selected = if (isDragging) dragFraction < 0.5f else selectedIndex == 0,
        onClick = {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onSelectIndex(0)
        },
        modifier = Modifier.weight(1f).testTag("drawer_tab_apps"),
      )
      ScrubbableTabSegment(
        icon = secondIcon,
        label = secondLabel,
        selected = if (isDragging) dragFraction >= 0.5f else selectedIndex == 1,
        onClick = {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onSelectIndex(1)
        },
        modifier = Modifier.weight(1f).testTag("drawer_tab_widgets"),
      )
    }
  }
}

@Composable
private fun ScrubbableTabSegment(
  icon: ImageVector,
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  Row(
    modifier =
      modifier
        .fillMaxSize()
        .clip(CircleShape)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onClick,
        ),
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = if (selected) glass.textPrimary else glass.textSecondary,
      modifier = Modifier.size(17.dp),
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = label,
      style =
        MaterialTheme.typography.labelLarge.copy(
          fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        ),
      color = if (selected) glass.textPrimary else glass.textSecondary,
      maxLines = 1,
    )
  }
}
