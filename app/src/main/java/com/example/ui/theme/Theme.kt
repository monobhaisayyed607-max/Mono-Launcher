package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.model.IconStyleMode
import com.example.model.ThemeMode

private val DarkColorScheme =
  darkColorScheme(
    primary = AuroraCyanDark,
    onPrimary = Color(0xFF061621),
    secondary = AuroraVioletDark,
    onSecondary = Color(0xFF140D26),
    tertiary = AuroraFrostDark,
    background = Color.Transparent,
    onBackground = DarkInkPrimary,
    surface = DarkGlassElevated,
    onSurface = DarkInkPrimary,
    surfaceVariant = Color(0xFF1E2940),
    onSurfaceVariant = DarkInkSecondary,
    outline = Color(0xFF64748B),
    error = DestructiveRoseDark,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = AuroraCyanLight,
    onPrimary = Color(0xFFFFFFFF),
    secondary = AuroraVioletLight,
    onSecondary = Color(0xFFFFFFFF),
    tertiary = LightInkPrimary,
    background = Color.Transparent,
    onBackground = LightInkPrimary,
    surface = LightGlassElevated,
    onSurface = LightInkPrimary,
    surfaceVariant = Color(0xFFE3EAF7),
    onSurfaceVariant = LightInkSecondary,
    outline = Color(0xFF94A3B8),
    error = DestructiveRoseLight,
  )

/** Dynamic 3D Liquid Glass visual tokens driven by Theme Mode and user sliders. */
@Immutable
data class LiquidGlassTokens(
  val isDark: Boolean,
  val glassOpacity: Float,
  val blurIntensity: Float,
  val backdropOpacity: Float,
  val specularHighlightOpacity: Float,
  val glassFillColor: Color,
  val glassElevatedFillColor: Color,
  val overlayScrimColor: Color,
  val innerSheenBrush: Brush,
  val auroraBorderBrush: Brush,
  val subtleFrostBorderBrush: Brush,
  val accentCyan: Color,
  val accentViolet: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val textMuted: Color,
  val chargingColor: Color,
  val destructiveColor: Color,
  val shadowAmbient: Color,
  val shadowSpot: Color,
  val dividerColor: Color,
)

val LocalLiquidGlass =
  staticCompositionLocalOf {
    buildLiquidGlassTokens(
      isDark = true,
      glassOpacity = 0.24f,
      blurIntensity = 0.75f,
      backdropOpacity = 0.80f,
      specularHighlightOpacity = 0.75f,
    )
  }

val LocalIconStyleMode =
  staticCompositionLocalOf { IconStyleMode.LIQUID_GLASS_COLOR }

val LocalIconStyleLock =
  staticCompositionLocalOf { true }

val MonoGlass: LiquidGlassTokens
  @Composable @ReadOnlyComposable get() = LocalLiquidGlass.current

val MonoIconStyle: IconStyleMode
  @Composable @ReadOnlyComposable get() = LocalIconStyleMode.current

val MonoIconStyleLock: Boolean
  @Composable @ReadOnlyComposable get() = LocalIconStyleLock.current

private fun buildLiquidGlassTokens(
  isDark: Boolean,
  glassOpacity: Float,
  blurIntensity: Float,
  backdropOpacity: Float,
  specularHighlightOpacity: Float,
): LiquidGlassTokens {
  val clampedOpacity = glassOpacity.coerceIn(0.10f, 0.58f)
  val clampedBlur = blurIntensity.coerceIn(0.0f, 1.0f)
  val clampedBackdrop = backdropOpacity.coerceIn(0.40f, 0.95f)
  val clampedSpecular = specularHighlightOpacity.coerceIn(0.0f, 1.0f)
  // Scale specular highlights around default 0.75 (0.0 = matte, 0.75 = 1.0x baseline, 1.0 = ~1.33x crystal glint).
  val specFactor = clampedSpecular / 0.75f

  return if (isDark) {
    // Rich smoked charcoal 3D Liquid Glass driven directly by Backdrop Opacity, Live Blur, and Specular Highlight Opacity.
    val fillAlpha = (clampedBackdrop * 0.88f + clampedBlur * 0.08f).coerceIn(0.38f, 0.96f)
    val elevatedAlpha = (fillAlpha + 0.07f).coerceIn(0.45f, 0.97f)
    val scrimAlpha = (clampedBackdrop + clampedBlur * 0.06f).coerceIn(0.40f, 0.95f)
    LiquidGlassTokens(
      isDark = true,
      glassOpacity = clampedOpacity,
      blurIntensity = clampedBlur,
      backdropOpacity = clampedBackdrop,
      specularHighlightOpacity = clampedSpecular,
      glassFillColor = DarkGlassBase.copy(alpha = fillAlpha),
      glassElevatedFillColor = DarkGlassElevated.copy(alpha = elevatedAlpha),
      overlayScrimColor = DarkGlassOverlay.copy(alpha = scrimAlpha),
      innerSheenBrush =
        Brush.verticalGradient(
          0.0f to Color.White.copy(alpha = ((0.09f + clampedBlur * 0.02f) * specFactor).coerceIn(0f, 0.24f)),
          0.10f to Color.White.copy(alpha = (0.03f * specFactor).coerceIn(0f, 0.10f)),
          0.44f to Color.Transparent,
          0.78f to AuroraVioletDark.copy(alpha = (0.025f * specFactor).coerceIn(0f, 0.06f)),
          1.0f to Color.Black.copy(alpha = 0.24f),
        ),
      auroraBorderBrush =
        Brush.linearGradient(
          colors =
            listOf(
              Color.White.copy(alpha = (0.42f * specFactor).coerceIn(0.06f, 0.80f)),
              AuroraCyanDark.copy(alpha = (0.26f * specFactor).coerceIn(0.08f, 0.48f)),
              Color.White.copy(alpha = (0.14f * specFactor).coerceIn(0.04f, 0.34f)),
              AuroraVioletDark.copy(alpha = (0.24f * specFactor).coerceIn(0.08f, 0.46f)),
              Color.White.copy(alpha = (0.20f * specFactor).coerceIn(0.05f, 0.42f)),
            ),
        ),
      subtleFrostBorderBrush =
        Brush.linearGradient(
          colors =
            listOf(
              Color.White.copy(alpha = (0.30f * specFactor).coerceIn(0.05f, 0.62f)),
              AuroraCyanDark.copy(alpha = (0.16f * specFactor).coerceIn(0.05f, 0.32f)),
              Color.White.copy(alpha = (0.10f * specFactor).coerceIn(0.03f, 0.26f)),
              AuroraVioletDark.copy(alpha = (0.15f * specFactor).coerceIn(0.05f, 0.30f)),
            ),
        ),
      accentCyan = AuroraCyanDark,
      accentViolet = AuroraVioletDark,
      textPrimary = DarkInkPrimary,
      textSecondary = DarkInkSecondary,
      textMuted = DarkInkMuted,
      chargingColor = ChargingMintDark,
      destructiveColor = DestructiveRoseDark,
      shadowAmbient = Color.Black.copy(alpha = 0.66f),
      shadowSpot = Color.Black.copy(alpha = 0.48f),
      dividerColor = Color.White.copy(alpha = 0.13f),
    )
  } else {
    val fillAlpha = (clampedOpacity + 0.22f + clampedBlur * 0.18f).coerceIn(0.34f, 0.84f)
    val elevatedAlpha = (fillAlpha + 0.12f).coerceIn(0.50f, 0.92f)
    val scrimAlpha = (0.48f + clampedBlur * 0.30f).coerceIn(0.42f, 0.84f)
    LiquidGlassTokens(
      isDark = false,
      glassOpacity = clampedOpacity,
      blurIntensity = clampedBlur,
      backdropOpacity = clampedBackdrop,
      specularHighlightOpacity = clampedSpecular,
      glassFillColor = LightGlassBase.copy(alpha = fillAlpha),
      glassElevatedFillColor = LightGlassElevated.copy(alpha = elevatedAlpha),
      overlayScrimColor = LightGlassOverlay.copy(alpha = scrimAlpha),
      innerSheenBrush =
        Brush.verticalGradient(
          colors =
            listOf(
              Color.White.copy(alpha = 0.62f),
              Color.White.copy(alpha = 0.18f),
              Color.Transparent,
            ),
        ),
      auroraBorderBrush =
        Brush.linearGradient(
          colors =
            listOf(
              Color.White.copy(alpha = 0.92f),
              AuroraCyanLight.copy(alpha = 0.50f),
              Color.White.copy(alpha = 0.66f),
              AuroraVioletLight.copy(alpha = 0.44f),
            ),
        ),
      subtleFrostBorderBrush =
        Brush.linearGradient(
          colors =
            listOf(
              Color.White.copy(alpha = 0.78f),
              AuroraCyanLight.copy(alpha = 0.28f),
              AuroraVioletLight.copy(alpha = 0.24f),
            ),
        ),
      accentCyan = AuroraCyanLight,
      accentViolet = AuroraVioletLight,
      textPrimary = LightInkPrimary,
      textSecondary = LightInkSecondary,
      textMuted = LightInkMuted,
      chargingColor = ChargingMintLight,
      destructiveColor = DestructiveRoseLight,
      shadowAmbient = Color(0xFF1E293B).copy(alpha = 0.16f),
      shadowSpot = AuroraVioletLight.copy(alpha = 0.14f),
      dividerColor = Color(0xFF1E293B).copy(alpha = 0.10f),
    )
  }
}

@Composable
fun MonoLauncherTheme(
  themeMode: ThemeMode,
  glassOpacity: Float,
  blurIntensity: Float,
  backdropOpacity: Float = 0.80f,
  specularHighlightOpacity: Float = 0.75f,
  iconStyleMode: IconStyleMode = IconStyleMode.LIQUID_GLASS_COLOR,
  iconStyleLock: Boolean = true,
  content: @Composable () -> Unit,
) {
  // Dark 3D Liquid Glass is permanently locked as the active theme across all screens.
  val isDark = true

  val tokens =
    remember(isDark, glassOpacity, blurIntensity, backdropOpacity, specularHighlightOpacity) {
      buildLiquidGlassTokens(
        isDark = isDark,
        glassOpacity = glassOpacity,
        blurIntensity = blurIntensity,
        backdropOpacity = backdropOpacity,
        specularHighlightOpacity = specularHighlightOpacity,
      )
    }

  val colorScheme = if (isDark) DarkColorScheme else LightColorScheme

  CompositionLocalProvider(
    LocalLiquidGlass provides tokens,
    LocalIconStyleMode provides iconStyleMode,
    LocalIconStyleLock provides iconStyleLock,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = MonoLauncherTypography,
      content = content,
    )
  }
}
