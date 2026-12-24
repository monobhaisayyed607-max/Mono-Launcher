package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
 * sheen, ambient depth shadow, and a frost-silver cyan-violet aurora hairline border.
 */
@Composable
fun LiquidGlassSurface(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(28.dp),
  elevated: Boolean = false,
  strongAuroraBorder: Boolean = true,
  shadowElevation: Dp = 14.dp,
  content: @Composable BoxScope.() -> Unit,
) {
  val glass = MonoGlass
  val fillColor = if (elevated) glass.glassElevatedFillColor else glass.glassFillColor
  val borderBrush = if (strongAuroraBorder) glass.auroraBorderBrush else glass.subtleFrostBorderBrush

  Box(
    modifier =
      modifier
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
          // Cache top specular highlight & bottom bevel brushes per card size for zero-alloc 120Hz scroll/paging.
          val insetX = (size.width * 0.12f).coerceAtMost(28.dp.toPx())
          val hasHighlight = size.width > insetX * 2f
          val topY = 0.85.dp.toPx()
          val bottomY = size.height - 0.85.dp.toPx()
          val topStrokePx = 1.dp.toPx()
          val bottomStrokePx = 0.9.dp.toPx()
          val specFactor = (glass.specularHighlightOpacity / 0.75f).coerceIn(0f, 1.35f)
          val topBrush =
            if (hasHighlight && specFactor > 0.01f) {
              Brush.horizontalGradient(
                colors =
                  listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = ((if (glass.isDark) 0.34f else 0.78f) * specFactor).coerceIn(0f, 0.92f)),
                    Color.White.copy(alpha = ((if (glass.isDark) 0.50f else 0.92f) * specFactor).coerceIn(0f, 0.98f)),
                    Color.White.copy(alpha = ((if (glass.isDark) 0.34f else 0.78f) * specFactor).coerceIn(0f, 0.92f)),
                    Color.Transparent,
                  ),
                startX = insetX,
                endX = size.width - insetX,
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
        .border(width = 1.dp, brush = borderBrush, shape = shape),
    content = content,
  )
}

/**
 * Smooth, deep aurora mesh gradient wallpaper rendered on the GPU via `Canvas` (rich dark navy,
 * royal blue, deep violet, and soft glowing cyan/indigo highlights) with gentle ambient drift so
 * every frosted glass card, Origin Island, Search pill, and Dock stays crisp and legible.
 */
@Composable
fun AmbientAuroraBackdrop(modifier: Modifier = Modifier) {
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

  val infinite = rememberInfiniteTransition(label = "home_aurora_mesh")
  val phase by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = (2.0 * kotlin.math.PI).toFloat(),
      animationSpec = infiniteRepeatable(tween(26000, easing = LinearEasing), RepeatMode.Restart),
      label = "home_aurora_phase",
    )

  Canvas(
    modifier =
      modifier
        .fillMaxSize()
        .background(Color(0xFF040814))
        .semantics { contentDescription = "Deep aurora mesh wallpaper" },
  ) {
    val w = size.width
    val h = size.height
    val maxDim = maxOf(w, h)

    // Seamless midnight navy -> royal indigo base with zero harsh split seams.
    drawRect(
      brush =
        Brush.verticalGradient(
          colors =
            listOf(
              Color(0xFF050B1F),
              Color(0xFF07102B),
              Color(0xFF0A0C24),
              Color(0xFF040713),
            ),
        ),
    )

    // Top-left royal blue aurora wash illuminating Origin Island & top widgets.
    val royalCenter =
      Offset(
        x = w * (0.20f + 0.12f * kotlin.math.cos(phase)),
        y = h * (0.16f + 0.08f * kotlin.math.sin(phase * 0.9f)),
      )
    drawCircle(
      brush =
        Brush.radialGradient(
          colors =
            listOf(
              Color(0xFF1A4FC2).copy(alpha = 0.44f),
              Color(0xFF0F2C73).copy(alpha = 0.22f),
              Color.Transparent,
            ),
          center = royalCenter,
          radius = maxDim * 0.68f,
        ),
      radius = maxDim * 0.68f,
      center = royalCenter,
    )

    // Mid-right deep violet nebula glow giving frosted squircle glass icons rich depth.
    val violetCenter =
      Offset(
        x = w * (0.82f + 0.10f * kotlin.math.sin(phase + 1.4f)),
        y = h * (0.38f + 0.10f * kotlin.math.cos(phase * 0.8f)),
      )
    drawCircle(
      brush =
        Brush.radialGradient(
          colors =
            listOf(
              Color(0xFF5B21B6).copy(alpha = 0.46f),
              Color(0xFF3B157A).copy(alpha = 0.22f),
              Color.Transparent,
            ),
          center = violetCenter,
          radius = maxDim * 0.66f,
        ),
      radius = maxDim * 0.66f,
      center = violetCenter,
    )

    // Soft electric cyan accent bloom behind middle-left icon grid.
    val cyanCenter =
      Offset(
        x = w * (0.16f + 0.14f * kotlin.math.sin(phase + 2.6f)),
        y = h * (0.58f + 0.07f * kotlin.math.cos(phase)),
      )
    drawCircle(
      brush =
        Brush.radialGradient(
          colors =
            listOf(
              Color(0xFF06B6D4).copy(alpha = 0.24f),
              Color(0xFF1D4ED8).copy(alpha = 0.12f),
              Color.Transparent,
            ),
          center = cyanCenter,
          radius = maxDim * 0.52f,
        ),
      radius = maxDim * 0.52f,
      center = cyanCenter,
    )

    // Lower luminous indigo/magenta halo cradling the frosted Search pill & Dock.
    val dockHaloCenter =
      Offset(
        x = w * (0.58f + 0.16f * kotlin.math.cos(phase + 3.8f)),
        y = h * (0.86f + 0.05f * kotlin.math.sin(phase * 1.1f)),
      )
    drawCircle(
      brush =
        Brush.radialGradient(
          colors =
            listOf(
              Color(0xFF6D28D9).copy(alpha = 0.34f),
              Color(0xFF0EA5E9).copy(alpha = 0.16f),
              Color.Transparent,
            ),
          center = dockHaloCenter,
          radius = maxDim * 0.56f,
        ),
      radius = maxDim * 0.56f,
      center = dockHaloCenter,
    )

    // Subtle upper specular veil & lower vignette for crisp label legibility.
    drawRect(
      brush =
        Brush.verticalGradient(
          colors =
            listOf(
              Color(0xFF020612).copy(alpha = 0.18f),
              Color.Transparent,
              Color.Transparent,
              Color(0xFF02050F).copy(alpha = 0.34f),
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
