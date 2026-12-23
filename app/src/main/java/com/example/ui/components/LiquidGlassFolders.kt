package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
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
) {
  val glass = MonoGlass
  val preview = apps.take(4)

  Column(
    modifier =
      modifier
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = false, color = glass.accentCyan.copy(alpha = 0.2f)),
          onClick = onClick,
        )
        .testTag("home_folder_${folder.id}"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Box(
      modifier =
        Modifier.size(iconSize)
          .clip(DefaultIosSquircleShape)
          .background(
            if (isMergeHighlighted) {
              Brush.linearGradient(
                listOf(glass.accentCyan.copy(alpha = 0.36f), glass.accentViolet.copy(alpha = 0.34f)),
              )
            } else if (glass.isDark) {
              Brush.verticalGradient(
                listOf(
                  Color(0xFF0A1120).copy(alpha = 0.44f),
                  Color(0xFF060B16).copy(alpha = 0.40f),
                ),
              )
            } else {
              Brush.linearGradient(listOf(Color.White.copy(alpha = 0.56f), Color.White.copy(alpha = 0.44f)))
            },
          )
          .background(
            Brush.verticalGradient(
              0.0f to Color.White.copy(alpha = if (glass.isDark) 0.22f else 0.42f),
              0.38f to Color.Transparent,
            ),
          )
          .border(
            width = if (isMergeHighlighted) 1.6.dp else 1.dp,
            brush = glass.auroraBorderBrush,
            shape = DefaultIosSquircleShape,
          )
          .padding(iconSize * 0.12f),
      contentAlignment = Alignment.Center,
    ) {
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
 * Elastic spring-expanded 3x3 frosted glass folder card (stiffness = MediumLow, damping = 0.84f)
 * with inline editable title, launchable app grid, remove-from-folder badges, and Ungroup action.
 */
@Composable
fun ExpandedFolderOverlay(
  folder: HomeFolder?,
  apps: List<AppEntry>,
  onDismiss: () -> Unit,
  onLaunchApp: (AppEntry, Rect) -> Unit,
  onRenameFolder: (folderId: String, newTitle: String) -> Unit,
  onRemoveAppFromFolder: (folderId: String, packageName: String) -> Unit,
  onDissolveFolder: (folderId: String) -> Unit,
) {
  val glass = MonoGlass

  AnimatedVisibility(
    visible = folder != null,
    enter = fadeIn(MonoMotion.AppSpring),
    exit = fadeOut(MonoMotion.AppSpring),
  ) {
    val active = folder ?: return@AnimatedVisibility
    var draftTitle by remember(active.id) { mutableStateOf(active.title) }

    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(glass.overlayScrimColor.copy(alpha = if (glass.isDark) 0.72f else 0.56f))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {
              if (draftTitle.trim() != active.title) {
                onRenameFolder(active.id, draftTitle)
              }
              onDismiss()
            },
          )
          .testTag("expanded_folder_overlay"),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 360.dp)
            .padding(horizontal = 24.dp)
            .animateEnterExit(
              enter = scaleIn(initialScale = 0.72f, animationSpec = MonoMotion.AppSpring),
              exit = scaleOut(targetScale = 0.78f, animationSpec = MonoMotion.AppSpring),
            )
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {},
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Inline editable folder title above the 3x3 card.
        Box(
          modifier =
            Modifier.clip(RoundedCornerShape(16.dp))
              .background(
                if (glass.isDark) Color.White.copy(alpha = 0.10f)
                else Color.White.copy(alpha = 0.62f),
              )
              .border(0.75.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(16.dp))
              .padding(horizontal = 18.dp, vertical = 10.dp),
          contentAlignment = Alignment.Center,
        ) {
          BasicTextField(
            value = draftTitle,
            onValueChange = { next ->
              draftTitle = next.take(24)
              onRenameFolder(active.id, draftTitle)
            },
            singleLine = true,
            textStyle =
              MaterialTheme.typography.headlineSmall.copy(
                color = glass.textPrimary,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
              ),
            cursorBrush = SolidColor(glass.accentCyan),
            modifier = Modifier.testTag("folder_title_input"),
          )
        }

        // Frosted 3x3 glass card.
        LiquidGlassSurface(
          shape = RoundedCornerShape(32.dp),
          elevated = true,
          strongAuroraBorder = true,
          shadowElevation = 26.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            apps.take(9).chunked(3).forEach { rowApps ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
              ) {
                for (i in 0 until 3) {
                  val app = rowApps.getOrNull(i)
                  Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                  ) {
                    if (app != null) {
                      var bounds by remember { mutableStateOf(Rect.Zero) }
                      Box {
                        LauncherAppIconTile(
                          app = app,
                          iconSize = 58.dp,
                          showLabel = true,
                          enableLongClick = false,
                          onClick = {
                            onDismiss()
                            onLaunchApp(app, bounds)
                          },
                          onLongClick = {},
                          onBoundsChanged = { bounds = it },
                        )
                        // Subtle remove-from-folder chip at top-right.
                        Box(
                          modifier =
                            Modifier.align(Alignment.TopEnd)
                              .size(22.dp)
                              .clip(CircleShape)
                              .background(glass.destructiveColor.copy(alpha = 0.90f))
                              .border(0.75.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                              .clickable { onRemoveAppFromFolder(active.id, app.packageName) },
                          contentAlignment = Alignment.Center,
                        ) {
                          Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = stringResource(R.string.folder_remove_app_cd, app.label),
                            tint = Color.White,
                            modifier = Modifier.size(14.dp),
                          )
                        }
                      }
                    }
                  }
                }
              }
            }

            // Footer actions: Ungroup & Close
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(R.string.folder_ungroup),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = glass.destructiveColor,
                modifier =
                  Modifier.clip(RoundedCornerShape(14.dp))
                    .clickable { onDissolveFolder(active.id) }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("folder_ungroup_button"),
              )
              Text(
                text = stringResource(R.string.edit_mode_done),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = glass.accentCyan,
                modifier =
                  Modifier.clip(RoundedCornerShape(14.dp))
                    .clickable {
                      if (draftTitle.trim() != active.title) {
                        onRenameFolder(active.id, draftTitle)
                      }
                      onDismiss()
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
              )
            }
          }
        }
      }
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
