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
private const val RIPPLE_DURATION_MS = 500
private const val MAX_TILT_DEGREES = 9.5f

@Immutable
internal class LiquidRippleWave(
  val id: Long,
  val originNormalized: Offset,
  val progress: Animatable<Float, *> = Animatable(0f),
)

/**
 * Lightweight per-tile state driving the interactive liquid water touch ripple, dynamic specular
 * sheen hotspot, directional rim highlight, and subtle 3D perspective tilt.
 *
 * All per-frame reads occur exclusively inside draw scopes and `graphicsLayer`, avoiding layout
 * passes and recompositions during touch interaction.
 */
@Stable
class LiquidTouchGlassState(
  private val scope: CoroutineScope,
) {
  var isTouching by mutableStateOf(false)
    private set

  var touchNormalizedX by mutableFloatStateOf(0.5f)
    private set

  var touchNormalizedY by mutableFloatStateOf(0.3f)
    private set

  val pressGlow = Animatable(0f)
  val tiltX = Animatable(0f)
  val tiltY = Animatable(0f)

  internal val ripples = mutableStateListOf<LiquidRippleWave>()
  private var nextWaveId = 0L

  private val tiltSpring =
    spring<Float>(
      dampingRatio = 0.68f,
      stiffness = 1400f,
    )

  private val releaseTiltSpring =
    spring<Float>(
      dampingRatio = 0.62f,
      stiffness = 520f,
    )

  private val glowInSpring =
    spring<Float>(
      dampingRatio = 0.85f,
      stiffness = 1600f,
    )

  private val glowOutSpring =
    spring<Float>(
      dampingRatio = 0.90f,
      stiffness = Spring.StiffnessMediumLow,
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
    scope.launch { pressGlow.animateTo(0f, glowOutSpring) }
  }

  fun onPointerCancel() {
    if (!isTouching) return
    isTouching = false
    scope.launch { tiltX.animateTo(0f, tiltSpring) }
    scope.launch { tiltY.animateTo(0f, tiltSpring) }
    scope.launch { pressGlow.animateTo(0f, tween(durationMillis = 160)) }
  }

  private fun animateTiltToward(nx: Float, ny: Float) {
    // Pressing the top edge tilts top away (positive rotationX); pressing right tilts right away (positive rotationY).
    val centeredX = (nx - 0.5f) * 2f
    val centeredY = (ny - 0.5f) * 2f
    val targetRotX = (-centeredY * MAX_TILT_DEGREES).coerceIn(-MAX_TILT_DEGREES, MAX_TILT_DEGREES)
    val targetRotY = (centeredX * MAX_TILT_DEGREES).coerceIn(-MAX_TILT_DEGREES, MAX_TILT_DEGREES)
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
fun rememberLiquidTouchGlassState(): LiquidTouchGlassState {
  val scope = rememberCoroutineScope()
  return remember(scope) { LiquidTouchGlassState(scope) }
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
                if (movedDistance > 0.5f) {
                  // Cancel tilt if pointer drifts far outside the icon bounds.
                  val margin = max(w, h) * 0.45f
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
 * Applies smooth 3D perspective tilt matching the touched corner while keeping the standard
 * press scale, lift, and alpha curves intact.
 */
fun Modifier.liquidTouchTiltTransform(
  state: LiquidTouchGlassState,
  scale: () -> Float,
  translationYDp: () -> Float,
  alpha: () -> Float = { 1f },
): Modifier =
  graphicsLayer {
    val s = scale()
    scaleX = s
    scaleY = s
    translationY = translationYDp() * density
    rotationX = state.tiltX.value
    rotationY = state.tiltY.value
    cameraDistance = 14f * density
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
    val hasRipples = state.ripples.isNotEmpty()
    if (glow <= 0.01f && !hasRipples) return@drawWithContent

    val specFactor = (glass.specularHighlightOpacity / 0.75f).coerceIn(0.22f, 1.35f)
    val w = size.width
    val h = size.height
    if (w <= 1f || h <= 1f) return@drawWithContent
    val diag = hypot(w, h)
    val touchCenter = Offset(state.touchNormalizedX * w, state.touchNormalizedY * h)

    // 1. Dynamic touch-tracking specular glass sheen hotspot.
    if (glow > 0.01f) {
      val sheenRadius = (diag * 0.68f).coerceAtLeast(1f)
      drawRect(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                Color.White.copy(alpha = (0.34f * glow * specFactor).coerceIn(0f, 0.50f)),
                glass.accentCyan.copy(alpha = (0.16f * glow * specFactor).coerceIn(0f, 0.28f)),
                Color.Transparent,
              ),
            center = touchCenter,
            radius = sheenRadius,
          ),
      )

      // Subtle glossy tilt highlight band sliding diagonally opposite the pressed side.
      val glintStart =
        Offset(
          x = (1f - state.touchNormalizedX) * w * 0.35f,
          y = (1f - state.touchNormalizedY) * h * 0.18f,
        )
      drawRect(
        brush =
          Brush.linearGradient(
            colors =
              listOf(
                Color.Transparent,
                Color.White.copy(alpha = (0.18f * glow * specFactor).coerceIn(0f, 0.30f)),
                Color.Transparent,
              ),
            start = Offset(glintStart.x - w * 0.35f, glintStart.y - h * 0.35f),
            end = Offset(glintStart.x + w * 0.65f, glintStart.y + h * 0.65f),
          ),
      )
    }

    // 2. Soft expanding liquid water ring(s) + inner caustic bloom.
    for (i in state.ripples.indices) {
      val wave = state.ripples[i]
      val p = wave.progress.value.coerceIn(0f, 1f)
      if (p >= 1f) continue

      val origin = Offset(wave.originNormalized.x * w, wave.originNormalized.y * h)
      val fade = (1f - p) * (1f - p * 0.35f)
      val outerRadius = (diag * (0.12f + 1.18f * p)).coerceAtLeast(1f)
      val innerGlowRadius = (diag * (0.08f + 0.72f * p)).coerceAtLeast(1f)

      // Soft radial caustic glow filling the wake behind the ring.
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                glass.accentCyan.copy(alpha = (0.28f * fade * specFactor).coerceIn(0f, 0.42f)),
                Color.White.copy(alpha = (0.16f * fade * specFactor).coerceIn(0f, 0.28f)),
                Color.Transparent,
              ),
            center = origin,
            radius = innerGlowRadius,
          ),
        radius = innerGlowRadius,
        center = origin,
      )

      // Soft wide cyan halo + crisp white meniscus crest for uniform liquid glass clarity.
      val haloWidthPx = ((8.5f - 4.0f * p).coerceAtLeast(3.2f)).dp.toPx()
      drawCircle(
        color = glass.accentCyan.copy(alpha = (0.34f * fade * specFactor).coerceIn(0f, 0.48f)),
        radius = outerRadius,
        center = origin,
        style = Stroke(width = haloWidthPx),
      )
      val ringStrokePx = ((2.4f - 1.0f * p).coerceAtLeast(1.0f)).dp.toPx()
      drawCircle(
        color = Color.White.copy(alpha = (0.68f * fade * specFactor).coerceIn(0f, 0.86f)),
        radius = outerRadius,
        center = origin,
        style = Stroke(width = ringStrokePx),
      )

      // Subtle trailing secondary harmonic ripple for true liquid depth.
      if (p > 0.14f) {
        val p2 = ((p - 0.14f) / 0.86f).coerceIn(0f, 1f)
        val fade2 = (1f - p2) * 0.55f
        val r2 = (diag * (0.08f + 0.88f * p2)).coerceAtLeast(1f)
        drawCircle(
          color = Color.White.copy(alpha = (0.34f * fade2 * specFactor).coerceIn(0f, 0.44f)),
          radius = r2,
          center = origin,
          style = Stroke(width = 1.25.dp.toPx()),
        )
      }
    }

    // 3. Directional glossy glass rim highlight brightening the edge closest to the touch point.
    val rimAlpha = max(glow, state.ripples.maxOfOrNull { (1f - it.progress.value) * 0.5f } ?: 0f)
    if (rimAlpha > 0.02f) {
      val outline = shape.createOutline(size, layoutDirection, this)
      drawOutline(
        outline = outline,
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                Color.White.copy(alpha = (0.92f * rimAlpha * specFactor).coerceIn(0f, 1.0f)),
                glass.accentCyan.copy(alpha = (0.54f * rimAlpha * specFactor).coerceIn(0f, 0.78f)),
                Color.White.copy(alpha = (0.14f * rimAlpha * specFactor).coerceIn(0f, 0.30f)),
              ),
            center = touchCenter,
            radius = (diag * 0.75f).coerceAtLeast(1f),
          ),
        style = Stroke(width = 1.65.dp.toPx()),
      )
    }
  }
