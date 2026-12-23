package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppEntry
import com.example.model.IconStyleMode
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
        .drawWithContent {
          drawContent()
          // Razor-thin top specular highlight + subtle bottom glass bevel simulating 3D refraction.
          val insetX = (size.width * 0.12f).coerceAtMost(28.dp.toPx())
          if (size.width > insetX * 2f) {
            val topY = 0.85.dp.toPx()
            drawLine(
              brush =
                Brush.horizontalGradient(
                  colors =
                    listOf(
                      Color.Transparent,
                      Color.White.copy(alpha = if (glass.isDark) 0.52f else 0.78f),
                      Color.White.copy(alpha = if (glass.isDark) 0.72f else 0.92f),
                      Color.White.copy(alpha = if (glass.isDark) 0.52f else 0.78f),
                      Color.Transparent,
                    ),
                  startX = insetX,
                  endX = size.width - insetX,
                ),
              start = Offset(insetX, topY),
              end = Offset(size.width - insetX, topY),
              strokeWidth = 1.1.dp.toPx(),
            )
            if (glass.isDark) {
              val bottomY = size.height - 0.85.dp.toPx()
              drawLine(
                brush =
                  Brush.horizontalGradient(
                    colors =
                      listOf(
                        Color.Transparent,
                        glass.accentCyan.copy(alpha = 0.24f),
                        glass.accentViolet.copy(alpha = 0.24f),
                        Color.Transparent,
                      ),
                    startX = insetX,
                    endX = size.width - insetX,
                  ),
                start = Offset(insetX, bottomY),
                end = Offset(size.width - insetX, bottomY),
                strokeWidth = 0.9.dp.toPx(),
              )
            }
          }
        }
        .border(width = 1.dp, brush = borderBrush, shape = shape),
    content = content,
  )
}

/**
 * Subtle ambient aurora wallpaper drawn only when the user enables "Ambient Aurora" backdrop mode
 * (leaving the real Android system wallpaper fully transparent by default).
 */
@Composable
fun AmbientAuroraBackdrop(modifier: Modifier = Modifier) {
  val glass = MonoGlass
  val imageRes = if (glass.isDark) R.drawable.img_aurora_dark_1797954941718 else R.drawable.img_aurora_light_clean_1797954964169
  Box(modifier = modifier.fillMaxSize()) {
    Image(
      painter = painterResource(id = imageRes),
      contentDescription = stringResource(R.string.cd_aurora_backdrop),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    // Gentle atmospheric scrim for crisp contrast on clock numerals and frosted borders.
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors =
                if (glass.isDark) {
                  listOf(
                    Color(0xFF050811).copy(alpha = 0.24f),
                    Color.Transparent,
                    Color(0xFF050811).copy(alpha = 0.34f),
                  )
                } else {
                  listOf(
                    Color.White.copy(alpha = 0.16f),
                    Color.Transparent,
                    Color(0xFFDCE7F7).copy(alpha = 0.22f),
                  )
                },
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
        .graphicsLayer {}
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
        .drawWithContent {
          drawContent()
          // Razor-sharp top-edge glossy specular rim simulating curved 3D Liquid Glass.
          val insetX = widthInsetForRim(this.size.width)
          if (this.size.width > insetX * 2f) {
            val topY = 0.9.dp.toPx()
            drawLine(
              brush =
                Brush.horizontalGradient(
                  listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.68f),
                    Color.White.copy(alpha = 0.90f),
                    Color.White.copy(alpha = 0.68f),
                    Color.Transparent,
                  ),
                  startX = insetX,
                  endX = this.size.width - insetX,
                ),
              start = Offset(insetX, topY),
              end = Offset(this.size.width - insetX, topY),
              strokeWidth = if (size < 30.dp) 0.65.dp.toPx() else 1.15.dp.toPx(),
            )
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
          Modifier.fillMaxSize()
            .graphicsLayer {
              if (iconStyleMode == IconStyleMode.FROSTED_DARK_MONO) {
                alpha = 0.92f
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

      Image(
        bitmap = icon,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        colorFilter = activeFilter,
        modifier =
          Modifier.fillMaxSize()
            .padding(imgInset)
            .clip(if (imgInset > 0.dp) DefaultIosSquircleShape else iconShape)
            .graphicsLayer {
              // Subtle optical crop prevents any microscopic outer OEM edge seam from showing.
              val bleed = if (imgInset > 0.dp) 1f else 1.04f
              scaleX = bleed
              scaleY = bleed
              alpha = if (iconStyleMode == IconStyleMode.FROSTED_DARK_MONO) 0.94f else 1f
            },
      )
    }

    // Crisp 3D glossy top specular sheen & subtle lower bevel shading.
    val topSheenAlpha =
      when (iconStyleMode) {
        IconStyleMode.LIQUID_GLASS_COLOR -> 0.28f
        IconStyleMode.FROSTED_DARK_MONO -> 0.18f
        IconStyleMode.SYSTEM_ADAPTIVE -> 0.14f
      }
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
  labelColor: Color = Color.Unspecified,
  onBoundsChanged: ((Rect) -> Unit)? = null,
) {
  val glass = MonoGlass
  val haptics = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.88f else 1.0f,
      animationSpec = MonoMotion.MicroSpring,
      label = "app_icon_press_scale",
    )

  Column(
    modifier =
      modifier
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .clip(RoundedCornerShape(18.dp))
        .let { base ->
          if (enableLongClick) {
            base.combinedClickable(
              interactionSource = interactionSource,
              indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.35f)),
              onClick = onClick,
              onLongClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onLongClick()
              },
            )
          } else {
            base.clickable(
              interactionSource = interactionSource,
              indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.35f)),
              onClick = onClick,
            )
          }
        }
        .padding(vertical = if (inDock) 4.dp else 6.dp, horizontal = 4.dp)
        .semantics { contentDescription = app.label },
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    StyledAppIconBadge(
      icon = app.icon,
      size = iconSize,
      packageName = app.packageName,
      label = app.label,
      elevatedShadow = true,
      modifier =
        Modifier.onGloballyPositioned { coords ->
          onBoundsChanged?.invoke(coords.boundsInRoot())
        },
    )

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
