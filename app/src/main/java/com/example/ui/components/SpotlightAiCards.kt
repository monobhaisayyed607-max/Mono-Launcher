package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppEntry
import com.example.ui.theme.MonoGlass

private const val SpotlightCardSpringStiffness = 3200f
private const val INITIAL_PROMPT_COUNT = 5

private val SpotlightFloatSpring =
  spring<Float>(dampingRatio = 0.86f, stiffness = SpotlightCardSpringStiffness)

private val SpotlightSizeSpring =
  spring<IntSize>(dampingRatio = 0.86f, stiffness = SpotlightCardSpringStiffness)

enum class SpotlightAiTab {
  ASK_AI,
  HOT_APPS,
  MINI_GAMES,
}

@Immutable
private data class AppHighlightRowData(
  val titleRes: Int,
  val descRes: Int,
  val icon: ImageVector,
  val accent: Color,
)

private val APP_HIGHLIGHTS_LIST =
  listOf(
    AppHighlightRowData(
      titleRes = R.string.spotlight_highlight_1_title,
      descRes = R.string.spotlight_highlight_1_desc,
      icon = Icons.Rounded.DirectionsRun,
      accent = Color(0xFF38BDF8),
    ),
    AppHighlightRowData(
      titleRes = R.string.spotlight_highlight_2_title,
      descRes = R.string.spotlight_highlight_2_desc,
      icon = Icons.Rounded.Restaurant,
      accent = Color(0xFFFBBF24),
    ),
    AppHighlightRowData(
      titleRes = R.string.spotlight_highlight_3_title,
      descRes = R.string.spotlight_highlight_3_desc,
      icon = Icons.Rounded.PieChart,
      accent = Color(0xFFA78BFA),
    ),
    AppHighlightRowData(
      titleRes = R.string.spotlight_highlight_4_title,
      descRes = R.string.spotlight_highlight_4_desc,
      icon = Icons.Rounded.WaterDrop,
      accent = Color(0xFF22D3EE),
    ),
    AppHighlightRowData(
      titleRes = R.string.spotlight_highlight_5_title,
      descRes = R.string.spotlight_highlight_5_desc,
      icon = Icons.Rounded.MonitorWeight,
      accent = Color(0xFF34D399),
    ),
  )

/**
 * Frosted Dark 3D Liquid Glass fallback banner shown inside Spotlight when the user attempts
 * to send a prompt to Mono AI Chat and the companion app is not installed on the device.
 */
@Composable
fun MonoAiFallbackBanner(
  query: String?,
  onSearchWeb: (String) -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  AnimatedVisibility(
    visible = !query.isNullOrBlank(),
    enter = expandVertically(animationSpec = SpotlightSizeSpring) + fadeIn(SpotlightFloatSpring),
    exit = shrinkVertically(animationSpec = SpotlightSizeSpring) + fadeOut(SpotlightFloatSpring),
    modifier = modifier.fillMaxWidth(),
  ) {
    val activeQuery = query.orEmpty()
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .padding(bottom = 12.dp)
          .clip(RoundedCornerShape(20.dp))
          .background(
            Brush.linearGradient(
              listOf(
                Color(0xFF38BDF8).copy(alpha = 0.16f),
                Color(0xFFA78BFA).copy(alpha = 0.14f),
              ),
            ),
          )
          .border(1.dp, glass.auroraBorderBrush, RoundedCornerShape(20.dp))
          .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp)
          .testTag("spotlight_mono_ai_fallback_banner"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Language,
        contentDescription = null,
        tint = glass.accentCyan,
        modifier = Modifier.size(19.dp),
      )
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = stringResource(R.string.spotlight_mono_ai_fallback_title),
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = Color.White,
          maxLines = 1,
        )
        Text(
          text = stringResource(R.string.spotlight_mono_ai_fallback_body, activeQuery),
          style = MaterialTheme.typography.labelSmall,
          color = Color.White.copy(alpha = 0.78f),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Surface(
        onClick = { onSearchWeb(activeQuery) },
        shape = CircleShape,
        color = glass.accentCyan.copy(alpha = 0.24f),
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .border(0.8.dp, glass.accentCyan.copy(alpha = 0.60f), CircleShape)
            .testTag("spotlight_fallback_search_web"),
      ) {
        Text(
          text = stringResource(R.string.spotlight_search_web_button),
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = Color.White,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        )
      }
      IconButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("spotlight_fallback_dismiss"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = stringResource(R.string.cd_clear_search),
          tint = Color.White.copy(alpha = 0.75f),
          modifier = Modifier.size(17.dp),
        )
      }
    }
  }
}

/**
 * Sleek Dark 3D Liquid Glass "Mono AI Chat — Ask AI" card featuring Ask AI, Hot Apps, and
 * Mini Games tabs, all 9 quick-starter prompts (5 default + inline View more expansion),
 * and real installed top apps & games from the device.
 */
@Composable
fun MonoAiAskCard(
  hotApps: List<AppEntry>,
  gameApps: List<AppEntry>,
  onAskPrompt: (String) -> Unit,
  onLaunchApp: (AppEntry, Rect) -> Unit,
  onLongPressApp: (AppEntry, String) -> Unit,
  onOpenAllApps: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val haptics = LocalHapticFeedback.current
  var selectedTab by remember { mutableStateOf(SpotlightAiTab.ASK_AI) }
  var showAllPrompts by remember { mutableStateOf(false) }

  val prompts =
    listOf(
      stringResource(R.string.spotlight_prompt_1),
      stringResource(R.string.spotlight_prompt_2),
      stringResource(R.string.spotlight_prompt_3),
      stringResource(R.string.spotlight_prompt_4),
      stringResource(R.string.spotlight_prompt_5),
      stringResource(R.string.spotlight_prompt_6),
      stringResource(R.string.spotlight_prompt_7),
      stringResource(R.string.spotlight_prompt_8),
      stringResource(R.string.spotlight_prompt_9),
    )

  LiquidGlassSurface(
    shape = RoundedCornerShape(24.dp),
    shadowElevation = 12.dp,
    strongAuroraBorder = true,
    modifier =
      modifier.fillMaxWidth()
        .animateContentSize(animationSpec = SpotlightSizeSpring)
        .testTag("spotlight_mono_ai_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Card Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier =
            Modifier.size(34.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(
                Brush.linearGradient(
                  listOf(
                    glass.accentCyan.copy(alpha = 0.28f),
                    glass.accentViolet.copy(alpha = 0.30f),
                  ),
                ),
              )
              .border(0.8.dp, glass.auroraBorderBrush, RoundedCornerShape(12.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.spotlight_mono_ai_card_title),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = stringResource(R.string.spotlight_mono_ai_card_subtitle),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.65f),
            maxLines = 1,
          )
        }
      }

      // Tabs Row: Ask AI | Hot Apps | Mini Games
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.06f))
            .border(0.7.dp, Color.White.copy(alpha = 0.12f), CircleShape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        SpotlightTabPill(
          label = stringResource(R.string.spotlight_tab_ask_ai),
          icon = Icons.Rounded.AutoAwesome,
          selected = selectedTab == SpotlightAiTab.ASK_AI,
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            selectedTab = SpotlightAiTab.ASK_AI
          },
          modifier = Modifier.weight(1f).testTag("spotlight_tab_ask_ai"),
        )
        SpotlightTabPill(
          label = stringResource(R.string.spotlight_tab_hot_apps),
          icon = Icons.Rounded.LocalFireDepartment,
          selected = selectedTab == SpotlightAiTab.HOT_APPS,
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            selectedTab = SpotlightAiTab.HOT_APPS
          },
          modifier = Modifier.weight(1f).testTag("spotlight_tab_hot_apps"),
        )
        SpotlightTabPill(
          label = stringResource(R.string.spotlight_tab_mini_games),
          icon = Icons.Rounded.SportsEsports,
          selected = selectedTab == SpotlightAiTab.MINI_GAMES,
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            selectedTab = SpotlightAiTab.MINI_GAMES
          },
          modifier = Modifier.weight(1f).testTag("spotlight_tab_mini_games"),
        )
      }

      // Animated Tab Content
      AnimatedContent(
        targetState = selectedTab,
        transitionSpec = {
          fadeIn(SpotlightFloatSpring).togetherWith(fadeOut(SpotlightFloatSpring))
        },
        label = "spotlight_ai_tab_content",
      ) { tab ->
        when (tab) {
          SpotlightAiTab.ASK_AI -> {
            val visiblePrompts = if (showAllPrompts) prompts else prompts.take(INITIAL_PROMPT_COUNT)
            Column(modifier = Modifier.fillMaxWidth()) {
              visiblePrompts.forEachIndexed { idx, promptText ->
                Row(
                  modifier =
                    Modifier.fillMaxWidth()
                      .minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(14.dp))
                      .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.24f)),
                        onClick = {
                          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                          onAskPrompt(promptText)
                        },
                      )
                      .padding(horizontal = 8.dp, vertical = 12.dp)
                      .testTag("spotlight_prompt_row_$idx"),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Box(
                    modifier =
                      Modifier.size(22.dp)
                        .clip(CircleShape)
                        .background(glass.accentCyan.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.AutoAwesome,
                      contentDescription = null,
                      tint = glass.accentCyan,
                      modifier = Modifier.size(12.dp),
                    )
                  }
                  Text(
                    text = promptText,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = Color.White.copy(alpha = 0.92f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
                  Icon(
                    imageVector = Icons.Rounded.NorthEast,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.48f),
                    modifier = Modifier.size(16.dp),
                  )
                }
                if (idx < visiblePrompts.lastIndex) {
                  HorizontalDivider(
                    color = Color.White.copy(alpha = 0.09f),
                    thickness = 0.7.dp,
                    modifier = Modifier.padding(horizontal = 8.dp),
                  )
                }
              }

              Spacer(modifier = Modifier.height(6.dp))
              val chevronRot by
                animateFloatAsState(
                  targetValue = if (showAllPrompts) 180f else 0f,
                  animationSpec = SpotlightFloatSpring,
                  label = "spotlight_view_more_chevron",
                )
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(0.75.dp, glass.subtleFrostBorderBrush, CircleShape)
                    .clickable {
                      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                      showAllPrompts = !showAllPrompts
                    }
                    .padding(horizontal = 14.dp, vertical = 9.dp)
                    .testTag("spotlight_view_more_button"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text =
                    stringResource(
                      if (showAllPrompts) R.string.spotlight_show_less
                      else R.string.spotlight_view_more,
                    ),
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                  color = glass.accentCyan,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                  imageVector = Icons.Rounded.ExpandMore,
                  contentDescription = null,
                  tint = glass.accentCyan,
                  modifier = Modifier.size(17.dp).graphicsLayer { rotationZ = chevronRot },
                )
              }
            }
          }

          SpotlightAiTab.HOT_APPS -> {
            SpotlightMiniAppGrid(
              apps = hotApps.take(8),
              sourceTag = "spotlight_hot_apps",
              emptyMessage = stringResource(R.string.spotlight_games_empty),
              onLaunchApp = onLaunchApp,
              onLongPressApp = onLongPressApp,
              onOpenAllApps = onOpenAllApps,
            )
          }

          SpotlightAiTab.MINI_GAMES -> {
            SpotlightMiniAppGrid(
              apps = gameApps.take(8),
              sourceTag = "spotlight_mini_games",
              emptyMessage = stringResource(R.string.spotlight_games_empty),
              onLaunchApp = onLaunchApp,
              onLongPressApp = onLongPressApp,
              onOpenAllApps = onOpenAllApps,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SpotlightTabPill(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(CircleShape)
        .background(
          if (selected) {
            Brush.linearGradient(
              listOf(
                glass.accentCyan.copy(alpha = 0.28f),
                glass.accentViolet.copy(alpha = 0.26f),
              ),
            )
          } else {
            SolidColor(Color.Transparent)
          },
        )
        .border(
          width = if (selected) 0.85.dp else 0.dp,
          brush = if (selected) glass.auroraBorderBrush else SolidColor(Color.Transparent),
          shape = CircleShape,
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 8.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) Color.White else Color.White.copy(alpha = 0.58f),
        modifier = Modifier.size(13.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, fontSize = 11.sp),
        color = if (selected) Color.White else Color.White.copy(alpha = 0.68f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun SpotlightMiniAppGrid(
  apps: List<AppEntry>,
  sourceTag: String,
  emptyMessage: String,
  onLaunchApp: (AppEntry, Rect) -> Unit,
  onLongPressApp: (AppEntry, String) -> Unit,
  onOpenAllApps: () -> Unit,
) {
  val glass = MonoGlass
  if (apps.isEmpty()) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = emptyMessage,
        style = MaterialTheme.typography.bodySmall,
        color = Color.White.copy(alpha = 0.68f),
        textAlign = TextAlign.Center,
      )
      Surface(
        onClick = onOpenAllApps,
        shape = CircleShape,
        color = glass.accentCyan.copy(alpha = 0.18f),
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .border(0.8.dp, glass.accentCyan.copy(alpha = 0.45f), CircleShape),
      ) {
        Text(
          text = stringResource(R.string.spotlight_browse_all_apps),
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = Color.White,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
      }
    }
    return
  }

  Column(
    modifier = Modifier.fillMaxWidth().testTag("${sourceTag}_grid"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    apps.chunked(4).forEach { rowApps ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        rowApps.forEach { app ->
          var itemBounds by remember(app.packageName) { mutableStateOf(Rect.Zero) }
          LauncherAppIconTile(
            app = app,
            iconSize = 48.dp,
            showLabel = true,
            labelColor = Color.White.copy(alpha = 0.90f),
            onClick = { onLaunchApp(app, itemBounds) },
            onLongClick = { onLongPressApp(app, sourceTag) },
            onBoundsChanged = { itemBounds = it },
            modifier = Modifier.weight(1f),
          )
        }
        repeat(4 - rowApps.size) {
          Spacer(modifier = Modifier.weight(1f))
        }
      }
    }
  }
}

/**
 * Expandable "App highlights" Dark 3D Liquid Glass card ("Generated by AI") with a smooth
 * spring reveal showing 5 structured highlight rows separated by hairline glass dividers.
 */
@Composable
fun AppHighlightsGlassCard(
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val haptics = LocalHapticFeedback.current
  var isExpanded by remember { mutableStateOf(false) }

  LiquidGlassSurface(
    shape = RoundedCornerShape(24.dp),
    shadowElevation = 12.dp,
    strongAuroraBorder = isExpanded,
    modifier =
      modifier.fillMaxWidth()
        .animateContentSize(animationSpec = SpotlightSizeSpring)
        .testTag("spotlight_app_highlights_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = stringResource(R.string.spotlight_highlights_title),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = glass.accentViolet,
              modifier = Modifier.size(11.dp),
            )
            Text(
              text = stringResource(R.string.spotlight_highlights_generated_by_ai),
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
              color = Color.White.copy(alpha = 0.60f),
            )
          }
        }

        Surface(
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            isExpanded = !isExpanded
          },
          shape = CircleShape,
          color = if (isExpanded) glass.accentViolet.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.10f),
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .border(
                width = 0.8.dp,
                brush = if (isExpanded) glass.auroraBorderBrush else glass.subtleFrostBorderBrush,
                shape = CircleShape,
              )
              .testTag("spotlight_highlights_toggle"),
        ) {
          Text(
            text =
              stringResource(
                if (isExpanded) R.string.spotlight_highlights_hide
                else R.string.spotlight_highlights_show,
              ),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (isExpanded) Color.White else glass.accentCyan,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
          )
        }
      }

      AnimatedVisibility(
        visible = isExpanded,
        enter = expandVertically(animationSpec = SpotlightSizeSpring) + fadeIn(SpotlightFloatSpring),
        exit = shrinkVertically(animationSpec = SpotlightSizeSpring) + fadeOut(SpotlightFloatSpring),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          HorizontalDivider(color = Color.White.copy(alpha = 0.12f), thickness = 0.75.dp)
          Spacer(modifier = Modifier.height(6.dp))

          APP_HIGHLIGHTS_LIST.forEachIndexed { idx, row ->
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(row.accent.copy(alpha = 0.18f))
                    .border(0.7.dp, row.accent.copy(alpha = 0.44f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = row.icon,
                  contentDescription = null,
                  tint = row.accent,
                  modifier = Modifier.size(16.dp),
                )
              }
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Text(
                  text = stringResource(row.titleRes),
                  style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                  color = Color.White,
                )
                Text(
                  text = stringResource(row.descRes),
                  style = MaterialTheme.typography.bodySmall,
                  color = Color.White.copy(alpha = 0.72f),
                )
              }
            }
            if (idx < APP_HIGHLIGHTS_LIST.lastIndex) {
              HorizontalDivider(
                color = Color.White.copy(alpha = 0.10f),
                thickness = 0.7.dp,
              )
            }
          }

          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.spotlight_highlights_generated_by_ai),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = Color.White.copy(alpha = 0.46f),
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }
  }
}
