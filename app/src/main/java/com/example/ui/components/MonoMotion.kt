package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.example.model.AppEntry
import com.example.ui.theme.MonoGlass
import kotlin.math.roundToInt

/**
 * Unified, hardware-friendly, interruptible spring physics tuned to feel identically fluid across
 * 60Hz budget devices, 90Hz mid-range screens, and 120Hz flagships
 * (stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.84f).
 */
object MonoMotion {
  /** Primary app open/close morph spring: snappy, interruptible, zero harsh bounce. */
  val AppSpring =
    spring<Float>(
      dampingRatio = 0.86f,
      stiffness = 1800f,
    )

  /** Reverse close morph spring returning smoothly into the source icon. */
  val AppCloseSpring =
    spring<Float>(
      dampingRatio = 0.86f,
      stiffness = 1800f,
    )

  /** Snappy spring for Control Sheet, Widget Picker, Drawer, and Quick Menus. */
  val SheetSpring =
    spring<Float>(
      dampingRatio = 0.86f,
      stiffness = 2200f,
    )

  /** Snappy zero-delay spring for iOS 27 swipe-down Search or Ask overlay (between Medium and High). */
  val SpotlightSpring =
    spring<Float>(
      dampingRatio = 0.86f,
      stiffness = 3200f,
    )

  /** IntSize/content-size spring matching SpotlightSpring. */
  val SpotlightSizeSpring =
    spring<androidx.compose.ui.unit.IntSize>(
      dampingRatio = 0.86f,
      stiffness = 3200f,
    )

  /** IntOffset variant matching SpotlightSpring for instant slide-in/out overlays. */
  val SpotlightSlideSpring =
    spring<IntOffset>(
      dampingRatio = 0.86f,
      stiffness = 3200f,
    )

  /** IntOffset variant for snappy App Drawer & sheet slide transitions. */
  val SheetSlideSpring =
    spring<IntOffset>(
      dampingRatio = 0.86f,
      stiffness = 2200f,
    )

  /** Dp variant for liquid page indicator and corner/size morphs. */
  val AppSpringDp =
    spring<Dp>(
      dampingRatio = 0.86f,
      stiffness = 1800f,
    )

  /** Tactile micro-spring for icon press-down & magnetic grid settle. */
  val MicroSpring =
    spring<Float>(
      dampingRatio = 0.84f,
      stiffness = Spring.StiffnessMedium,
    )

  /** Elastic squash-and-rebound spring for 3D squircle icon taps across 60/90/120Hz displays. */
  val IconPressSpring =
    spring<Float>(
      dampingRatio = 0.72f,
      stiffness = 2600f,
    )

  /** Silky lift spring for 3D squircle icon pointer hover on tablets, foldables, and DeX. */
  val IconHoverSpring =
    spring<Float>(
      dampingRatio = 0.80f,
      stiffness = 1400f,
    )

  /** Snappy iOS 27 3D pager snap & elastic overscroll bounce across 60/90/120Hz displays. */
  val PagerSpring =
    spring<Float>(
      dampingRatio = 0.86f,
      stiffness = 2200f,
    )

  /** Origin Island morph spring (stiffness = Spring.StiffnessMedium, dampingRatio = 0.8f). */
  val IslandSpring =
    spring<Float>(
      dampingRatio = 0.8f,
      stiffness = Spring.StiffnessMedium,
    )

  /** Origin Island Dp dimension morph spring. */
  val IslandSpringDp =
    spring<Dp>(
      dampingRatio = 0.8f,
      stiffness = Spring.StiffnessMedium,
    )

  /** Origin Island IntOffset slide morph spring. */
  val IslandSlideSpring =
    spring<IntOffset>(
      dampingRatio = 0.8f,
      stiffness = Spring.StiffnessMedium,
    )

  /** Floating Liquid Glass pill indicator & scrubbing bead spring (stiffness = MediumLow, damping = 0.80f). */
  val LiquidPillSpring =
    spring<Float>(
      dampingRatio = 0.80f,
      stiffness = Spring.StiffnessMediumLow,
    )

  /** Dp variant for Floating Liquid Glass pill indicator width/position glides. */
  val LiquidPillSpringDp =
    spring<Dp>(
      dampingRatio = 0.80f,
      stiffness = Spring.StiffnessMediumLow,
    )

  /** Home Screen Edit Mode zoom-out / thumbnail settle spring. */
  val EditModeSpring =
    spring<Float>(
      dampingRatio = 0.82f,
      stiffness = Spring.StiffnessMediumLow,
    )

  /** IntOffset variant for Edit Mode toolbar and thumbnail reordering. */
  val EditModeSlideSpring =
    spring<IntOffset>(
      dampingRatio = 0.82f,
      stiffness = Spring.StiffnessMediumLow,
    )

  /** Elastic lift/scale/glow spring for Home Screen drag-and-drop (stiffness = MediumLow, damping = 0.80f). */
  val DragLiftSpring =
    spring<Float>(
      dampingRatio = 0.80f,
      stiffness = Spring.StiffnessMediumLow,
    )

  /** Magnetic drop-settle spring returning lifted icons or widgets smoothly into their target slot. */
  val DragSettleSpring =
    spring<androidx.compose.ui.geometry.Offset>(
      dampingRatio = 0.80f,
      stiffness = Spring.StiffnessMediumLow,
    )

  /** Pop-in spring for the compact floating Quick Action Pill beside pressed icons and widgets. */
  val QuickPillSpring =
    spring<Float>(
      dampingRatio = 0.80f,
      stiffness = Spring.StiffnessMediumLow,
    )

  /** IntSize spring for smooth widget removal and reflow transitions on Hero Home. */
  val LayoutReflowSpring =
    spring<androidx.compose.ui.unit.IntSize>(
      dampingRatio = 0.82f,
      stiffness = Spring.StiffnessMediumLow,
    )

  /** Fast handoff delay (ms) letting the icon clearly bloom before starting the target Activity. */
  const val LAUNCH_HANDOFF_DELAY_MS = 105L

  /** Subtle wallpaper & Home zoom-out scale behind an opening app window. */
  const val BACKDROP_ZOOM_OUT_SCALE = 0.93f

  /** Quantizes dynamic blur radius to 2dp steps to avoid rebuilding blur shaders every sub-pixel frame. */
  fun quantizedBlurDp(rawProgress: Float, maxBlurDp: Float = 14f): Dp {
    if (rawProgress <= 0.02f) return 0.dp
    val quantized = ((rawProgress * maxBlurDp) / 2f).roundToInt() * 2f
    return quantized.coerceIn(0f, maxBlurDp).dp
  }
}

/**
 * Snapshot describing an active or recently closed app launch morph animation anchored directly
 * to the tapped app icon's bounds inside the root window, with a cached ambient tint sampled once
 * from the icon bitmap.
 */
@Immutable
data class AppLaunchVisual(
  val app: AppEntry,
  val sourceRect: Rect,
  val sourceCornerRadiusDp: Float,
  val accentColor: Color = sampleIconDominantColor(app.icon),
)

/** Samples a tiny center-weighted 4x4 grid of the cached icon bitmap once on launch (zero jank). */
fun sampleIconDominantColor(icon: ImageBitmap): Color {
  return runCatching {
    val bmp = icon.asAndroidBitmap()
    if (bmp.width <= 0 || bmp.height <= 0) return Color(0xFF4F6D9A)
    var rSum = 0L
    var gSum = 0L
    var bSum = 0L
    var count = 0L
    val steps = 4
    for (xi in 1..steps) {
      for (yi in 1..steps) {
        val px = bmp.getPixel((bmp.width * xi) / (steps + 1), (bmp.height * yi) / (steps + 1))
        if (android.graphics.Color.alpha(px) > 80) {
          rSum += android.graphics.Color.red(px)
          gSum += android.graphics.Color.green(px)
          bSum += android.graphics.Color.blue(px)
          count++
        }
      }
    }
    if (count == 0L) Color(0xFF4F6D9A)
    else Color(
      red = (rSum / count).toInt().coerceIn(0, 255),
      green = (gSum / count).toInt().coerceIn(0, 255),
      blue = (bSum / count).toInt().coerceIn(0, 255),
      alpha = 255,
    )
  }.getOrDefault(Color(0xFF4F6D9A))
}

/**
 * True iOS 27-style rounded-corner morph overlay that scales cleanly from the tapped icon's exact
 * position and corner radius to full screen with mathematically uniform circular corners and a
 * luminous icon-tinted frosted glass portal.
 */
@Composable
fun AppLaunchMorphOverlay(
  launchVisual: AppLaunchVisual?,
  progress: Animatable<Float, *>,
  containerWidthPx: Float,
  containerHeightPx: Float,
  modifier: Modifier = Modifier,
) {
  val visual = launchVisual ?: return
  val p = progress.value.coerceIn(0f, 1.03f)
  if (p <= 0.004f) return

  val clampedP = p.coerceIn(0f, 1f)
  val density = LocalDensity.current
  val glass = MonoGlass

  val src = visual.sourceRect
  val validSource = src.width > 4f && src.height > 4f && containerWidthPx > 1f && containerHeightPx > 1f

  val startW = if (validSource) src.width else containerWidthPx * 0.16f
  val startH = if (validSource) src.height else startW
  val startCenterX = if (validSource) src.center.x else containerWidthPx * 0.5f
  val startCenterY = if (validSource) src.center.y else containerHeightPx * 0.80f

  val currentWPx = lerp(startW, containerWidthPx, p).coerceAtLeast(1f)
  val currentHPx = lerp(startH, containerHeightPx, p).coerceAtLeast(1f)
  val currentLeftPx = lerp(startCenterX, containerWidthPx * 0.5f, p) - currentWPx * 0.5f
  val currentTopPx = lerp(startCenterY, containerHeightPx * 0.5f, p) - currentHPx * 0.5f

  val cornerDp =
    if (clampedP < 0.72f) {
      lerp(visual.sourceCornerRadiusDp, 42f, clampedP / 0.72f)
    } else {
      lerp(42f, 0f, (clampedP - 0.72f) / 0.28f)
    }
  val portalShape = RoundedCornerShape(cornerDp.dp)

  val iconAlpha = (1f - (clampedP * 1.15f)).coerceIn(0f, 1f)
  val iconDisplaySizeDp =
    with(density) { lerp(startW, minOf(containerWidthPx, containerHeightPx) * 0.42f, clampedP).toDp() }
  val borderAlpha = (1f - clampedP * 1.05f).coerceIn(0f, 0.88f)
  val tintAlpha = (0.36f + clampedP * 0.52f).coerceIn(0.32f, 0.90f)
  val neutralSurface = if (glass.isDark) Color(0xFF1A2233) else Color(0xFFF6F9FF)

  Box(modifier = modifier.fillMaxSize()) {
    Box(
      modifier =
        Modifier.offset { IntOffset(currentLeftPx.roundToInt(), currentTopPx.roundToInt()) }
          .size(
            width = with(density) { currentWPx.toDp() },
            height = with(density) { currentHPx.toDp() },
          )
          .clip(portalShape)
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  visual.accentColor.copy(alpha = tintAlpha * 0.88f),
                  neutralSurface.copy(alpha = (0.58f + clampedP * 0.36f).coerceIn(0.55f, 0.96f)),
                  visual.accentColor.copy(alpha = tintAlpha * 0.62f),
                ),
            ),
          )
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  Color.White.copy(alpha = if (glass.isDark) 0.16f else 0.58f),
                  Color.Transparent,
                  glass.accentViolet.copy(alpha = 0.12f),
                ),
            ),
          )
          .border(
            width = if (borderAlpha > 0.02f) 1.25.dp else 0.dp,
            brush =
              Brush.linearGradient(
                listOf(
                  Color.White.copy(alpha = 0.72f * borderAlpha),
                  glass.accentCyan.copy(alpha = 0.55f * borderAlpha),
                  glass.accentViolet.copy(alpha = 0.50f * borderAlpha),
                ),
              ),
            shape = portalShape,
          ),
      contentAlignment = Alignment.Center,
    ) {
      if (iconAlpha > 0.01f) {
        Image(
          bitmap = visual.app.icon,
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier =
            Modifier.size(iconDisplaySizeDp)
              .clip(RoundedCornerShape(lerp(visual.sourceCornerRadiusDp, 32f, clampedP).dp))
              .graphicsLayer { alpha = iconAlpha },
        )
      }
    }
  }
}
