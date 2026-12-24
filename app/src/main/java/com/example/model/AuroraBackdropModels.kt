package com.example.model

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.R

/**
 * Six curated animated Ambient Aurora mesh gradient themes for Mono Launcher's
 * Dark 3D Liquid Glass wallpaper engine. Zero bundled bitmaps — rendered on the GPU.
 */
@Immutable
enum class AuroraPreset(
  val key: String,
  @StringRes val labelRes: Int,
  val baseTop: Color,
  val baseUpperMid: Color,
  val baseLowerMid: Color,
  val baseBottom: Color,
  val lobe1: Color,
  val lobe1Outer: Color,
  val lobe2: Color,
  val lobe2Outer: Color,
  val lobe3: Color,
  val lobe3Outer: Color,
  val lobe4: Color,
  val lobe4Outer: Color,
  val accentColor: Color,
) {
  MIDNIGHT_AURORA(
    key = "midnight_aurora",
    labelRes = R.string.aurora_preset_midnight,
    baseTop = Color(0xFF050B1F),
    baseUpperMid = Color(0xFF07102B),
    baseLowerMid = Color(0xFF0A0C24),
    baseBottom = Color(0xFF040713),
    lobe1 = Color(0xFF1A4FC2),
    lobe1Outer = Color(0xFF0F2C73),
    lobe2 = Color(0xFF5B21B6),
    lobe2Outer = Color(0xFF3B157A),
    lobe3 = Color(0xFF06B6D4),
    lobe3Outer = Color(0xFF1D4ED8),
    lobe4 = Color(0xFF6D28D9),
    lobe4Outer = Color(0xFF0EA5E9),
    accentColor = Color(0xFF22D3EE),
  ),
  CYBER_VIOLET(
    key = "cyber_violet",
    labelRes = R.string.aurora_preset_cyber_violet,
    baseTop = Color(0xFF090418),
    baseUpperMid = Color(0xFF12082A),
    baseLowerMid = Color(0xFF0F0622),
    baseBottom = Color(0xFF050210),
    lobe1 = Color(0xFF7C3AED),
    lobe1Outer = Color(0xFF4C1D95),
    lobe2 = Color(0xFFC026D3),
    lobe2Outer = Color(0xFF701A75),
    lobe3 = Color(0xFF22D3EE),
    lobe3Outer = Color(0xFF4338CA),
    lobe4 = Color(0xFFA855F7),
    lobe4Outer = Color(0xFF312E81),
    accentColor = Color(0xFFD946EF),
  ),
  OCEAN_PRISM(
    key = "ocean_prism",
    labelRes = R.string.aurora_preset_ocean_prism,
    baseTop = Color(0xFF030B16),
    baseUpperMid = Color(0xFF051829),
    baseLowerMid = Color(0xFF041424),
    baseBottom = Color(0xFF020810),
    lobe1 = Color(0xFF0284C7),
    lobe1Outer = Color(0xFF075985),
    lobe2 = Color(0xFF0D9488),
    lobe2Outer = Color(0xFF115E59),
    lobe3 = Color(0xFF38BDF8),
    lobe3Outer = Color(0xFF0E7490),
    lobe4 = Color(0xFF2DD4BF),
    lobe4Outer = Color(0xFF0369A1),
    accentColor = Color(0xFF38BDF8),
  ),
  SOLAR_EMBER(
    key = "solar_ember",
    labelRes = R.string.aurora_preset_solar_ember,
    baseTop = Color(0xFF120612),
    baseUpperMid = Color(0xFF1E0B1A),
    baseLowerMid = Color(0xFF170814),
    baseBottom = Color(0xFF0B040A),
    lobe1 = Color(0xFFEA580C),
    lobe1Outer = Color(0xFF9A3412),
    lobe2 = Color(0xFFBE185D),
    lobe2Outer = Color(0xFF6B21A8),
    lobe3 = Color(0xFFF59E0B),
    lobe3Outer = Color(0xFFC2410C),
    lobe4 = Color(0xFFE11D48),
    lobe4Outer = Color(0xFF7E22CE),
    accentColor = Color(0xFFFB923C),
  ),
  EMERALD_MIST(
    key = "emerald_mist",
    labelRes = R.string.aurora_preset_emerald_mist,
    baseTop = Color(0xFF030F10),
    baseUpperMid = Color(0xFF051C1C),
    baseLowerMid = Color(0xFF041718),
    baseBottom = Color(0xFF02090A),
    lobe1 = Color(0xFF059669),
    lobe1Outer = Color(0xFF065F46),
    lobe2 = Color(0xFF0891B2),
    lobe2Outer = Color(0xFF155E75),
    lobe3 = Color(0xFF34D399),
    lobe3Outer = Color(0xFF047857),
    lobe4 = Color(0xFF14B8A6),
    lobe4Outer = Color(0xFF0F766E),
    accentColor = Color(0xFF34D399),
  ),
  ROSE_NEBULA(
    key = "rose_nebula",
    labelRes = R.string.aurora_preset_rose_nebula,
    baseTop = Color(0xFF110514),
    baseUpperMid = Color(0xFF1C0A24),
    baseLowerMid = Color(0xFF14071B),
    baseBottom = Color(0xFF08030C),
    lobe1 = Color(0xFFDB2777),
    lobe1Outer = Color(0xFF831843),
    lobe2 = Color(0xFF7E22CE),
    lobe2Outer = Color(0xFF4C1D95),
    lobe3 = Color(0xFFF472B6),
    lobe3Outer = Color(0xFFA21CAF),
    lobe4 = Color(0xFFC084FC),
    lobe4Outer = Color(0xFFBE185D),
    accentColor = Color(0xFFF472B6),
  );

  companion object {
    const val DEFAULT_SPEED = 0.70f
    const val MIN_SPEED = 0.0f
    const val MAX_SPEED = 1.50f

    const val DEFAULT_GLOW_INTENSITY = 1.0f
    const val MIN_GLOW_INTENSITY = 0.35f
    const val MAX_GLOW_INTENSITY = 1.35f

    fun fromKey(key: String?): AuroraPreset =
      entries.firstOrNull { it.key == key } ?: MIDNIGHT_AURORA
  }
}
