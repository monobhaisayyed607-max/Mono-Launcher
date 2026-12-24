package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import com.example.model.AuroraPreset
import com.example.ui.components.AuroraDynamicControlsCard
import com.example.ui.components.AuroraPresetGrid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.model.BackdropMode
import com.example.model.IconStyleMode
import com.example.model.LauncherUiState
import com.example.model.ThemeMode
import com.example.model.WeatherPlacement
import com.example.model.WeatherWidgetSize
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MonoMotion
import com.example.ui.components.StyledAppIconBadge
import com.example.ui.theme.MonoGlass
import kotlin.math.roundToInt

/**
 * Spring pop-up frosted translucent Control Sheet for rapid Light/Dark/Auto glass toggles,
 * backdrop selection, frost sliders, and instant entry into the Glass Widget Picker.
 */
@Composable
fun ControlSheetOverlay(
  visible: Boolean,
  uiState: LauncherUiState,
  onDismiss: () -> Unit,
  onSelectThemeMode: (ThemeMode) -> Unit,
  onSelectBackdropMode: (BackdropMode) -> Unit,
  onGlassOpacityChange: (Float) -> Unit,
  onBlurIntensityChange: (Float) -> Unit,
  onOpenWidgets: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  val glass = MonoGlass
  val settings = uiState.settings

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(animationSpec = MonoMotion.SheetSpring),
    exit = fadeOut(animationSpec = MonoMotion.SheetSpring),
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(glass.overlayScrimColor.copy(alpha = (glass.overlayScrimColor.alpha * 0.78f).coerceIn(0.24f, 0.64f)))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
          )
          .testTag("control_sheet_overlay"),
      contentAlignment = Alignment.BottomCenter,
    ) {
      LiquidGlassSurface(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 520.dp)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .animateEnterExit(
              enter =
                slideInVertically(
                  initialOffsetY = { (it * 0.65f).toInt() },
                  animationSpec = MonoMotion.SheetSlideSpring,
                ) + scaleIn(initialScale = 0.94f, animationSpec = MonoMotion.SheetSpring),
              exit =
                slideOutVertically(
                  targetOffsetY = { (it * 0.55f).toInt() },
                  animationSpec = MonoMotion.SheetSlideSpring,
                ) + scaleOut(targetScale = 0.96f, animationSpec = MonoMotion.SheetSpring),
            )
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {},
            ),
        shape = RoundedCornerShape(32.dp),
        elevated = true,
        strongAuroraBorder = true,
        shadowElevation = 24.dp,
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
          // Header
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.size(36.dp)
                  .clip(CircleShape)
                  .background(
                    Brush.linearGradient(
                      listOf(glass.accentCyan.copy(alpha = 0.28f), glass.accentViolet.copy(alpha = 0.26f)),
                    ),
                  )
                  .border(0.75.dp, glass.auroraBorderBrush, CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = null,
                tint = glass.textPrimary,
                modifier = Modifier.size(18.dp),
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.control_sheet_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = glass.textPrimary,
              )
              Text(
                text = stringResource(R.string.control_sheet_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.size(48.dp).testTag("control_sheet_close_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.cd_close_drawer),
                tint = glass.textSecondary,
                modifier = Modifier.size(20.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Backdrop toggle pills.
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SheetTogglePill(
              icon = Icons.Rounded.Wallpaper,
              label = stringResource(R.string.settings_backdrop_system),
              selected = settings.backdropMode == BackdropMode.SYSTEM_WALLPAPER,
              onClick = { onSelectBackdropMode(BackdropMode.SYSTEM_WALLPAPER) },
              modifier = Modifier.weight(1f).testTag("control_backdrop_system"),
            )
            SheetTogglePill(
              icon = Icons.Outlined.AutoAwesome,
              label = stringResource(R.string.settings_backdrop_ambient),
              selected = settings.backdropMode == BackdropMode.AMBIENT_AURORA,
              onClick = { onSelectBackdropMode(BackdropMode.AMBIENT_AURORA) },
              modifier = Modifier.weight(1f).testTag("control_backdrop_ambient"),
            )
          }

          Spacer(modifier = Modifier.height(14.dp))
          HorizontalDivider(color = glass.dividerColor, thickness = 0.75.dp)
          Spacer(modifier = Modifier.height(12.dp))

          // Compact live sliders.
          CompactSheetSlider(
            label = stringResource(R.string.settings_glass_transparency_label),
            valueText = "${(settings.glassOpacity * 100).roundToInt()}%",
            value = settings.glassOpacity,
            valueRange = 0.10f..0.58f,
            onValueChange = onGlassOpacityChange,
          )
          CompactSheetSlider(
            label = stringResource(R.string.settings_glass_blur_label),
            valueText = "${(settings.blurIntensity * 100).roundToInt()}%",
            value = settings.blurIntensity,
            valueRange = 0.0f..1.0f,
            onValueChange = onBlurIntensityChange,
          )

          Spacer(modifier = Modifier.height(10.dp))
          HorizontalDivider(color = glass.dividerColor, thickness = 0.75.dp)
          Spacer(modifier = Modifier.height(6.dp))

          SheetActionRow(
            icon = Icons.Outlined.Widgets,
            label = stringResource(R.string.control_sheet_widgets_button),
            onClick = onOpenWidgets,
            testTag = "control_open_widgets_button",
          )
          SheetActionRow(
            icon = Icons.Outlined.Settings,
            label = stringResource(R.string.control_sheet_all_settings_button),
            onClick = onOpenSettings,
            testTag = "control_open_settings_button",
          )
        }
      }
    }
  }
}

/**
 * Spring pop-up frosted translucent Glass Widget Picker letting users toggle real Hero Home
 * widgets live with zero fake data.
 */
@Composable
fun WidgetPickerOverlay(
  visible: Boolean,
  uiState: LauncherUiState,
  onDismiss: () -> Unit,
  onToggleClock: (Boolean) -> Unit,
  onToggleBattery: (Boolean) -> Unit,
  onToggleQuickStats: (Boolean) -> Unit,
  onToggleHealth: (Boolean) -> Unit,
  onToggleMusic: (Boolean) -> Unit,
  onSelectWeatherPlacement: (WeatherPlacement) -> Unit,
  onSelectWeatherSize: (WeatherWidgetSize) -> Unit,
) {
  val glass = MonoGlass
  val settings = uiState.settings

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(animationSpec = MonoMotion.SheetSpring),
    exit = fadeOut(animationSpec = MonoMotion.SheetSpring),
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(glass.overlayScrimColor.copy(alpha = (glass.overlayScrimColor.alpha * 0.78f).coerceIn(0.24f, 0.64f)))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
          )
          .testTag("widget_picker_overlay"),
      contentAlignment = Alignment.BottomCenter,
    ) {
      LiquidGlassSurface(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 520.dp)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .animateEnterExit(
              enter =
                slideInVertically(
                  initialOffsetY = { (it * 0.65f).toInt() },
                  animationSpec = MonoMotion.SheetSlideSpring,
                ) + scaleIn(initialScale = 0.94f, animationSpec = MonoMotion.SheetSpring),
              exit =
                slideOutVertically(
                  targetOffsetY = { (it * 0.55f).toInt() },
                  animationSpec = MonoMotion.SheetSlideSpring,
                ) + scaleOut(targetScale = 0.96f, animationSpec = MonoMotion.SheetSpring),
            )
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {},
            ),
        shape = RoundedCornerShape(32.dp),
        elevated = true,
        strongAuroraBorder = true,
        shadowElevation = 24.dp,
      ) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.size(36.dp)
                  .clip(CircleShape)
                  .background(
                    Brush.linearGradient(
                      listOf(glass.accentCyan.copy(alpha = 0.28f), glass.accentViolet.copy(alpha = 0.26f)),
                    ),
                  )
                  .border(0.75.dp, glass.auroraBorderBrush, CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Outlined.Widgets,
                contentDescription = null,
                tint = glass.textPrimary,
                modifier = Modifier.size(18.dp),
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.widget_picker_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = glass.textPrimary,
              )
              Text(
                text = stringResource(R.string.widget_picker_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textSecondary,
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Weather widget toggle + size pills inside picker.
          WidgetToggleRow(
            icon = Icons.Rounded.WbSunny,
            title = stringResource(R.string.widget_weather_title),
            subtitle = stringResource(R.string.widget_weather_subtitle),
            checked = settings.weatherPlacement != WeatherPlacement.HIDDEN,
            onCheckedChange = { enabled ->
              onSelectWeatherPlacement(if (enabled) WeatherPlacement.HERO else WeatherPlacement.HIDDEN)
            },
            testTag = "widget_toggle_weather",
          )
          if (settings.weatherPlacement != WeatherPlacement.HIDDEN) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              SheetTogglePill(
                icon = Icons.Rounded.WbSunny,
                label = stringResource(R.string.widget_weather_compact),
                selected = settings.weatherWidgetSize == WeatherWidgetSize.COMPACT,
                onClick = { onSelectWeatherSize(WeatherWidgetSize.COMPACT) },
                modifier = Modifier.weight(1f),
              )
              SheetTogglePill(
                icon = Icons.Rounded.WbSunny,
                label = stringResource(R.string.widget_weather_wide),
                selected = settings.weatherWidgetSize == WeatherWidgetSize.WIDE,
                onClick = { onSelectWeatherSize(WeatherWidgetSize.WIDE) },
                modifier = Modifier.weight(1f),
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
          WidgetToggleRow(
            icon = Icons.Rounded.Schedule,
            title = stringResource(R.string.widget_clock_title),
            subtitle = stringResource(R.string.widget_clock_subtitle),
            checked = settings.showClockWidget,
            onCheckedChange = onToggleClock,
            testTag = "widget_toggle_clock",
          )
          Spacer(modifier = Modifier.height(10.dp))
          WidgetToggleRow(
            icon = Icons.Rounded.BatteryChargingFull,
            title = stringResource(R.string.widget_battery_title),
            subtitle = stringResource(R.string.widget_battery_subtitle),
            checked = settings.showBatteryWidget,
            onCheckedChange = onToggleBattery,
            testTag = "widget_toggle_battery",
          )
          Spacer(modifier = Modifier.height(10.dp))
          WidgetToggleRow(
            icon = Icons.Outlined.DirectionsWalk,
            title = stringResource(R.string.widget_health_title),
            subtitle = stringResource(R.string.widget_health_subtitle),
            checked = settings.showHealthWidget,
            onCheckedChange = onToggleHealth,
            testTag = "widget_toggle_health",
          )
          Spacer(modifier = Modifier.height(10.dp))
          WidgetToggleRow(
            icon = Icons.Outlined.GraphicEq,
            title = stringResource(R.string.widget_music_title),
            subtitle = stringResource(R.string.widget_music_subtitle),
            checked = settings.showMusicWidget,
            onCheckedChange = onToggleMusic,
            testTag = "widget_toggle_music",
          )
          Spacer(modifier = Modifier.height(10.dp))
          WidgetToggleRow(
            icon = Icons.Outlined.AutoAwesome,
            title = stringResource(R.string.widget_quick_stats_title),
            subtitle = stringResource(R.string.widget_quick_stats_subtitle),
            checked = settings.showQuickStatsWidget,
            onCheckedChange = onToggleQuickStats,
            testTag = "widget_toggle_quick_stats",
          )

          Spacer(modifier = Modifier.height(16.dp))
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                  Brush.linearGradient(
                    listOf(glass.accentCyan.copy(alpha = 0.30f), glass.accentViolet.copy(alpha = 0.28f)),
                  ),
                )
                .border(1.dp, glass.auroraBorderBrush, RoundedCornerShape(20.dp))
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.28f)),
                  onClick = onDismiss,
                )
                .padding(vertical = 13.dp)
                .testTag("widget_picker_done_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(R.string.widget_done_button),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              color = glass.textPrimary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SheetTogglePill(
  icon: ImageVector,
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val bgBrush =
    if (selected) {
      Brush.linearGradient(
        listOf(glass.accentCyan.copy(alpha = 0.28f), glass.accentViolet.copy(alpha = 0.24f)),
      )
    } else {
      val muted =
        if (glass.isDark) Color.White.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.45f)
      Brush.linearGradient(listOf(muted, muted))
    }

  Row(
    modifier =
      modifier
        .height(48.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(bgBrush)
        .border(
          width = if (selected) 1.dp else 0.75.dp,
          brush = if (selected) glass.auroraBorderBrush else glass.subtleFrostBorderBrush,
          shape = RoundedCornerShape(16.dp),
        )
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.24f)),
          onClick = onClick,
        )
        .padding(horizontal = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = if (selected) glass.textPrimary else glass.textSecondary,
      modifier = Modifier.size(16.dp),
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
      color = if (selected) glass.textPrimary else glass.textSecondary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun CompactSheetSlider(
  label: String,
  valueText: String,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
) {
  val glass = MonoGlass
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = glass.textPrimary,
      )
      Text(
        text = valueText,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = glass.accentCyan,
      )
    }
    Slider(
      value = value,
      onValueChange = onValueChange,
      valueRange = valueRange,
      colors =
        SliderDefaults.colors(
          thumbColor = glass.textPrimary,
          activeTrackColor = glass.accentCyan,
          inactiveTrackColor = glass.dividerColor,
        ),
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

@Composable
private fun SheetActionRow(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
  testTag: String,
) {
  val glass = MonoGlass
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .height(48.dp)
        .clip(RoundedCornerShape(16.dp))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.22f)),
          onClick = onClick,
        )
        .padding(horizontal = 8.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = glass.accentCyan,
      modifier = Modifier.size(20.dp),
    )
    Spacer(modifier = Modifier.width(12.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
      color = glass.textPrimary,
      modifier = Modifier.weight(1f),
    )
    Icon(
      imageVector = Icons.Rounded.ChevronRight,
      contentDescription = null,
      tint = glass.textMuted,
      modifier = Modifier.size(20.dp),
    )
  }
}

@Composable
private fun WidgetToggleRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  val glass = MonoGlass
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(
          if (glass.isDark) Color.White.copy(alpha = 0.07f) else Color.White.copy(alpha = 0.52f),
        )
        .border(0.75.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(20.dp))
        .clickable { onCheckedChange(!checked) }
        .padding(horizontal = 14.dp, vertical = 12.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = if (checked) glass.accentCyan else glass.textSecondary,
      modifier = Modifier.size(22.dp),
    )
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = glass.textPrimary,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = glass.textSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors =
        SwitchDefaults.colors(
          checkedThumbColor = Color.White,
          checkedTrackColor = glass.accentCyan,
          uncheckedThumbColor = glass.textSecondary,
          uncheckedTrackColor = glass.dividerColor,
        ),
    )
  }
}

/**
 * Inline frosted Wallpapers sheet launched from Home Screen Edit Mode toolbar.
 * Lets users switch between Dark Aurora, Light Crystal, Live System Wallpaper, or launch Android's
 * system wallpaper chooser directly.
 */
@Composable
fun WallpapersSheetOverlay(
  visible: Boolean,
  uiState: LauncherUiState,
  onDismiss: () -> Unit,
  onSelectBackdropAndTheme: (BackdropMode, ThemeMode?) -> Unit,
  onSelectAuroraPreset: (AuroraPreset) -> Unit,
  onAuroraSpeedChange: (Float) -> Unit,
  onAuroraGlowIntensityChange: (Float) -> Unit,
  onBlurIntensityChange: (Float) -> Unit,
  onResetAurora: () -> Unit,
  onOpenSystemWallpaperPicker: () -> Unit,
) {
  val glass = MonoGlass
  val settings = uiState.settings
  val isAuroraActive = settings.backdropMode == BackdropMode.AMBIENT_AURORA

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(animationSpec = MonoMotion.SheetSpring),
    exit = fadeOut(animationSpec = MonoMotion.SheetSpring),
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          // Light scrim keeps the live aurora mesh wallpaper clearly visible while adjusting presets & sliders.
          .background(glass.overlayScrimColor.copy(alpha = 0.28f))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
          )
          .testTag("wallpapers_sheet_overlay"),
      contentAlignment = Alignment.BottomCenter,
    ) {
      LiquidGlassSurface(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 520.dp)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .heightIn(max = 610.dp)
            .animateEnterExit(
              enter =
                slideInVertically(
                  initialOffsetY = { (it * 0.65f).toInt() },
                  animationSpec = MonoMotion.SheetSlideSpring,
                ) + scaleIn(initialScale = 0.94f, animationSpec = MonoMotion.SheetSpring),
              exit =
                slideOutVertically(
                  targetOffsetY = { (it * 0.55f).toInt() },
                  animationSpec = MonoMotion.SheetSlideSpring,
                ) + scaleOut(targetScale = 0.96f, animationSpec = MonoMotion.SheetSpring),
            )
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {},
            ),
        shape = RoundedCornerShape(32.dp),
        elevated = true,
        strongAuroraBorder = true,
        shadowElevation = 24.dp,
      ) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 18.dp, vertical = 16.dp),
        ) {
          // Header with Reset pill and 48dp Close button.
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.size(38.dp)
                  .clip(RoundedCornerShape(13.dp))
                  .background(settings.auroraPreset.accentColor.copy(alpha = 0.22f))
                  .border(0.8.dp, settings.auroraPreset.accentColor.copy(alpha = 0.55f), RoundedCornerShape(13.dp)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Wallpaper,
                contentDescription = null,
                tint = settings.auroraPreset.accentColor,
                modifier = Modifier.size(20.dp),
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.wallpapers_sheet_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = glass.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = stringResource(R.string.wallpapers_sheet_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = glass.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(CircleShape)
                  .background(Color.White.copy(alpha = 0.12f))
                  .border(0.8.dp, glass.subtleFrostBorderBrush, CircleShape)
                  .clickable(onClick = onResetAurora)
                  .padding(horizontal = 11.dp, vertical = 6.dp)
                  .testTag("wallpaper_reset_aurora"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(R.string.wallpapers_reset),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = glass.textPrimary,
              )
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.cd_close_drawer),
                tint = glass.textSecondary,
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // 6 Curated Animated Aurora Theme Swatches.
          Text(
            text = stringResource(R.string.wallpapers_section_themes),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = glass.textSecondary,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
          )
          AuroraPresetGrid(
            selectedPreset = settings.auroraPreset,
            isAuroraActive = isAuroraActive,
            glowIntensity = settings.auroraGlowIntensity,
            onSelectPreset = onSelectAuroraPreset,
          )

          Spacer(modifier = Modifier.height(14.dp))

          // Live Speed, Glow Intensity, and Backdrop Blur controls.
          Text(
            text = stringResource(R.string.wallpapers_section_controls),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = glass.textSecondary,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
          )
          AuroraDynamicControlsCard(
            speed = settings.auroraSpeed,
            glowIntensity = settings.auroraGlowIntensity,
            blurIntensity = settings.blurIntensity,
            onSpeedChange = onAuroraSpeedChange,
            onGlowIntensityChange = onAuroraGlowIntensityChange,
            onBlurIntensityChange = onBlurIntensityChange,
            accentColor = settings.auroraPreset.accentColor,
          )

          Spacer(modifier = Modifier.height(14.dp))

          // Live System Wallpaper toggle & Android chooser shortcut.
          Text(
            text = stringResource(R.string.wallpapers_section_system),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = glass.textSecondary,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
          )
          SheetTogglePill(
            icon = Icons.Rounded.Wallpaper,
            label = stringResource(R.string.wallpapers_system_live),
            selected = settings.backdropMode == BackdropMode.SYSTEM_WALLPAPER,
            onClick = { onSelectBackdropAndTheme(BackdropMode.SYSTEM_WALLPAPER, null) },
            modifier = Modifier.fillMaxWidth().testTag("wallpaper_system_live_toggle"),
          )

          Spacer(modifier = Modifier.height(10.dp))

          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                  Brush.linearGradient(
                    listOf(
                      settings.auroraPreset.accentColor.copy(alpha = 0.28f),
                      glass.accentViolet.copy(alpha = 0.26f),
                    ),
                  ),
                )
                .border(1.dp, glass.auroraBorderBrush, RoundedCornerShape(18.dp))
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.28f)),
                  onClick = onOpenSystemWallpaperPicker,
                )
                .testTag("wallpaper_open_system_picker"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(R.string.wallpapers_system_picker_button),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              color = glass.textPrimary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun WallpaperSwatchCard(
  imageRes: Int,
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  Box(
    modifier =
      modifier
        .height(112.dp)
        .clip(RoundedCornerShape(22.dp))
        .border(
          width = if (selected) 2.dp else 0.9.dp,
          brush = if (selected) glass.auroraBorderBrush else glass.subtleFrostBorderBrush,
          shape = RoundedCornerShape(22.dp),
        )
        .clickable(onClick = onClick),
  ) {
    Image(
      painter = painterResource(id = imageRes),
      contentDescription = label,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .fillMaxWidth()
          .background(Color.Black.copy(alpha = 0.42f))
          .padding(vertical = 6.dp, horizontal = 10.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = Color.White,
        maxLines = 1,
      )
    }
  }
}

/**
 * Inline frosted System Style sheet launched from Home Screen Edit Mode toolbar.
 * Houses Theme Mode (Light / Dark / Auto), built-in 3D Glass Icon Engine selector + live icon
 * preview, and Glass Transparency / Blur sliders.
 */
@Composable
fun SystemStyleSheetOverlay(
  visible: Boolean,
  uiState: LauncherUiState,
  onDismiss: () -> Unit,
  onSelectThemeMode: (ThemeMode) -> Unit,
  onSelectIconStyleMode: (IconStyleMode) -> Unit,
  onToggleIconStyleLock: (Boolean) -> Unit,
  onGlassOpacityChange: (Float) -> Unit,
  onBlurIntensityChange: (Float) -> Unit,
) {
  val glass = MonoGlass
  val settings = uiState.settings

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(animationSpec = MonoMotion.SheetSpring),
    exit = fadeOut(animationSpec = MonoMotion.SheetSpring),
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(glass.overlayScrimColor.copy(alpha = (glass.overlayScrimColor.alpha * 0.72f).coerceIn(0.22f, 0.62f)))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
          )
          .testTag("system_style_sheet_overlay"),
      contentAlignment = Alignment.BottomCenter,
    ) {
      LiquidGlassSurface(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 520.dp)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .animateEnterExit(
              enter =
                slideInVertically(
                  initialOffsetY = { (it * 0.65f).toInt() },
                  animationSpec = MonoMotion.SheetSlideSpring,
                ) + scaleIn(initialScale = 0.94f, animationSpec = MonoMotion.SheetSpring),
              exit =
                slideOutVertically(
                  targetOffsetY = { (it * 0.55f).toInt() },
                  animationSpec = MonoMotion.SheetSlideSpring,
                ) + scaleOut(targetScale = 0.96f, animationSpec = MonoMotion.SheetSpring),
            )
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {},
            ),
        shape = RoundedCornerShape(32.dp),
        elevated = true,
        strongAuroraBorder = true,
        shadowElevation = 24.dp,
      ) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Outlined.AutoAwesome,
              contentDescription = null,
              tint = glass.accentCyan,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.system_style_sheet_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = glass.textPrimary,
              )
              Text(
                text = stringResource(R.string.system_style_sheet_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.cd_close_drawer),
                tint = glass.textSecondary,
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))
          Text(
            text = stringResource(R.string.settings_icon_style_label),
            style = MaterialTheme.typography.labelLarge,
            color = glass.textPrimary,
          )
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SheetTogglePill(
              icon = Icons.Outlined.Layers,
              label = stringResource(R.string.settings_icon_style_glass_color),
              selected = settings.iconStyleMode == IconStyleMode.LIQUID_GLASS_COLOR,
              onClick = { onSelectIconStyleMode(IconStyleMode.LIQUID_GLASS_COLOR) },
              modifier = Modifier.weight(1f),
            )
            SheetTogglePill(
              icon = Icons.Outlined.Contrast,
              label = stringResource(R.string.settings_icon_style_frosted_mono),
              selected = settings.iconStyleMode == IconStyleMode.FROSTED_DARK_MONO,
              onClick = { onSelectIconStyleMode(IconStyleMode.FROSTED_DARK_MONO) },
              modifier = Modifier.weight(1f),
            )
            SheetTogglePill(
              icon = Icons.Outlined.Palette,
              label = stringResource(R.string.settings_icon_style_adaptive),
              selected = settings.iconStyleMode == IconStyleMode.SYSTEM_ADAPTIVE,
              onClick = { onSelectIconStyleMode(IconStyleMode.SYSTEM_ADAPTIVE) },
              modifier = Modifier.weight(1f),
            )
          }

          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                  if (settings.iconStyleLock) glass.accentCyan.copy(alpha = if (glass.isDark) 0.16f else 0.12f)
                  else if (glass.isDark) Color.White.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.44f),
                )
                .border(0.8.dp, if (settings.iconStyleLock) glass.auroraBorderBrush else glass.subtleFrostBorderBrush, RoundedCornerShape(16.dp))
                .clickable { onToggleIconStyleLock(!settings.iconStyleLock) }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = stringResource(R.string.settings_icon_lock_title),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              color = glass.textPrimary,
            )
            Text(
              text =
                stringResource(
                  if (settings.iconStyleLock) R.string.settings_icon_lock_on
                  else R.string.settings_icon_lock_off,
                ),
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = if (settings.iconStyleLock) glass.accentCyan else glass.textMuted,
            )
          }

          val previewApps = uiState.dockApps.ifEmpty { uiState.allApps }.take(4)
          if (previewApps.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(18.dp))
                  .background(
                    if (glass.isDark) Color.White.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.48f),
                  )
                  .border(0.75.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(18.dp))
                  .padding(vertical = 12.dp, horizontal = 10.dp),
              horizontalArrangement = Arrangement.SpaceEvenly,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              previewApps.forEach { app ->
                StyledAppIconBadge(
                  icon = app.icon,
                  size = 46.dp,
                  packageName = app.packageName,
                  label = app.label,
                  iconStyleMode = settings.iconStyleMode,
                  iconStyleLock = settings.iconStyleLock,
                  elevatedShadow = true,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))
          CompactSheetSlider(
            label = stringResource(R.string.settings_glass_transparency_label),
            valueText = "${(settings.glassOpacity * 100).roundToInt()}%",
            value = settings.glassOpacity,
            valueRange = 0.10f..0.58f,
            onValueChange = onGlassOpacityChange,
          )
          CompactSheetSlider(
            label = stringResource(R.string.settings_glass_blur_label),
            valueText = "${(settings.blurIntensity * 100).roundToInt()}%",
            value = settings.blurIntensity,
            valueRange = 0.0f..1.0f,
            onValueChange = onBlurIntensityChange,
          )
        }
      }
    }
  }
}
