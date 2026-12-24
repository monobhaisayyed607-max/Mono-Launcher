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
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LiquidGlassTokens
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
 * Always-dark luminous 3D Liquid Glass token set scoped to the MonoOS 7 Setup Wizard so touch
 * ripples, dynamic diagonal specular sheen, and glowing inner rims stay radiant regardless of the
 * Home Screen's Light/Dark theme selection.
 */
internal val MonoOs7GlassTokens: LiquidGlassTokens =
  LiquidGlassTokens(
    isDark = true,
    glassOpacity = 0.24f,
    blurIntensity = 0.80f,
    backdropOpacity = 0.82f,
    specularHighlightOpacity = 0.88f,
    glassFillColor = Color(0xFF0D1730).copy(alpha = 0.56f),
    glassElevatedFillColor = Color(0xFF101C3B).copy(alpha = 0.66f),
    overlayScrimColor = Color(0xFF060B1D).copy(alpha = 0.78f),
    innerSheenBrush =
      Brush.verticalGradient(
        listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
      ),
    auroraBorderBrush =
      Brush.linearGradient(
        listOf(
          Color.White.copy(alpha = 0.72f),
          MonoOs7Palette.ElectricCyan.copy(alpha = 0.42f),
          Color.White.copy(alpha = 0.16f),
          MonoOs7Palette.LuminousViolet.copy(alpha = 0.46f),
        ),
      ),
    subtleFrostBorderBrush =
      Brush.verticalGradient(
        listOf(Color.White.copy(alpha = 0.52f), Color.White.copy(alpha = 0.14f)),
      ),
    accentCyan = MonoOs7Palette.ElectricCyan,
    accentViolet = MonoOs7Palette.LuminousViolet,
    textPrimary = MonoOs7Palette.InkPrimary,
    textSecondary = MonoOs7Palette.InkSecondary,
    textMuted = MonoOs7Palette.InkMuted,
    chargingColor = MonoOs7Palette.EmeraldMint,
    destructiveColor = Color(0xFFFB7185),
    shadowAmbient = Color.Black.copy(alpha = 0.46f),
    shadowSpot = MonoOs7Palette.ElectricCyan.copy(alpha = 0.36f),
    dividerColor = Color.White.copy(alpha = 0.14f),
  )

/**
 * Draws crisp 1.dp top and side specular edge refraction glints to give frosted 3D Liquid Glass
 * surfaces sculpted thickness and optical edge clarity.
 */
internal fun ContentDrawScope.drawMonoOs7SpecularEdges(
  topAlpha: Float = 0.90f,
  sideAlpha: Float = 0.34f,
  insetFraction: Float = 0.12f,
) {
  val w = size.width
  val h = size.height
  if (w <= 4f || h <= 4f) return
  val stroke = 1.dp.toPx()

  val topInset = w * insetFraction
  if (w > topInset * 2f) {
    drawLine(
      brush =
        Brush.horizontalGradient(
          colors =
            listOf(
              Color.Transparent,
              Color.White.copy(alpha = topAlpha * 0.72f),
              Color.White.copy(alpha = topAlpha),
              MonoOs7Palette.ElectricCyan.copy(alpha = topAlpha * 0.58f),
              Color.Transparent,
            ),
          startX = topInset,
          endX = w - topInset,
        ),
      start = Offset(topInset, stroke * 0.75f),
      end = Offset(w - topInset, stroke * 0.75f),
      strokeWidth = stroke,
    )
  }

  val sideTop = h * 0.18f
  val sideBottom = h * 0.74f
  if (sideBottom > sideTop + 4f) {
    drawLine(
      brush =
        Brush.verticalGradient(
          colors =
            listOf(
              Color.Transparent,
              Color.White.copy(alpha = sideAlpha),
              MonoOs7Palette.ElectricCyan.copy(alpha = sideAlpha * 0.55f),
              Color.Transparent,
            ),
          startY = sideTop,
          endY = sideBottom,
        ),
      start = Offset(stroke * 0.75f, sideTop),
      end = Offset(stroke * 0.75f, sideBottom),
      strokeWidth = stroke,
    )
    drawLine(
      brush =
        Brush.verticalGradient(
          colors =
            listOf(
              Color.Transparent,
              MonoOs7Palette.LuminousViolet.copy(alpha = sideAlpha * 0.65f),
              Color.White.copy(alpha = sideAlpha * 0.78f),
              Color.Transparent,
            ),
          startY = sideTop,
          endY = sideBottom,
        ),
      start = Offset(w - stroke * 0.75f, sideTop),
      end = Offset(w - stroke * 0.75f, sideBottom),
      strokeWidth = stroke,
    )
  }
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
  val touchGlass = rememberLiquidTouchGlassState(maxTiltDegrees = 6.5f)

  Box(
    modifier =
      modifier
        .size(size * 1.32f)
        .liquidTouchPointerObserver(touchGlass)
        .liquidTouchTiltTransform(
          state = touchGlass,
          scale = { breath * touchGlass.pressScale.value },
        ),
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

    // Interactive clipped glass ripple & sheen over the sphere core.
    Box(
      modifier =
        Modifier.size(size * 0.95f)
          .clip(CircleShape)
          .liquidTouchGlassOverlay(touchGlass, MonoOs7GlassTokens, CircleShape),
    )
  }
}

/**
 * Translucent full-colour 3D Liquid Glass card used across all MonoOS 7 Setup steps, complete
 * with multi-layered glass fill, 1.dp top/side specular edge refraction, ambient shadow, and
 * interactive touch ripple, dynamic sheen, and subtle 3D tilt spring bounce-back.
 */
@Composable
fun MonoOs7GlassCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(28.dp),
  elevated: Boolean = false,
  enableLiquidTouch: Boolean = true,
  liquidTiltMaxDegrees: Float = 2.6f,
  cornerRadiusRatio: Float = 0.16f,
  onClick: (() -> Unit)? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val touchGlass =
    if (enableLiquidTouch) rememberLiquidTouchGlassState(maxTiltDegrees = liquidTiltMaxDegrees)
    else null

  val interactionModifier =
    if (touchGlass != null) {
      Modifier
        .liquidTouchPointerObserver(touchGlass)
        .liquidTouchTiltTransform(touchGlass)
        .liquidTouchOuterGlow(touchGlass, MonoOs7GlassTokens, cornerRadiusRatio = cornerRadiusRatio)
    } else {
      Modifier
    }

  val clickModifier =
    if (onClick != null) {
      Modifier.clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onClick,
      )
    } else {
      Modifier
    }

  Box(
    modifier =
      modifier
        .then(interactionModifier)
        .shadow(
          elevation = if (elevated) 22.dp else 13.dp,
          shape = shape,
          clip = false,
          ambientColor = Color.Black.copy(alpha = 0.48f),
          spotColor =
            if (elevated) MonoOs7Palette.ElectricCyan.copy(alpha = 0.34f)
            else MonoOs7Palette.AuroraBlue.copy(alpha = 0.40f),
        )
        .clip(shape)
        .background(
          Brush.verticalGradient(
            colors =
              if (elevated) {
                listOf(
                  Color.White.copy(alpha = 0.24f),
                  Color(0xFF101D3D).copy(alpha = 0.56f),
                  Color(0xFF091229).copy(alpha = 0.72f),
                )
              } else {
                listOf(
                  Color.White.copy(alpha = 0.18f),
                  Color(0xFF0D1730).copy(alpha = 0.48f),
                  Color(0xFF081024).copy(alpha = 0.62f),
                )
              },
          ),
        )
        .then(clickModifier)
        .drawWithContent {
          drawContent()
          drawMonoOs7SpecularEdges(
            topAlpha = if (elevated) 0.96f else 0.84f,
            sideAlpha = if (elevated) 0.42f else 0.30f,
          )
        }
        .then(
          if (touchGlass != null) Modifier.liquidTouchGlassOverlay(touchGlass, MonoOs7GlassTokens, shape)
          else Modifier,
        )
        .border(
          width = 1.dp,
          brush =
            Brush.linearGradient(
              listOf(
                Color.White.copy(alpha = if (elevated) 0.72f else 0.60f),
                MonoOs7Palette.ElectricCyan.copy(alpha = if (elevated) 0.44f else 0.34f),
                Color.White.copy(alpha = 0.14f),
                MonoOs7Palette.LuminousViolet.copy(alpha = if (elevated) 0.46f else 0.36f),
              ),
            ),
          shape = shape,
        ),
    content = content,
  )
}

/**
 * Primary luminous 3D Liquid Glass pill button ("Get Started", "Continue", "Agree", "Enter Home
 * Screen") with expanding touch-origin glass ripple, dynamic specular reflection sweep, glowing
 * inner rim, and spring tactile scale bounce (`dampingRatio = 0.6f, stiffness = 400f`).
 */
@Composable
fun MonoOs7PrimaryPillButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val touchGlass = rememberLiquidTouchGlassState(maxTiltDegrees = 5.2f)

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .height(56.dp)
        .liquidTouchPointerObserver(touchGlass)
        .liquidTouchTiltTransform(touchGlass)
        .liquidTouchOuterGlow(touchGlass, MonoOs7GlassTokens, cornerRadiusRatio = 0.5f)
        .shadow(
          elevation = 18.dp,
          shape = CircleShape,
          ambientColor = MonoOs7Palette.ElectricCyan.copy(alpha = 0.48f),
          spotColor = MonoOs7Palette.LuminousViolet.copy(alpha = 0.56f),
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
        .drawWithContent {
          drawContent()
          // Multi-layered inner top glass gloss for liquid depth.
          drawRect(
            brush =
              Brush.verticalGradient(
                colors =
                  listOf(
                    Color.White.copy(alpha = 0.34f),
                    Color.White.copy(alpha = 0.08f),
                    Color.Transparent,
                    Color.Black.copy(alpha = 0.14f),
                  ),
              ),
          )
          drawMonoOs7SpecularEdges(topAlpha = 0.96f, sideAlpha = 0.44f, insetFraction = 0.10f)
        }
        .liquidTouchGlassOverlay(touchGlass, MonoOs7GlassTokens, CircleShape)
        .border(
          width = 1.15.dp,
          brush =
            Brush.verticalGradient(
              listOf(
                Color.White.copy(alpha = 0.90f),
                MonoOs7Palette.ElectricCyan.copy(alpha = 0.42f),
                Color.White.copy(alpha = 0.24f),
              ),
            ),
          shape = CircleShape,
        )
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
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

/**
 * Secondary frosted 3D Liquid Glass pill button for real Android system shortcuts & optional
 * actions, with full interactive glass ripple, specular sheen, and 3D tactile spring bounce.
 */
@Composable
fun MonoOs7SecondaryPillButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val touchGlass = rememberLiquidTouchGlassState(maxTiltDegrees = 4.8f)

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .height(48.dp)
        .liquidTouchPointerObserver(touchGlass)
        .liquidTouchTiltTransform(touchGlass)
        .liquidTouchOuterGlow(touchGlass, MonoOs7GlassTokens, cornerRadiusRatio = 0.5f)
        .shadow(
          elevation = 10.dp,
          shape = CircleShape,
          ambientColor = Color.Black.copy(alpha = 0.36f),
          spotColor = MonoOs7Palette.ElectricCyan.copy(alpha = 0.24f),
        )
        .clip(CircleShape)
        .background(
          Brush.verticalGradient(
            listOf(
              Color.White.copy(alpha = 0.22f),
              Color.White.copy(alpha = 0.11f),
              Color(0xFF0A142B).copy(alpha = 0.46f),
            ),
          ),
        )
        .drawWithContent {
          drawContent()
          drawMonoOs7SpecularEdges(topAlpha = 0.84f, sideAlpha = 0.34f, insetFraction = 0.12f)
        }
        .liquidTouchGlassOverlay(touchGlass, MonoOs7GlassTokens, CircleShape)
        .border(
          width = 1.dp,
          brush =
            Brush.linearGradient(
              listOf(
                Color.White.copy(alpha = 0.62f),
                MonoOs7Palette.ElectricCyan.copy(alpha = 0.28f),
                Color.White.copy(alpha = 0.20f),
              ),
            ),
          shape = CircleShape,
        )
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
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

/**
 * Interactive frosted 3D Liquid Glass pill chip used for the "MONOOS 7" hero badge and header "Skip"
 * action. Supports touch-origin ripple, dynamic sheen, 1.dp specular edges, and spring bounce.
 */
@Composable
fun MonoOs7GlassPillChip(
  label: String,
  accentTint: Color = MonoOs7Palette.InkPrimary,
  onClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
  horizontalPadding: Dp = 14.dp,
  verticalPadding: Dp = 6.dp,
  minTouchTarget: Boolean = onClick != null,
  textStyle: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
) {
  val touchGlass = rememberLiquidTouchGlassState(maxTiltDegrees = 6.0f)

  Box(
    modifier =
      modifier
        .then(if (minTouchTarget) Modifier.minimumInteractiveComponentSize() else Modifier)
        .liquidTouchPointerObserver(touchGlass)
        .liquidTouchTiltTransform(touchGlass)
        .liquidTouchOuterGlow(touchGlass, MonoOs7GlassTokens, cornerRadiusRatio = 0.5f)
        .shadow(
          elevation = 8.dp,
          shape = CircleShape,
          ambientColor = Color.Black.copy(alpha = 0.34f),
          spotColor = accentTint.copy(alpha = 0.30f),
        )
        .clip(CircleShape)
        .background(
          Brush.verticalGradient(
            listOf(
              Color.White.copy(alpha = 0.22f),
              Color(0xFF0E1A36).copy(alpha = 0.52f),
            ),
          ),
        )
        .drawWithContent {
          drawContent()
          drawMonoOs7SpecularEdges(topAlpha = 0.88f, sideAlpha = 0.34f, insetFraction = 0.14f)
        }
        .liquidTouchGlassOverlay(touchGlass, MonoOs7GlassTokens, CircleShape)
        .border(
          width = 1.dp,
          brush =
            Brush.linearGradient(
              listOf(
                Color.White.copy(alpha = 0.66f),
                accentTint.copy(alpha = 0.36f),
                Color.White.copy(alpha = 0.18f),
              ),
            ),
          shape = CircleShape,
        )
        .then(
          if (onClick != null) {
            Modifier.clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = onClick,
            )
          } else {
            Modifier
          },
        )
        .padding(horizontal = horizontalPadding, vertical = verticalPadding),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = textStyle,
      color = accentTint,
    )
  }
}

/**
 * Interactive 48.dp frosted 3D Liquid Glass circular icon button used for the wizard Back arrow.
 */
@Composable
fun MonoOs7GlassCircleIconButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val touchGlass = rememberLiquidTouchGlassState(maxTiltDegrees = 7.0f)

  Box(
    modifier =
      modifier
        .size(48.dp)
        .liquidTouchPointerObserver(touchGlass)
        .liquidTouchTiltTransform(touchGlass)
        .liquidTouchOuterGlow(touchGlass, MonoOs7GlassTokens, cornerRadiusRatio = 0.5f)
        .padding(4.dp)
        .shadow(
          elevation = 10.dp,
          shape = CircleShape,
          ambientColor = Color.Black.copy(alpha = 0.38f),
          spotColor = MonoOs7Palette.ElectricCyan.copy(alpha = 0.28f),
        )
        .clip(CircleShape)
        .background(
          Brush.verticalGradient(
            listOf(
              Color.White.copy(alpha = 0.22f),
              Color(0xFF0E1A36).copy(alpha = 0.52f),
            ),
          ),
        )
        .drawWithContent {
          drawContent()
          drawMonoOs7SpecularEdges(topAlpha = 0.88f, sideAlpha = 0.36f, insetFraction = 0.18f)
        }
        .liquidTouchGlassOverlay(touchGlass, MonoOs7GlassTokens, CircleShape)
        .border(
          width = 1.dp,
          brush =
            Brush.linearGradient(
              listOf(
                Color.White.copy(alpha = 0.68f),
                MonoOs7Palette.ElectricCyan.copy(alpha = 0.36f),
                Color.White.copy(alpha = 0.18f),
              ),
            ),
          shape = CircleShape,
        )
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onClick,
        ),
    contentAlignment = Alignment.Center,
    content = content,
  )
}

/**
 * Multi-layered frosted 3D Liquid Glass 9-step capsule progress bar rendered in the wizard header,
 * with crisp 1.dp specular rim, subtle drop shadow, and glowing cyan→violet active segment.
 */
@Composable
fun MonoOs7StepProgressBar(
  currentStep: Int,
  totalSteps: Int,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .shadow(
          elevation = 8.dp,
          shape = CircleShape,
          ambientColor = Color.Black.copy(alpha = 0.32f),
          spotColor = MonoOs7Palette.ElectricCyan.copy(alpha = 0.22f),
        )
        .clip(CircleShape)
        .background(
          Brush.verticalGradient(
            listOf(
              Color.White.copy(alpha = 0.14f),
              Color(0xFF0A1328).copy(alpha = 0.46f),
            ),
          ),
        )
        .drawWithContent {
          drawContent()
          drawMonoOs7SpecularEdges(topAlpha = 0.72f, sideAlpha = 0.22f, insetFraction = 0.08f)
        }
        .border(
          width = 0.9.dp,
          brush =
            Brush.linearGradient(
              listOf(
                Color.White.copy(alpha = 0.48f),
                MonoOs7Palette.ElectricCyan.copy(alpha = 0.24f),
                Color.White.copy(alpha = 0.14f),
              ),
            ),
          shape = CircleShape,
        )
        .padding(horizontal = 6.dp, vertical = 5.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      for (idx in 0 until totalSteps) {
        val filled = idx <= currentStep
        val active = idx == currentStep
        val weightFactor by
          animateFloatAsState(
            targetValue = if (active) 2.35f else 1.0f,
            animationSpec = MonoOs7FloatSpring,
            label = "monoos7_step_dot_$idx",
          )
        Box(
          modifier =
            Modifier.weight(weightFactor)
              .height(6.dp)
              .then(
                if (active) {
                  Modifier.shadow(
                    elevation = 6.dp,
                    shape = CircleShape,
                    ambientColor = MonoOs7Palette.ElectricCyan.copy(alpha = 0.65f),
                    spotColor = MonoOs7Palette.LuminousViolet.copy(alpha = 0.65f),
                  )
                } else {
                  Modifier
                },
              )
              .clip(CircleShape)
              .background(
                if (filled) {
                  Brush.horizontalGradient(
                    listOf(MonoOs7Palette.ElectricCyan, MonoOs7Palette.LuminousViolet),
                  )
                } else {
                  Brush.horizontalGradient(
                    listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.20f)),
                  )
                },
              )
              .drawWithContent {
                drawContent()
                if (filled) {
                  drawRect(
                    brush =
                      Brush.verticalGradient(
                        listOf(
                          Color.White.copy(alpha = 0.56f),
                          Color.Transparent,
                        ),
                      ),
                  )
                }
              },
        )
      }
    }
  }
}
