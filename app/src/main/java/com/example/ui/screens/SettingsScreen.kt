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
import android.os.Build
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
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.SortByAlpha
import com.example.R
import com.example.model.AppEntry
import com.example.model.BackdropMode
import com.example.model.DrawerSortMode
import com.example.model.GestureAction
import com.example.model.GridPreset
import com.example.model.IconStyleMode
import com.example.model.LauncherUiState
import com.example.model.MonoCompanionApps
import com.example.model.NotificationBadgeColor
import com.example.model.NotificationBadgePosition
import com.example.model.NotificationBadgeSize
import com.example.model.NotificationBadgeStyle
import com.example.model.OriginQuickActionKind
import com.example.model.ThemeMode
import com.example.ui.components.BadgesAndLiveDataCard
import com.example.ui.components.GestureActionPickerDialog
import com.example.ui.components.GestureSettingsCard
import com.example.ui.components.GestureSlot
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MonoMotion
import com.example.ui.components.OriginQuickActionsSettingsCard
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
  onSelectDrawerSortMode: (DrawerSortMode) -> Unit,
  onSelectIconStyleMode: (IconStyleMode) -> Unit,
  onToggleIconStyleLock: (Boolean) -> Unit,
  onIconSizeChange: (Float) -> Unit,
  onGlassOpacityChange: (Float) -> Unit,
  onBlurIntensityChange: (Float) -> Unit,
  onBackdropOpacityChange: (Float) -> Unit,
  onSpecularHighlightOpacityChange: (Float) -> Unit,
  onSelectDoubleTapAction: (GestureAction) -> Unit,
  onSelectSwipeUpAction: (GestureAction) -> Unit,
  onResetGestureActions: () -> Unit,
  onOpenAccessibilitySettings: () -> Unit,
  onSelectNotificationBadgeStyle: (NotificationBadgeStyle) -> Unit,
  onSelectNotificationBadgeColor: (NotificationBadgeColor) -> Unit,
  onSelectNotificationBadgeSize: (NotificationBadgeSize) -> Unit,
  onSelectNotificationBadgePosition: (NotificationBadgePosition) -> Unit,
  onOpenNotificationAccessSettings: () -> Unit,
  onRequestCalendarPermission: () -> Unit,
  onRequestBluetoothPermission: () -> Unit,
  onPerformOriginQuickAction: (OriginQuickActionKind) -> Unit,
  onToggleOriginQuickActionVisibility: (OriginQuickActionKind, Boolean) -> Unit,
  onMoveOriginQuickAction: (Int, Int) -> Unit,
  onResetOriginQuickActions: () -> Unit,
  onOpenDndAccessSettings: () -> Unit,
  onOpenWriteSettingsScreen: () -> Unit,
  onOpenCompanionApp: (packageName: String, displayName: String) -> Unit,
  onReplayMonoOs7Setup: () -> Unit,
) {
  val glass = MonoGlass
  val settings = uiState.settings
  val context = LocalContext.current
  var showUpToDateDialog by remember { mutableStateOf(false) }
  var activeGesturePicker by remember { mutableStateOf<GestureSlot?>(null) }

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
          .background(glass.overlayScrimColor)
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  glass.accentCyan.copy(alpha = if (glass.isDark) 0.10f else 0.10f),
                  Color.Transparent,
                  glass.accentViolet.copy(alpha = if (glass.isDark) 0.12f else 0.10f),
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

          // 2. Appearance & Glass controls with compact live preview directly above the sliders.
          // Dark 3D Liquid Glass is permanently locked; Theme Mode selector stays hidden.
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

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = glass.dividerColor, thickness = 0.75.dp)
                Spacer(modifier = Modifier.height(14.dp))

                // Compact Live Dark 3D Liquid Glass Preview Card directly above the sliders.
                LiveGlassPreviewCard(
                  iconSizeDp = settings.iconSizeDp,
                  blurIntensity = settings.blurIntensity,
                  backdropOpacity = settings.backdropOpacity,
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Dedicated Live Blur Intensity (0%–100%), Backdrop Opacity (40%–95%), & Specular Highlight Opacity (0%–100%).
                LiveBlurAndOpacityControls(
                  blurIntensity = settings.blurIntensity,
                  backdropOpacity = settings.backdropOpacity,
                  specularHighlightOpacity = settings.specularHighlightOpacity,
                  onBlurIntensityChange = onBlurIntensityChange,
                  onBackdropOpacityChange = onBackdropOpacityChange,
                  onSpecularHighlightOpacityChange = onSpecularHighlightOpacityChange,
                )

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = glass.dividerColor, thickness = 0.75.dp)
                Spacer(modifier = Modifier.height(12.dp))

                GlassSliderRow(
                  label = stringResource(R.string.settings_glass_transparency_label),
                  valueText = "${(settings.glassOpacity * 100).roundToInt()}%",
                  value = settings.glassOpacity,
                  valueRange = 0.10f..0.58f,
                  onValueChange = onGlassOpacityChange,
                  testTag = "settings_transparency_slider",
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

                Spacer(modifier = Modifier.height(18.dp))
                HorizontalDivider(color = glass.dividerColor, thickness = 0.75.dp)
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                  text = stringResource(R.string.settings_drawer_sort_label),
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = glass.textPrimary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  val azSelected = settings.drawerSortMode == DrawerSortMode.ALPHABETICAL
                  val usedSelected = settings.drawerSortMode == DrawerSortMode.MOST_USED
                  Box(
                    modifier =
                      Modifier.weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                          if (azSelected) {
                            Brush.linearGradient(
                              listOf(glass.accentCyan.copy(alpha = 0.24f), glass.accentViolet.copy(alpha = 0.22f)),
                            )
                          } else {
                            val muted = Color.White.copy(alpha = 0.06f)
                            Brush.linearGradient(listOf(muted, muted))
                          },
                        )
                        .border(
                          width = if (azSelected) 1.dp else 0.75.dp,
                          brush = if (azSelected) glass.auroraBorderBrush else glass.subtleFrostBorderBrush,
                          shape = RoundedCornerShape(16.dp),
                        )
                        .clickable { onSelectDrawerSortMode(DrawerSortMode.ALPHABETICAL) }
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                        .testTag("settings_drawer_sort_az"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.SortByAlpha,
                        contentDescription = null,
                        tint = if (azSelected) glass.accentCyan else glass.textSecondary,
                        modifier = Modifier.size(16.dp),
                      )
                      Text(
                        text = stringResource(R.string.drawer_sort_az),
                        style = MaterialTheme.typography.labelLarge.copy(
                          fontWeight = if (azSelected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = if (azSelected) glass.textPrimary else glass.textSecondary,
                        maxLines = 1,
                      )
                    }
                  }
                  Box(
                    modifier =
                      Modifier.weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                          if (usedSelected) {
                            Brush.linearGradient(
                              listOf(glass.accentCyan.copy(alpha = 0.24f), glass.accentViolet.copy(alpha = 0.22f)),
                            )
                          } else {
                            val muted = Color.White.copy(alpha = 0.06f)
                            Brush.linearGradient(listOf(muted, muted))
                          },
                        )
                        .border(
                          width = if (usedSelected) 1.dp else 0.75.dp,
                          brush = if (usedSelected) glass.auroraBorderBrush else glass.subtleFrostBorderBrush,
                          shape = RoundedCornerShape(16.dp),
                        )
                        .clickable { onSelectDrawerSortMode(DrawerSortMode.MOST_USED) }
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                        .testTag("settings_drawer_sort_most_used"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Icon(
                        imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = if (usedSelected) glass.accentCyan else glass.textSecondary,
                        modifier = Modifier.size(16.dp),
                      )
                      Text(
                        text = stringResource(R.string.drawer_sort_most_used),
                        style = MaterialTheme.typography.labelLarge.copy(
                          fontWeight = if (usedSelected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = if (usedSelected) glass.textPrimary else glass.textSecondary,
                        maxLines = 1,
                      )
                    }
                  }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = stringResource(R.string.settings_drawer_sort_helper),
                  style = MaterialTheme.typography.bodyMedium,
                  color = glass.textMuted,
                )
              }
            }
          }

          // 4.2. Gesture Settings (Double Tap & Swipe Up actions).
          item(key = "gestures_section") {
            SectionHeader(title = stringResource(R.string.settings_section_gestures))
            Spacer(modifier = Modifier.height(8.dp))
            GestureSettingsCard(
              doubleTapAction = settings.doubleTapAction,
              swipeUpAction = settings.swipeUpAction,
              isGestureServiceEnabled = uiState.systemStatus.isGestureServiceEnabled,
              onClickDoubleTap = { activeGesturePicker = GestureSlot.DOUBLE_TAP },
              onClickSwipeUp = { activeGesturePicker = GestureSlot.SWIPE_UP },
              onResetDefaults = onResetGestureActions,
              onOpenAccessibilitySettings = onOpenAccessibilitySettings,
            )
          }

          // 4.3. Notification Badges & Opt-in Live Data (Calendar, Bluetooth, Media Art).
          item(key = "badges_live_data_section") {
            SectionHeader(title = stringResource(R.string.settings_section_badges))
            Spacer(modifier = Modifier.height(8.dp))
            BadgesAndLiveDataCard(
              badgeConfig = settings.notificationBadgeConfig,
              isNotificationAccessEnabled = uiState.isNotificationAccessEnabled,
              hasCalendarPermission = uiState.hasCalendarPermission,
              hasBluetoothPermission = uiState.hasBluetoothPermission,
              onSelectBadgeStyle = onSelectNotificationBadgeStyle,
              onSelectBadgeColor = onSelectNotificationBadgeColor,
              onSelectBadgeSize = onSelectNotificationBadgeSize,
              onSelectBadgePosition = onSelectNotificationBadgePosition,
              onOpenNotificationAccess = onOpenNotificationAccessSettings,
              onRequestCalendarPermission = onRequestCalendarPermission,
              onRequestBluetoothPermission = onRequestBluetoothPermission,
            )
          }

          // 4.4. Origin Island Quick Action Toggle Bar customization.
          item(key = "origin_quick_actions_section") {
            SectionHeader(title = stringResource(R.string.settings_section_quick_actions))
            Spacer(modifier = Modifier.height(8.dp))
            OriginQuickActionsSettingsCard(
              entries = settings.originQuickActions,
              systemState = uiState.quickActionState,
              onPerformAction = onPerformOriginQuickAction,
              onToggleVisibility = onToggleOriginQuickActionVisibility,
              onMoveAction = onMoveOriginQuickAction,
              onResetDefaults = onResetOriginQuickActions,
              onOpenDndAccess = onOpenDndAccessSettings,
              onOpenWriteSettings = onOpenWriteSettingsScreen,
            )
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

            Spacer(modifier = Modifier.height(12.dp))

            // Replay MonoOS 7 First-Time Setup Wizard card.
            LiquidGlassSurface(
              shape = RoundedCornerShape(22.dp),
              elevated = false,
              shadowElevation = 6.dp,
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(22.dp))
                  .clickable(onClick = onReplayMonoOs7Setup)
                  .testTag("settings_replay_monoos7_setup"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier =
                    Modifier.size(40.dp)
                      .clip(RoundedCornerShape(14.dp))
                      .background(
                        Brush.linearGradient(
                          colors =
                            listOf(
                              glass.accentCyan.copy(alpha = 0.28f),
                              glass.accentViolet.copy(alpha = 0.28f),
                            ),
                        ),
                      ),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = glass.textPrimary,
                    modifier = Modifier.size(20.dp),
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = stringResource(R.string.settings_replay_setup_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = glass.textPrimary,
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = stringResource(R.string.settings_replay_setup_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary,
                  )
                }
                Icon(
                  imageVector = Icons.Rounded.ChevronRight,
                  contentDescription = null,
                  tint = glass.textSecondary,
                  modifier = Modifier.size(20.dp),
                )
              }
            }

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

      // Frosted Dark 3D Liquid Glass gesture action picker modal.
      GestureActionPickerDialog(
        slot = activeGesturePicker,
        selectedAction =
          if (activeGesturePicker == GestureSlot.DOUBLE_TAP) settings.doubleTapAction
          else settings.swipeUpAction,
        onSelectAction = { action ->
          if (activeGesturePicker == GestureSlot.DOUBLE_TAP) {
            onSelectDoubleTapAction(action)
          } else {
            onSelectSwipeUpAction(action)
          }
        },
        onDismiss = { activeGesturePicker = null },
      )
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
  blurIntensity: Float,
  backdropOpacity: Float,
) {
  val glass = MonoGlass
  val density = LocalDensity.current
  val clampedBlur = blurIntensity.coerceIn(0f, 1f)
  val clampedBackdrop = backdropOpacity.coerceIn(0.40f, 0.95f)
  val liveBlurPx = with(density) { (clampedBlur * 22f).dp.toPx() }.roundToInt().coerceAtLeast(0)
  val cachedPreviewBlur =
    remember(liveBlurPx) {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && liveBlurPx > 1) {
        BlurEffect(
          radiusX = liveBlurPx.toFloat(),
          radiusY = liveBlurPx.toFloat(),
          edgeTreatment = TileMode.Decal,
        )
      } else {
        null
      }
    }
  val blurPct = (clampedBlur * 100).roundToInt()
  val opacityPct = (clampedBackdrop * 100).roundToInt()

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(126.dp)
        .clip(RoundedCornerShape(22.dp))
        .border(1.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(22.dp))
        .testTag("settings_live_glass_preview"),
  ) {
    // Vibrant bright-accent aurora backdrop behind the preview to test real legibility.
    Image(
      painter = painterResource(id = R.drawable.img_aurora_dark_1797954941718),
      contentDescription = stringResource(R.string.settings_preview_label),
      contentScale = ContentScale.Crop,
      modifier =
        Modifier.fillMaxSize()
          .graphicsLayer { renderEffect = cachedPreviewBlur },
    )
    // Bright highlight patch to simulate a bright wallpaper area beneath smoked glass.
    Box(
      modifier =
        Modifier.fillMaxSize()
          .graphicsLayer { alpha = 0.28f }
          .background(
            Brush.radialGradient(
              colors = listOf(Color(0xFFE0F2FE), Color.Transparent),
            ),
          ),
    )
    // Live Dark Smoked Tint layer driven directly by Backdrop Opacity slider (40%–95%) in draw phase.
    Box(
      modifier =
        Modifier.fillMaxSize()
          .graphicsLayer { alpha = clampedBackdrop * 0.72f }
          .background(Color(0xFF060911)),
    )
    LiquidGlassSurface(
      modifier = Modifier.fillMaxSize().padding(12.dp),
      shape = RoundedCornerShape(18.dp),
      elevated = false,
      strongAuroraBorder = true,
      shadowElevation = 10.dp,
    ) {
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(iconSizeDp.coerceIn(40f, 52f).dp)
              .clip(RoundedCornerShape(14.dp))
              .background(
                Brush.linearGradient(
                  listOf(glass.accentCyan.copy(alpha = 0.42f), glass.accentViolet.copy(alpha = 0.42f)),
                ),
              )
              .border(1.dp, glass.auroraBorderBrush, RoundedCornerShape(14.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Outlined.Layers,
            contentDescription = null,
            tint = glass.textPrimary,
            modifier = Modifier.size(20.dp),
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = stringResource(R.string.settings_preview_title),
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = glass.textPrimary,
              maxLines = 1,
            )
            Box(
              modifier =
                Modifier.clip(CircleShape)
                  .background(glass.accentCyan.copy(alpha = 0.16f))
                  .border(0.7.dp, glass.accentCyan.copy(alpha = 0.46f), CircleShape)
                  .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
              Text(
                text = stringResource(R.string.settings_glass_blur_readout, blurPct, opacityPct),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = glass.accentCyan,
                maxLines = 1,
              )
            }
          }
          Text(
            text = "DECEMBER • Battery • App library",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
            color = glass.textPrimary.copy(alpha = 0.90f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = stringResource(R.string.settings_preview_subtitle),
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
private fun LiveBlurAndOpacityControls(
  blurIntensity: Float,
  backdropOpacity: Float,
  specularHighlightOpacity: Float,
  onBlurIntensityChange: (Float) -> Unit,
  onBackdropOpacityChange: (Float) -> Unit,
  onSpecularHighlightOpacityChange: (Float) -> Unit,
) {
  val glass = MonoGlass
  val haptics = LocalHapticFeedback.current
  val clampedBlur = blurIntensity.coerceIn(0f, 1f)
  val clampedOpacity = backdropOpacity.coerceIn(0.40f, 0.95f)
  val clampedSpecular = specularHighlightOpacity.coerceIn(0f, 1f)
  val blurPct = (clampedBlur * 100).roundToInt()
  val opacityPct = (clampedOpacity * 100).roundToInt()
  val specularPct = (clampedSpecular * 100).roundToInt()
  val defaultBlur = 0.75f
  val defaultOpacity = 0.80f
  val defaultSpecular = 0.75f
  val showReset =
    kotlin.math.abs(clampedBlur - defaultBlur) > 0.02f ||
      kotlin.math.abs(clampedOpacity - defaultOpacity) > 0.02f ||
      kotlin.math.abs(clampedSpecular - defaultSpecular) > 0.02f

  data class GlassPreset(
    val label: String,
    val blur: Float,
    val opacity: Float,
    val specular: Float,
  )

  val presets =
    listOf(
      GlassPreset(stringResource(R.string.settings_glass_blur_preset_clear), 0.25f, 0.50f, 0.95f),
      GlassPreset(stringResource(R.string.settings_glass_blur_preset_smoked), 0.55f, 0.68f, 0.55f),
      GlassPreset(stringResource(R.string.settings_glass_blur_preset_frosted), 0.75f, 0.80f, 0.75f),
      GlassPreset(stringResource(R.string.settings_glass_blur_preset_deep), 1.00f, 0.92f, 0.35f),
    )

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(Color.White.copy(alpha = 0.05f))
        .border(0.8.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(20.dp))
        .padding(horizontal = 14.dp, vertical = 14.dp)
        .testTag("settings_live_blur_card"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // 1. Live Blur Intensity Slider (0%–100%, default 75%)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.Contrast,
          contentDescription = null,
          tint = glass.accentCyan,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = stringResource(R.string.settings_glass_blur_label),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
          modifier = Modifier.weight(1f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Box(
          modifier =
            Modifier.clip(CircleShape)
              .background(glass.accentCyan.copy(alpha = 0.16f))
              .border(0.75.dp, glass.accentCyan.copy(alpha = 0.48f), CircleShape)
              .padding(horizontal = 10.dp, vertical = 3.dp)
              .testTag("settings_blur_badge"),
        ) {
          Text(
            text = stringResource(R.string.settings_glass_blur_badge, blurPct),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = glass.accentCyan,
            maxLines = 1,
          )
        }
      }
      Text(
        text = stringResource(R.string.settings_glass_blur_helper),
        style = MaterialTheme.typography.bodySmall,
        color = glass.textMuted,
      )
      Slider(
        value = clampedBlur,
        onValueChange = onBlurIntensityChange,
        valueRange = 0.0f..1.0f,
        colors =
          SliderDefaults.colors(
            thumbColor = Color.White,
            activeTrackColor = glass.accentCyan,
            inactiveTrackColor = Color.White.copy(alpha = 0.16f),
          ),
        modifier = Modifier.fillMaxWidth().testTag("settings_blur_slider"),
      )
    }

    HorizontalDivider(color = glass.dividerColor, thickness = 0.7.dp)

    // 2. Live Backdrop Opacity Slider (40%–95%, default 80%)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.DarkMode,
          contentDescription = null,
          tint = glass.accentViolet,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = stringResource(R.string.settings_glass_backdrop_opacity_label),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
          modifier = Modifier.weight(1f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Box(
          modifier =
            Modifier.clip(CircleShape)
              .background(glass.accentViolet.copy(alpha = 0.18f))
              .border(0.75.dp, glass.accentViolet.copy(alpha = 0.48f), CircleShape)
              .padding(horizontal = 10.dp, vertical = 3.dp)
              .testTag("settings_backdrop_opacity_badge"),
        ) {
          Text(
            text = stringResource(R.string.settings_glass_blur_badge, opacityPct),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = glass.accentViolet,
            maxLines = 1,
          )
        }
      }
      Text(
        text = stringResource(R.string.settings_glass_backdrop_opacity_helper),
        style = MaterialTheme.typography.bodySmall,
        color = glass.textMuted,
      )
      Slider(
        value = clampedOpacity,
        onValueChange = onBackdropOpacityChange,
        valueRange = 0.40f..0.95f,
        colors =
          SliderDefaults.colors(
            thumbColor = Color.White,
            activeTrackColor = glass.accentViolet,
            inactiveTrackColor = Color.White.copy(alpha = 0.16f),
          ),
        modifier = Modifier.fillMaxWidth().testTag("settings_backdrop_opacity_slider"),
      )
      // Visual density strip showing exact dark smoked tint gradient from 40% to 95%.
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(
              Brush.horizontalGradient(
                listOf(
                  Color(0xFF0A0E17).copy(alpha = 0.40f),
                  Color(0xFF0A0E17).copy(alpha = 0.95f),
                ),
              ),
            )
            .border(0.5.dp, Color.White.copy(alpha = 0.16f), CircleShape),
      )
    }

    HorizontalDivider(color = glass.dividerColor, thickness = 0.7.dp)

    // 3. Specular Highlight Opacity Slider (0%–100%, default 75%)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.AutoAwesome,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = stringResource(R.string.settings_glass_specular_label),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
          modifier = Modifier.weight(1f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Box(
          modifier =
            Modifier.clip(CircleShape)
              .background(Color.White.copy(alpha = 0.14f))
              .border(0.75.dp, Color.White.copy(alpha = 0.44f), CircleShape)
              .padding(horizontal = 10.dp, vertical = 3.dp)
              .testTag("settings_specular_opacity_badge"),
        ) {
          Text(
            text = stringResource(R.string.settings_glass_blur_badge, specularPct),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            maxLines = 1,
          )
        }
      }
      Text(
        text = stringResource(R.string.settings_glass_specular_helper),
        style = MaterialTheme.typography.bodySmall,
        color = glass.textMuted,
      )
      Slider(
        value = clampedSpecular,
        onValueChange = onSpecularHighlightOpacityChange,
        valueRange = 0.0f..1.0f,
        colors =
          SliderDefaults.colors(
            thumbColor = Color.White,
            activeTrackColor = Color.White.copy(alpha = 0.92f),
            inactiveTrackColor = Color.White.copy(alpha = 0.16f),
          ),
        modifier = Modifier.fillMaxWidth().testTag("settings_specular_opacity_slider"),
      )
      // Live glossy specular rim preview bar showing matte (0%) to bright crystal edge (100%).
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(
              Brush.horizontalGradient(
                listOf(
                  Color.White.copy(alpha = 0.04f),
                  Color.White.copy(alpha = (0.35f + clampedSpecular * 0.65f).coerceIn(0.05f, 1.0f)),
                  glass.accentCyan.copy(alpha = (0.12f + clampedSpecular * 0.68f).coerceIn(0.05f, 0.85f)),
                ),
              ),
            )
            .border(0.5.dp, Color.White.copy(alpha = 0.18f), CircleShape),
      )
    }

    // Quick curated presets updating blur radius, dark smoked tint, and specular highlight together.
    Row(
      modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      presets.forEach { preset ->
        val isSelected =
          kotlin.math.abs(clampedBlur - preset.blur) < 0.06f &&
            kotlin.math.abs(clampedOpacity - preset.opacity) < 0.05f &&
            kotlin.math.abs(clampedSpecular - preset.specular) < 0.08f
        Box(
          modifier =
            Modifier.weight(1f)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(14.dp))
              .background(
                if (isSelected) glass.accentCyan.copy(alpha = 0.22f)
                else Color.White.copy(alpha = 0.05f),
              )
              .border(
                width = if (isSelected) 1.dp else 0.65.dp,
                brush = if (isSelected) glass.auroraBorderBrush else glass.subtleFrostBorderBrush,
                shape = RoundedCornerShape(14.dp),
              )
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.25f)),
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onBlurIntensityChange(preset.blur)
                  onBackdropOpacityChange(preset.opacity)
                  onSpecularHighlightOpacityChange(preset.specular)
                },
              )
              .padding(vertical = 8.dp)
              .testTag("settings_blur_preset_${preset.label.lowercase()}"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = preset.label,
            style =
              MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              ),
            color = if (isSelected) glass.textPrimary else glass.textSecondary,
            maxLines = 1,
          )
        }
      }
    }

    if (showReset) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
      ) {
        Row(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(CircleShape)
              .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onBlurIntensityChange(defaultBlur)
                onBackdropOpacityChange(defaultOpacity)
                onSpecularHighlightOpacityChange(defaultSpecular)
              }
              .padding(horizontal = 10.dp, vertical = 6.dp)
              .testTag("settings_blur_reset_button"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = stringResource(R.string.settings_glass_blur_reset),
            tint = glass.accentCyan,
            modifier = Modifier.size(15.dp),
          )
          Text(
            text = stringResource(R.string.settings_glass_blur_reset),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = glass.accentCyan,
          )
        }
      }
    }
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
