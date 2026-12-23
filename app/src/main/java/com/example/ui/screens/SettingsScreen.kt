package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BuildCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.Palette
import com.example.R
import com.example.model.AppEntry
import com.example.model.BackdropMode
import com.example.model.GridPreset
import com.example.model.IconStyleMode
import com.example.model.LauncherUiState
import com.example.model.MonoCompanionApps
import com.example.model.ThemeMode
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MonoMotion
import com.example.ui.components.StyledAppIconBadge
import com.example.ui.theme.MonoGlass
import kotlin.math.roundToInt

/**
 * Launcher Settings screen styled in 3D Liquid Glass, offering Default Home Launcher setup,
 * Theme Mode (Light / Dark / Auto), Wallpaper Backdrop mode, live Glass Transparency & Blur
 * sliders, Grid Size (4x5 / 5x6), Icon Size slider, and About & More Apps links.
 */
@Composable
fun SettingsScreen(
  visible: Boolean,
  uiState: LauncherUiState,
  onClose: () -> Unit,
  onRequestDefaultLauncher: () -> Unit,
  onSelectThemeMode: (ThemeMode) -> Unit,
  onSelectBackdropMode: (BackdropMode) -> Unit,
  onSelectGridPreset: (GridPreset) -> Unit,
  onSelectIconStyleMode: (IconStyleMode) -> Unit,
  onToggleIconStyleLock: (Boolean) -> Unit,
  onIconSizeChange: (Float) -> Unit,
  onGlassOpacityChange: (Float) -> Unit,
  onBlurIntensityChange: (Float) -> Unit,
  onOpenCompanionApp: (packageName: String, displayName: String) -> Unit,
) {
  val glass = MonoGlass
  val settings = uiState.settings
  val context = LocalContext.current
  var showUpToDateDialog by remember { mutableStateOf(false) }

  AnimatedVisibility(
    visible = visible,
    enter =
      fadeIn(animationSpec = MonoMotion.AppSpring) +
        slideInHorizontally(
          initialOffsetX = { (it * 0.22f).toInt() },
          animationSpec = MonoMotion.SheetSlideSpring,
        ),
    exit =
      fadeOut(animationSpec = MonoMotion.AppSpring) +
        slideOutHorizontally(
          targetOffsetX = { (it * 0.22f).toInt() },
          animationSpec = MonoMotion.SheetSlideSpring,
        ),
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            if (glass.isDark) Color(0xFF090E1A)
            else Color(0xFFF3F7FE),
          )
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  glass.accentCyan.copy(alpha = if (glass.isDark) 0.14f else 0.10f),
                  Color.Transparent,
                  glass.accentViolet.copy(alpha = if (glass.isDark) 0.16f else 0.10f),
                ),
            ),
          )
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {},
          )
          .testTag("settings_screen"),
    ) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .widthIn(max = 640.dp)
            .align(Alignment.TopCenter),
      ) {
        // Header bar.
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          LiquidGlassSurface(
            shape = CircleShape,
            shadowElevation = 8.dp,
            strongAuroraBorder = true,
            modifier = Modifier.size(48.dp),
          ) {
            IconButton(
              onClick = onClose,
              modifier = Modifier.fillMaxSize().testTag("settings_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.cd_navigate_back),
                tint = glass.textPrimary,
                modifier = Modifier.size(22.dp),
              )
            }
          }
          Spacer(modifier = Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.settings_title),
              style = MaterialTheme.typography.headlineSmall,
              color = glass.textPrimary,
            )
            Text(
              text = stringResource(R.string.settings_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = glass.textSecondary,
            )
          }
        }

        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 76.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          // 1. Set as Default Launcher banner card.
          item(key = "default_launcher_card") {
            DefaultLauncherCard(
              isDefault = uiState.systemStatus.isDefaultLauncher,
              onRequestDefault = onRequestDefaultLauncher,
            )
          }

          // 2. Live Glass Preview card.
          item(key = "glass_preview_card") {
            LiveGlassPreviewCard(
              iconSizeDp = settings.iconSizeDp,
              glassOpacity = settings.glassOpacity,
              blurIntensity = settings.blurIntensity,
            )
          }

          // 3. Appearance & Glass controls (Dark 3D Liquid Glass permanently locked; Theme Mode selector hidden).
          item(key = "appearance_section") {
            SectionHeader(title = stringResource(R.string.settings_section_appearance))
            Spacer(modifier = Modifier.height(8.dp))
            LiquidGlassSurface(
              shape = RoundedCornerShape(26.dp),
              shadowElevation = 12.dp,
              strongAuroraBorder = true,
            ) {
              Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                Text(
                  text = stringResource(R.string.settings_backdrop_label),
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = glass.textPrimary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                BackdropModeControl(
                  selected = settings.backdropMode,
                  onSelect = onSelectBackdropMode,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = stringResource(R.string.settings_backdrop_helper),
                  style = MaterialTheme.typography.bodyMedium,
                  color = glass.textMuted,
                )

                Spacer(modifier = Modifier.height(18.dp))
                HorizontalDivider(color = glass.dividerColor, thickness = 0.75.dp)
                Spacer(modifier = Modifier.height(14.dp))

                GlassSliderRow(
                  label = stringResource(R.string.settings_glass_transparency_label),
                  valueText = "${(settings.glassOpacity * 100).roundToInt()}%",
                  value = settings.glassOpacity,
                  valueRange = 0.10f..0.58f,
                  onValueChange = onGlassOpacityChange,
                  testTag = "settings_transparency_slider",
                )

                Spacer(modifier = Modifier.height(12.dp))

                GlassSliderRow(
                  label = stringResource(R.string.settings_glass_blur_label),
                  valueText = "${(settings.blurIntensity * 100).roundToInt()}%",
                  value = settings.blurIntensity,
                  valueRange = 0.0f..1.0f,
                  onValueChange = onBlurIntensityChange,
                  testTag = "settings_blur_slider",
                )
              }
            }
          }

          // 4. Home & Grid controls.
          item(key = "layout_section") {
            SectionHeader(title = stringResource(R.string.settings_section_layout))
            Spacer(modifier = Modifier.height(8.dp))
            LiquidGlassSurface(
              shape = RoundedCornerShape(26.dp),
              shadowElevation = 12.dp,
              strongAuroraBorder = true,
            ) {
              Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                Text(
                  text = stringResource(R.string.settings_grid_size_label),
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = glass.textPrimary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  GridPresetOptionCard(
                    preset = GridPreset.GRID_4X5,
                    label = stringResource(R.string.settings_grid_4x5),
                    selected = settings.gridPreset == GridPreset.GRID_4X5,
                    onClick = { onSelectGridPreset(GridPreset.GRID_4X5) },
                    modifier = Modifier.weight(1f).testTag("settings_grid_4x5"),
                  )
                  GridPresetOptionCard(
                    preset = GridPreset.GRID_5X6,
                    label = stringResource(R.string.settings_grid_5x6),
                    selected = settings.gridPreset == GridPreset.GRID_5X6,
                    onClick = { onSelectGridPreset(GridPreset.GRID_5X6) },
                    modifier = Modifier.weight(1f).testTag("settings_grid_5x6"),
                  )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = stringResource(R.string.settings_grid_helper),
                  style = MaterialTheme.typography.bodyMedium,
                  color = glass.textMuted,
                )

                Spacer(modifier = Modifier.height(18.dp))
                HorizontalDivider(color = glass.dividerColor, thickness = 0.75.dp)
                Spacer(modifier = Modifier.height(14.dp))

                GlassSliderRow(
                  label = stringResource(R.string.settings_icon_size_label),
                  valueText = "${settings.iconSizeDp.roundToInt()} dp",
                  value = settings.iconSizeDp,
                  valueRange = 44f..64f,
                  onValueChange = onIconSizeChange,
                  testTag = "settings_icon_size_slider",
                )
              }
            }
          }

          // 4.5. Built-in 3D Glass & Adaptive Color Icon Engine.
          item(key = "icon_engine_section") {
            SectionHeader(title = stringResource(R.string.settings_section_icons))
            Spacer(modifier = Modifier.height(8.dp))
            LiquidGlassSurface(
              shape = RoundedCornerShape(26.dp),
              shadowElevation = 12.dp,
              strongAuroraBorder = true,
            ) {
              Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                // Icon Style Lock toggle row (uniform continuous iOS-style squircle).
                Row(
                  modifier =
                    Modifier.fillMaxWidth()
                      .clip(RoundedCornerShape(18.dp))
                      .background(
                        if (settings.iconStyleLock) {
                          glass.accentCyan.copy(alpha = if (glass.isDark) 0.14f else 0.12f)
                        } else {
                          if (glass.isDark) Color.White.copy(alpha = 0.05f)
                          else Color.White.copy(alpha = 0.44f)
                        },
                      )
                      .border(
                        width = if (settings.iconStyleLock) 1.dp else 0.75.dp,
                        brush =
                          if (settings.iconStyleLock) glass.auroraBorderBrush
                          else glass.subtleFrostBorderBrush,
                        shape = RoundedCornerShape(18.dp),
                      )
                      .clickable { onToggleIconStyleLock(!settings.iconStyleLock) }
                      .padding(horizontal = 14.dp, vertical = 10.dp)
                      .testTag("settings_icon_style_lock_row"),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector =
                      if (settings.iconStyleLock) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                    contentDescription = null,
                    tint = if (settings.iconStyleLock) glass.accentCyan else glass.textSecondary,
                    modifier = Modifier.size(20.dp),
                  )
                  Spacer(modifier = Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = stringResource(R.string.settings_icon_lock_title),
                      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                      color = glass.textPrimary,
                    )
                    Text(
                      text = stringResource(R.string.settings_icon_lock_subtitle),
                      style = MaterialTheme.typography.labelSmall,
                      color = glass.textSecondary,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                  Switch(
                    checked = settings.iconStyleLock,
                    onCheckedChange = onToggleIconStyleLock,
                    colors =
                      SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = glass.accentCyan,
                      ),
                    modifier = Modifier.testTag("settings_icon_style_lock_switch"),
                  )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = glass.dividerColor, thickness = 0.75.dp)
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                  text = stringResource(R.string.settings_icon_style_label),
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = glass.textPrimary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  GlassChoiceChip(
                    label = stringResource(R.string.settings_icon_style_glass_color),
                    icon = Icons.Outlined.Layers,
                    selected = settings.iconStyleMode == IconStyleMode.LIQUID_GLASS_COLOR,
                    onClick = { onSelectIconStyleMode(IconStyleMode.LIQUID_GLASS_COLOR) },
                    modifier = Modifier.weight(1f).testTag("settings_icon_mode_glass"),
                  )
                  GlassChoiceChip(
                    label = stringResource(R.string.settings_icon_style_frosted_mono),
                    icon = Icons.Outlined.Contrast,
                    selected = settings.iconStyleMode == IconStyleMode.FROSTED_DARK_MONO,
                    onClick = { onSelectIconStyleMode(IconStyleMode.FROSTED_DARK_MONO) },
                    modifier = Modifier.weight(1f).testTag("settings_icon_mode_mono"),
                  )
                  GlassChoiceChip(
                    label = stringResource(R.string.settings_icon_style_adaptive),
                    icon = Icons.Outlined.Palette,
                    selected = settings.iconStyleMode == IconStyleMode.SYSTEM_ADAPTIVE,
                    onClick = { onSelectIconStyleMode(IconStyleMode.SYSTEM_ADAPTIVE) },
                    modifier = Modifier.weight(1f).testTag("settings_icon_mode_adaptive"),
                  )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                  text =
                    stringResource(
                      when (settings.iconStyleMode) {
                        IconStyleMode.LIQUID_GLASS_COLOR -> R.string.settings_icon_style_glass_color_desc
                        IconStyleMode.FROSTED_DARK_MONO -> R.string.settings_icon_style_frosted_mono_desc
                        IconStyleMode.SYSTEM_ADAPTIVE -> R.string.settings_icon_style_adaptive_desc
                      },
                    ),
                  style = MaterialTheme.typography.bodyMedium,
                  color = glass.textSecondary,
                )

                val previewApps = uiState.dockApps.ifEmpty { uiState.allApps }.take(4)
                if (previewApps.isNotEmpty()) {
                  Spacer(modifier = Modifier.height(14.dp))
                  HorizontalDivider(color = glass.dividerColor, thickness = 0.75.dp)
                  Spacer(modifier = Modifier.height(12.dp))
                  Text(
                    text = stringResource(R.string.settings_icon_preview_label),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = glass.textMuted,
                  )
                  Spacer(modifier = Modifier.height(10.dp))
                  IconEnginePreviewStrip(
                    apps = previewApps,
                    iconStyleMode = settings.iconStyleMode,
                    iconStyleLock = settings.iconStyleLock,
                    iconSizeDp = settings.iconSizeDp.coerceIn(44f, 56f),
                  )
                }
              }
            }
          }

          // 5. About & More Apps (Dark 3D Liquid Glass Cards).
          item(key = "about_section") {
            val openReleaseUrl: (String) -> Unit = { url ->
              runCatching {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                context.startActivity(intent)
              }.onFailure {
                Toast.makeText(context, context.getString(R.string.msg_no_browser), Toast.LENGTH_SHORT).show()
              }
            }

            SectionHeader(title = stringResource(R.string.settings_section_about))
            Spacer(modifier = Modifier.height(8.dp))

            // About App Info Card.
            AboutAppInfoGlassCard(
              onCheckForUpdates = { showUpToDateDialog = true },
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
              text = stringResource(R.string.settings_more_apps_label),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              color = glass.textSecondary,
              modifier = Modifier.padding(start = 6.dp, bottom = 8.dp),
            )

            // Mono AI Chat Card.
            MoreAppDownloadGlassCard(
              icon = Icons.Outlined.AutoAwesome,
              title = stringResource(R.string.settings_mono_ai_chat_title),
              subtitle = stringResource(R.string.settings_mono_ai_chat_subtitle),
              onDownloadClick = {
                openReleaseUrl("https://github.com/monobhaisayyed607-max/Mono-AI-Chat/releases/tag/v1.0.0.0")
              },
              testTag = "settings_mono_ai_chat_link",
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Mono Mobile Repair Card.
            MoreAppDownloadGlassCard(
              icon = Icons.Outlined.BuildCircle,
              title = stringResource(R.string.settings_mono_repair_title),
              subtitle = stringResource(R.string.settings_mono_repair_subtitle),
              onDownloadClick = {
                openReleaseUrl("https://github.com/monobhaisayyed607-max/Mono-Mobile-Repair/releases")
              },
              testTag = "settings_mono_repair_link",
            )

            Spacer(modifier = Modifier.height(18.dp))
            Column(
              modifier = Modifier.fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = stringResource(R.string.settings_about_build_line),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = glass.textSecondary,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = stringResource(R.string.settings_footer_credit),
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textMuted,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(20.dp))
            }
          }
        }
      }

      // Frosted Dark 3D Liquid Glass "You're Up to Date" dialog.
      AnimatedVisibility(
        visible = showUpToDateDialog,
        enter = fadeIn(MonoMotion.SheetSpring),
        exit = fadeOut(MonoMotion.SheetSpring),
      ) {
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(Color.Black.copy(alpha = 0.62f))
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { showUpToDateDialog = false },
              ),
          contentAlignment = Alignment.Center,
        ) {
          LiquidGlassSurface(
            shape = RoundedCornerShape(28.dp),
            elevated = true,
            strongAuroraBorder = true,
            shadowElevation = 24.dp,
            modifier =
              Modifier.fillMaxWidth()
                .widthIn(max = 360.dp)
                .padding(horizontal = 24.dp)
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = null,
                  onClick = {},
                )
                .testTag("settings_updates_dialog"),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(22.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Box(
                modifier =
                  Modifier.size(52.dp)
                    .clip(CircleShape)
                    .background(glass.chargingColor.copy(alpha = 0.18f))
                    .border(1.dp, glass.chargingColor.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  tint = glass.chargingColor,
                  modifier = Modifier.size(28.dp),
                )
              }
              Spacer(modifier = Modifier.height(14.dp))
              Text(
                text = stringResource(R.string.settings_updates_dialog_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = glass.textPrimary,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = stringResource(R.string.settings_updates_dialog_body),
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textSecondary,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(20.dp))
              Box(
                modifier =
                  Modifier.fillMaxWidth()
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(
                      Brush.linearGradient(
                        listOf(glass.accentCyan.copy(alpha = 0.34f), glass.accentViolet.copy(alpha = 0.32f)),
                      ),
                    )
                    .border(1.dp, glass.auroraBorderBrush, CircleShape)
                    .clickable(onClick = { showUpToDateDialog = false })
                    .testTag("settings_updates_dialog_ok"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(R.string.settings_updates_dialog_ok),
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                  color = glass.textPrimary,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SectionHeader(title: String) {
  Text(
    text = title,
    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
    color = MonoGlass.accentCyan,
    modifier = Modifier.padding(start = 6.dp),
  )
}

@Composable
private fun DefaultLauncherCard(
  isDefault: Boolean,
  onRequestDefault: () -> Unit,
) {
  val glass = MonoGlass
  LiquidGlassSurface(
    shape = RoundedCornerShape(26.dp),
    elevated = true,
    strongAuroraBorder = true,
    shadowElevation = 14.dp,
    modifier = Modifier.fillMaxWidth().testTag("default_launcher_card"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier =
            Modifier.size(44.dp)
              .clip(CircleShape)
              .background(
                Brush.linearGradient(
                  listOf(glass.accentCyan.copy(alpha = 0.28f), glass.accentViolet.copy(alpha = 0.26f)),
                ),
              )
              .border(1.dp, glass.auroraBorderBrush, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = if (isDefault) Icons.Rounded.CheckCircle else Icons.Outlined.Home,
            contentDescription = null,
            tint = if (isDefault) glass.chargingColor else glass.textPrimary,
            modifier = Modifier.size(22.dp),
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.settings_default_launcher_title),
            style = MaterialTheme.typography.titleMedium,
            color = glass.textPrimary,
          )
          Text(
            text =
              stringResource(
                if (isDefault) R.string.settings_default_launcher_active
                else R.string.settings_default_launcher_inactive,
              ),
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textSecondary,
          )
        }
        if (isDefault) {
          Box(
            modifier =
              Modifier.clip(RoundedCornerShape(14.dp))
                .background(glass.chargingColor.copy(alpha = 0.18f))
                .border(0.75.dp, glass.chargingColor.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp),
          ) {
            Text(
              text = stringResource(R.string.settings_default_badge),
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = glass.chargingColor,
            )
          }
        }
      }

      if (!isDefault) {
        Spacer(modifier = Modifier.height(14.dp))
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(18.dp))
              .background(
                Brush.linearGradient(
                  listOf(glass.accentCyan.copy(alpha = 0.34f), glass.accentViolet.copy(alpha = 0.32f)),
                ),
              )
              .border(1.dp, glass.auroraBorderBrush, RoundedCornerShape(18.dp))
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.3f)),
                onClick = onRequestDefault,
              )
              .padding(vertical = 13.dp)
              .testTag("set_default_launcher_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.settings_set_default_button),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = glass.textPrimary,
          )
        }
      }
    }
  }
}

@Composable
private fun LiveGlassPreviewCard(
  iconSizeDp: Float,
  glassOpacity: Float,
  blurIntensity: Float,
) {
  val glass = MonoGlass
  val bgRes = if (glass.isDark) R.drawable.img_aurora_dark_1797954941718 else R.drawable.img_aurora_light_clean_1797954964169

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(132.dp)
        .clip(RoundedCornerShape(26.dp))
        .border(1.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(26.dp)),
  ) {
    Image(
      painter = painterResource(id = bgRes),
      contentDescription = stringResource(R.string.settings_preview_label),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    LiquidGlassSurface(
      modifier = Modifier.fillMaxSize().padding(14.dp),
      shape = RoundedCornerShape(22.dp),
      elevated = false,
      strongAuroraBorder = true,
      shadowElevation = 10.dp,
    ) {
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(iconSizeDp.coerceIn(42f, 58f).dp)
              .clip(RoundedCornerShape(16.dp))
              .background(
                Brush.linearGradient(
                  listOf(glass.accentCyan.copy(alpha = 0.40f), glass.accentViolet.copy(alpha = 0.40f)),
                ),
              )
              .border(1.dp, glass.auroraBorderBrush, RoundedCornerShape(16.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Outlined.Layers,
            contentDescription = null,
            tint = glass.textPrimary,
            modifier = Modifier.size(22.dp),
          )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.settings_preview_title),
            style = MaterialTheme.typography.titleMedium,
            color = glass.textPrimary,
          )
          Text(
            text = stringResource(R.string.settings_preview_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text =
              "Tint ${(glassOpacity * 100).roundToInt()}%  •  Frost ${(blurIntensity * 100).roundToInt()}%  •  ${iconSizeDp.roundToInt()}dp",
            style = MaterialTheme.typography.labelSmall,
            color = glass.accentCyan,
          )
        }
      }
    }
  }
}

@Composable
private fun ThemeSegmentedControl(
  selected: ThemeMode,
  onSelect: (ThemeMode) -> Unit,
) {
  val options =
    listOf(
      Triple(ThemeMode.LIGHT, R.string.settings_theme_light, Icons.Outlined.LightMode),
      Triple(ThemeMode.DARK, R.string.settings_theme_dark, Icons.Outlined.DarkMode),
      Triple(ThemeMode.AUTO, R.string.settings_theme_auto, Icons.Outlined.BrightnessAuto),
    )

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    options.forEach { (mode, labelRes, icon) ->
      val active = selected == mode
      GlassChoiceChip(
        label = stringResource(labelRes),
        icon = icon,
        selected = active,
        onClick = { onSelect(mode) },
        modifier = Modifier.weight(1f).testTag("settings_theme_${mode.key}"),
      )
    }
  }
}

@Composable
private fun BackdropModeControl(
  selected: BackdropMode,
  onSelect: (BackdropMode) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    GlassChoiceChip(
      label = stringResource(R.string.settings_backdrop_system),
      icon = Icons.Rounded.Wallpaper,
      selected = selected == BackdropMode.SYSTEM_WALLPAPER,
      onClick = { onSelect(BackdropMode.SYSTEM_WALLPAPER) },
      modifier = Modifier.weight(1f).testTag("settings_backdrop_system"),
    )
    GlassChoiceChip(
      label = stringResource(R.string.settings_backdrop_ambient),
      icon = Icons.Outlined.AutoAwesome,
      selected = selected == BackdropMode.AMBIENT_AURORA,
      onClick = { onSelect(BackdropMode.AMBIENT_AURORA) },
      modifier = Modifier.weight(1f).testTag("settings_backdrop_ambient"),
    )
  }
}

@Composable
private fun GlassChoiceChip(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val bgColor =
    if (selected) {
      Brush.linearGradient(
        listOf(glass.accentCyan.copy(alpha = 0.28f), glass.accentViolet.copy(alpha = 0.24f)),
      )
    } else {
      val muted =
        if (glass.isDark) Color.White.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.44f)
      Brush.linearGradient(listOf(muted, muted))
    }

  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .background(bgColor)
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
        .padding(vertical = 11.dp, horizontal = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = if (selected) glass.textPrimary else glass.textSecondary,
      modifier = Modifier.size(18.dp),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
      color = if (selected) glass.textPrimary else glass.textSecondary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun GridPresetOptionCard(
  preset: GridPreset,
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val bgBrush =
    if (selected) {
      Brush.linearGradient(
        listOf(glass.accentCyan.copy(alpha = 0.26f), glass.accentViolet.copy(alpha = 0.24f)),
      )
    } else {
      val muted =
        if (glass.isDark) Color.White.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.44f)
      Brush.linearGradient(listOf(muted, muted))
    }

  Row(
    modifier =
      modifier
        .clip(RoundedCornerShape(18.dp))
        .background(bgBrush)
        .border(
          width = if (selected) 1.dp else 0.75.dp,
          brush = if (selected) glass.auroraBorderBrush else glass.subtleFrostBorderBrush,
          shape = RoundedCornerShape(18.dp),
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 14.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Icon(
      imageVector = Icons.Rounded.GridView,
      contentDescription = null,
      tint = if (selected) glass.accentCyan else glass.textSecondary,
      modifier = Modifier.size(18.dp),
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = "$label  (${preset.columns} col)",
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
      color = if (selected) glass.textPrimary else glass.textSecondary,
      maxLines = 1,
    )
  }
}

@Composable
private fun GlassSliderRow(
  label: String,
  valueText: String,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
  testTag: String,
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
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
        color = glass.textPrimary,
      )
      Text(
        text = valueText,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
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
      modifier = Modifier.fillMaxWidth().testTag(testTag),
    )
  }
}

@Composable
private fun CompanionAppRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String,
) {
  val glass = MonoGlass
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.22f)),
          onClick = onClick,
        )
        .padding(horizontal = 18.dp, vertical = 14.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier.size(42.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(
            Brush.linearGradient(
              listOf(glass.accentCyan.copy(alpha = 0.22f), glass.accentViolet.copy(alpha = 0.24f)),
            ),
          )
          .border(0.75.dp, glass.auroraBorderBrush, RoundedCornerShape(14.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = glass.textPrimary,
        modifier = Modifier.size(21.dp),
      )
    }
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = glass.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = glass.textSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Icon(
      imageVector = Icons.Rounded.ChevronRight,
      contentDescription = null,
      tint = glass.textMuted,
      modifier = Modifier.size(22.dp),
    )
  }
}

@Composable
private fun AboutAppInfoGlassCard(
  onCheckForUpdates: () -> Unit,
) {
  val glass = MonoGlass
  LiquidGlassSurface(
    shape = RoundedCornerShape(26.dp),
    elevated = false,
    strongAuroraBorder = true,
    shadowElevation = 14.dp,
    modifier = Modifier.fillMaxWidth().testTag("settings_about_info_card"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Image(
          painter = painterResource(id = R.drawable.mono_launcher_logo),
          contentDescription = stringResource(R.string.app_name),
          contentScale = ContentScale.Crop,
          modifier =
            Modifier.size(54.dp)
              .clip(RoundedCornerShape(13.dp))
              .border(0.9.dp, glass.auroraBorderBrush, RoundedCornerShape(13.dp)),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.settings_about_app_title),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = glass.textPrimary,
          )
          Text(
            text = stringResource(R.string.settings_about_build_line),
            style = MaterialTheme.typography.labelSmall,
            color = glass.textMuted,
            maxLines = 2,
          )
        }
        Box(
          modifier =
            Modifier.clip(CircleShape)
              .background(glass.accentCyan.copy(alpha = 0.16f))
              .border(0.8.dp, glass.accentCyan.copy(alpha = 0.52f), CircleShape)
              .padding(horizontal = 10.dp, vertical = 5.dp),
        ) {
          Text(
            text = stringResource(R.string.settings_about_version_pill),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = glass.accentCyan,
            maxLines = 1,
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))
      HorizontalDivider(color = glass.dividerColor, thickness = 0.75.dp)
      Spacer(modifier = Modifier.height(12.dp))

      AboutDetailRow(
        icon = Icons.Outlined.Person,
        label = stringResource(R.string.settings_about_developer_label),
        value = stringResource(R.string.settings_about_developer_value),
      )
      Spacer(modifier = Modifier.height(10.dp))
      AboutDetailRow(
        icon = Icons.Outlined.LocationOn,
        label = stringResource(R.string.settings_about_studio_label),
        value = stringResource(R.string.settings_about_studio_value),
      )
      Spacer(modifier = Modifier.height(10.dp))
      AboutDetailRow(
        icon = Icons.Outlined.WorkOutline,
        label = stringResource(R.string.settings_about_specialty_label),
        value = stringResource(R.string.settings_about_specialty_value),
      )

      Spacer(modifier = Modifier.height(16.dp))
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .height(48.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(
                listOf(glass.accentCyan.copy(alpha = 0.28f), glass.accentViolet.copy(alpha = 0.28f)),
              ),
            )
            .border(1.dp, glass.auroraBorderBrush, CircleShape)
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.28f)),
              onClick = onCheckForUpdates,
            )
            .testTag("settings_check_updates_button"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        Icon(
          imageVector = Icons.Outlined.SystemUpdate,
          contentDescription = null,
          tint = glass.textPrimary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.settings_check_updates_button),
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
        )
      }
    }
  }
}

@Composable
private fun AboutDetailRow(
  icon: ImageVector,
  label: String,
  value: String,
) {
  val glass = MonoGlass
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.Top,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = glass.accentCyan,
      modifier = Modifier.padding(top = 2.dp).size(17.dp),
    )
    Spacer(modifier = Modifier.width(10.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = glass.textMuted,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
        color = glass.textPrimary,
      )
    }
  }
}

@Composable
private fun MoreAppDownloadGlassCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onDownloadClick: () -> Unit,
  testTag: String,
) {
  val glass = MonoGlass
  LiquidGlassSurface(
    shape = RoundedCornerShape(24.dp),
    elevated = false,
    strongAuroraBorder = true,
    shadowElevation = 12.dp,
    modifier = Modifier.fillMaxWidth().testTag(testTag),
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.22f)),
            onClick = onDownloadClick,
          )
          .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
              Brush.linearGradient(
                listOf(glass.accentCyan.copy(alpha = 0.26f), glass.accentViolet.copy(alpha = 0.26f)),
              ),
            )
            .border(1.dp, glass.auroraBorderBrush, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = glass.textPrimary,
          modifier = Modifier.size(22.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = glass.textSecondary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(modifier = Modifier.width(10.dp))
      Row(
        modifier =
          Modifier.height(48.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(
                listOf(glass.accentCyan.copy(alpha = 0.28f), glass.accentViolet.copy(alpha = 0.28f)),
              ),
            )
            .border(0.9.dp, glass.auroraBorderBrush, CircleShape)
            .clickable(onClick = onDownloadClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Download,
          contentDescription = null,
          tint = glass.textPrimary,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = stringResource(R.string.settings_download_now),
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun IconEnginePreviewStrip(
  apps: List<AppEntry>,
  iconStyleMode: IconStyleMode,
  iconStyleLock: Boolean,
  iconSizeDp: Float,
) {
  val glass = MonoGlass
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(
          if (glass.isDark) Color.White.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.48f),
        )
        .border(0.75.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(20.dp))
        .padding(horizontal = 14.dp, vertical = 14.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      apps.forEach { app ->
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          StyledAppIconBadge(
            icon = app.icon,
            size = iconSizeDp.dp,
            packageName = app.packageName,
            label = app.label,
            iconStyleMode = iconStyleMode,
            iconStyleLock = iconStyleLock,
            elevatedShadow = true,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = app.label,
            style = MaterialTheme.typography.labelSmall,
            color = glass.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}
