package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppEntry
import com.example.model.HomeFolder
import com.example.ui.theme.MonoGlass
import kotlinx.coroutines.delay

private const val MAX_FOLDER_APPS = 9
private const val MAX_FOLDER_TITLE_LEN = 24

private val FolderItemPopSpring =
  spring<Float>(
    dampingRatio = 0.72f,
    stiffness = 360f,
  )

/**
 * Immersive full-screen frosted Dark 3D Liquid Glass folder popup view with customizable folder
 * titles, one-tap category preset chips, live unread badge counters, staggered spring app reveals,
 * an Edit/Organize mode, an in-folder Add App picker, and a floating glass bottom action bar.
 */
@Composable
fun ExpandedFolderOverlay(
  folder: HomeFolder?,
  apps: List<AppEntry>,
  onDismiss: () -> Unit,
  onLaunchApp: (AppEntry, Rect) -> Unit,
  onRenameFolder: (folderId: String, newTitle: String, announce: Boolean) -> Unit,
  onRemoveAppFromFolder: (folderId: String, packageName: String) -> Unit,
  onDissolveFolder: (folderId: String) -> Unit,
  allApps: List<AppEntry> = emptyList(),
  onAddAppToFolder: ((folderId: String, app: AppEntry) -> Unit)? = null,
  sourceRect: Rect = Rect.Zero,
) {
  val glass = MonoGlass

  AnimatedVisibility(
    visible = folder != null,
    enter = fadeIn(animationSpec = spring(dampingRatio = 0.80f, stiffness = 420f)),
    exit = fadeOut(animationSpec = spring(dampingRatio = 0.84f, stiffness = 440f)),
  ) {
    val active = folder ?: return@AnimatedVisibility
    val expandProgress by
      transition.animateFloat(
        transitionSpec = { spring(dampingRatio = 0.72f, stiffness = 360f) },
        label = "folder_3d_expand_progress",
      ) { state ->
        if (state == EnterExitState.Visible) 1f else 0f
      }
    val expandScale = 0.36f + 0.64f * expandProgress
    val expandTiltX = (1f - expandProgress) * 9f
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val titleFocusRequester = remember { FocusRequester() }

    var isEditingTitle by remember(active.id) { mutableStateOf(false) }
    var isOrganizing by remember(active.id) { mutableStateOf(false) }
    var showAddAppsSheet by remember(active.id) { mutableStateOf(false) }
    var confirmUngroup by remember(active.id) { mutableStateOf(false) }
    var titleField by
      remember(active.id) {
        mutableStateOf(TextFieldValue(active.title, TextRange(active.title.length)))
      }

    // Keep draft in sync when external title updates arrive while not actively typing.
    LaunchedEffect(active.title, isEditingTitle) {
      if (!isEditingTitle && titleField.text != active.title) {
        titleField = TextFieldValue(active.title, TextRange(active.title.length))
      }
    }

    LaunchedEffect(isEditingTitle) {
      if (isEditingTitle) {
        titleField = TextFieldValue(titleField.text, TextRange(0, titleField.text.length))
        delay(80L)
        runCatching { titleFocusRequester.requestFocus() }
        keyboardController?.show()
      }
    }

    // Auto-clear armed ungroup confirmation after 3.5s so accidental taps expire safely.
    LaunchedEffect(confirmUngroup) {
      if (confirmUngroup) {
        delay(3500L)
        confirmUngroup = false
      }
    }

    val defaultFolderName = stringResource(R.string.folder_default_name)
    val commitTitle: (String, Boolean) -> Unit = { raw, announce ->
      val cleaned = raw.trim().ifEmpty { defaultFolderName }.take(MAX_FOLDER_TITLE_LEN)
      titleField = TextFieldValue(cleaned, TextRange(cleaned.length))
      val changed = cleaned != active.title
      isEditingTitle = false
      focusManager.clearFocus()
      keyboardController?.hide()
      if (changed) {
        onRenameFolder(active.id, cleaned, announce)
      }
    }

    val dismissPopup: () -> Unit = {
      if (isEditingTitle) {
        commitTitle(titleField.text, true)
      } else {
        focusManager.clearFocus()
        keyboardController?.hide()
      }
      onDismiss()
    }

    BackHandler(
      enabled = isEditingTitle || showAddAppsSheet || isOrganizing || confirmUngroup,
    ) {
      when {
        isEditingTitle -> commitTitle(titleField.text, true)
        showAddAppsSheet -> showAddAppsSheet = false
        confirmUngroup -> confirmUngroup = false
        isOrganizing -> isOrganizing = false
      }
    }

    val uniqueFolderApps =
      remember(apps) {
        val seenPkgs = HashSet<String>()
        val seenLabels = HashSet<String>()
        apps.filter { app ->
          val key = app.label.replace(Regex("\\s+"), " ").trim().lowercase()
          seenPkgs.add(app.packageName) && (key.isEmpty() || seenLabels.add(key))
        }.take(MAX_FOLDER_APPS)
      }

    val isGoogleFolder = active.id == DEFAULT_GOOGLE_FOLDER_ID
    val googleSlots =
      remember(isGoogleFolder, uniqueFolderApps) {
        if (isGoogleFolder) resolveGoogleFolderSlots(uniqueFolderApps) else emptyList()
      }
    val displayedCount = if (isGoogleFolder) googleSlots.size else uniqueFolderApps.size

    val notifCounts = LocalNotificationCounts.current
    val badgeConfig = LocalNotificationBadgeConfig.current
    val totalUnread =
      remember(uniqueFolderApps, notifCounts) {
        uniqueFolderApps.sumOf { notifCounts[it.packageName] ?: 0 }
      }

    val titlePresets =
      listOf(
        stringResource(R.string.folder_preset_social),
        stringResource(R.string.folder_preset_work),
        stringResource(R.string.folder_preset_media),
        stringResource(R.string.folder_preset_games),
        stringResource(R.string.folder_preset_tools),
        stringResource(R.string.folder_preset_finance),
        stringResource(R.string.folder_preset_travel),
        stringResource(R.string.folder_preset_utilities),
      )

    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(Color(0xFF030712).copy(alpha = 0.72f))
          .drawBehind {
            // Subtle dual aurora ambient bloom behind the floating glass folder card.
            drawRect(
              brush =
                Brush.radialGradient(
                  colors = listOf(glass.accentCyan.copy(alpha = 0.20f), Color.Transparent),
                  center = Offset(size.width * 0.22f, size.height * 0.26f),
                  radius = size.minDimension * 0.85f,
                ),
            )
            drawRect(
              brush =
                Brush.radialGradient(
                  colors = listOf(glass.accentViolet.copy(alpha = 0.22f), Color.Transparent),
                  center = Offset(size.width * 0.80f, size.height * 0.74f),
                  radius = size.minDimension * 0.90f,
                ),
            )
          }
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {
              when {
                isEditingTitle -> commitTitle(titleField.text, true)
                showAddAppsSheet -> showAddAppsSheet = false
                confirmUngroup -> confirmUngroup = false
                else -> dismissPopup()
              }
            },
          )
          .testTag("expanded_folder_overlay"),
    ) {
      // Top-right frosted Close button anchored cleanly beneath status bars.
      LiquidGlassSurface(
        shape = CircleShape,
        elevated = true,
        strongAuroraBorder = true,
        shadowElevation = 10.dp,
        modifier =
          Modifier.align(Alignment.TopEnd)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(top = 12.dp, end = 16.dp)
            .size(48.dp),
      ) {
        IconButton(
          onClick = dismissPopup,
          modifier = Modifier.fillMaxSize().testTag("folder_close_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.folder_close_cd),
            tint = glass.textPrimary,
            modifier = Modifier.size(22.dp),
          )
        }
      }

      // Centered full-screen folder hero anchored smoothly to the tapped folder's exact origin rect.
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val originOffsetX =
          if (sourceRect.width > 4f && sourceRect.height > 4f) {
            sourceRect.center.x - constraints.maxWidth * 0.5f
          } else {
            0f
          }
        val originOffsetY =
          if (sourceRect.width > 4f && sourceRect.height > 4f) {
            sourceRect.center.y - constraints.maxHeight * 0.5f
          } else {
            0f
          }

        Column(
          modifier =
            Modifier.fillMaxSize()
              .windowInsetsPadding(WindowInsets.statusBars)
              .windowInsetsPadding(WindowInsets.navigationBars)
              .windowInsetsPadding(WindowInsets.ime)
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 20.dp, vertical = 20.dp)
              .graphicsLayer {
                val safeScale = expandScale.coerceAtLeast(0.20f)
                scaleX = safeScale
                scaleY = safeScale
                translationX = originOffsetX * (1f - expandProgress)
                translationY = originOffsetY * (1f - expandProgress)
                rotationX = expandTiltX
                cameraDistance = 16f * density
                alpha = expandProgress.coerceIn(0f, 1f)
              },
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
        Spacer(modifier = Modifier.height(28.dp))

        // Customizable Folder Title header (display mode ↔ glowing inline editor + quick presets).
        AnimatedContent(
          targetState = isEditingTitle,
          transitionSpec = {
            (fadeIn(MonoMotion.SheetSpring) + scaleIn(initialScale = 0.94f, animationSpec = MonoMotion.SheetSpring))
              .togetherWith(
                fadeOut(MonoMotion.SheetSpring) + scaleOut(targetScale = 0.94f, animationSpec = MonoMotion.SheetSpring),
              )
          },
          label = "folder_title_mode",
        ) { editing ->
          if (editing) {
            Column(
              modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              LiquidGlassSurface(
                shape = RoundedCornerShape(24.dp),
                elevated = true,
                strongAuroraBorder = true,
                shadowElevation = 18.dp,
                modifier =
                  Modifier.fillMaxWidth()
                    .clickable(
                      interactionSource = remember { MutableInteractionSource() },
                      indication = null,
                      onClick = {},
                    ),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Box(modifier = Modifier.weight(1f)) {
                    if (titleField.text.isEmpty()) {
                      Text(
                        text = stringResource(R.string.folder_rename_hint),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = glass.textMuted,
                      )
                    }
                    BasicTextField(
                      value = titleField,
                      onValueChange = { next ->
                        if (next.text.length <= MAX_FOLDER_TITLE_LEN) {
                          titleField = next
                        } else {
                          titleField = next.copy(text = next.text.take(MAX_FOLDER_TITLE_LEN))
                        }
                      },
                      singleLine = true,
                      textStyle =
                        MaterialTheme.typography.headlineSmall.copy(
                          color = glass.textPrimary,
                          fontWeight = FontWeight.Bold,
                        ),
                      cursorBrush = SolidColor(glass.accentCyan),
                      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                      keyboardActions = KeyboardActions(onDone = { commitTitle(titleField.text, true) }),
                      modifier =
                        Modifier.fillMaxWidth()
                          .focusRequester(titleFocusRequester)
                          .testTag("folder_title_input"),
                    )
                  }
                  if (titleField.text.isNotEmpty()) {
                    IconButton(
                      onClick = { titleField = TextFieldValue("") },
                      modifier = Modifier.testTag("folder_title_clear_button"),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.folder_clear_title_cd),
                        tint = glass.textSecondary,
                        modifier = Modifier.size(18.dp),
                      )
                    }
                  }
                  IconButton(
                    onClick = { commitTitle(titleField.text, true) },
                    modifier = Modifier.testTag("folder_title_save_button"),
                  ) {
                    Box(
                      modifier =
                        Modifier.size(34.dp)
                          .clip(CircleShape)
                          .background(
                            Brush.linearGradient(
                              listOf(glass.accentCyan, glass.accentViolet),
                            ),
                          ),
                      contentAlignment = Alignment.Center,
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = stringResource(R.string.folder_save_title_cd),
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                      )
                    }
                  }
                }
              }

              // Character count & one-tap quick category preset chips.
              Text(
                text = stringResource(R.string.folder_title_counter_format, titleField.text.length),
                style = MaterialTheme.typography.labelSmall,
                color = glass.textSecondary,
              )

              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                titlePresets.forEach { preset ->
                  val isSelected = titleField.text.equals(preset, ignoreCase = true)
                  Surface(
                    onClick = {
                      titleField = TextFieldValue(preset, TextRange(preset.length))
                      commitTitle(preset, true)
                    },
                    shape = CircleShape,
                    color =
                      if (isSelected) glass.accentCyan.copy(alpha = 0.28f)
                      else glass.glassFillColor.copy(alpha = 0.72f),
                    modifier =
                      Modifier.minimumInteractiveComponentSize()
                        .border(
                          width = 0.9.dp,
                          brush = if (isSelected) glass.auroraBorderBrush else glass.subtleFrostBorderBrush,
                          shape = CircleShape,
                        )
                        .testTag("folder_preset_${preset.lowercase()}"),
                  ) {
                    Text(
                      text = preset,
                      style =
                        MaterialTheme.typography.labelMedium.copy(
                          fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        ),
                      color = if (isSelected) Color.White else glass.textPrimary,
                      modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    )
                  }
                }
              }
            }
          } else {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier =
                  Modifier.clip(RoundedCornerShape(20.dp))
                    .clickable(
                      interactionSource = remember { MutableInteractionSource() },
                      indication = ripple(bounded = true, color = glass.accentCyan.copy(alpha = 0.25f)),
                      onClick = { isEditingTitle = true },
                    )
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("folder_title_display"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = active.title,
                  style =
                    MaterialTheme.typography.headlineLarge.copy(
                      fontWeight = FontWeight.Bold,
                      letterSpacing = (-0.5).sp,
                    ),
                  color = glass.textPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  textAlign = TextAlign.Center,
                )
                Box(
                  modifier =
                    Modifier.size(28.dp)
                      .clip(CircleShape)
                      .background(Color.White.copy(alpha = 0.12f))
                      .border(0.8.dp, glass.subtleFrostBorderBrush, CircleShape),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = stringResource(R.string.folder_tap_to_rename_cd, active.title),
                    tint = glass.textSecondary,
                    modifier = Modifier.size(15.dp),
                  )
                }
              }

              // Metadata pills: live app count & aggregated unread badge count.
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                FolderMetaPill(
                  icon = Icons.Rounded.GridView,
                  label = stringResource(R.string.folder_app_count_format, displayedCount),
                  tint = glass.textSecondary,
                  borderColor = Color.White.copy(alpha = 0.16f),
                )
                if (totalUnread > 0) {
                  val badgeAccent = Color(badgeConfig.color.fillArgb)
                  FolderMetaPill(
                    label = stringResource(R.string.folder_unread_count_format, totalUnread),
                    tint = Color.White,
                    fillColor = badgeAccent.copy(alpha = 0.30f),
                    borderColor = badgeAccent.copy(alpha = 0.65f),
                  )
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Main floating Dark 3D Liquid Glass 3×3 folder card with spring 3D expand animation.
        LiquidGlassSurface(
          shape = RoundedCornerShape(36.dp),
          elevated = true,
          strongAuroraBorder = true,
          shadowElevation = 30.dp,
          modifier =
            Modifier.fillMaxWidth()
              .widthIn(max = 420.dp)
              .graphicsLayer {
                scaleX = expandScale
                scaleY = expandScale
                cameraDistance = 16f * density
                rotationX = expandTiltX
              }
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                  if (isEditingTitle) commitTitle(titleField.text, true)
                },
              ),
        ) {
          BoxWithConstraints(
            modifier =
              Modifier.fillMaxWidth()
                .background(
                  Brush.verticalGradient(
                    listOf(
                      Color.White.copy(alpha = 0.11f),
                      glass.glassElevatedFillColor,
                      Color(0xFF070C18).copy(alpha = 0.62f),
                    ),
                  ),
                )
                .padding(horizontal = 18.dp, vertical = 22.dp),
          ) {
            val iconSize = (maxWidth / 4.8f).coerceIn(54.dp, 68.dp)
            val showAddTile =
              !isGoogleFolder && isOrganizing && onAddAppToFolder != null && uniqueFolderApps.size < MAX_FOLDER_APPS
            val totalSlots =
              if (isGoogleFolder) googleSlots.size
              else uniqueFolderApps.size + (if (showAddTile) 1 else 0)
            val rowCount = ((totalSlots + 2) / 3).coerceAtLeast(1)

            Column(
              modifier = Modifier.fillMaxWidth(),
              verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
              for (rowIdx in 0 until rowCount) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceEvenly,
                  verticalAlignment = Alignment.Top,
                ) {
                  for (colIdx in 0 until 3) {
                    val slotIdx = rowIdx * 3 + colIdx
                    val googleSlot = if (isGoogleFolder) googleSlots.getOrNull(slotIdx) else null
                    val app =
                      when {
                        isGoogleFolder -> (googleSlot as? GoogleFolderSlot.Installed)?.app
                        else -> uniqueFolderApps.getOrNull(slotIdx)
                      }
                    val fallbackSpec = (googleSlot as? GoogleFolderSlot.Fallback)?.spec
                    val isAddSlot = showAddTile && slotIdx == uniqueFolderApps.size
                    Box(
                      modifier = Modifier.weight(1f),
                      contentAlignment = Alignment.Center,
                    ) {
                      when {
                        fallbackSpec != null -> {
                          StaggeredFolderIconSlot(
                            index = slotIdx,
                            folderId = active.id,
                          ) {
                            GoogleFallbackTile(
                              spec = fallbackSpec,
                              iconSize = iconSize,
                            )
                          }
                        }
                        app != null -> {
                          StaggeredFolderIconSlot(
                            index = slotIdx,
                            folderId = active.id,
                          ) {
                            var bounds by remember { mutableStateOf(Rect.Zero) }
                            Box(contentAlignment = Alignment.TopEnd) {
                              LauncherAppIconTile(
                                app = app,
                                iconSize = iconSize,
                                showLabel = true,
                                enableLongClick = true,
                                enableLiquidTouch = true,
                                onClick = {
                                  if (isOrganizing) {
                                    isOrganizing = false
                                  } else {
                                    dismissPopup()
                                    onLaunchApp(app, bounds)
                                  }
                                },
                                onLongClick = { isOrganizing = !isOrganizing },
                                onBoundsChanged = { bounds = it },
                              )
                              androidx.compose.animation.AnimatedVisibility(
                                visible = isOrganizing,
                                enter = scaleIn(initialScale = 0.2f, animationSpec = FolderItemPopSpring) + fadeIn(),
                                exit = scaleOut(targetScale = 0.2f) + fadeOut(),
                                modifier = Modifier.align(Alignment.TopEnd),
                              ) {
                                Box(
                                  modifier =
                                    Modifier.minimumInteractiveComponentSize()
                                      .clickable { onRemoveAppFromFolder(active.id, app.packageName) }
                                      .testTag("folder_remove_${app.packageName}"),
                                  contentAlignment = Alignment.Center,
                                ) {
                                  Box(
                                    modifier =
                                      Modifier.size(24.dp)
                                        .clip(CircleShape)
                                        .background(glass.destructiveColor)
                                        .border(1.2.dp, Color.White.copy(alpha = 0.90f), CircleShape),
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
                        isAddSlot -> {
                          AddAppGlassSlot(
                            iconSize = iconSize,
                            onClick = { showAddAppsSheet = true },
                          )
                        }
                        else -> Spacer(modifier = Modifier.size(iconSize))
                      }
                    }
                  }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Floating frosted bottom action bar: Edit/Done, Rename, and safe two-tap Ungroup.
        LiquidGlassSurface(
          shape = CircleShape,
          elevated = true,
          strongAuroraBorder = true,
          shadowElevation = 18.dp,
          modifier =
            Modifier.widthIn(max = 420.dp)
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
              ),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            FolderActionPill(
              icon = if (isOrganizing) Icons.Rounded.Check else Icons.Rounded.Tune,
              label =
                stringResource(
                  if (isOrganizing) R.string.edit_mode_done else R.string.folder_edit_action,
                ),
              accent = if (isOrganizing) glass.accentCyan else glass.textPrimary,
              active = isOrganizing,
              onClick = {
                confirmUngroup = false
                isOrganizing = !isOrganizing
              },
              testTag = "folder_edit_button",
            )
            FolderActionPill(
              icon = Icons.Rounded.Edit,
              label = stringResource(R.string.folder_rename_action),
              accent = if (isEditingTitle) glass.accentCyan else glass.textPrimary,
              active = isEditingTitle,
              onClick = {
                confirmUngroup = false
                isEditingTitle = true
              },
              testTag = "folder_rename_button",
            )
            FolderActionPill(
              icon = Icons.Rounded.DeleteOutline,
              label =
                stringResource(
                  if (confirmUngroup) R.string.folder_ungroup_confirm else R.string.folder_ungroup,
                ),
              accent = glass.destructiveColor,
              active = confirmUngroup,
              onClick = {
                if (confirmUngroup) {
                  confirmUngroup = false
                  onDissolveFolder(active.id)
                } else {
                  confirmUngroup = true
                }
              },
              testTag = "folder_ungroup_button",
            )
          }
        }
        }
      }

      // In-folder frosted Dark 3D Liquid Glass "Add Apps" picker sheet.
      if (onAddAppToFolder != null) {
        val folderPackages = remember(active.packages) { active.packages.toSet() }
        val addableApps =
          remember(allApps, folderPackages) {
            val seenLabels = HashSet<String>()
            allApps.filter { app ->
              val norm = app.label.replace(Regex("\\s+"), " ").trim().lowercase()
              app.packageName !in folderPackages && (norm.isEmpty() || seenLabels.add(norm))
            }.sortedBy { it.label.lowercase() }
          }
        AnimatedVisibility(
          visible = showAddAppsSheet,
          enter = slideInVertically(initialOffsetY = { it / 2 }, animationSpec = MonoMotion.SheetSlideSpring) + fadeIn(),
          exit = slideOutVertically(targetOffsetY = { it / 2 }, animationSpec = MonoMotion.SheetSlideSpring) + fadeOut(),
          modifier = Modifier.align(Alignment.BottomCenter),
        ) {
          InFolderAddAppSheet(
            apps = addableApps,
            onDismiss = { showAddAppsSheet = false },
            onSelectApp = { selected ->
              onAddAppToFolder(active.id, selected)
              if (uniqueFolderApps.size + 1 >= MAX_FOLDER_APPS) {
                showAddAppsSheet = false
              }
            },
          )
        }
      }
    }
  }
}

@Composable
private fun StaggeredFolderIconSlot(
  index: Int,
  folderId: String,
  content: @Composable () -> Unit,
) {
  val progress = remember(folderId) { Animatable(0f) }
  LaunchedEffect(folderId, index) {
    delay((index * 24L).coerceAtMost(180L))
    progress.animateTo(1f, animationSpec = FolderItemPopSpring)
  }
  Box(
    modifier =
      Modifier.graphicsLayer {
        val p = progress.value
        val s = 0.78f + (0.22f * p)
        scaleX = s
        scaleY = s
        translationY = (1f - p) * 18.dp.toPx()
        alpha = p.coerceIn(0f, 1f)
      },
  ) {
    content()
  }
}

@Composable
private fun AddAppGlassSlot(
  iconSize: androidx.compose.ui.unit.Dp,
  onClick: () -> Unit,
) {
  val glass = MonoGlass
  Column(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .padding(vertical = 6.dp, horizontal = 4.dp)
        .testTag("folder_add_app_slot"),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier =
        Modifier.size(iconSize)
          .clip(DefaultIosSquircleShape)
          .background(Color.White.copy(alpha = 0.08f))
          .border(1.2.dp, glass.auroraBorderBrush, DefaultIosSquircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.Add,
        contentDescription = stringResource(R.string.folder_add_app_title),
        tint = glass.accentCyan,
        modifier = Modifier.size(iconSize * 0.44f),
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = stringResource(R.string.folder_add_app_tile),
      style = MaterialTheme.typography.labelMedium,
      color = glass.textSecondary,
      maxLines = 1,
    )
  }
}

@Composable
private fun FolderMetaPill(
  label: String,
  tint: Color,
  borderColor: Color,
  icon: ImageVector? = null,
  fillColor: Color = Color.White.copy(alpha = 0.09f),
) {
  Row(
    modifier =
      Modifier.clip(CircleShape)
        .background(fillColor)
        .border(0.8.dp, borderColor, CircleShape)
        .padding(horizontal = 12.dp, vertical = 5.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    if (icon != null) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(13.dp),
      )
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
      color = tint,
      maxLines = 1,
    )
  }
}

@Composable
private fun FolderActionPill(
  icon: ImageVector,
  label: String,
  accent: Color,
  active: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  val bg = if (active) accent.copy(alpha = 0.22f) else Color.Transparent
  Row(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .heightIn(min = 44.dp)
        .clip(CircleShape)
        .background(bg)
        .border(
          width = if (active) 0.9.dp else 0.dp,
          color = if (active) accent.copy(alpha = 0.65f) else Color.Transparent,
          shape = CircleShape,
        )
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = accent.copy(alpha = 0.28f)),
          onClick = onClick,
        )
        .padding(horizontal = 14.dp, vertical = 10.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = accent,
      modifier = Modifier.size(18.dp),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
      color = accent,
      maxLines = 1,
    )
  }
}

@Composable
private fun InFolderAddAppSheet(
  apps: List<AppEntry>,
  onDismiss: () -> Unit,
  onSelectApp: (AppEntry) -> Unit,
) {
  val glass = MonoGlass
  var query by remember { mutableStateOf("") }
  val filtered =
    remember(apps, query) {
      val q = query.trim().lowercase()
      if (q.isEmpty()) apps
      else apps.filter { it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q) }
    }

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .windowInsetsPadding(WindowInsets.navigationBars)
        .windowInsetsPadding(WindowInsets.ime)
        .padding(horizontal = 12.dp, vertical = 12.dp),
    contentAlignment = Alignment.BottomCenter,
  ) {
    LiquidGlassSurface(
      shape = RoundedCornerShape(30.dp),
      elevated = true,
      strongAuroraBorder = true,
      shadowElevation = 28.dp,
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 460.dp)
          .heightIn(max = 420.dp)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {},
          )
          .testTag("folder_add_app_sheet"),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .background(Color(0xFF0A1020).copy(alpha = 0.88f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.FolderOpen,
            contentDescription = null,
            tint = glass.accentCyan,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.folder_add_app_title),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = glass.textPrimary,
            modifier = Modifier.weight(1f),
          )
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.folder_close_cd),
              tint = glass.textSecondary,
            )
          }
        }

        // Frosted search field.
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.08f))
              .border(0.8.dp, glass.subtleFrostBorderBrush, CircleShape)
              .padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = glass.textSecondary,
            modifier = Modifier.size(18.dp),
          )
          Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
              Text(
                text = stringResource(R.string.folder_add_app_search_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textMuted,
              )
            }
            BasicTextField(
              value = query,
              onValueChange = { query = it },
              singleLine = true,
              textStyle = MaterialTheme.typography.bodyMedium.copy(color = glass.textPrimary),
              cursorBrush = SolidColor(glass.accentCyan),
              modifier = Modifier.fillMaxWidth().testTag("folder_add_app_search_input"),
            )
          }
          if (query.isNotEmpty()) {
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clickable { query = "" },
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.cd_clear_search),
                tint = glass.textSecondary,
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }

        if (filtered.isEmpty()) {
          Box(
            modifier = Modifier.fillMaxWidth().height(120.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(R.string.folder_add_app_empty),
              style = MaterialTheme.typography.bodyMedium,
              color = glass.textSecondary,
            )
          }
        } else {
          LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp),
            contentPadding = PaddingValues(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(filtered, key = { "${it.packageName}_${it.activityName}" }) { app ->
              LauncherAppIconTile(
                app = app,
                iconSize = 48.dp,
                showLabel = true,
                enableLongClick = false,
                onClick = { onSelectApp(app) },
                onLongClick = {},
              )
            }
          }
        }
      }
    }
  }
}
