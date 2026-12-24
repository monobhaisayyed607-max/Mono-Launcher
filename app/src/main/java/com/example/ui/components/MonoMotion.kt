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
  /** Primary app open/close morph spring: natural, fluid, jitter-free across 60/90/120Hz. */
  val AppSpring =
    spring<Float>(
      dampingRatio = 0.72f,
      stiffness = 360f,
    )

  /** Reverse close morph spring returning smoothly into the source icon. */
  val AppCloseSpring =
    spring<Float>(
      dampingRatio = 0.72f,
      stiffness = 360f,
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
 * Ultra-smooth, zero-relayout GPU launch morph overlay powered strictly by `graphicsLayer`
 * transforms (`scaleX`, `scaleY`, `translationX`, `translationY`, `alpha`). Separates the
 * expanding frosted-glass portal card from the uniform aspect-locked app icon layer so the
 * icon never stretches or drops frames during 60Hz/90Hz/120Hz spring launches and returns.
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
  val density = LocalDensity.current
  val glass = MonoGlass

  val src = visual.sourceRect
  val validSource = src.width > 4f && src.height > 4f && containerWidthPx > 1f && containerHeightPx > 1f

  val startW = if (validSource) src.width else containerWidthPx * 0.16f
  val startH = if (validSource) src.height else startW
  val startCenterX = if (validSource) src.center.x else containerWidthPx * 0.5f
  val startCenterY = if (validSource) src.center.y else containerHeightPx * 0.80f
  val startScaleX = (startW / containerWidthPx.coerceAtLeast(1f)).coerceIn(0.05f, 1f)
  val startScaleY = (startH / containerHeightPx.coerceAtLeast(1f)).coerceIn(0.05f, 1f)
  val startTx = startCenterX - containerWidthPx * 0.5f
  val startTy = startCenterY - containerHeightPx * 0.5f

  val iconTargetPx = (minOf(containerWidthPx, containerHeightPx) * 0.30f).coerceAtLeast(startW)
  val iconBaseDp = with(density) { iconTargetPx.toDp() }
  val iconStartScale = (startW / iconTargetPx).coerceIn(0.18f, 1f)

  val portalShape = RoundedCornerShape(36.dp)
  val neutralSurface = if (glass.isDark) Color(0xFF141C2B) else Color(0xFFF6F9FF)

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.Center,
  ) {
    // 1. Expanding frosted Liquid Glass backdrop portal (100% GPU layer transform).
    Box(
      modifier =
        Modifier.fillMaxSize()
          .graphicsLayer {
            val rawP = progress.value
            val clampedP = rawP.coerceIn(0f, 1f)
            val safeP = rawP.coerceIn(0f, 1.06f)
            alpha =
              if (clampedP <= 0.004f) 0f
              else (clampedP * 3.8f).coerceIn(0f, 1f)
            scaleX = lerp(startScaleX, 1.0f, safeP).coerceAtLeast(0.01f)
            scaleY = lerp(startScaleY, 1.0f, safeP).coerceAtLeast(0.01f)
            translationX = lerp(startTx, 0f, safeP)
            translationY = lerp(startTy, 0f, safeP)
            clip = clampedP < 0.96f
            shape = portalShape
          }
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  visual.accentColor.copy(alpha = 0.80f),
                  neutralSurface.copy(alpha = 0.94f),
                  visual.accentColor.copy(alpha = 0.56f),
                ),
            ),
          )
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  Color.White.copy(alpha = if (glass.isDark) 0.14f else 0.52f),
                  Color.Transparent,
                  glass.accentViolet.copy(alpha = 0.12f),
                ),
            ),
          )
          .border(
            width = 1.25.dp,
            brush =
              Brush.linearGradient(
                listOf(
                  Color.White.copy(alpha = 0.65f),
                  glass.accentCyan.copy(alpha = 0.45f),
                  glass.accentViolet.copy(alpha = 0.42f),
                ),
              ),
            shape = portalShape,
          ),
    )

    // 2. Crisp uniform aspect-locked app icon layer zooming directly from the source icon bounds.
    Image(
      bitmap = visual.app.icon,
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier =
        Modifier.size(iconBaseDp)
          .graphicsLayer {
            val rawP = progress.value
            val clampedP = rawP.coerceIn(0f, 1f)
            val safeP = rawP.coerceIn(0f, 1.06f)
            val uniformScale = lerp(iconStartScale, 1.08f, safeP).coerceAtLeast(0.01f)
            scaleX = uniformScale
            scaleY = uniformScale
            translationX = lerp(startTx, 0f, safeP)
            translationY = lerp(startTy, 0f, safeP)
            alpha =
              if (clampedP <= 0.004f) 0f
              else (1f - clampedP * 1.18f).coerceIn(0f, 1f)
            clip = true
            shape = RoundedCornerShape(visual.sourceCornerRadiusDp.dp)
          },
    )
  }
}
