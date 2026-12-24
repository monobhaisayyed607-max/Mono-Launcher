package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.model.QuickNotesUiState
import com.example.ui.theme.MonoGlass

/**
 * Full-screen frosted Dark 3D Liquid Glass expanded Quick Notes editor overlay.
 * Shares the exact live local note store with every Quick Notes widget on Today & Home screens.
 */
@Composable
fun ExpandedQuickNotesEditor(
  visible: Boolean,
  state: QuickNotesUiState,
  actions: QuickNotesActions,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val haptics = LocalHapticFeedback.current

  if (visible) {
    BackHandler { actions.onCloseExpandedEditor() }
  }

  AnimatedVisibility(
    visible = visible,
    enter =
      fadeIn(animationSpec = spring(dampingRatio = 0.86f, stiffness = QuickNotesSpringStiffness)) +
        scaleIn(initialScale = 0.94f, animationSpec = spring(dampingRatio = 0.86f, stiffness = QuickNotesSpringStiffness)),
    exit =
      fadeOut(animationSpec = spring(dampingRatio = 0.9f, stiffness = QuickNotesSpringStiffness)) +
        scaleOut(targetScale = 0.95f, animationSpec = spring(dampingRatio = 0.9f, stiffness = QuickNotesSpringStiffness)),
    modifier = modifier.fillMaxSize().zIndex(60f),
  ) {
    val active = state.activeNote
    var titleDraft by remember(active.id) { mutableStateOf(active.title) }
    var bodyDraft by remember(active.id) { mutableStateOf(active.content) }

    LaunchedEffect(active.id, active.title) {
      if (active.title != titleDraft) titleDraft = active.title
    }
    LaunchedEffect(active.id, active.content) {
      if (active.content != bodyDraft) bodyDraft = active.content
    }

    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(glass.overlayScrimColor)
          .background(
            Brush.verticalGradient(
              listOf(
                QuickNotesAmber.copy(alpha = 0.12f),
                Color.Transparent,
                glass.accentCyan.copy(alpha = 0.10f),
              ),
            ),
          )
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {},
          )
          .statusBarsPadding()
          .navigationBarsPadding()
          .imePadding()
          .testTag("expanded_quick_notes_editor"),
    ) {
      Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Top bar: Close, Saved pulse, Pin, Delete.
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          IconButton(
            onClick = actions.onCloseExpandedEditor,
            modifier = Modifier.testTag("quick_notes_editor_close"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.quick_notes_close_editor_cd),
              tint = glass.textPrimary,
            )
          }

          QuickNoteSavedPulsePill(syncState = state.syncState)

          Row(verticalAlignment = Alignment.CenterVertically) {
            val pinScale by
              animateFloatAsState(
                targetValue = if (active.isPinned) 1.18f else 1.0f,
                animationSpec = QuickNotesSpring,
                label = "editor_pin_scale",
              )
            IconButton(
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                actions.onTogglePin(active.id)
              },
              modifier = Modifier.testTag("quick_notes_editor_pin"),
            ) {
              Icon(
                imageVector = Icons.Rounded.PushPin,
                contentDescription = stringResource(if (active.isPinned) R.string.quick_notes_unpin else R.string.quick_notes_pin),
                tint = if (active.isPinned) QuickNotesAmber else glass.textSecondary,
                modifier = Modifier.size(20.dp).graphicsLayer { scaleX = pinScale; scaleY = pinScale },
              )
            }
            IconButton(
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                actions.onDeleteNote(active.id)
              },
              modifier = Modifier.testTag("quick_notes_editor_delete"),
            ) {
              Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = stringResource(R.string.quick_notes_delete_cd),
                tint = glass.destructiveColor,
                modifier = Modifier.size(21.dp),
              )
            }
          }
        }

        // Horizontal quick switcher strip + New button.
        QuickNoteSwitcherStrip(
          notes = state.sortedNotes,
          activeNoteId = active.id,
          onSelectNote = actions.onSelectNote,
          onCreateNote = actions.onCreateNote,
        )

        // Main frosted glass note studio card.
        LiquidGlassSurface(
          shape = RoundedCornerShape(28.dp),
          elevated = true,
          strongAuroraBorder = true,
          shadowElevation = 18.dp,
          modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
          AnimatedContent(
            targetState = active.id,
            transitionSpec = {
              (fadeIn(spring(dampingRatio = 0.86f, stiffness = QuickNotesSpringStiffness)) +
                slideInHorizontally(spring(dampingRatio = 0.86f, stiffness = QuickNotesSpringStiffness)) { it / 10 })
                .togetherWith(
                  fadeOut(spring(dampingRatio = 0.86f, stiffness = QuickNotesSpringStiffness)) +
                    slideOutHorizontally(spring(dampingRatio = 0.86f, stiffness = QuickNotesSpringStiffness)) { -it / 10 },
                )
            },
            label = "expanded_note_switch",
            modifier = Modifier.fillMaxSize(),
          ) { _ ->
            Column(
              modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              BasicTextField(
                value = titleDraft,
                onValueChange = {
                  titleDraft = it
                  actions.onUpdateTitle(it)
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.titleLarge.copy(color = glass.textPrimary, fontWeight = FontWeight.Bold),
                cursorBrush = SolidColor(QuickNotesAmber),
                modifier = Modifier.fillMaxWidth().testTag("quick_notes_editor_title"),
                decorationBox = { inner ->
                  if (titleDraft.isEmpty()) {
                    Text(
                      text = stringResource(R.string.quick_notes_title_hint),
                      style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                      color = glass.textMuted,
                    )
                  }
                  inner()
                },
              )

              HorizontalDivider(color = glass.dividerColor.copy(alpha = 0.45f))

              BasicTextField(
                value = bodyDraft,
                onValueChange = {
                  bodyDraft = it
                  actions.onUpdateContent(it)
                },
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = glass.textPrimary),
                cursorBrush = SolidColor(QuickNotesAmber),
                modifier = Modifier.weight(1f).fillMaxWidth().testTag("quick_notes_editor_body"),
                decorationBox = { inner ->
                  if (bodyDraft.isEmpty()) {
                    Text(
                      text = stringResource(R.string.quick_notes_body_hint),
                      style = MaterialTheme.typography.bodyLarge,
                      color = glass.textMuted,
                    )
                  }
                  inner()
                },
              )
            }
          }
        }

        // Bottom floating glass action capsule: Voice, Copy, Clear/Undo, Char count.
        LiquidGlassSurface(
          shape = CircleShape,
          elevated = true,
          shadowElevation = 14.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Surface(
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  actions.onStartVoiceDictation()
                },
                shape = CircleShape,
                color = QuickNotesAmber.copy(alpha = 0.20f),
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .border(0.8.dp, QuickNotesAmber.copy(alpha = 0.56f), CircleShape)
                    .testTag("quick_notes_editor_voice"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(Icons.Rounded.Mic, contentDescription = null, tint = QuickNotesAmber, modifier = Modifier.size(18.dp))
                  Text(
                    text = "Dictate",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = glass.textPrimary,
                  )
                }
              }

              Spacer(modifier = Modifier.width(4.dp))

              IconButton(
                onClick = {
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  actions.onCopyActive()
                },
                modifier = Modifier.testTag("quick_notes_editor_copy"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.ContentCopy,
                  contentDescription = stringResource(R.string.quick_notes_copy),
                  tint = glass.textPrimary,
                  modifier = Modifier.size(19.dp),
                )
              }

              if (state.canUndoClearForActive) {
                Surface(
                  onClick = actions.onUndoClear,
                  shape = CircleShape,
                  color = glass.accentCyan.copy(alpha = 0.20f),
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .border(0.8.dp, glass.accentCyan.copy(alpha = 0.52f), CircleShape)
                      .testTag("quick_notes_editor_undo"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(Icons.Rounded.Undo, contentDescription = null, tint = glass.accentCyan, modifier = Modifier.size(16.dp))
                    Text(
                      text = stringResource(R.string.quick_notes_undo),
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = glass.accentCyan,
                    )
                  }
                }
              } else {
                IconButton(
                  onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    actions.onClearActive()
                  },
                  modifier = Modifier.testTag("quick_notes_editor_clear"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.DeleteSweep,
                    contentDescription = stringResource(R.string.quick_notes_clear),
                    tint = glass.textSecondary,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }

            Text(
              text = stringResource(R.string.quick_notes_char_count, bodyDraft.length),
              style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
              color = glass.textMuted,
              modifier = Modifier.padding(end = 8.dp),
            )
          }
        }
      }
    }
  }
}
