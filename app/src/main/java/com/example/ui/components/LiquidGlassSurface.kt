package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import com.example.model.AuroraPreset
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppEntry
import com.example.model.IconStyleMode
import com.example.model.NotificationBadgeStyle
import com.example.ui.theme.MonoGlass
import com.example.ui.theme.MonoIconStyle
import com.example.ui.theme.MonoIconStyleLock

/**
 * Signature 3D Liquid Glass surface featuring layered translucency, directional inner specular
 * sheen, ambient depth shadow, crisp 1dp top/side specular edge refraction, and interactive
 * liquid touch ripples with subtle 3D tilt and spring bounce-back.
 */
@Composable
fun LiquidGlassSurface(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(28.dp),
  elevated: Boolean = false,
  strongAuroraBorder: Boolean = true,
  shadowElevation: Dp = 14.dp,
  enableLiquidTouch: Boolean = true,
  liquidTiltMaxDegrees: Float = 3.2f,
  content: @Composable BoxScope.() -> Unit,
) {
  val glass = MonoGlass
  val fillColor = if (elevated) glass.glassElevatedFillColor else glass.glassFillColor
  val borderBrush = if (strongAuroraBorder) glass.auroraBorderBrush else glass.subtleFrostBorderBrush
  val liquidTouchState =
    if (enableLiquidTouch) rememberLiquidTouchGlassState(maxTiltDegrees = liquidTiltMaxDegrees) else null

  Box(
    modifier =
      modifier
        .let { base ->
          if (liquidTouchState != null) {
            base
              .liquidTouchPointerObserver(liquidTouchState)
              .liquidTouchTiltTransform(
                state = liquidTouchState,
                scale = { liquidTouchState.pressScale.value },
                translationYDp = { 0f },
              )
              .liquidTouchOuterGlow(
                state = liquidTouchState,
                glass = glass,
                cornerRadiusRatio = 0.18f,
              )
          } else {
            base
          }
        }
        .shadow(
          elevation = shadowElevation,
          shape = shape,
          clip = false,
          ambientColor = glass.shadowAmbient,
          spotColor = glass.shadowSpot,
        )
        .clip(shape)
        .background(fillColor)
        .background(glass.innerSheenBrush)
        .drawWithCache {
          // Cache top/side specular highlights & bottom bevel brushes per card size for zero-alloc 120Hz scroll/paging.
          val insetX = (size.width * 0.12f).coerceAtMost(28.dp.toPx())
          val insetY = (size.height * 0.18f).coerceAtMost(26.dp.toPx())
          val hasHighlight = size.width > insetX * 2f
          val hasSideHighlight = size.height > insetY * 2f + 12.dp.toPx()
          val topY = 0.85.dp.toPx()
          val bottomY = size.height - 0.85.dp.toPx()
          val leftX = 0.85.dp.toPx()
          val rightX = size.width - 0.85.dp.toPx()
          val topStrokePx = 1.dp.toPx()
          val sideStrokePx = 0.95.dp.toPx()
          val bottomStrokePx = 0.9.dp.toPx()
          val specFactor = (glass.specularHighlightOpacity / 0.75f).coerceIn(0f, 1.35f)
          val topBrush =
            if (hasHighlight && specFactor > 0.01f) {
              Brush.horizontalGradient(
                colors =
                  listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = ((if (glass.isDark) 0.36f else 0.78f) * specFactor).coerceIn(0f, 0.92f)),
                    Color.White.copy(alpha = ((if (glass.isDark) 0.56f else 0.92f) * specFactor).coerceIn(0f, 0.98f)),
                    Color.White.copy(alpha = ((if (glass.isDark) 0.36f else 0.78f) * specFactor).coerceIn(0f, 0.92f)),
                    Color.Transparent,
                  ),
                startX = insetX,
                endX = size.width - insetX,
              )
            } else {
              null
            }
          val sideEndY = (size.height * 0.72f).coerceAtLeast(insetY + 1f)
          val leftSideBrush =
            if (hasSideHighlight && specFactor > 0.01f) {
              Brush.verticalGradient(
                colors =
                  listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = ((if (glass.isDark) 0.26f else 0.54f) * specFactor).coerceIn(0f, 0.68f)),
                    glass.accentCyan.copy(alpha = ((if (glass.isDark) 0.14f else 0.22f) * specFactor).coerceIn(0f, 0.36f)),
                    Color.Transparent,
                  ),
                startY = insetY,
                endY = sideEndY,
              )
            } else {
              null
            }
          val rightSideBrush =
            if (hasSideHighlight && specFactor > 0.01f) {
              Brush.verticalGradient(
                colors =
                  listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = ((if (glass.isDark) 0.20f else 0.44f) * specFactor).coerceIn(0f, 0.56f)),
                    glass.accentViolet.copy(alpha = ((if (glass.isDark) 0.16f else 0.24f) * specFactor).coerceIn(0f, 0.38f)),
                    Color.Transparent,
                  ),
                startY = insetY,
                endY = sideEndY,
              )
            } else {
              null
            }
          val bottomBrush =
            if (hasHighlight && glass.isDark && specFactor > 0.01f) {
              Brush.horizontalGradient(
                colors =
                  listOf(
                    Color.Transparent,
                    glass.accentCyan.copy(alpha = (0.24f * specFactor).coerceIn(0f, 0.52f)),
                    glass.accentViolet.copy(alpha = (0.24f * specFactor).coerceIn(0f, 0.52f)),
                    Color.Transparent,
                  ),
                startX = insetX,
                endX = size.width - insetX,
              )
            } else {
              null
            }
          onDrawWithContent {
            drawContent()
            if (topBrush != null) {
              drawLine(
                brush = topBrush,
                start = Offset(insetX, topY),
                end = Offset(size.width - insetX, topY),
                strokeWidth = topStrokePx,
              )
            }
            if (leftSideBrush != null) {
              drawLine(
                brush = leftSideBrush,
                start = Offset(leftX, insetY),
                end = Offset(leftX, sideEndY),
                strokeWidth = sideStrokePx,
              )
            }
            if (rightSideBrush != null) {
              drawLine(
                brush = rightSideBrush,
                start = Offset(rightX, insetY),
                end = Offset(rightX, sideEndY),
                strokeWidth = sideStrokePx,
              )
            }
            if (bottomBrush != null) {
              drawLine(
                brush = bottomBrush,
                start = Offset(insetX, bottomY),
                end = Offset(size.width - insetX, bottomY),
                strokeWidth = bottomStrokePx,
              )
            }
          }
        }
        .let { base ->
          if (liquidTouchState != null) {
            base.liquidTouchGlassOverlay(
              state = liquidTouchState,
              glass = glass,
              shape = shape,
            )
          } else {
            base
          }
        }
        .border(width = 1.dp, brush = borderBrush, shape = shape),
    content = content,
  )
}

/**
 * Smooth, deep aurora mesh gradient wallpaper rendered on the GPU via `Canvas` with 6 curated
 * animated themes, smooth color crossfading, adjustable motion speed (0.0x pauses cleanly),
 * and live glow intensity scaling.
 */
@Composable
fun AmbientAuroraBackdrop(
  preset: AuroraPreset = AuroraPreset.MIDNIGHT_AURORA,
  speed: Float = AuroraPreset.DEFAULT_SPEED,
  glowIntensity: Float = AuroraPreset.DEFAULT_GLOW_INTENSITY,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  if (!glass.isDark) {
    Box(modifier = modifier.fillMaxSize()) {
      Image(
        painter = painterResource(id = R.drawable.img_aurora_light_clean_1797954964169),
        contentDescription = stringResource(R.string.cd_aurora_backdrop),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors =
                  listOf(
                    Color.White.copy(alpha = 0.16f),
                    Color.Transparent,
                    Color(0xFFDCE7F7).copy(alpha = 0.22f),
                  ),
              ),
            ),
      )
    }
    return
  }

  val colorSpec = tween<Color>(durationMillis = 480)
  val baseTop by animateColorAsState(preset.baseTop, colorSpec, label = "aurora_base_top")
  val baseUpperMid by animateColorAsState(preset.baseUpperMid, colorSpec, label = "aurora_base_umid")
  val baseLowerMid by animateColorAsState(preset.baseLowerMid, colorSpec, label = "aurora_base_lmid")
  val baseBottom by animateColorAsState(preset.baseBottom, colorSpec, label = "aurora_base_bot")
  val lobe1 by animateColorAsState(preset.lobe1, colorSpec, label = "aurora_lobe1")
  val lobe1Outer by animateColorAsState(preset.lobe1Outer, colorSpec, label = "aurora_lobe1_o")
  val lobe2 by animateColorAsState(preset.lobe2, colorSpec, label = "aurora_lobe2")
  val lobe2Outer by animateColorAsState(preset.lobe2Outer, colorSpec, label = "aurora_lobe2_o")
  val lobe3 by animateColorAsState(preset.lobe3, colorSpec, label = "aurora_lobe3")
  val lobe3Outer by animateColorAsState(preset.lobe3Outer, colorSpec, label = "aurora_lobe3_o")
  val lobe4 by animateColorAsState(preset.lobe4, colorSpec, label = "aurora_lobe4")
  val lobe4Outer by animateColorAsState(preset.lobe4Outer, colorSpec, label = "aurora_lobe4_o")

  // Single frame-clock phase integrator that pauses cleanly when speed is set to 0.0x (Static).
  var phase by remember { mutableFloatStateOf(0.45f) }
  val safeSpeed = speed.coerceIn(AuroraPreset.MIN_SPEED, AuroraPreset.MAX_SPEED)
  LaunchedEffect(safeSpeed) {
    if (safeSpeed <= 0.01f) return@LaunchedEffect
    var lastFrame = 0L
    val radPerSec = (2.0 * kotlin.math.PI / 24.0).toFloat() * safeSpeed
    while (true) {
      withFrameNanos { frame ->
        if (lastFrame == 0L) {
          lastFrame = frame
          return@withFrameNanos
        }
        val dt = ((frame - lastFrame) / 1_000_000_000f).coerceIn(0f, 0.05f)
        lastFrame = frame
        phase = (phase + radPerSec * dt) % (2.0 * kotlin.math.PI).toFloat()
      }
    }
  }

  val safeGlow = glowIntensity.coerceIn(AuroraPreset.MIN_GLOW_INTENSITY, AuroraPreset.MAX_GLOW_INTENSITY)

  Canvas(
    modifier =
      modifier
        .fillMaxSize()
        .background(baseBottom)
        .semantics { contentDescription = "Deep aurora mesh wallpaper" },
  ) {
    val w = size.width
    val h = size.height
    val maxDim = maxOf(w, h)

    drawRect(
      brush =
        Brush.verticalGradient(
          colors = listOf(baseTop, baseUpperMid, baseLowerMid, baseBottom),
        ),
    )

    val center1 =
      Offset(
        x = w * (0.20f + 0.12f * kotlin.math.cos(phase)),
        y = h * (0.16f + 0.08f * kotlin.math.sin(phase * 0.9f)),
      )
    drawCircle(
      brush =
        Brush.radialGradient(
          colors =
            listOf(
              lobe1.copy(alpha = (0.44f * safeGlow).coerceIn(0f, 0.88f)),
              lobe1Outer.copy(alpha = (0.22f * safeGlow).coerceIn(0f, 0.56f)),
              Color.Transparent,
            ),
          center = center1,
          radius = maxDim * 0.68f,
        ),
      radius = maxDim * 0.68f,
      center = center1,
    )

    val center2 =
      Offset(
        x = w * (0.82f + 0.10f * kotlin.math.sin(phase + 1.4f)),
        y = h * (0.38f + 0.10f * kotlin.math.cos(phase * 0.8f)),
      )
    drawCircle(
      brush =
        Brush.radialGradient(
          colors =
            listOf(
              lobe2.copy(alpha = (0.46f * safeGlow).coerceIn(0f, 0.88f)),
              lobe2Outer.copy(alpha = (0.22f * safeGlow).coerceIn(0f, 0.56f)),
              Color.Transparent,
            ),
          center = center2,
          radius = maxDim * 0.66f,
        ),
      radius = maxDim * 0.66f,
      center = center2,
    )

    val center3 =
      Offset(
        x = w * (0.16f + 0.14f * kotlin.math.sin(phase + 2.6f)),
        y = h * (0.58f + 0.07f * kotlin.math.cos(phase)),
      )
    drawCircle(
      brush =
        Brush.radialGradient(
          colors =
            listOf(
              lobe3.copy(alpha = (0.26f * safeGlow).coerceIn(0f, 0.72f)),
              lobe3Outer.copy(alpha = (0.14f * safeGlow).coerceIn(0f, 0.48f)),
              Color.Transparent,
            ),
          center = center3,
          radius = maxDim * 0.52f,
        ),
      radius = maxDim * 0.52f,
      center = center3,
    )

    val center4 =
      Offset(
        x = w * (0.58f + 0.16f * kotlin.math.cos(phase + 3.8f)),
        y = h * (0.86f + 0.05f * kotlin.math.sin(phase * 1.1f)),
      )
    drawCircle(
      brush =
        Brush.radialGradient(
          colors =
            listOf(
              lobe4.copy(alpha = (0.34f * safeGlow).coerceIn(0f, 0.78f)),
              lobe4Outer.copy(alpha = (0.16f * safeGlow).coerceIn(0f, 0.48f)),
              Color.Transparent,
            ),
          center = center4,
          radius = maxDim * 0.56f,
        ),
      radius = maxDim * 0.56f,
      center = center4,
    )

    drawRect(
      brush =
        Brush.verticalGradient(
          colors =
            listOf(
              Color(0xFF020612).copy(alpha = 0.16f),
              Color.Transparent,
              Color.Transparent,
              Color(0xFF02050F).copy(alpha = 0.30f),
            ),
        ),
    )
  }
}

/**
 * True continuous iOS-style squircle Shape (approx. 23% corner radius) using smooth cubic Bezier
 * corner transitions so every app icon and folder shares an organic, uninterrupted silhouette.
 */
class IosSquircleShape(private val cornerFraction: Float = 0.23f) : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
  ): Outline {
    val w = size.width
    val h = size.height
    val minSide = minOf(w, h)
    // Continuous squircle extends tangents ~1.30x further along edges than a circular arc.
    val r = (minSide * cornerFraction).coerceIn(0f, minSide * 0.42f)
    val smooth = (r * 1.32f).coerceAtMost(minSide * 0.5f)
    val handle = r * 0.46f

    val path =
      Path().apply {
        moveTo(smooth, 0f)
        lineTo(w - smooth, 0f)
        cubicTo(w - handle, 0f, w, handle, w, smooth)
        lineTo(w, h - smooth)
        cubicTo(w, h - handle, w - handle, h, w - smooth, h)
        lineTo(smooth, h)
        cubicTo(handle, h, 0f, h - handle, 0f, h - smooth)
        lineTo(0f, smooth)
        cubicTo(0f, handle, handle, 0f, smooth, 0f)
        close()
      }
    return Outline.Generic(path)
  }
}

/** Shared zero-allocation continuous iOS-style squircle silhouette (23% corner radius). */
val DefaultIosSquircleShape: Shape = IosSquircleShape(cornerFraction = 0.23f)

/**
 * Built-in hardware-accelerated 3D Glass & Locked Squircle Icon Engine shell applied to every
 * installed system and user app icon across Home, Dock, Folders, App Library/Drawer, Search, and
 * Settings Preview.
 */
@Composable
fun StyledAppIconBadge(
  icon: ImageBitmap,
  size: Dp,
  modifier: Modifier = Modifier,
  packageName: String = "",
  label: String = "",
  iconStyleMode: IconStyleMode = MonoIconStyle,
  iconStyleLock: Boolean = MonoIconStyleLock,
  elevatedShadow: Boolean = true,
  liquidTouchState: LiquidTouchGlassState? = null,
) {
  val glass = MonoGlass
  val iconShape =
    if (iconStyleLock) DefaultIosSquircleShape
    else RoundedCornerShape((size * 0.23f).coerceIn(8.dp, 18.dp))

  val systemIconKind =
    remember(packageName, label) {
      IosSystemIconMapper.resolve(packageName = packageName, label = label)
    }

  // Cached GPU ColorFilters (zero bitmap re-allocation across 60/90/120Hz scrolling).
  val monoFilter =
    remember {
      val matrix =
        ColorMatrix().apply {
          setToSaturation(0f)
          val boost =
            ColorMatrix(
              floatArrayOf(
                1.22f, 0f, 0f, 0f, 20f,
                0f, 1.22f, 0f, 0f, 20f,
                0f, 0f, 1.22f, 0f, 20f,
                0f, 0f, 0f, 0.96f, 0f,
              ),
            )
          timesAssign(boost)
        }
      ColorFilter.colorMatrix(matrix)
    }

  val shellFill =
    when (iconStyleMode) {
      IconStyleMode.LIQUID_GLASS_COLOR -> Color(0xFF0E1522)
      IconStyleMode.FROSTED_DARK_MONO -> Color(0xFF10151E).copy(alpha = 0.94f)
      IconStyleMode.SYSTEM_ADAPTIVE -> Color(0xFF0E1522)
    }

  val rimBrush =
    when (iconStyleMode) {
      IconStyleMode.LIQUID_GLASS_COLOR ->
        Brush.linearGradient(
          0.0f to Color.White.copy(alpha = 0.78f),
          0.30f to Color(0xFFBDE8FF).copy(alpha = 0.34f),
          0.62f to Color.White.copy(alpha = 0.14f),
          1.0f to glass.accentViolet.copy(alpha = 0.42f),
        )
      IconStyleMode.FROSTED_DARK_MONO ->
        Brush.linearGradient(
          listOf(
            Color.White.copy(alpha = 0.46f),
            Color(0xFF94A3B8).copy(alpha = 0.24f),
            Color.White.copy(alpha = 0.14f),
          ),
        )
      IconStyleMode.SYSTEM_ADAPTIVE ->
        Brush.linearGradient(
          listOf(
            Color.White.copy(alpha = 0.56f),
            Color.White.copy(alpha = 0.12f),
          ),
        )
    }

  val borderWidth =
    when (iconStyleMode) {
      IconStyleMode.LIQUID_GLASS_COLOR -> if (size < 30.dp) 0.65.dp else 1.05.dp
      IconStyleMode.FROSTED_DARK_MONO -> if (size < 30.dp) 0.6.dp else 0.95.dp
      IconStyleMode.SYSTEM_ADAPTIVE -> 0.75.dp
    }

  Box(
    modifier =
      modifier
        .size(size)
        .shadow(
          elevation = if (elevatedShadow) 10.dp else 3.dp,
          shape = iconShape,
          clip = false,
          ambientColor = Color.Black.copy(alpha = 0.62f),
          spotColor =
            when (iconStyleMode) {
              IconStyleMode.LIQUID_GLASS_COLOR -> Color(0xFF0A1426).copy(alpha = 0.72f)
              IconStyleMode.FROSTED_DARK_MONO -> Color.Black.copy(alpha = 0.48f)
              IconStyleMode.SYSTEM_ADAPTIVE -> Color.Black.copy(alpha = 0.44f)
            },
        )
        .clip(iconShape)
        .background(shellFill)
        .drawWithCache {
          // Cache top-edge glossy specular rim brush & stroke geometry per icon size for zero-alloc 120Hz scroll.
          val insetX = widthInsetForRim(this.size.width)
          val hasRim = this.size.width > insetX * 2f
          val topY = 0.9.dp.toPx()
          val strokePx = if (size < 30.dp) 0.65.dp.toPx() else 1.15.dp.toPx()
          val specFactor = (glass.specularHighlightOpacity / 0.75f).coerceIn(0f, 1.35f)
          val rimGradient =
            if (hasRim && specFactor > 0.01f) {
              Brush.horizontalGradient(
                listOf(
                  Color.Transparent,
                  Color.White.copy(alpha = (0.68f * specFactor).coerceIn(0f, 0.94f)),
                  Color.White.copy(alpha = (0.90f * specFactor).coerceIn(0f, 1.0f)),
                  Color.White.copy(alpha = (0.68f * specFactor).coerceIn(0f, 0.94f)),
                  Color.Transparent,
                ),
                startX = insetX,
                endX = this.size.width - insetX,
              )
            } else {
              null
            }
          onDrawWithContent {
            drawContent()
            if (rimGradient != null) {
              drawLine(
                brush = rimGradient,
                start = Offset(insetX, topY),
                end = Offset(this.size.width - insetX, topY),
                strokeWidth = strokePx,
              )
            }
          }
        }
        .let { base ->
          if (liquidTouchState != null) {
            base.liquidTouchGlassOverlay(
              state = liquidTouchState,
              glass = glass,
              shape = iconShape,
            )
          } else {
            base
          }
        }
        .border(width = borderWidth, brush = rimBrush, shape = iconShape),
    contentAlignment = Alignment.Center,
  ) {
    if (systemIconKind != null) {
      // Built-in Full-Color 3D iOS Liquid Glass system app vector/canvas icon.
      IosSystemIconArtwork(
        kind = systemIconKind,
        modifier =
          Modifier.fillMaxSize().let { base ->
            if (iconStyleMode == IconStyleMode.FROSTED_DARK_MONO) {
              base.graphicsLayer { alpha = 0.92f }
            } else {
              base
            }
          },
      )
    } else {
      // Universal 3D Liquid Glass wrapper for third-party apps (full-bleed squircle, zero borders).
      val activeFilter =
        if (iconStyleMode == IconStyleMode.FROSTED_DARK_MONO) monoFilter else null
      val imgInset =
        if (iconStyleMode == IconStyleMode.FROSTED_DARK_MONO) (size * 0.08f).coerceAtLeast(1.5.dp)
        else 0.dp
      val bleed = if (imgInset > 0.dp) 1f else 1.04f
      val imgAlpha = if (iconStyleMode == IconStyleMode.FROSTED_DARK_MONO) 0.94f else 1f

      Image(
        bitmap = icon,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        colorFilter = activeFilter,
        modifier =
          Modifier.fillMaxSize()
            .padding(imgInset)
            .clip(if (imgInset > 0.dp) DefaultIosSquircleShape else iconShape)
            .let { base ->
              if (bleed != 1f || imgAlpha != 1f) {
                base.graphicsLayer {
                  scaleX = bleed
                  scaleY = bleed
                  alpha = imgAlpha
                }
              } else {
                base
              }
            },
      )
    }

    // Crisp 3D glossy top specular sheen & subtle lower bevel shading scaled by user preference.
    val iconSpecFactor = (glass.specularHighlightOpacity / 0.75f).coerceIn(0f, 1.35f)
    val topSheenAlpha =
      (when (iconStyleMode) {
        IconStyleMode.LIQUID_GLASS_COLOR -> 0.28f
        IconStyleMode.FROSTED_DARK_MONO -> 0.18f
        IconStyleMode.SYSTEM_ADAPTIVE -> 0.14f
      } * iconSpecFactor).coerceIn(0f, 0.56f)
    val bottomShadowAlpha =
      when (iconStyleMode) {
        IconStyleMode.LIQUID_GLASS_COLOR -> 0.12f
        IconStyleMode.FROSTED_DARK_MONO -> 0.22f
        IconStyleMode.SYSTEM_ADAPTIVE -> 0.08f
      }

    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              0.0f to Color.White.copy(alpha = topSheenAlpha),
              0.24f to Color.White.copy(alpha = topSheenAlpha * 0.26f),
              0.42f to Color.Transparent,
              0.82f to Color.Transparent,
              1.0f to Color.Black.copy(alpha = bottomShadowAlpha),
            ),
          ),
    )
  }
}

private fun widthInsetForRim(widthPx: Float): Float = (widthPx * 0.20f).coerceAtLeast(2f)

/**
 * Reusable app icon tile used in the Dock, pinned Home pages, and Smart App Drawer. Features
 * elastic spring press feedback, built-in 3D Glass Icon Engine styling, and haptic long-press.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherAppIconTile(
  app: AppEntry,
  iconSize: Dp,
  showLabel: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  modifier: Modifier = Modifier,
  inDock: Boolean = false,
  enableLongClick: Boolean = true,
  enableLiquidTouch: Boolean = false,
  labelColor: Color = Color.Unspecified,
  onBoundsChanged: ((Rect) -> Unit)? = null,
) {
  val glass = MonoGlass
  val haptics = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val isHovered by interactionSource.collectIsHoveredAsState()
  val liquidTouchState = if (enableLiquidTouch) rememberLiquidTouchGlassState() else null

  // Read State<Float> exclusively inside graphicsLayer so spring ticks never recompose the badge or label.
  val scaleState =
    animateFloatAsState(
      targetValue =
        when {
          isPressed -> 0.86f
          isHovered -> 1.07f
          else -> 1.0f
        },
      animationSpec = if (isPressed || !isHovered) MonoMotion.IconPressSpring else MonoMotion.IconHoverSpring,
      label = "app_icon_touch_scale",
    )
  val liftDpState =
    animateFloatAsState(
      targetValue =
        when {
          isPressed -> 1.5f
          isHovered -> -2.5f
          else -> 0f
        },
      animationSpec = if (isPressed || !isHovered) MonoMotion.IconPressSpring else MonoMotion.IconHoverSpring,
      label = "app_icon_touch_lift",
    )
  val alphaState =
    animateFloatAsState(
      targetValue = if (isPressed) 0.94f else 1.0f,
      animationSpec = MonoMotion.IconPressSpring,
      label = "app_icon_touch_alpha",
    )

  val clickIndication =
    if (enableLiquidTouch) null
    else ripple(bounded = false, color = glass.accentCyan.copy(alpha = 0.28f))

  Column(
    modifier =
      modifier
        .graphicsLayer {
          val s = scaleState.value
          scaleX = s
          scaleY = s
          translationY = liftDpState.value * density
          alpha = alphaState.value
        }
        .hoverable(interactionSource)
        .let { base ->
          if (enableLongClick) {
            base.combinedClickable(
              interactionSource = interactionSource,
              indication = clickIndication,
              onClick = onClick,
              onLongClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onLongClick()
              },
            )
          } else {
            base.clickable(
              interactionSource = interactionSource,
              indication = clickIndication,
              onClick = onClick,
            )
          }
        }
        .padding(vertical = if (inDock) 4.dp else 6.dp, horizontal = 4.dp)
        .semantics { contentDescription = app.label },
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    val notifCounts = LocalNotificationCounts.current
    val badgeConfig = LocalNotificationBadgeConfig.current
    val badgeCount = notifCounts[app.packageName] ?: 0
    Box(
      modifier =
        Modifier.onGloballyPositioned { coords ->
          onBoundsChanged?.invoke(coords.boundsInRoot())
        }
          .let { base ->
            if (liquidTouchState != null) {
              base
                .liquidTouchPointerObserver(liquidTouchState)
                .liquidTouchTiltTransform(
                  state = liquidTouchState,
                  scale = { 1f },
                  translationYDp = { 0f },
                )
                .liquidTouchOuterGlow(
                  state = liquidTouchState,
                  glass = glass,
                )
            } else {
              base
            }
          },
    ) {
      StyledAppIconBadge(
        icon = app.icon,
        size = iconSize,
        packageName = app.packageName,
        label = app.label,
        elevatedShadow = true,
        liquidTouchState = liquidTouchState,
      )
      AnimatedNotificationBadge(
        count = badgeCount,
        config = badgeConfig,
      )
    }

    if (showLabel) {
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = app.label,
        style = MaterialTheme.typography.labelMedium,
        color = if (labelColor != Color.Unspecified) labelColor else glass.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
    }
  }
}

val LocalNotificationCounts = staticCompositionLocalOf<Map<String, Int>> { emptyMap() }
val LocalNotificationBadgeStyle = staticCompositionLocalOf { NotificationBadgeStyle.COUNT }
