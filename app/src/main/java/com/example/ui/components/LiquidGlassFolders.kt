package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppEntry
import com.example.model.HomeFolder
import com.example.ui.theme.MonoGlass

/**
 * Compact Liquid Glass folder tile rendered directly on Home Screen grid slots.
 * Displays up to 4 mini app icons inside a rounded frosted squircle with a crisp label underneath.
 */
@Composable
fun FolderPreviewTile(
  folder: HomeFolder,
  apps: List<AppEntry>,
  iconSize: Dp,
  isMergeHighlighted: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enableLiquidTouch: Boolean = true,
  onBoundsChanged: (Rect) -> Unit = {},
) {
  val glass = MonoGlass
  val isGoogleFolder = folder.id == DEFAULT_GOOGLE_FOLDER_ID
  val useThreeByThree = isGoogleFolder || apps.size > 4
  val googleSlots =
    remember(isGoogleFolder, apps) {
      if (isGoogleFolder) resolveGoogleFolderSlots(apps) else emptyList()
    }
  val preview = remember(apps, useThreeByThree) { apps.take(if (useThreeByThree) 9 else 4) }
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val isHovered by interactionSource.collectIsHoveredAsState()
  val liquidTouchState = if (enableLiquidTouch) rememberLiquidTouchGlassState() else null
  val scaleState =
    animateFloatAsState(
      targetValue =
        when {
          isPressed -> 0.88f
          isMergeHighlighted -> 1.08f
          isHovered -> 1.06f
          else -> 1.0f
        },
      animationSpec = if (isPressed || !isHovered) MonoMotion.IconPressSpring else MonoMotion.IconHoverSpring,
      label = "folder_tile_touch_scale",
    )
  val liftDpState =
    animateFloatAsState(
      targetValue =
        when {
          isPressed -> 1.5f
          isHovered || isMergeHighlighted -> -2.0f
          else -> 0f
        },
      animationSpec = if (isPressed || !isHovered) MonoMotion.IconPressSpring else MonoMotion.IconHoverSpring,
      label = "folder_tile_touch_lift",
    )

  Column(
    modifier =
      modifier
        .graphicsLayer {
          val s = scaleState.value
          scaleX = s
          scaleY = s
          translationY = liftDpState.value * density
        }
        .hoverable(interactionSource)
        .clickable(
          interactionSource = interactionSource,
          indication = if (enableLiquidTouch) null else ripple(bounded = false, color = glass.accentCyan.copy(alpha = 0.2f)),
          onClick = onClick,
        )
        .testTag("home_folder_${folder.id}"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    val notifCounts = LocalNotificationCounts.current
    val badgeConfig = LocalNotificationBadgeConfig.current
    val folderUnreadCount =
      remember(folder.packages, notifCounts) {
        folder.packages.sumOf { notifCounts[it] ?: 0 }
      }
    Box(
      modifier =
        Modifier.size(iconSize)
          .onGloballyPositioned { onBoundsChanged(it.boundsInRoot()) }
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
      Box(
        modifier =
          Modifier.fillMaxSize()
            .clip(DefaultIosSquircleShape)
            .background(
              if (isMergeHighlighted) {
                Brush.linearGradient(
                  listOf(glass.accentCyan.copy(alpha = 0.36f), glass.accentViolet.copy(alpha = 0.34f)),
                )
              } else if (glass.isDark) {
                Brush.verticalGradient(
                  listOf(
                    glass.glassElevatedFillColor,
                    glass.glassFillColor,
                  ),
                )
              } else {
                Brush.linearGradient(listOf(Color.White.copy(alpha = 0.56f), Color.White.copy(alpha = 0.44f)))
              },
            )
            .background(
              Brush.verticalGradient(
                0.0f to Color.White.copy(alpha = if (glass.isDark) 0.12f else 0.44f),
                0.38f to Color.Transparent,
              ),
            )
            .let { base ->
              if (liquidTouchState != null) {
                base.liquidTouchGlassOverlay(
                  state = liquidTouchState,
                  glass = glass,
                  shape = DefaultIosSquircleShape,
                )
              } else {
                base
              }
            }
            .border(
              width = if (isMergeHighlighted) 1.6.dp else 1.dp,
              brush = glass.auroraBorderBrush,
              shape = DefaultIosSquircleShape,
            )
            .padding(iconSize * (if (useThreeByThree) 0.105f else 0.12f)),
        contentAlignment = Alignment.Center,
      ) {
        if (useThreeByThree) {
          val miniSize = iconSize * 0.225f
          val gap = iconSize * 0.048f
          Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            for (row in 0 until 3) {
              Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                for (col in 0 until 3) {
                  val idx = row * 3 + col
                  if (isGoogleFolder) {
                    when (val slot = googleSlots.getOrNull(idx)) {
                      is GoogleFolderSlot.Installed ->
                        StyledAppIconBadge(
                          icon = slot.app.icon,
                          size = miniSize,
                          packageName = slot.app.packageName,
                          label = slot.app.label,
                          elevatedShadow = false,
                        )
                      is GoogleFolderSlot.Fallback ->
                        GoogleFallbackBadge(spec = slot.spec, size = miniSize)
                      null -> Spacer(modifier = Modifier.size(miniSize))
                    }
                  } else {
                    preview.getOrNull(idx)?.let {
                      StyledAppIconBadge(
                        icon = it.icon,
                        size = miniSize,
                        packageName = it.packageName,
                        label = it.label,
                        elevatedShadow = false,
                      )
                    } ?: Spacer(modifier = Modifier.size(miniSize))
                  }
                }
              }
            }
          }
        } else {
          val miniSize = iconSize * 0.32f
          Column(verticalArrangement = Arrangement.spacedBy(iconSize * 0.06f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(iconSize * 0.06f)) {
              preview.getOrNull(0)?.let {
                StyledAppIconBadge(icon = it.icon, size = miniSize, packageName = it.packageName, label = it.label, elevatedShadow = false)
              } ?: Spacer(modifier = Modifier.size(miniSize))
              preview.getOrNull(1)?.let {
                StyledAppIconBadge(icon = it.icon, size = miniSize, packageName = it.packageName, label = it.label, elevatedShadow = false)
              } ?: Spacer(modifier = Modifier.size(miniSize))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(iconSize * 0.06f)) {
              preview.getOrNull(2)?.let {
                StyledAppIconBadge(icon = it.icon, size = miniSize, packageName = it.packageName, label = it.label, elevatedShadow = false)
              } ?: Spacer(modifier = Modifier.size(miniSize))
              preview.getOrNull(3)?.let {
                StyledAppIconBadge(icon = it.icon, size = miniSize, packageName = it.packageName, label = it.label, elevatedShadow = false)
              } ?: Spacer(modifier = Modifier.size(miniSize))
            }
          }
        }
      }
      AnimatedNotificationBadge(
        count = folderUnreadCount,
        config = badgeConfig,
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = folder.title,
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
      color = glass.textPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
      modifier = Modifier.padding(horizontal = 2.dp),
    )
  }
}

/**
 * Large 2×2 Dark 3D Liquid Glass folder rendered on the right half of the minimal Vivo-style
 * Page 1 layout. Displays a crisp 3×3 preview grid of Google apps with built-in fallbacks,
 * specular glass borders, interactive liquid touch ripples, and subtle 3D spring press tilt.
 */
@Composable
fun LargeGoogleFolderTile(
  folder: HomeFolder,
  apps: List<AppEntry>,
  preferredSize: Dp,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enableLiquidTouch: Boolean = true,
  onBoundsChanged: (Rect) -> Unit = {},
) {
  val glass = MonoGlass
  val googleSlots = remember(apps) { resolveGoogleFolderSlots(apps) }
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val isHovered by interactionSource.collectIsHoveredAsState()
  val liquidTouchState =
    if (enableLiquidTouch) rememberLiquidTouchGlassState(maxTiltDegrees = 4.2f) else null

  val scaleState =
    animateFloatAsState(
      targetValue =
        when {
          isPressed -> 0.94f
          isHovered -> 1.025f
          else -> 1.0f
        },
      animationSpec = if (isPressed || !isHovered) MonoMotion.IconPressSpring else MonoMotion.IconHoverSpring,
      label = "large_google_folder_scale",
    )
  val liftDpState =
    animateFloatAsState(
      targetValue =
        when {
          isPressed -> 1.5f
          isHovered -> -2.0f
          else -> 0f
        },
      animationSpec = if (isPressed || !isHovered) MonoMotion.IconPressSpring else MonoMotion.IconHoverSpring,
      label = "large_google_folder_lift",
    )

  val notifCounts = LocalNotificationCounts.current
  val badgeConfig = LocalNotificationBadgeConfig.current
  val folderUnreadCount =
    remember(folder.packages, notifCounts) {
      folder.packages.sumOf { notifCounts[it] ?: 0 }
    }

  BoxWithConstraints(
    modifier = modifier,
    contentAlignment = Alignment.TopCenter,
  ) {
    val folderSize = minOf(maxWidth, preferredSize).coerceAtLeast(116.dp)
    val folderShape = RoundedCornerShape((folderSize * 0.21f).coerceIn(24.dp, 32.dp))
    val innerPadding = folderSize * 0.105f
    val gap = folderSize * 0.052f
    val miniSize = ((folderSize - innerPadding * 2f - gap * 2f) / 3f).coerceAtLeast(24.dp)

    Column(
      modifier =
        Modifier
          .graphicsLayer {
            val s = scaleState.value
            scaleX = s
            scaleY = s
            translationY = liftDpState.value * density
          }
          .hoverable(interactionSource)
          .clickable(
            interactionSource = interactionSource,
            indication = if (enableLiquidTouch) null else ripple(bounded = false, color = glass.accentCyan.copy(alpha = 0.2f)),
            onClick = onClick,
          )
          .testTag("home_folder_large_${folder.id}"),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier =
          Modifier.size(folderSize)
            .onGloballyPositioned { onBoundsChanged(it.boundsInRoot()) }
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
        Box(
          modifier =
            Modifier.fillMaxSize()
              .shadow(
                elevation = 16.dp,
                shape = folderShape,
                ambientColor = Color.Black.copy(alpha = 0.42f),
                spotColor = Color.Black.copy(alpha = 0.50f),
              )
              .clip(folderShape)
              .background(
                if (glass.isDark) {
                  Brush.verticalGradient(
                    colors =
                      listOf(
                        Color(0xFF1F2738).copy(alpha = 0.68f),
                        Color(0xFF101522).copy(alpha = 0.78f),
                      ),
                  )
                } else {
                  Brush.verticalGradient(
                    colors =
                      listOf(
                        Color.White.copy(alpha = 0.62f),
                        Color(0xFFE7EEF8).copy(alpha = 0.50f),
                      ),
                  )
                },
              )
              .background(
                Brush.linearGradient(
                  0.0f to Color.White.copy(alpha = if (glass.isDark) 0.16f else 0.48f),
                  0.42f to Color.Transparent,
                  1.0f to glass.accentCyan.copy(alpha = if (glass.isDark) 0.06f else 0.04f),
                ),
              )
              .let { base ->
                if (liquidTouchState != null) {
                  base.liquidTouchGlassOverlay(
                    state = liquidTouchState,
                    glass = glass,
                    shape = folderShape,
                  )
                } else {
                  base
                }
              }
              .border(
                width = 1.dp,
                brush =
                  Brush.linearGradient(
                    0.0f to Color.White.copy(alpha = if (glass.isDark) 0.40f else 0.80f),
                    0.45f to Color.White.copy(alpha = if (glass.isDark) 0.14f else 0.35f),
                    1.0f to glass.accentCyan.copy(alpha = if (glass.isDark) 0.24f else 0.22f),
                  ),
                shape = folderShape,
              )
              .padding(innerPadding),
          contentAlignment = Alignment.Center,
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            for (row in 0 until 3) {
              Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                for (col in 0 until 3) {
                  val idx = row * 3 + col
                  when (val slot = googleSlots.getOrNull(idx)) {
                    is GoogleFolderSlot.Installed ->
                      StyledAppIconBadge(
                        icon = slot.app.icon,
                        size = miniSize,
                        packageName = slot.app.packageName,
                        label = slot.app.label,
                        elevatedShadow = false,
                      )
                    is GoogleFolderSlot.Fallback ->
                      GoogleFallbackBadge(spec = slot.spec, size = miniSize)
                    null -> Spacer(modifier = Modifier.size(miniSize))
                  }
                }
              }
            }
          }
        }
        AnimatedNotificationBadge(
          count = folderUnreadCount,
          config = badgeConfig,
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = folder.title,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
        color = glass.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 4.dp),
      )
    }
  }
}

/**
 * Compact frosted Liquid Glass Folder Picker opened from the Quick Action Pill ("Folder")
 * so users can group any app into a new or existing folder.
 */
@Composable
fun FolderPickerOverlay(
  app: AppEntry?,
  existingFolders: List<HomeFolder>,
  onDismiss: () -> Unit,
  onCreateFolder: (app: AppEntry, title: String) -> Unit,
  onAddToFolder: (app: AppEntry, folderId: String) -> Unit,
) {
  val glass = MonoGlass

  AnimatedVisibility(
    visible = app != null,
    enter = fadeIn(MonoMotion.SheetSpring),
    exit = fadeOut(MonoMotion.SheetSpring),
  ) {
    val activeApp = app ?: return@AnimatedVisibility
    val defaultName = stringResource(R.string.folder_default_name)
    var newName by remember(activeApp.packageName) { mutableStateOf(defaultName) }

    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(glass.overlayScrimColor.copy(alpha = 0.64f))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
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
            .widthIn(max = 380.dp)
            .padding(horizontal = 24.dp)
            .animateEnterExit(
              enter = scaleIn(initialScale = 0.88f, animationSpec = MonoMotion.SheetSpring),
              exit = scaleOut(targetScale = 0.92f, animationSpec = MonoMotion.SheetSpring),
            )
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {},
            ),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.folder_picker_title),
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
              color = glass.textPrimary,
              modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.cd_close_drawer),
                tint = glass.textSecondary,
              )
            }
          }

          // New Folder creator row.
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                  if (glass.isDark) Color.White.copy(alpha = 0.08f)
                  else Color.White.copy(alpha = 0.56f),
                )
                .border(0.8.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(18.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.CreateNewFolder,
              contentDescription = null,
              tint = glass.accentCyan,
              modifier = Modifier.size(20.dp),
            )
            Box(modifier = Modifier.weight(1f)) {
              if (newName.isEmpty()) {
                Text(
                  text = stringResource(R.string.folder_rename_hint),
                  style = MaterialTheme.typography.bodyMedium,
                  color = glass.textMuted,
                )
              }
              BasicTextField(
                value = newName,
                onValueChange = { newName = it.take(24) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = glass.textPrimary),
                cursorBrush = SolidColor(glass.accentCyan),
                modifier = Modifier.fillMaxWidth(),
              )
            }
            Box(
              modifier =
                Modifier.clip(CircleShape)
                  .background(
                    Brush.linearGradient(
                      listOf(glass.accentCyan.copy(alpha = 0.34f), glass.accentViolet.copy(alpha = 0.32f)),
                    ),
                  )
                  .clickable { onCreateFolder(activeApp, newName) }
                  .padding(horizontal = 12.dp, vertical = 7.dp),
            ) {
              Text(
                text = stringResource(R.string.folder_create_new),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = glass.textPrimary,
              )
            }
          }

          if (existingFolders.isNotEmpty()) {
            LazyColumn(
              modifier = Modifier.fillMaxWidth().height((existingFolders.size * 52).coerceAtMost(200).dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              items(existingFolders, key = { it.id }) { folder ->
                Row(
                  modifier =
                    Modifier.fillMaxWidth()
                      .height(48.dp)
                      .clip(RoundedCornerShape(16.dp))
                      .background(
                        if (glass.isDark) Color.White.copy(alpha = 0.05f)
                        else Color.White.copy(alpha = 0.42f),
                      )
                      .clickable { onAddToFolder(activeApp, folder.id) }
                      .padding(horizontal = 14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Folder,
                    contentDescription = null,
                    tint = glass.accentCyan,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                    text = folder.title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = glass.textPrimary,
                    modifier = Modifier.weight(1f),
                  )
                  Text(
                    text = "${folder.packages.size}/9",
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textSecondary,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
