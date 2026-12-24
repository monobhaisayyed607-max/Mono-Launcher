package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal const val MonoOs7SpringStiffness = 3200f
internal const val MonoOs7SpringDamping = 0.86f

internal val MonoOs7FloatSpring =
  spring<Float>(dampingRatio = MonoOs7SpringDamping, stiffness = MonoOs7SpringStiffness)

internal val MonoOs7SizeSpring =
  spring<IntSize>(dampingRatio = MonoOs7SpringDamping, stiffness = MonoOs7SpringStiffness)

/** Vibrant Full-Colour 3D Liquid Glass accent palette for the MonoOS 7 Setup Wizard. */
object MonoOs7Palette {
  val DeepNight = Color(0xFF060B1D)
  val AuroraBlue = Color(0xFF0E3A8A)
  val ElectricCyan = Color(0xFF22D3EE)
  val LuminousViolet = Color(0xFF8B5CF6)
  val AuroraMagenta = Color(0xFFD946EF)
  val WarmPeach = Color(0xFFFB923C)
  val SolarAmber = Color(0xFFFBBF24)
  val EmeraldMint = Color(0xFF34D399)
  val InkPrimary = Color(0xFFF8FAFC)
  val InkSecondary = Color(0xFFE2E8F0)
  val InkMuted = Color(0xFFB4C6E4)
}

/**
 * Full-colour animated aurora mesh gradient backdrop layered behind the translucent 3D liquid
 * glass setup cards. Renders entirely on the GPU via `Canvas` with smooth 60/90/120Hz motion.
 */
@Composable
fun MonoOs7AuroraMeshBackdrop(
  fullColorIntensity: Boolean = true,
  modifier: Modifier = Modifier,
) {
  val infinite = rememberInfiniteTransition(label = "monoos7_mesh_backdrop")
  val phase by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = (2f * PI).toFloat(),
      animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Restart),
      label = "monoos7_mesh_phase",
    )

  val colorScale = if (fullColorIntensity) 1f else 0.42f

  Canvas(modifier = modifier.fillMaxSize().background(MonoOs7Palette.DeepNight)) {
    val w = size.width
    val h = size.height
    val maxDim = maxOf(w, h)

    // Base rich indigo-blue gradient.
    drawRect(
      brush =
        Brush.linearGradient(
          colors =
            listOf(
              Color(0xFF050A1B),
              MonoOs7Palette.AuroraBlue.copy(alpha = 0.65f * colorScale + 0.16f),
              Color(0xFF150B30),
            ),
          start = Offset.Zero,
          end = Offset(w, h),
        ),
    )

    // Drifting aurora cyan lobe.
    val cyanCenter =
      Offset(
        x = w * (0.18f + 0.16f * cos(phase)),
        y = h * (0.18f + 0.12f * sin(phase * 0.9f)),
      )
    drawCircle(
      brush =
        Brush.radialGradient(
          colors =
            listOf(
              MonoOs7Palette.ElectricCyan.copy(alpha = 0.48f * colorScale),
              MonoOs7Palette.AuroraBlue.copy(alpha = 0.20f * colorScale),
              Color.Transparent,
            ),
          center = cyanCenter,
          radius = maxDim * 0.62f,
        ),
      radius = maxDim * 0.62f,
      center = cyanCenter,
    )

    // Drifting luminous violet lobe.
    val violetCenter =
      Offset(
        x = w * (0.82f + 0.14f * sin(phase + 1.2f)),
        y = h * (0.34f + 0.14f * cos(phase * 0.8f)),
      )
    drawCircle(
      brush =
        Brush.radialGradient(
          colors =
            listOf(
              MonoOs7Palette.LuminousViolet.copy(alpha = 0.56f * colorScale),
              MonoOs7Palette.AuroraMagenta.copy(alpha = 0.24f * colorScale),
              Color.Transparent,
            ),
          center = violetCenter,
          radius = maxDim * 0.66f,
        ),
      radius = maxDim * 0.66f,
      center = violetCenter,
    )

    // Warm solar peach/amber highlight drifting near lower-left / center.
    val warmCenter =
      Offset(
        x = w * (0.30f + 0.22f * sin(phase + 2.8f)),
        y = h * (0.78f + 0.10f * cos(phase * 1.1f)),
      )
    drawCircle(
      brush =
        Brush.radialGradient(
          colors =
            listOf(
              MonoOs7Palette.WarmPeach.copy(alpha = 0.36f * colorScale),
              MonoOs7Palette.SolarAmber.copy(alpha = 0.16f * colorScale),
              Color.Transparent,
            ),
          center = warmCenter,
          radius = maxDim * 0.52f,
        ),
      radius = maxDim * 0.52f,
      center = warmCenter,
    )

    // Soft teal/magenta horizon lobe at bottom-right.
    val bottomRight =
      Offset(
        x = w * (0.86f + 0.10f * cos(phase + 4.1f)),
        y = h * (0.84f + 0.08f * sin(phase)),
      )
    drawCircle(
      brush =
        Brush.radialGradient(
          colors =
            listOf(
              MonoOs7Palette.AuroraMagenta.copy(alpha = 0.30f * colorScale),
              MonoOs7Palette.ElectricCyan.copy(alpha = 0.14f * colorScale),
              Color.Transparent,
            ),
          center = bottomRight,
          radius = maxDim * 0.48f,
        ),
      radius = maxDim * 0.48f,
      center = bottomRight,
    )
  }
}

/**
 * Glowing animated 3D gradient orb inspired by flagship OS setup welcome screens, complete with
 * drifting internal caustics, crisp curved specular glass reflection, and breathing ambient halo.
 */
@Composable
fun MonoOs7GlowingOrb(
  size: Dp = 186.dp,
  celebrationBoost: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val infinite = rememberInfiniteTransition(label = "monoos7_orb")
  val orbit by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = (2f * PI).toFloat(),
      animationSpec = infiniteRepeatable(tween(7200, easing = LinearEasing), RepeatMode.Restart),
      label = "monoos7_orb_orbit",
    )
  val breath by
    infinite.animateFloat(
      initialValue = 0.96f,
      targetValue = if (celebrationBoost) 1.07f else 1.035f,
      animationSpec = infiniteRepeatable(tween(2600), RepeatMode.Reverse),
      label = "monoos7_orb_breath",
    )

  Box(
    modifier =
      modifier.size(size * 1.32f).graphicsLayer {
        scaleX = breath
        scaleY = breath
      },
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cx = this.size.width * 0.5f
      val cy = this.size.height * 0.5f
      val r = (this.size.minDimension * 0.36f)

      // Outer luminous halo.
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                MonoOs7Palette.ElectricCyan.copy(alpha = 0.42f),
                MonoOs7Palette.LuminousViolet.copy(alpha = 0.28f),
                MonoOs7Palette.WarmPeach.copy(alpha = 0.14f),
                Color.Transparent,
              ),
            center = Offset(cx, cy),
            radius = r * 1.65f,
          ),
        radius = r * 1.65f,
        center = Offset(cx, cy),
      )

      // Core 3D glass sphere body.
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                Color.White.copy(alpha = 0.92f),
                MonoOs7Palette.ElectricCyan.copy(alpha = 0.95f),
                MonoOs7Palette.LuminousViolet.copy(alpha = 0.95f),
                MonoOs7Palette.AuroraBlue.copy(alpha = 0.98f),
              ),
            center = Offset(cx - r * 0.26f, cy - r * 0.28f),
            radius = r * 1.25f,
          ),
        radius = r,
        center = Offset(cx, cy),
      )

      // Drifting warm solar caustic lobe inside sphere.
      val warmOffset = Offset(cx + cos(orbit) * r * 0.32f, cy + sin(orbit) * r * 0.28f)
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                MonoOs7Palette.SolarAmber.copy(alpha = 0.72f),
                MonoOs7Palette.AuroraMagenta.copy(alpha = 0.42f),
                Color.Transparent,
              ),
            center = warmOffset,
            radius = r * 0.76f,
          ),
        radius = r * 0.76f,
        center = warmOffset,
      )

      // Drifting cyan caustic counter-lobe.
      val cyanOffset = Offset(cx - cos(orbit + 1.1f) * r * 0.28f, cy + sin(orbit + 1.8f) * r * 0.30f)
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                Color(0xFFA5F3FC).copy(alpha = 0.70f),
                MonoOs7Palette.ElectricCyan.copy(alpha = 0.34f),
                Color.Transparent,
              ),
            center = cyanOffset,
            radius = r * 0.62f,
          ),
        radius = r * 0.62f,
        center = cyanOffset,
      )

      // Crisp 3D top-left specular glass reflection highlight.
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                Color.White.copy(alpha = 0.92f),
                Color.White.copy(alpha = 0.28f),
                Color.Transparent,
              ),
            center = Offset(cx - r * 0.32f, cy - r * 0.36f),
            radius = r * 0.42f,
          ),
        radius = r * 0.42f,
        center = Offset(cx - r * 0.32f, cy - r * 0.36f),
      )

      // Subtle glossy rim stroke.
      drawCircle(
        brush =
          Brush.linearGradient(
            colors =
              listOf(
                Color.White.copy(alpha = 0.88f),
                MonoOs7Palette.ElectricCyan.copy(alpha = 0.40f),
                MonoOs7Palette.WarmPeach.copy(alpha = 0.46f),
                Color.White.copy(alpha = 0.24f),
              ),
            start = Offset(cx - r, cy - r),
            end = Offset(cx + r, cy + r),
          ),
        radius = r,
        center = Offset(cx, cy),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()),
      )
    }
  }
}

/**
 * Translucent full-colour 3D Liquid Glass card used across all MonoOS 7 Setup steps, complete
 * with specular top-edge sheen, subtle inner glow, aurora border, and soft ambient shadow.
 */
@Composable
fun MonoOs7GlassCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(28.dp),
  elevated: Boolean = false,
  content: @Composable BoxScope.() -> Unit,
) {
  Box(
    modifier =
      modifier
        .shadow(
          elevation = if (elevated) 20.dp else 12.dp,
          shape = shape,
          clip = false,
          ambientColor = Color.Black.copy(alpha = 0.45f),
          spotColor = MonoOs7Palette.AuroraBlue.copy(alpha = 0.38f),
        )
        .clip(shape)
        .background(
          Brush.verticalGradient(
            colors =
              if (elevated) {
                listOf(
                  Color.White.copy(alpha = 0.22f),
                  Color(0xFF0F1B38).copy(alpha = 0.56f),
                  Color(0xFF0A1228).copy(alpha = 0.68f),
                )
              } else {
                listOf(
                  Color.White.copy(alpha = 0.16f),
                  Color(0xFF0D1730).copy(alpha = 0.48f),
                  Color(0xFF091024).copy(alpha = 0.60f),
                )
              },
          ),
        )
        .drawWithContent {
          drawContent()
          // Bright top-edge specular glass glint.
          val inset = size.width * 0.14f
          if (size.width > inset * 2f) {
            drawLine(
              brush =
                Brush.horizontalGradient(
                  listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.80f),
                    Color.White.copy(alpha = 0.96f),
                    Color.White.copy(alpha = 0.80f),
                    Color.Transparent,
                  ),
                  startX = inset,
                  endX = size.width - inset,
                ),
              start = Offset(inset, 1.dp.toPx()),
              end = Offset(size.width - inset, 1.dp.toPx()),
              strokeWidth = 1.3.dp.toPx(),
            )
          }
        }
        .border(
          width = 1.dp,
          brush =
            Brush.linearGradient(
              listOf(
                Color.White.copy(alpha = 0.62f),
                MonoOs7Palette.ElectricCyan.copy(alpha = 0.34f),
                Color.White.copy(alpha = 0.14f),
                MonoOs7Palette.LuminousViolet.copy(alpha = 0.38f),
              ),
            ),
          shape = shape,
        ),
    content = content,
  )
}

/** Primary luminous glass pill button ("Get Started", "Continue", "Agree", "Enter Home Screen"). */
@Composable
fun MonoOs7PrimaryPillButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .height(56.dp)
        .shadow(
          elevation = 16.dp,
          shape = CircleShape,
          ambientColor = MonoOs7Palette.ElectricCyan.copy(alpha = 0.45f),
          spotColor = MonoOs7Palette.LuminousViolet.copy(alpha = 0.50f),
        )
        .clip(CircleShape)
        .background(
          Brush.linearGradient(
            colors =
              listOf(
                MonoOs7Palette.ElectricCyan,
                Color(0xFF3B82F6),
                MonoOs7Palette.LuminousViolet,
              ),
          ),
        )
        .border(
          width = 1.2.dp,
          brush =
            Brush.verticalGradient(
              listOf(Color.White.copy(alpha = 0.88f), Color.White.copy(alpha = 0.24f)),
            ),
          shape = CircleShape,
        )
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.35f)),
          onClick = onClick,
        ),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
      color = Color.White,
    )
  }
}

/** Secondary frosted glass pill button for real system shortcuts & optional actions. */
@Composable
fun MonoOs7SecondaryPillButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .height(48.dp)
        .clip(CircleShape)
        .background(Color.White.copy(alpha = 0.14f))
        .border(1.dp, Color.White.copy(alpha = 0.32f), CircleShape)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = MonoOs7Palette.ElectricCyan.copy(alpha = 0.3f)),
          onClick = onClick,
        )
        .padding(horizontal = 16.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
      color = MonoOs7Palette.InkPrimary,
    )
  }
}

/** Slim animated 9-step liquid capsule progress bar rendered in the top wizard header. */
@Composable
fun MonoOs7StepProgressBar(
  currentStep: Int,
  totalSteps: Int,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    for (idx in 0 until totalSteps) {
      val filled = idx <= currentStep
      val active = idx == currentStep
      val weightFactor by
        animateFloatAsState(
          targetValue = if (active) 2.2f else 1.0f,
          animationSpec = MonoOs7FloatSpring,
          label = "monoos7_step_dot_$idx",
        )
      Box(
        modifier =
          Modifier.weight(weightFactor)
            .height(5.dp)
            .clip(CircleShape)
            .background(
              if (filled) {
                Brush.horizontalGradient(
                  listOf(MonoOs7Palette.ElectricCyan, MonoOs7Palette.LuminousViolet),
                )
              } else {
                Brush.horizontalGradient(
                  listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.22f)),
                )
              },
            ),
      )
    }
  }
}
