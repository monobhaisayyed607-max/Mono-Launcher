package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

private const val CALM_SPIN_SPEED_DEG_PER_SEC = 24f // Serene ~15s per full 360° turn
private const val MAX_FLICK_SPEED_DEG_PER_SEC = 680f
private const val BOB_ANGULAR_SPEED_RAD_PER_SEC = 1.65f
private const val VELOCITY_BLEND_RATE = 2.6f

/**
 * Interactive 3D Liquid Glass "MONO LAUNCHER" hero emblem for the MonoOS 7 Welcome screen.
 *
 * Uses a single `withFrameNanos` GPU-paced loop to blend a calm continuous 360° Y-axis rotation
 * with manual horizontal drag-to-spin momentum, gentle vertical floating bob, subtle X-axis
 * micro-tilt, edge-thickness glass refraction shimmer, and a sweeping diagonal specular glint.
 * Recomposes only at the 90°/270° face-swap crossings; every intermediate frame stays strictly
 * inside `graphicsLayer` and draw phases for smooth 60Hz/90Hz/120Hz pacing.
 */
@Composable
fun MonoOs7RotatingGlassIcon(
  size: Dp = 188.dp,
  modifier: Modifier = Modifier,
) {
  val density = LocalDensity.current
  val iconCd = stringResource(R.string.monoos7_icon_cd)
  val squircleShape = remember(size) { RoundedCornerShape(size * 0.24f) }

  // Continuous unwrapped Y-axis rotation; start angled slightly for instant 3D depth.
  var angleDeg by remember { mutableFloatStateOf(-12f) }
  var velocityDegPerSec by remember { mutableFloatStateOf(CALM_SPIN_SPEED_DEG_PER_SEC) }
  var bobPhase by remember { mutableFloatStateOf(0f) }
  var isDragging by remember { mutableStateOf(false) }

  val pressScale by
    animateFloatAsState(
      targetValue = if (isDragging) 0.96f else 1f,
      animationSpec = MonoOs7FloatSpring,
      label = "monoos7_icon_press_scale",
    )

  // Only recompose twice per 360° revolution when swapping front/back faces at cos == 0.
  val isFrontFacing by remember {
    derivedStateOf { cos(Math.toRadians(angleDeg.toDouble())) >= 0.0 }
  }

  // Single frame-clock physics loop: silky 60/90/120Hz pacing with seamless drag-to-auto blend.
  LaunchedEffect(Unit) {
    var lastFrameNanos = 0L
    while (true) {
      withFrameNanos { frameNanos ->
        if (lastFrameNanos == 0L) {
          lastFrameNanos = frameNanos
          return@withFrameNanos
        }
        val rawDt = (frameNanos - lastFrameNanos) / 1_000_000_000f
        lastFrameNanos = frameNanos
        val dt = rawDt.coerceIn(0f, 0.05f)

        bobPhase = (bobPhase + BOB_ANGULAR_SPEED_RAD_PER_SEC * dt) % (2f * PI).toFloat()

        if (!isDragging) {
          val blend = 1f - exp(-dt * VELOCITY_BLEND_RATE)
          velocityDegPerSec += (CALM_SPIN_SPEED_DEG_PER_SEC - velocityDegPerSec) * blend
          angleDeg += velocityDegPerSec * dt
          // Keep float magnitude bounded without disrupting visual continuity.
          if (abs(angleDeg) > 36000f) {
            angleDeg %= 360f
          }
        }
      }
    }
  }

  val dragDegPerPx = with(density) { 0.62f / this.density.coerceAtLeast(1f) }
  val maxBobPx = with(density) { 6.5.dp.toPx() }
  val cameraDistPx = 12f * density.density

  Box(
    modifier =
      modifier
        .size(size * 1.30f)
        .semantics { contentDescription = iconCd }
        .testTag("monoos7_rotating_glass_icon")
        .pointerInput(dragDegPerPx) {
          val velocityTracker = VelocityTracker()
          detectHorizontalDragGestures(
            onDragStart = {
              isDragging = true
              velocityDegPerSec = 0f
              velocityTracker.resetTracking()
            },
            onDragEnd = {
              val vxPxPerSec = velocityTracker.calculateVelocity().x
              val targetDegPerSec =
                (vxPxPerSec * dragDegPerPx).coerceIn(
                  -MAX_FLICK_SPEED_DEG_PER_SEC,
                  MAX_FLICK_SPEED_DEG_PER_SEC,
                )
              velocityDegPerSec =
                if (abs(targetDegPerSec) > 18f) targetDegPerSec else CALM_SPIN_SPEED_DEG_PER_SEC
              isDragging = false
            },
            onDragCancel = {
              velocityDegPerSec = CALM_SPIN_SPEED_DEG_PER_SEC
              isDragging = false
            },
            onHorizontalDrag = { change, dragAmount ->
              change.consume()
              velocityTracker.addPosition(change.uptimeMillis, change.position)
              angleDeg += dragAmount * dragDegPerPx
            },
          )
        },
    contentAlignment = Alignment.Center,
  ) {
    // 1. Ambient breathing cyan/violet halo behind the floating slab.
    Canvas(modifier = Modifier.fillMaxSize()) {
      val rad = Math.toRadians(angleDeg.toDouble())
      val faceFactor = abs(cos(rad)).toFloat()
      val bob = sin(bobPhase) * maxBobPx
      val cx = this.size.width * 0.5f
      val cy = this.size.height * 0.47f + bob * 0.55f
      val haloRadius = this.size.minDimension * (0.45f + 0.06f * faceFactor)

      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                MonoOs7Palette.ElectricCyan.copy(alpha = 0.34f + 0.14f * faceFactor),
                MonoOs7Palette.LuminousViolet.copy(alpha = 0.24f + 0.08f * (1f - faceFactor)),
                MonoOs7Palette.AuroraMagenta.copy(alpha = 0.10f),
                Color.Transparent,
              ),
            center = Offset(cx, cy),
            radius = haloRadius,
          ),
        radius = haloRadius,
        center = Offset(cx, cy),
      )

      // Soft floating contact shadow underneath the levitating squircle.
      val shadowY = this.size.height * 0.90f
      val bobNorm = (sin(bobPhase) + 1f) * 0.5f // 0 = high, 1 = low
      val shadowWidth = this.size.width * (0.36f + 0.10f * faceFactor) * (0.90f + 0.14f * bobNorm)
      val shadowHeight = this.size.height * 0.048f
      drawOval(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                Color.Black.copy(alpha = 0.38f + 0.14f * bobNorm),
                MonoOs7Palette.ElectricCyan.copy(alpha = 0.08f * faceFactor),
                Color.Transparent,
              ),
            center = Offset(cx, shadowY),
            radius = shadowWidth * 0.65f,
          ),
        topLeft = Offset(cx - shadowWidth * 0.5f, shadowY - shadowHeight * 0.5f),
        size = androidx.compose.ui.geometry.Size(shadowWidth, shadowHeight),
      )
    }

    // 2. Subtle edge-thickness prism shimmer when rotating past grazing angles (90° / 270°).
    Box(
      modifier =
        Modifier.width(12.dp)
          .height(size * 0.92f)
          .graphicsLayer {
            val rad = Math.toRadians(angleDeg.toDouble())
            val edgePresence = abs(sin(rad)).toFloat().let { it * it }
            alpha = edgePresence * 0.88f
            translationY = sin(bobPhase) * maxBobPx
            scaleX = 0.5f + 0.7f * edgePresence
            scaleY = pressScale
          }
          .clip(CircleShape)
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  Color.White.copy(alpha = 0.80f),
                  MonoOs7Palette.ElectricCyan.copy(alpha = 0.86f),
                  MonoOs7Palette.LuminousViolet.copy(alpha = 0.82f),
                  MonoOs7Palette.WarmPeach.copy(alpha = 0.55f),
                  Color.White.copy(alpha = 0.70f),
                ),
            ),
          ),
    )

    // 3. Rotating 3D glass squircle body (hardware-accelerated projection).
    Box(
      modifier =
        Modifier.size(size)
          .graphicsLayer {
            rotationY = angleDeg
            rotationX = cos(bobPhase * 0.8f) * 3.6f
            translationY = sin(bobPhase) * maxBobPx
            cameraDistance = cameraDistPx
            scaleX = pressScale
            scaleY = pressScale
          }
          .clip(squircleShape)
          .drawWithContent {
            drawContent()
            // Live diagonal specular light sweep physically synchronized to rotationY.
            val sweepProgress = sin(Math.toRadians(angleDeg.toDouble())).toFloat()
            val w = this.size.width
            val h = this.size.height
            val bandCenter = w * (0.5f + sweepProgress * 0.72f)
            val bandWidth = w * 0.42f
            drawRect(
              brush =
                Brush.linearGradient(
                  colors =
                    listOf(
                      Color.Transparent,
                      Color.White.copy(alpha = 0.24f),
                      Color.White.copy(alpha = 0.42f),
                      Color.Transparent,
                    ),
                  start = Offset(bandCenter - bandWidth, 0f),
                  end = Offset(bandCenter + bandWidth, h),
                ),
            )
          }
          .border(
            width = 1.6.dp,
            brush =
              Brush.linearGradient(
                colors =
                  listOf(
                    Color.White.copy(alpha = 0.88f),
                    MonoOs7Palette.ElectricCyan.copy(alpha = 0.72f),
                    Color.White.copy(alpha = 0.20f),
                    MonoOs7Palette.LuminousViolet.copy(alpha = 0.78f),
                    Color.White.copy(alpha = 0.64f),
                  ),
              ),
            shape = squircleShape,
          ),
      contentAlignment = Alignment.Center,
    ) {
      if (isFrontFacing) {
        FrontGlassIconFace(size = size)
      } else {
        // Counter-rotate 180° around Y so the frosted MONOOS 7 emblem reads left-to-right.
        Box(
          modifier =
            Modifier.fillMaxSize().graphicsLayer {
              rotationY = 180f
            },
        ) {
          BackMonoOs7GlassFace()
        }
      }
    }
  }
}

@Composable
private fun FrontGlassIconFace(size: Dp) {
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.linearGradient(
            colors =
              listOf(
                Color(0xFF0A1428).copy(alpha = 0.78f),
                Color(0xFF070E20).copy(alpha = 0.88f),
              ),
          ),
        ),
    contentAlignment = Alignment.Center,
  ) {
    // Clean, watermark-free bundled MONO LAUNCHER 3D Liquid Glass drawable.
    Image(
      painter = painterResource(id = R.drawable.mono_launcher_logo),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier =
        Modifier.fillMaxSize().graphicsLayer {
          // Slight zoom centers tightly on the beveled glass squircle emblem.
          scaleX = 1.12f
          scaleY = 1.12f
        },
    )

    // Translucent top-edge liquid glass inner sheen.
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  Color.White.copy(alpha = 0.22f),
                  Color.Transparent,
                  Color.Transparent,
                  MonoOs7Palette.ElectricCyan.copy(alpha = 0.14f),
                ),
            ),
          ),
    )

    // Subtle specular corner dot highlight to reinforce glossy liquid depth.
    Canvas(modifier = Modifier.size(size)) {
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                Color.White.copy(alpha = 0.26f),
                Color.Transparent,
              ),
            center = Offset(this.size.width * 0.22f, this.size.height * 0.18f),
            radius = this.size.minDimension * 0.34f,
          ),
        radius = this.size.minDimension * 0.34f,
        center = Offset(this.size.width * 0.22f, this.size.height * 0.18f),
      )
    }
  }
}

@Composable
private fun BackMonoOs7GlassFace() {
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.linearGradient(
            colors =
              listOf(
                Color(0xFF13244A).copy(alpha = 0.90f),
                Color(0xFF0A142D).copy(alpha = 0.92f),
                Color(0xFF1D133E).copy(alpha = 0.92f),
              ),
          ),
        ),
    contentAlignment = Alignment.Center,
  ) {
    // Internal frosted radial luminescence and concentric liquid glass rings.
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cx = size.width * 0.5f
      val cy = size.height * 0.5f
      val minDim = size.minDimension

      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                MonoOs7Palette.ElectricCyan.copy(alpha = 0.32f),
                MonoOs7Palette.LuminousViolet.copy(alpha = 0.26f),
                Color.Transparent,
              ),
            center = Offset(cx, cy),
            radius = minDim * 0.52f,
          ),
        radius = minDim * 0.52f,
        center = Offset(cx, cy),
      )

      drawCircle(
        color = Color.White.copy(alpha = 0.14f),
        radius = minDim * 0.36f,
        center = Offset(cx, cy),
        style = Stroke(width = 1.dp.toPx()),
      )
      drawCircle(
        brush =
          Brush.linearGradient(
            listOf(
              MonoOs7Palette.ElectricCyan.copy(alpha = 0.52f),
              MonoOs7Palette.LuminousViolet.copy(alpha = 0.44f),
            ),
          ),
        radius = minDim * 0.29f,
        center = Offset(cx, cy),
        style = Stroke(width = 1.4.dp.toPx()),
      )
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.padding(16.dp),
    ) {
      Box(
        modifier =
          Modifier.size(38.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(
                listOf(
                  MonoOs7Palette.ElectricCyan.copy(alpha = 0.34f),
                  MonoOs7Palette.LuminousViolet.copy(alpha = 0.36f),
                ),
              ),
            )
            .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.AutoAwesome,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(20.dp),
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Box(
        modifier =
          Modifier.clip(CircleShape)
            .background(Color.White.copy(alpha = 0.14f))
            .border(0.9.dp, Color.White.copy(alpha = 0.42f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 4.dp),
      ) {
        Text(
          text = stringResource(R.string.monoos7_badge),
          style =
            MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.8.sp,
            ),
          color = MonoOs7Palette.ElectricCyan,
          textAlign = TextAlign.Center,
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = stringResource(R.string.monoos7_back_caption),
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
        color = MonoOs7Palette.InkSecondary.copy(alpha = 0.86f),
        textAlign = TextAlign.Center,
      )
    }
  }
}
