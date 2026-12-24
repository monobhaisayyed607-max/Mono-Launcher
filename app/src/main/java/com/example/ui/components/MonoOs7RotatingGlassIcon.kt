package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

private const val WOBBLE_Y_RAD_PER_SEC = 0.88f
private const val WOBBLE_X_RAD_PER_SEC = 0.62f
private const val BOB_RAD_PER_SEC = 1.45f
private const val SPECULAR_SWEEP_RAD_PER_SEC = 0.76f
private const val WOBBLE_Y_AMPLITUDE_DEG = 12.5f
private const val WOBBLE_X_AMPLITUDE_DEG = 4.8f
private const val MAX_DRAG_TILT_DEG = 24f
private const val DRAG_RETURN_RATE = 4.6f

/**
 * Interactive 3D Liquid Glass "MONO LAUNCHER" hero emblem for the MonoOS 7 Hello screen.
 *
 * Uses a single `withFrameNanos` GPU-paced loop reading animation state strictly inside
 * `graphicsLayer` and draw phases—zero recompositions per frame across 60Hz, 90Hz, and 120Hz.
 * Features the bundled 3D Liquid Glass artwork with a serene continuous 3D wobble, gentle vertical
 * levitation, dynamic specular light sweep, ambient cyan/violet halo, and responsive drag-to-tilt.
 */
@Composable
fun MonoOs7RotatingGlassIcon(
  size: Dp = 192.dp,
  modifier: Modifier = Modifier,
) {
  val density = LocalDensity.current
  val iconCd = stringResource(R.string.monoos7_icon_cd)
  val squircleShape = remember(size) { RoundedCornerShape(size * 0.24f) }
  val touchGlass = rememberLiquidTouchGlassState(maxTiltDegrees = 6.5f)

  // Continuous unwrapped phases + bounded interactive drag tilt offset.
  var wobblePhaseY by remember { mutableFloatStateOf(0.45f) }
  var wobblePhaseX by remember { mutableFloatStateOf(0.15f) }
  var bobPhase by remember { mutableFloatStateOf(0f) }
  var sweepPhase by remember { mutableFloatStateOf(-0.6f) }
  var dragTiltYDeg by remember { mutableFloatStateOf(0f) }
  var isDragging by remember { mutableStateOf(false) }

  val dragScale by
    animateFloatAsState(
      targetValue = if (isDragging) 0.96f else 1f,
      animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
      label = "monoos7_icon_drag_scale",
    )

  // Single frame-clock physics loop: zero per-frame recompositions, identical feel on 60/90/120Hz.
  LaunchedEffect(Unit) {
    val twoPi = (2.0 * PI).toFloat()
    var lastFrameNanos = 0L
    while (true) {
      withFrameNanos { frameNanos ->
        if (lastFrameNanos == 0L) {
          lastFrameNanos = frameNanos
          return@withFrameNanos
        }
        val dt = ((frameNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
        lastFrameNanos = frameNanos

        wobblePhaseY = (wobblePhaseY + WOBBLE_Y_RAD_PER_SEC * dt) % twoPi
        wobblePhaseX = (wobblePhaseX + WOBBLE_X_RAD_PER_SEC * dt) % twoPi
        bobPhase = (bobPhase + BOB_RAD_PER_SEC * dt) % twoPi
        sweepPhase = (sweepPhase + SPECULAR_SWEEP_RAD_PER_SEC * dt) % twoPi

        if (!isDragging && dragTiltYDeg != 0f) {
          val decay = exp(-dt * DRAG_RETURN_RATE)
          dragTiltYDeg = if (kotlin.math.abs(dragTiltYDeg) < 0.05f) 0f else dragTiltYDeg * decay
        }
      }
    }
  }

  val dragDegPerPx = with(density) { 0.14f / this.density.coerceAtLeast(1f) }
  val maxBobPx = with(density) { 7.dp.toPx() }
  val cameraDistPx = 14f * density.density

  Box(
    modifier =
      modifier
        .size(size * 1.32f)
        .semantics { contentDescription = iconCd }
        .testTag("monoos7_rotating_glass_icon")
        .pointerInput(dragDegPerPx) {
          detectHorizontalDragGestures(
            onDragStart = { isDragging = true },
            onDragEnd = { isDragging = false },
            onDragCancel = { isDragging = false },
            onHorizontalDrag = { change, dragAmount ->
              change.consume()
              dragTiltYDeg =
                (dragTiltYDeg + dragAmount * dragDegPerPx)
                  .coerceIn(-MAX_DRAG_TILT_DEG, MAX_DRAG_TILT_DEG)
            },
          )
        },
    contentAlignment = Alignment.Center,
  ) {
    // 1. Ambient breathing cyan/violet halo + soft floating contact shadow (draw-phase only).
    Canvas(modifier = Modifier.fillMaxSize()) {
      val wobbleYNorm = sin(wobblePhaseY)
      val bob = sin(bobPhase) * maxBobPx
      val bobNorm = (sin(bobPhase) + 1f) * 0.5f // 0 = high, 1 = low
      val cx = this.size.width * 0.5f + wobbleYNorm * (this.size.width * 0.025f)
      val cy = this.size.height * 0.47f + bob * 0.50f
      val haloRadius = this.size.minDimension * (0.47f + 0.045f * cos(wobblePhaseX))

      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                MonoOs7Palette.ElectricCyan.copy(alpha = 0.34f + 0.08f * (1f - bobNorm)),
                MonoOs7Palette.LuminousViolet.copy(alpha = 0.24f + 0.06f * bobNorm),
                MonoOs7Palette.AuroraMagenta.copy(alpha = 0.10f),
                Color.Transparent,
              ),
            center = Offset(cx, cy),
            radius = haloRadius,
          ),
        radius = haloRadius,
        center = Offset(cx, cy),
      )

      val shadowY = this.size.height * 0.90f
      val shadowWidth = this.size.width * (0.42f + 0.08f * bobNorm)
      val shadowHeight = this.size.height * 0.046f
      drawOval(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                Color.Black.copy(alpha = 0.36f + 0.14f * bobNorm),
                MonoOs7Palette.ElectricCyan.copy(alpha = 0.09f),
                Color.Transparent,
              ),
            center = Offset(this.size.width * 0.5f, shadowY),
            radius = shadowWidth * 0.65f,
          ),
        topLeft = Offset(this.size.width * 0.5f - shadowWidth * 0.5f, shadowY - shadowHeight * 0.5f),
        size = androidx.compose.ui.geometry.Size(shadowWidth, shadowHeight),
      )
    }

    // 2. Floating 3D Liquid Glass squircle emblem (100% GPU graphicsLayer + drawWithContent).
    Box(
      modifier =
        Modifier.size(size)
          .liquidTouchPointerObserver(touchGlass)
          .graphicsLayer {
            val baseRotY = sin(wobblePhaseY) * WOBBLE_Y_AMPLITUDE_DEG
            val baseRotX = cos(wobblePhaseX) * WOBBLE_X_AMPLITUDE_DEG
            rotationY = (baseRotY + dragTiltYDeg + touchGlass.tiltY.value).coerceIn(-36f, 36f)
            rotationX = (baseRotX + touchGlass.tiltX.value).coerceIn(-18f, 18f)
            rotationZ = sin(wobblePhaseY * 0.5f) * 1.1f
            translationY = sin(bobPhase) * maxBobPx
            cameraDistance = cameraDistPx
            val s = dragScale * touchGlass.pressScale.value
            scaleX = s
            scaleY = s
          }
          .liquidTouchOuterGlow(touchGlass, MonoOs7GlassTokens, cornerRadiusRatio = 0.24f)
          .clip(squircleShape)
          .background(
            Brush.linearGradient(
              colors =
                listOf(
                  Color(0xFF0A1428).copy(alpha = 0.85f),
                  Color(0xFF060C1B).copy(alpha = 0.92f),
                ),
            ),
          )
          .drawWithContent {
            drawContent()
            val w = this.size.width
            val h = this.size.height

            // Soft top-edge glass sheen + bottom cyan rim.
            drawRect(
              brush =
                Brush.verticalGradient(
                  colors =
                    listOf(
                      Color.White.copy(alpha = 0.16f),
                      Color.Transparent,
                      Color.Transparent,
                      MonoOs7Palette.ElectricCyan.copy(alpha = 0.12f),
                    ),
                ),
            )

            // Dynamic diagonal specular light sweep synchronized to wobble, drag tilt & touch coordinate.
            val touchBias =
              (touchGlass.touchNormalizedX - 0.5f) * 0.42f * touchGlass.pressGlow.value
            val sweepPos =
              sin(sweepPhase) * 0.85f + (dragTiltYDeg / MAX_DRAG_TILT_DEG) * 0.35f + touchBias
            val bandCenter = w * (0.5f + sweepPos * 0.72f)
            val bandWidth = w * 0.38f
            drawRect(
              brush =
                Brush.linearGradient(
                  colors =
                    listOf(
                      Color.Transparent,
                      Color.White.copy(alpha = 0.16f),
                      Color.White.copy(alpha = 0.36f),
                      MonoOs7Palette.ElectricCyan.copy(alpha = 0.15f),
                      Color.Transparent,
                    ),
                  start = Offset(bandCenter - bandWidth, 0f),
                  end = Offset(bandCenter + bandWidth, h),
                ),
            )

            drawMonoOs7SpecularEdges(topAlpha = 0.86f, sideAlpha = 0.40f, insetFraction = 0.16f)
          }
          .liquidTouchGlassOverlay(touchGlass, MonoOs7GlassTokens, squircleShape)
          .border(
            width = 1.5.dp,
            brush =
              Brush.linearGradient(
                colors =
                  listOf(
                    Color.White.copy(alpha = 0.86f),
                    MonoOs7Palette.ElectricCyan.copy(alpha = 0.68f),
                    Color.White.copy(alpha = 0.18f),
                    MonoOs7Palette.LuminousViolet.copy(alpha = 0.72f),
                    Color.White.copy(alpha = 0.56f),
                  ),
              ),
            shape = squircleShape,
          ),
      contentAlignment = Alignment.Center,
    ) {
      Image(
        painter = painterResource(id = R.drawable.mono_launcher_logo),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    }
  }
}
