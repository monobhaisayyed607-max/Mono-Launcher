package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LiquidGlassTokens
import kotlin.math.hypot
import kotlin.math.max
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Maximum concurrent liquid ripple waves allowed per icon tile so rapid taps overlap cleanly
 * while keeping GPU draw work minimal across 60Hz, 90Hz, and 120Hz displays.
 */
private const val MAX_ACTIVE_RIPPLES = 2
private const val RIPPLE_DURATION_MS = 520
private const val DEFAULT_COMPACT_MAX_TILT_DEGREES = 7.5f
private const val HOLD_BOOST_DURATION_MS = 520

@Immutable
internal class LiquidRippleWave(
  val id: Long,
  val originNormalized: Offset,
  val progress: Animatable<Float, *> = Animatable(0f),
)

/**
 * Lightweight per-surface state driving the interactive liquid water touch ripple, dynamic diagonal
 * specular sheen hotspot, press-duration refraction boost, directional rim highlight, subtle 3D
 * perspective tilt, and tactile spring release bounce (`dampingRatio = 0.6f, stiffness = 400f`).
 *
 * All per-frame reads occur exclusively inside draw scopes and `graphicsLayer`, avoiding layout
 * passes and recompositions during touch interaction.
 */
@Stable
class LiquidTouchGlassState(
  private val scope: CoroutineScope,
  private val maxTiltDegrees: Float = DEFAULT_COMPACT_MAX_TILT_DEGREES,
) {
  var isTouching by mutableStateOf(false)
    private set

  var touchNormalizedX by mutableFloatStateOf(0.5f)
    private set

  var touchNormalizedY by mutableFloatStateOf(0.3f)
    private set

  val pressGlow = Animatable(0f)
  val pressScale = Animatable(1f)
  val holdBoost = Animatable(0f)
  val tiltX = Animatable(0f)
  val tiltY = Animatable(0f)

  internal val ripples = mutableStateListOf<LiquidRippleWave>()
  private var nextWaveId = 0L

  private val pressedScaleTarget: Float =
    if (maxTiltDegrees <= 4.5f) 0.978f else 0.945f

  private val tiltSpring =
    spring<Float>(
      dampingRatio = 0.72f,
      stiffness = 1200f,
    )

  private val releaseTiltSpring =
    spring<Float>(
      dampingRatio = 0.6f,
      stiffness = 400f,
    )

  private val pressScaleInSpring =
    spring<Float>(
      dampingRatio = 0.78f,
      stiffness = 1100f,
    )

  private val releaseScaleSpring =
    spring<Float>(
      dampingRatio = 0.6f,
      stiffness = 400f,
    )

  private val glowInSpring =
    spring<Float>(
      dampingRatio = 0.85f,
      stiffness = 1500f,
    )

  private val glowOutSpring =
    spring<Float>(
      dampingRatio = 0.90f,
      stiffness = Spring.StiffnessMediumLow,
    )

  private val holdOutSpring =
    spring<Float>(
      dampingRatio = 0.88f,
      stiffness = 380f,
    )

  fun onPointerDown(localOffset: Offset, size: Size) {
    if (size.width <= 1f || size.height <= 1f) return
    val nx = (localOffset.x / size.width).coerceIn(0f, 1f)
    val ny = (localOffset.y / size.height).coerceIn(0f, 1f)
    touchNormalizedX = nx
    touchNormalizedY = ny
    isTouching = true

    spawnRipple(Offset(nx, ny))
    animateTiltToward(nx, ny)
    scope.launch {
      pressGlow.animateTo(1f, glowInSpring)
    }
    scope.launch {
      pressScale.animateTo(pressedScaleTarget, pressScaleInSpring)
    }
    scope.launch {
      holdBoost.animateTo(1f, tween(durationMillis = HOLD_BOOST_DURATION_MS, easing = FastOutSlowInEasing))
    }
  }

  fun onPointerMove(localOffset: Offset, size: Size) {
    if (!isTouching || size.width <= 1f || size.height <= 1f) return
    val nx = (localOffset.x / size.width).coerceIn(0f, 1f)
    val ny = (localOffset.y / size.height).coerceIn(0f, 1f)
    touchNormalizedX = nx
    touchNormalizedY = ny
    animateTiltToward(nx, ny)
  }

  fun onPointerUp() {
    if (!isTouching) return
    isTouching = false
    scope.launch { tiltX.animateTo(0f, releaseTiltSpring) }
    scope.launch { tiltY.animateTo(0f, releaseTiltSpring) }
    scope.launch { pressScale.animateTo(1f, releaseScaleSpring) }
    scope.launch { pressGlow.animateTo(0f, glowOutSpring) }
    scope.launch { holdBoost.animateTo(0f, holdOutSpring) }
  }

  fun onPointerCancel() {
    if (!isTouching) return
    isTouching = false
    scope.launch { tiltX.animateTo(0f, releaseTiltSpring) }
    scope.launch { tiltY.animateTo(0f, releaseTiltSpring) }
    scope.launch { pressScale.animateTo(1f, releaseScaleSpring) }
    scope.launch { pressGlow.animateTo(0f, tween(durationMillis = 160)) }
    scope.launch { holdBoost.animateTo(0f, tween(durationMillis = 160)) }
  }

  private fun animateTiltToward(nx: Float, ny: Float) {
    // Pressing top edge tilts top away (positive rotationX); pressing right tilts right away (positive rotationY).
    val centeredX = (nx - 0.5f) * 2f
    val centeredY = (ny - 0.5f) * 2f
    val targetRotX = (-centeredY * maxTiltDegrees).coerceIn(-maxTiltDegrees, maxTiltDegrees)
    val targetRotY = (centeredX * maxTiltDegrees).coerceIn(-maxTiltDegrees, maxTiltDegrees)
    scope.launch { tiltX.animateTo(targetRotX, tiltSpring) }
    scope.launch { tiltY.animateTo(targetRotY, tiltSpring) }
  }

  private fun spawnRipple(normalizedOrigin: Offset) {
    if (ripples.size >= MAX_ACTIVE_RIPPLES) {
      ripples.removeAt(0)
    }
    val wave = LiquidRippleWave(id = nextWaveId++, originNormalized = normalizedOrigin)
    ripples.add(wave)
    scope.launch {
      wave.progress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = RIPPLE_DURATION_MS, easing = FastOutSlowInEasing),
      )
      ripples.remove(wave)
    }
  }
}

@Composable
fun rememberLiquidTouchGlassState(
  maxTiltDegrees: Float = DEFAULT_COMPACT_MAX_TILT_DEGREES,
): LiquidTouchGlassState {
  val scope = rememberCoroutineScope()
  return remember(scope, maxTiltDegrees) { LiquidTouchGlassState(scope, maxTiltDegrees) }
}

/**
 * Passive initial-pass pointer observer so touch-down ripple origin, live sheen gliding, and
 * 3D tilt never consume or delay taps, long-press drag-to-reorder, or horizontal Home paging.
 */
fun Modifier.liquidTouchPointerObserver(state: LiquidTouchGlassState): Modifier =
  pointerInput(state) {
    awaitPointerEventScope {
      var activePointerId = -1L
      while (true) {
        val event = awaitPointerEvent(PointerEventPass.Initial)
        val changes = event.changes
        if (activePointerId == -1L) {
          val down = changes.firstOrNull { it.pressed && !it.previousPressed }
          if (down != null) {
            activePointerId = down.id.value
            val w = size.width.toFloat()
            val h = size.height.toFloat()
            state.onPointerDown(down.position, Size(w, h))
          }
        } else {
          val tracked = changes.firstOrNull { it.id.value == activePointerId }
          if (tracked == null) {
            activePointerId = -1L
            state.onPointerCancel()
          } else {
            val w = size.width.toFloat()
            val h = size.height.toFloat()
            when {
              tracked.isConsumed -> {
                // Horizontal pager swipe or long-press drag claimed the gesture — reset cleanly.
                activePointerId = -1L
                state.onPointerCancel()
              }
              !tracked.pressed -> {
                activePointerId = -1L
                state.onPointerUp()
              }
              else -> {
                val movedDistance =
                  hypot(
                    tracked.position.x - tracked.previousPosition.x,
                    tracked.position.y - tracked.previousPosition.y,
                  )
                if (movedDistance > 2.0f) {
                  // Cancel tilt promptly when pointer drifts off card bounds or transitions to a scroll.
                  val minDim = if (w < h) w else h
                  val margin = max(28.dp.toPx(), minDim * 0.55f)
                  val inside =
                    tracked.position.x in -margin..(w + margin) &&
                      tracked.position.y in -margin..(h + margin)
                  if (inside) {
                    state.onPointerMove(tracked.position, Size(w, h))
                  } else {
                    activePointerId = -1L
                    state.onPointerCancel()
                  }
                }
              }
            }
          }
        }
      }
    }
  }

/**
 * Applies smooth 3D perspective tilt matching the touched corner while keeping the tactile press
 * scale bounce, lift, and alpha curves intact.
 */
fun Modifier.liquidTouchTiltTransform(
  state: LiquidTouchGlassState,
  scale: () -> Float = { state.pressScale.value },
  translationYDp: () -> Float = { 0f },
  alpha: () -> Float = { 1f },
): Modifier =
  graphicsLayer {
    val s = scale()
    scaleX = s
    scaleY = s
    translationY = translationYDp() * density
    rotationX = state.tiltX.value
    rotationY = state.tiltY.value
    cameraDistance = 16f * density
    this.alpha = alpha()
  }

/**
 * Soft unclipped ambient halo rendered directly behind a pressed squircle icon or folder tile.
 */
fun Modifier.liquidTouchOuterGlow(
  state: LiquidTouchGlassState,
  glass: LiquidGlassTokens,
  cornerRadiusRatio: Float = 0.24f,
): Modifier =
  drawBehind {
    val glow = state.pressGlow.value
    val activeRippleBoost = state.ripples.maxOfOrNull { (1f - it.progress.value).coerceIn(0f, 1f) } ?: 0f
    val intensity = max(glow, activeRippleBoost * 0.65f)
    if (intensity <= 0.01f) return@drawBehind

    val specFactor = (glass.specularHighlightOpacity / 0.75f).coerceIn(0.25f, 1.35f)
    val spread = 10.dp.toPx() * intensity
    val cx = state.touchNormalizedX * size.width
    val cy = state.touchNormalizedY * size.height
    val radius = max(size.width, size.height) * 0.78f + spread

    drawRoundRect(
      brush =
        Brush.radialGradient(
          colors =
            listOf(
              glass.accentCyan.copy(alpha = (0.34f * intensity * specFactor).coerceIn(0f, 0.48f)),
              glass.accentViolet.copy(alpha = (0.14f * intensity * specFactor).coerceIn(0f, 0.22f)),
              Color.Transparent,
            ),
          center = Offset(cx, cy),
          radius = radius.coerceAtLeast(1f),
        ),
      topLeft = Offset(-spread * 0.55f, -spread * 0.55f),
      size = Size(size.width + spread * 1.1f, size.height + spread * 1.1f),
      cornerRadius = CornerRadius(size.minDimension * cornerRadiusRatio + spread * 0.4f),
    )
  }

/**
 * Draws the clipped interactive Dark 3D Liquid Glass surface overlay on top of the icon artwork
 * (and beneath any floating notification badge):
 * 1. Dynamic radial specular sheen gliding smoothly under the finger
 * 2. Expanding soft liquid water ring(s) + gentle cyan inner caustic bloom from the exact tap point
 * 3. Directional glossy rim highlight brightening toward the touched edge
 */
fun Modifier.liquidTouchGlassOverlay(
  state: LiquidTouchGlassState,
  glass: LiquidGlassTokens,
  shape: Shape,
): Modifier =
  drawWithContent {
    drawContent()

    val glow = state.pressGlow.value
    val hold = state.holdBoost.value
    val hasRipples = state.ripples.isNotEmpty()
    if (glow <= 0.01f && hold <= 0.01f && !hasRipples) return@drawWithContent

    val specFactor = (glass.specularHighlightOpacity / 0.75f).coerceIn(0.22f, 1.35f)
    val w = size.width
    val h = size.height
    if (w <= 1f || h <= 1f) return@drawWithContent
    val diag = hypot(w, h)
    val minDim = if (w < h) w else h
    val isWideSurface = diag > 220.dp.toPx()
    val holdBoostFactor = 1f + hold * 0.28f
    val touchCenter = Offset(state.touchNormalizedX * w, state.touchNormalizedY * h)

    // 1. Dynamic touch-tracking specular glass sheen + diagonal light sweep reacting to press position & hold duration.
    if (glow > 0.01f || hold > 0.01f) {
      val baseSheen = max(glow, hold * 0.65f)
      val sheenRadius = (diag * (if (isWideSurface) 0.56f else 0.70f)).coerceAtLeast(1f)
      val spotAlpha = (if (isWideSurface) 0.22f else 0.30f) * baseSheen * holdBoostFactor * specFactor
      val cyanSpotAlpha = (if (isWideSurface) 0.10f else 0.14f) * baseSheen * holdBoostFactor * specFactor
      drawRect(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                Color.White.copy(alpha = spotAlpha.coerceIn(0f, 0.42f)),
                glass.accentCyan.copy(alpha = cyanSpotAlpha.coerceIn(0f, 0.24f)),
                Color.Transparent,
              ),
            center = touchCenter,
            radius = sheenRadius,
          ),
      )

      // Refined diagonal specular reflection band tilting and brightening with finger coordinate & hold duration.
      val shiftX = (state.touchNormalizedX - 0.5f) * w * 0.52f
      val shiftY = (state.touchNormalizedY - 0.5f) * h * 0.46f
      val bandAlpha = ((if (isWideSurface) 0.13f else 0.18f) * baseSheen * holdBoostFactor * specFactor).coerceIn(0f, 0.30f)
      val bandCenterX = w * 0.5f + shiftX * 0.65f
      val bandCenterY = h * 0.45f + shiftY * 0.65f
      val halfSpanX = w * (if (isWideSurface) 0.36f else 0.48f)
      val halfSpanY = h * (if (isWideSurface) 0.55f else 0.48f)
      drawRect(
        brush =
          Brush.linearGradient(
            0.0f to Color.Transparent,
            0.36f to Color.White.copy(alpha = bandAlpha * 0.22f),
            0.50f to Color.White.copy(alpha = bandAlpha),
            0.62f to glass.accentCyan.copy(alpha = bandAlpha * 0.45f),
            1.0f to Color.Transparent,
            start = Offset(bandCenterX - halfSpanX, bandCenterY - halfSpanY),
            end = Offset(bandCenterX + halfSpanX, bandCenterY + halfSpanY),
          ),
      )
    }

    // 2. Soft expanding liquid water ring(s) with glowing inner rim from the exact tap point.
    for (i in state.ripples.indices) {
      val wave = state.ripples[i]
      val p = wave.progress.value.coerceIn(0f, 1f)
      if (p >= 1f) continue

      val origin = Offset(wave.originNormalized.x * w, wave.originNormalized.y * h)
      val fade = (1f - p) * (1f - p * 0.32f)
      val maxSpread = if (isWideSurface) minOf(diag * 0.88f, max(w, h) * 0.96f) else diag * 1.18f
      val outerRadius = (minDim * 0.10f + maxSpread * p).coerceAtLeast(1f)
      val innerGlowRadius = (outerRadius * 0.82f).coerceAtLeast(1f)
      val innerRimRadius = (outerRadius - (if (isWideSurface) 3.0f else 2.2f).dp.toPx()).coerceAtLeast(1f)

      // Soft translucent wake filling smoothly behind the expanding meniscus.
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                glass.accentCyan.copy(alpha = ((if (isWideSurface) 0.16f else 0.24f) * fade * specFactor).coerceIn(0f, 0.36f)),
                Color.White.copy(alpha = ((if (isWideSurface) 0.09f else 0.14f) * fade * specFactor).coerceIn(0f, 0.24f)),
                Color.Transparent,
              ),
            center = origin,
            radius = innerGlowRadius,
          ),
        radius = innerGlowRadius,
        center = origin,
      )

      // Outer luminous cyan halo + crisp white meniscus crest.
      val haloWidthPx = (((if (isWideSurface) 7.5f else 8.0f) - 3.6f * p).coerceAtLeast(2.6f)).dp.toPx()
      drawCircle(
        color = glass.accentCyan.copy(alpha = ((if (isWideSurface) 0.22f else 0.30f) * fade * specFactor).coerceIn(0f, 0.42f)),
        radius = outerRadius,
        center = origin,
        style = Stroke(width = haloWidthPx),
      )
      val ringStrokePx = ((2.1f - 0.9f * p).coerceAtLeast(0.95f)).dp.toPx()
      drawCircle(
        color = Color.White.copy(alpha = ((if (isWideSurface) 0.48f else 0.62f) * fade * specFactor).coerceIn(0f, 0.80f)),
        radius = outerRadius,
        center = origin,
        style = Stroke(width = ringStrokePx),
      )

      // Soft glowing inner rim tucked right inside the crest for sculpted glass refraction depth.
      if (outerRadius > 8.dp.toPx()) {
        drawCircle(
          color = Color.White.copy(alpha = ((if (isWideSurface) 0.22f else 0.30f) * fade * specFactor).coerceIn(0f, 0.40f)),
          radius = innerRimRadius,
          center = origin,
          style = Stroke(width = 1.15.dp.toPx()),
        )
      }

      // Subtle trailing secondary harmonic ripple for liquid inertia.
      if (p > 0.16f) {
        val p2 = ((p - 0.16f) / 0.84f).coerceIn(0f, 1f)
        val fade2 = (1f - p2) * 0.48f
        val r2 = (minDim * 0.06f + maxSpread * 0.72f * p2).coerceAtLeast(1f)
        drawCircle(
          color = Color.White.copy(alpha = ((if (isWideSurface) 0.22f else 0.30f) * fade2 * specFactor).coerceIn(0f, 0.38f)),
          radius = r2,
          center = origin,
          style = Stroke(width = 1.1.dp.toPx()),
        )
      }
    }

    // 3. Directional glossy glass rim refraction brightening edges closest to the touch & scaling subtly with hold duration.
    val rimAlpha =
      max(
        max(glow, hold * 0.85f),
        state.ripples.maxOfOrNull { (1f - it.progress.value) * 0.48f } ?: 0f,
      )
    if (rimAlpha > 0.02f) {
      val outline = shape.createOutline(size, layoutDirection, this)
      drawOutline(
        outline = outline,
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                Color.White.copy(alpha = ((if (isWideSurface) 0.68f else 0.86f) * rimAlpha * holdBoostFactor * specFactor).coerceIn(0f, 0.96f)),
                glass.accentCyan.copy(alpha = ((if (isWideSurface) 0.36f else 0.48f) * rimAlpha * holdBoostFactor * specFactor).coerceIn(0f, 0.70f)),
                Color.White.copy(alpha = (0.10f * rimAlpha * specFactor).coerceIn(0f, 0.26f)),
              ),
            center = touchCenter,
            radius = (diag * 0.72f).coerceAtLeast(1f),
          ),
        style = Stroke(width = (if (isWideSurface) 1.25f else 1.55f).dp.toPx()),
      )
    }
  }
