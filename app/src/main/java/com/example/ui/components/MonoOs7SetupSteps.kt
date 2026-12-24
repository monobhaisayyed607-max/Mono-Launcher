package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.MonoOs7SetupCatalog
import com.example.model.QuickActionSystemState

@Composable
fun SetupWelcomeStep(
  onGetStarted: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Spacer(modifier = Modifier.height(8.dp))

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      MonoOs7RotatingGlassIcon(size = 188.dp)

      Box(
        modifier =
          Modifier.clip(CircleShape)
            .background(Color.White.copy(alpha = 0.14f))
            .border(0.9.dp, Color.White.copy(alpha = 0.36f), CircleShape)
            .padding(horizontal = 14.dp, vertical = 5.dp),
      ) {
        Text(
          text = stringResource(R.string.monoos7_badge),
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp),
          color = MonoOs7Palette.ElectricCyan,
        )
      }

      Text(
        text = stringResource(R.string.monoos7_hello_title),
        style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold, fontSize = 54.sp),
        color = MonoOs7Palette.InkPrimary,
        textAlign = TextAlign.Center,
      )

      Text(
        text = stringResource(R.string.monoos7_hello_subtitle),
        style = MaterialTheme.typography.bodyLarge,
        color = MonoOs7Palette.InkSecondary.copy(alpha = 0.88f),
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 12.dp),
      )
    }

    MonoOs7PrimaryPillButton(
      label = stringResource(R.string.monoos7_get_started),
      onClick = onGetStarted,
      modifier = Modifier.testTag("monoos7_get_started_button"),
    )
  }
}

@Composable
fun SetupLanguageStep(
  selectedLanguage: String,
  onSelectLanguage: (String) -> Unit,
  onContinue: () -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  Column(
    modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    SetupStepHeader(
      title = stringResource(R.string.monoos7_language_title),
      subtitle = stringResource(R.string.monoos7_language_subtitle),
    )

    MonoOs7GlassCard(modifier = Modifier.weight(1f).fillMaxWidth()) {
      LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize().testTag("monoos7_language_list"),
      ) {
        items(items = MonoOs7SetupCatalog.LANGUAGES, key = { it.code }) { lang ->
          val selected = selectedLanguage.equals(lang.englishName, ignoreCase = true)
          val rowScale by
            animateFloatAsState(
              targetValue = if (selected) 1.0f else 0.985f,
              animationSpec = MonoOs7FloatSpring,
              label = "lang_scale_${lang.code}",
            )
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .graphicsLayer { scaleX = rowScale; scaleY = rowScale }
                .clip(RoundedCornerShape(18.dp))
                .background(
                  if (selected) {
                    Brush.linearGradient(
                      listOf(
                        MonoOs7Palette.ElectricCyan.copy(alpha = 0.28f),
                        MonoOs7Palette.LuminousViolet.copy(alpha = 0.24f),
                      ),
                    )
                  } else {
                    SolidColor(Color.White.copy(alpha = 0.06f))
                  },
                )
                .border(
                  width = if (selected) 1.1.dp else 0.7.dp,
                  color = if (selected) MonoOs7Palette.ElectricCyan.copy(alpha = 0.80f) else Color.White.copy(alpha = 0.14f),
                  shape = RoundedCornerShape(18.dp),
                )
                .clickable {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  onSelectLanguage(lang.englishName)
                }
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("monoos7_lang_${lang.code}"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = lang.englishName,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold),
                color = MonoOs7Palette.InkPrimary,
              )
              Text(
                text = lang.nativeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MonoOs7Palette.InkMuted,
              )
            }
            Icon(
              imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
              contentDescription = null,
              tint = if (selected) MonoOs7Palette.ElectricCyan else Color.White.copy(alpha = 0.36f),
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }
    }

    MonoOs7PrimaryPillButton(
      label = stringResource(R.string.monoos7_continue),
      onClick = onContinue,
      modifier = Modifier.testTag("monoos7_continue_language"),
    )
  }
}

@Composable
fun SetupRegionStep(
  selectedRegion: String,
  onSelectRegion: (String) -> Unit,
  onContinue: () -> Unit,
) {
  val haptics = LocalHapticFeedback.current
  var query by remember { mutableStateOf("") }
  val filtered =
    remember(query) {
      val trimmed = query.trim().lowercase()
      if (trimmed.isEmpty()) MonoOs7SetupCatalog.REGIONS
      else MonoOs7SetupCatalog.REGIONS.filter {
        it.name.lowercase().contains(trimmed) || it.regionTag.lowercase().contains(trimmed)
      }
    }

  Column(
    modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    SetupStepHeader(
      title = stringResource(R.string.monoos7_region_title),
      subtitle = stringResource(R.string.monoos7_region_subtitle),
    )

    // Searchable glass bar.
    MonoOs7GlassCard(shape = CircleShape) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(Icons.Rounded.Search, contentDescription = null, tint = MonoOs7Palette.ElectricCyan, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f)) {
          if (query.isEmpty()) {
            Text(
              text = stringResource(R.string.monoos7_region_search_hint),
              style = MaterialTheme.typography.bodyMedium,
              color = MonoOs7Palette.InkMuted,
            )
          }
          BasicTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MonoOs7Palette.InkPrimary),
            cursorBrush = SolidColor(MonoOs7Palette.ElectricCyan),
            modifier = Modifier.fillMaxWidth().testTag("monoos7_region_search"),
          )
        }
        if (query.isNotEmpty()) {
          IconButton(onClick = { query = "" }) {
            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_clear_search), tint = MonoOs7Palette.InkSecondary, modifier = Modifier.size(18.dp))
          }
        }
      }
    }

    MonoOs7GlassCard(modifier = Modifier.weight(1f).fillMaxWidth()) {
      if (filtered.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Text(
            text = stringResource(R.string.monoos7_region_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = MonoOs7Palette.InkMuted,
          )
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxSize().testTag("monoos7_region_list"),
        ) {
          items(items = filtered, key = { it.code }) { region ->
            val selected = selectedRegion.equals(region.name, ignoreCase = true)
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(18.dp))
                  .background(
                    if (selected) {
                      Brush.linearGradient(
                        listOf(
                          MonoOs7Palette.ElectricCyan.copy(alpha = 0.28f),
                          MonoOs7Palette.LuminousViolet.copy(alpha = 0.24f),
                        ),
                      )
                    } else {
                      SolidColor(Color.White.copy(alpha = 0.06f))
                    },
                  )
                  .border(
                    width = if (selected) 1.1.dp else 0.7.dp,
                    color = if (selected) MonoOs7Palette.ElectricCyan.copy(alpha = 0.80f) else Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(18.dp),
                  )
                  .clickable {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectRegion(region.name)
                  }
                  .padding(horizontal = 16.dp, vertical = 14.dp)
                  .testTag("monoos7_region_${region.code}"),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = region.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold),
                    color = MonoOs7Palette.InkPrimary,
                  )
                  if (region.pinnedTop) {
                    Row(
                      modifier =
                        Modifier.clip(CircleShape)
                          .background(MonoOs7Palette.SolarAmber.copy(alpha = 0.22f))
                          .border(0.6.dp, MonoOs7Palette.SolarAmber.copy(alpha = 0.55f), CircleShape)
                          .padding(horizontal = 7.dp, vertical = 2.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                      Icon(Icons.Rounded.PushPin, contentDescription = null, tint = MonoOs7Palette.SolarAmber, modifier = Modifier.size(10.dp))
                      Text(
                        text = stringResource(R.string.monoos7_region_pinned_badge),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = MonoOs7Palette.SolarAmber,
                      )
                    }
                  }
                }
                Text(
                  text = region.regionTag,
                  style = MaterialTheme.typography.labelSmall,
                  color = MonoOs7Palette.InkMuted,
                )
              }
              Icon(
                imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (selected) MonoOs7Palette.ElectricCyan else Color.White.copy(alpha = 0.36f),
                modifier = Modifier.size(22.dp),
              )
            }
          }
        }
      }
    }

    MonoOs7PrimaryPillButton(
      label = stringResource(R.string.monoos7_continue),
      onClick = onContinue,
      modifier = Modifier.testTag("monoos7_continue_region"),
    )
  }
}

@Composable
fun SetupAppearanceStep(
  previewFullColor: Boolean,
  previewIslandEnabled: Boolean,
  onToggleFullColor: (Boolean) -> Unit,
  onToggleIslandPreview: (Boolean) -> Unit,
  onContinue: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    SetupStepHeader(
      title = stringResource(R.string.monoos7_appearance_title),
      subtitle = stringResource(R.string.monoos7_appearance_subtitle),
    )

    Column(
      modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Live mini launcher preview card (strictly preview-only inside Setup Wizard).
      MonoOs7GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
        val previewBg by
          animateColorAsState(
            targetValue = if (previewFullColor) Color(0xFF1E1B4B).copy(alpha = 0.55f) else Color(0xFF070B14).copy(alpha = 0.85f),
            label = "preview_bg_color",
          )
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .background(previewBg)
              .padding(18.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "9:41",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
              color = Color.White,
            )
            Box(
              modifier =
                Modifier.clip(CircleShape)
                  .background(Color.White.copy(alpha = 0.14f))
                  .padding(horizontal = 10.dp, vertical = 3.dp),
            ) {
              Text(
                text = stringResource(R.string.monoos7_preview_only_badge),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                color = MonoOs7Palette.ElectricCyan,
              )
            }
          }

          // Animated Origin Island preview capsule.
          val islandAlpha by
            animateFloatAsState(
              targetValue = if (previewIslandEnabled) 1f else 0.18f,
              animationSpec = MonoOs7FloatSpring,
              label = "preview_island_alpha",
            )
          val islandScale by
            animateFloatAsState(
              targetValue = if (previewIslandEnabled) 1f else 0.82f,
              animationSpec = MonoOs7FloatSpring,
              label = "preview_island_scale",
            )
          Box(
            modifier =
              Modifier.graphicsLayer { alpha = islandAlpha; scaleX = islandScale; scaleY = islandScale }
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.82f))
                .border(0.8.dp, Color.White.copy(alpha = 0.32f), CircleShape)
                .padding(horizontal = 20.dp, vertical = 8.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(MonoOs7Palette.EmeraldMint))
              Text(
                text = if (previewIslandEnabled) "Origin Island Active" else "Origin Island Hidden",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
              )
            }
          }

          // Mini 3D glass icon preview row.
          Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val colors =
              if (previewFullColor) {
                listOf(MonoOs7Palette.ElectricCyan, MonoOs7Palette.LuminousViolet, MonoOs7Palette.WarmPeach, MonoOs7Palette.EmeraldMint)
              } else {
                listOf(Color(0xFF334155), Color(0xFF475569), Color(0xFF1E293B), Color(0xFF3F4C63))
              }
            colors.forEach { tint ->
              Box(
                modifier =
                  Modifier.size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.verticalGradient(listOf(tint.copy(alpha = 0.90f), tint.copy(alpha = 0.45f))))
                    .border(0.9.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
              )
            }
          }
        }
      }

      // Theme preview selector cards.
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        AppearancePreviewCard(
          title = stringResource(R.string.monoos7_theme_full_color),
          selected = previewFullColor,
          swatchColors = listOf(MonoOs7Palette.ElectricCyan, MonoOs7Palette.LuminousViolet, MonoOs7Palette.WarmPeach),
          onClick = { onToggleFullColor(true) },
          modifier = Modifier.weight(1f).testTag("monoos7_preview_fullcolor"),
        )
        AppearancePreviewCard(
          title = stringResource(R.string.monoos7_theme_dark),
          selected = !previewFullColor,
          swatchColors = listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF38BDF8)),
          onClick = { onToggleFullColor(false) },
          modifier = Modifier.weight(1f).testTag("monoos7_preview_dark"),
        )
      }

      // Origin Island preview toggle row.
      MonoOs7GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MonoOs7Palette.ElectricCyan, modifier = Modifier.size(22.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.monoos7_origin_island_preview_title),
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
              color = MonoOs7Palette.InkPrimary,
            )
            Text(
              text = stringResource(R.string.monoos7_origin_island_preview_desc),
              style = MaterialTheme.typography.labelSmall,
              color = MonoOs7Palette.InkMuted,
            )
          }
          Switch(
            checked = previewIslandEnabled,
            onCheckedChange = onToggleIslandPreview,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MonoOs7Palette.ElectricCyan),
            modifier = Modifier.testTag("monoos7_preview_island_switch"),
          )
        }
      }
    }

    MonoOs7PrimaryPillButton(
      label = stringResource(R.string.monoos7_continue),
      onClick = onContinue,
      modifier = Modifier.testTag("monoos7_continue_appearance"),
    )
  }
}

@Composable
private fun AppearancePreviewCard(
  title: String,
  selected: Boolean,
  swatchColors: List<Color>,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  MonoOs7GlassCard(
    shape = RoundedCornerShape(22.dp),
    elevated = selected,
    modifier =
      modifier
        .clickable(onClick = onClick)
        .border(
          width = if (selected) 1.5.dp else 0.dp,
          color = if (selected) MonoOs7Palette.ElectricCyan else Color.Transparent,
          shape = RoundedCornerShape(22.dp),
        ),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        swatchColors.forEach { color ->
          Box(modifier = Modifier.size(18.dp).clip(CircleShape).background(color))
        }
      }
      Text(
        text = title,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = MonoOs7Palette.InkPrimary,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Icon(
        imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
        contentDescription = null,
        tint = if (selected) MonoOs7Palette.ElectricCyan else Color.White.copy(alpha = 0.4f),
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

@Composable
fun SetupWifiStep(
  quickActionState: QuickActionSystemState,
  onOpenWifiPanel: () -> Unit,
  onContinue: () -> Unit,
) {
  val statusText =
    when {
      quickActionState.isWifiConnected -> stringResource(R.string.monoos7_wifi_connected)
      quickActionState.isWifiEnabled -> stringResource(R.string.monoos7_wifi_on)
      else -> stringResource(R.string.monoos7_wifi_off)
    }
  val statusTint =
    when {
      quickActionState.isWifiConnected -> MonoOs7Palette.EmeraldMint
      quickActionState.isWifiEnabled -> MonoOs7Palette.ElectricCyan
      else -> MonoOs7Palette.InkMuted
    }

  Column(
    modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    SetupStepHeader(
      title = stringResource(R.string.monoos7_wifi_title),
      subtitle = stringResource(R.string.monoos7_wifi_subtitle),
    )

    MonoOs7GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          modifier =
            Modifier.size(72.dp)
              .clip(CircleShape)
              .background(statusTint.copy(alpha = 0.20f))
              .border(1.2.dp, statusTint.copy(alpha = 0.56f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = if (quickActionState.isWifiEnabled) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
            contentDescription = null,
            tint = statusTint,
            modifier = Modifier.size(34.dp),
          )
        }
        Text(
          text = statusText,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = MonoOs7Palette.InkPrimary,
        )
        MonoOs7SecondaryPillButton(
          label = stringResource(R.string.monoos7_wifi_open_panel),
          onClick = onOpenWifiPanel,
          modifier = Modifier.testTag("monoos7_open_wifi_button"),
        )
      }
    }

    MonoOs7PrimaryPillButton(
      label = stringResource(R.string.monoos7_continue),
      onClick = onContinue,
      modifier = Modifier.testTag("monoos7_continue_wifi"),
    )
  }
}

@Composable
fun SetupSecurityStep(
  onOpenSecuritySettings: () -> Unit,
  onOpenLocationSettings: () -> Unit,
  onContinue: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    SetupStepHeader(
      title = stringResource(R.string.monoos7_security_title),
      subtitle = stringResource(R.string.monoos7_security_subtitle),
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      MonoOs7GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
              modifier =
                Modifier.size(46.dp)
                  .clip(RoundedCornerShape(15.dp))
                  .background(MonoOs7Palette.LuminousViolet.copy(alpha = 0.24f))
                  .border(0.9.dp, MonoOs7Palette.LuminousViolet.copy(alpha = 0.60f), RoundedCornerShape(15.dp)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Rounded.Face, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.monoos7_face_passcode_title),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MonoOs7Palette.InkPrimary,
              )
              Text(
                text = stringResource(R.string.monoos7_face_passcode_desc),
                style = MaterialTheme.typography.labelSmall,
                color = MonoOs7Palette.InkMuted,
              )
            }
          }
          MonoOs7SecondaryPillButton(
            label = stringResource(R.string.monoos7_open_security),
            onClick = onOpenSecuritySettings,
            modifier = Modifier.testTag("monoos7_open_security_button"),
          )
        }
      }

      MonoOs7GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
              modifier =
                Modifier.size(46.dp)
                  .clip(RoundedCornerShape(15.dp))
                  .background(MonoOs7Palette.ElectricCyan.copy(alpha = 0.22f))
                  .border(0.9.dp, MonoOs7Palette.ElectricCyan.copy(alpha = 0.56f), RoundedCornerShape(15.dp)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MonoOs7Palette.ElectricCyan, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.monoos7_location_title),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MonoOs7Palette.InkPrimary,
              )
              Text(
                text = stringResource(R.string.monoos7_location_desc),
                style = MaterialTheme.typography.labelSmall,
                color = MonoOs7Palette.InkMuted,
              )
            }
          }
          MonoOs7SecondaryPillButton(
            label = stringResource(R.string.monoos7_location_manage),
            onClick = onOpenLocationSettings,
            modifier = Modifier.testTag("monoos7_open_location_button"),
          )
        }
      }
    }

    MonoOs7PrimaryPillButton(
      label = stringResource(R.string.monoos7_continue),
      onClick = onContinue,
      modifier = Modifier.testTag("monoos7_continue_security"),
    )
  }
}

@Composable
fun SetupMonoAiStep(
  isInstalled: Boolean,
  onConnectMonoAi: () -> Unit,
  onContinue: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    SetupStepHeader(
      title = stringResource(R.string.monoos7_ai_title),
      subtitle = stringResource(R.string.monoos7_ai_subtitle),
    )

    MonoOs7GlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          modifier =
            Modifier.size(72.dp)
              .clip(RoundedCornerShape(22.dp))
              .background(
                Brush.linearGradient(
                  listOf(MonoOs7Palette.ElectricCyan, MonoOs7Palette.LuminousViolet),
                ),
              )
              .border(1.2.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(22.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
        }
        Text(
          text = stringResource(R.string.monoos7_ai_card_title),
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = MonoOs7Palette.InkPrimary,
        )
        Text(
          text =
            stringResource(
              if (isInstalled) R.string.monoos7_ai_installed
              else R.string.monoos7_ai_not_installed,
            ),
          style = MaterialTheme.typography.bodySmall,
          color = if (isInstalled) MonoOs7Palette.EmeraldMint else MonoOs7Palette.InkMuted,
          textAlign = TextAlign.Center,
        )
        MonoOs7SecondaryPillButton(
          label =
            stringResource(
              if (isInstalled) R.string.monoos7_ai_connect_button
              else R.string.monoos7_ai_learn_more,
            ),
          onClick = onConnectMonoAi,
          modifier = Modifier.testTag("monoos7_connect_ai_button"),
        )
      }
    }

    MonoOs7PrimaryPillButton(
      label = stringResource(R.string.monoos7_continue),
      onClick = onContinue,
      modifier = Modifier.testTag("monoos7_continue_ai"),
    )
  }
}

@Composable
fun SetupTermsStep(
  onAgree: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    SetupStepHeader(
      title = stringResource(R.string.monoos7_terms_title),
      subtitle = stringResource(R.string.monoos7_terms_subtitle),
    )

    MonoOs7GlassCard(elevated = true, modifier = Modifier.weight(1f).fillMaxWidth()) {
      Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        TermsRow(
          icon = Icons.Rounded.VerifiedUser,
          title = "On-Device Preferences",
          body = "Your selected language, region, Home layout, folders, Quick Notes, and widget stack stay stored privately on your device.",
        )
        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
        TermsRow(
          icon = Icons.Rounded.Shield,
          title = "Optional Permissions Only",
          body = "Location, Calendar, Bluetooth, Notification Access, and System Settings shortcuts are only used when you choose to enable those features.",
        )
        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
        TermsRow(
          icon = Icons.Rounded.AutoAwesome,
          title = "Companion App Integration",
          body = "Spotlight prompts and assistant actions hand off cleanly to your installed Mono AI Chat app, with browser search fallback if unavailable.",
        )
      }
    }

    MonoOs7PrimaryPillButton(
      label = stringResource(R.string.monoos7_terms_agree),
      onClick = onAgree,
      modifier = Modifier.testTag("monoos7_agree_terms_button"),
    )
  }
}

@Composable
private fun TermsRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, body: String) {
  Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
    Box(
      modifier =
        Modifier.size(34.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(MonoOs7Palette.ElectricCyan.copy(alpha = 0.18f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(icon, contentDescription = null, tint = MonoOs7Palette.ElectricCyan, modifier = Modifier.size(18.dp))
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MonoOs7Palette.InkPrimary)
      Text(body, style = MaterialTheme.typography.bodySmall, color = MonoOs7Palette.InkSecondary.copy(alpha = 0.86f))
    }
  }
}

@Composable
fun SetupCompleteStep(
  selectedLanguage: String,
  selectedRegion: String,
  onEnterHome: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Spacer(modifier = Modifier.height(8.dp))

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      MonoOs7GlowingOrb(size = 164.dp, celebrationBoost = true)

      Text(
        text = stringResource(R.string.monoos7_welcome_title),
        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
        color = MonoOs7Palette.InkPrimary,
        textAlign = TextAlign.Center,
      )

      Text(
        text = stringResource(R.string.monoos7_welcome_subtitle),
        style = MaterialTheme.typography.bodyLarge,
        color = MonoOs7Palette.InkSecondary.copy(alpha = 0.88f),
        textAlign = TextAlign.Center,
      )

      MonoOs7GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            Text("Language", style = MaterialTheme.typography.labelSmall, color = MonoOs7Palette.InkMuted)
            Text(selectedLanguage, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MonoOs7Palette.InkPrimary)
          }
          Column(horizontalAlignment = Alignment.End) {
            Text("Region", style = MaterialTheme.typography.labelSmall, color = MonoOs7Palette.InkMuted)
            Text(selectedRegion, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MonoOs7Palette.InkPrimary)
          }
        }
      }
    }

    MonoOs7PrimaryPillButton(
      label = stringResource(R.string.monoos7_enter_home),
      onClick = onEnterHome,
      modifier = Modifier.testTag("monoos7_enter_home_button"),
    )
  }
}

@Composable
private fun SetupStepHeader(title: String, subtitle: String) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
    Text(
      text = title,
      style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
      color = MonoOs7Palette.InkPrimary,
    )
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = MonoOs7Palette.InkSecondary.copy(alpha = 0.84f),
    )
  }
}
