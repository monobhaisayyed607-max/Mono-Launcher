package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.QuickNoteItem
import com.example.model.QuickNoteSyncState
import com.example.model.QuickNotesUiState
import com.example.ui.theme.MonoGlass

internal val QuickNotesAmber = Color(0xFFFBBF24)
internal val QuickNotesSavedMint = Color(0xFF34D399)

internal const val QuickNotesSpringStiffness = 3200f

internal val QuickNotesSpring =
  spring<Float>(
    dampingRatio = 0.86f,
    stiffness = QuickNotesSpringStiffness,
  )

/** Shared action contract for every Quick Notes glass card and the full-screen expanded editor. */
@Immutable
data class QuickNotesActions(
  val onUpdateContent: (String) -> Unit = {},
  val onUpdateTitle: (String) -> Unit = {},
  val onSelectNote: (String) -> Unit = {},
  val onCycleNextNote: () -> Unit = {},
  val onCreateNote: () -> Unit = {},
  val onTogglePin: (String) -> Unit = {},
  val onDeleteNote: (String) -> Unit = {},
  val onClearActive: () -> Unit = {},
  val onUndoClear: () -> Unit = {},
  val onCopyActive: () -> Unit = {},
  val onStartVoiceDictation: () -> Unit = {},
  val onOpenExpandedEditor: () -> Unit = {},
  val onCloseExpandedEditor: () -> Unit = {},
)

val LocalQuickNotesActions = staticCompositionLocalOf { QuickNotesActions() }

/**
 * Animated auto-sync status pill displaying live Saving… / Saved / Auto-synced feedback
 * with a soft spring dot pulse.
 */
@Composable
fun QuickNoteSavedPulsePill(
  syncState: QuickNoteSyncState,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val dotColor by
    animateColorAsState(
      targetValue =
        when (syncState) {
          QuickNoteSyncState.SAVING -> QuickNotesAmber
          QuickNoteSyncState.SAVED -> QuickNotesSavedMint
          QuickNoteSyncState.IDLE -> glass.accentCyan.copy(alpha = 0.78f)
        },
      animationSpec = spring(dampingRatio = 0.86f, stiffness = QuickNotesSpringStiffness),
      label = "quick_note_sync_dot_color",
    )
  val dotScale by
    animateFloatAsState(
      targetValue =
        when (syncState) {
          QuickNoteSyncState.SAVING -> 1.25f
          QuickNoteSyncState.SAVED -> 1.38f
          QuickNoteSyncState.IDLE -> 1.0f
        },
      animationSpec = QuickNotesSpring,
      label = "quick_note_sync_dot_scale",
    )
  val label =
    when (syncState) {
      QuickNoteSyncState.SAVING -> stringResource(R.string.quick_notes_saving)
      QuickNoteSyncState.SAVED -> stringResource(R.string.quick_notes_saved)
      QuickNoteSyncState.IDLE -> stringResource(R.string.quick_notes_synced)
    }

  Row(
    modifier =
      modifier
        .clip(CircleShape)
        .background(dotColor.copy(alpha = 0.14f))
        .border(0.7.dp, dotColor.copy(alpha = 0.40f), CircleShape)
        .padding(horizontal = 8.dp, vertical = 4.dp)
        .testTag("quick_notes_sync_pill"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Box(
      modifier =
        Modifier.size(6.dp)
          .graphicsLayer {
            scaleX = dotScale
            scaleY = dotScale
          }
          .clip(CircleShape)
          .background(dotColor),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
      color = dotColor,
      maxLines = 1,
    )
  }
}

/**
 * Horizontal quick-switcher strip listing all saved notes (pinned favorites first) plus "+ New".
 */
@Composable
fun QuickNoteSwitcherStrip(
  notes: List<QuickNoteItem>,
  activeNoteId: String,
  onSelectNote: (String) -> Unit,
  onCreateNote: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val haptics = LocalHapticFeedback.current
  val scrollState = rememberScrollState()

  Row(
    modifier = modifier.fillMaxWidth().horizontalScroll(scrollState),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    notes.forEach { note ->
      val isSelected = note.id == activeNoteId
      val chipScale by
        animateFloatAsState(
          targetValue = if (isSelected) 1.0f else 0.96f,
          animationSpec = QuickNotesSpring,
          label = "quick_note_chip_scale",
        )
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .graphicsLayer {
              scaleX = chipScale
              scaleY = chipScale
            }
            .clip(CircleShape)
            .background(
              if (isSelected) {
                Brush.linearGradient(
                  listOf(QuickNotesAmber.copy(alpha = 0.28f), glass.accentCyan.copy(alpha = 0.16f)),
                )
              } else {
                SolidColor(glass.glassFillColor.copy(alpha = 0.65f))
              },
            )
            .border(
              width = if (isSelected) 1.1.dp else 0.75.dp,
              color = if (isSelected) QuickNotesAmber.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.16f),
              shape = CircleShape,
            )
            .clickable {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onSelectNote(note.id)
            }
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .testTag("quick_note_chip_${note.id}"),
        contentAlignment = Alignment.Center,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          if (note.isPinned) {
            Icon(
              imageVector = Icons.Rounded.PushPin,
              contentDescription = null,
              tint = QuickNotesAmber,
              modifier = Modifier.size(12.dp),
            )
          }
          Text(
            text = note.displayTitle,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium),
            color = if (isSelected) glass.textPrimary else glass.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }

    // "+ New" note pill
    Box(
      modifier =
        Modifier.minimumInteractiveComponentSize()
          .clip(CircleShape)
          .background(glass.accentCyan.copy(alpha = 0.16f))
          .border(0.8.dp, glass.accentCyan.copy(alpha = 0.48f), CircleShape)
          .clickable {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onCreateNote()
          }
          .padding(horizontal = 12.dp, vertical = 7.dp)
          .testTag("quick_note_new_button"),
      contentAlignment = Alignment.Center,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = null,
          tint = glass.accentCyan,
          modifier = Modifier.size(14.dp),
        )
        Text(
          text = stringResource(R.string.quick_notes_new),
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = glass.accentCyan,
          maxLines = 1,
        )
      }
    }
  }
}

/**
 * Full-featured 4×2 Dark 3D Liquid Glass Quick Notes card shared by the Today Widget Stack,
 * placed 4×2 widgets on Today/Home pages, and the OriginOS Widget Picker live preview.
 */
@Composable
fun QuickNotesCard4x2(
  state: QuickNotesUiState,
  actions: QuickNotesActions,
  isPreview: Boolean,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val haptics = LocalHapticFeedback.current
  val active = state.activeNote
  val sortedNotes = state.sortedNotes
  var showSwitcher by remember { mutableStateOf(false) }

  var draft by remember(active.id) { mutableStateOf(active.content) }
  LaunchedEffect(active.id, active.content) {
    if (active.content != draft) draft = active.content
  }

  Column(
    modifier = modifier.fillMaxWidth().testTag("quick_notes_card_4x2"),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Header: amber icon, quick switcher pill, live Saved pulse, Expand button.
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
        modifier =
          Modifier.size(28.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(QuickNotesAmber.copy(alpha = 0.18f))
            .border(0.75.dp, QuickNotesAmber.copy(alpha = 0.48f), RoundedCornerShape(9.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.EditNote,
          contentDescription = null,
          tint = QuickNotesAmber,
          modifier = Modifier.size(17.dp),
        )
      }

      // Note Switcher Pill
      val chevronRot by
        animateFloatAsState(
          targetValue = if (showSwitcher) 180f else 0f,
          animationSpec = QuickNotesSpring,
          label = "quick_note_switcher_chevron",
        )
      val switchCd = stringResource(R.string.quick_notes_switcher_cd)
      Row(
        modifier =
          Modifier.weight(1f)
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(glass.glassFillColor.copy(alpha = 0.56f))
            .border(0.75.dp, glass.subtleFrostBorderBrush, CircleShape)
            .clickable(enabled = !isPreview) {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              showSwitcher = !showSwitcher
            }
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .semantics { contentDescription = switchCd }
            .testTag("quick_notes_switcher_toggle"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        if (active.isPinned) {
          Icon(
            imageVector = Icons.Rounded.PushPin,
            contentDescription = null,
            tint = QuickNotesAmber,
            modifier = Modifier.size(12.dp),
          )
        }
        Text(
          text = active.displayTitle,
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
          color = glass.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f, fill = false),
        )
        if (sortedNotes.size > 1) {
          Text(
            text = "(${sortedNotes.size})",
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = glass.textMuted,
          )
        }
        Icon(
          imageVector = Icons.Rounded.ExpandMore,
          contentDescription = null,
          tint = glass.textSecondary,
          modifier = Modifier.size(15.dp).graphicsLayer { rotationZ = chevronRot },
        )
      }

      QuickNoteSavedPulsePill(syncState = state.syncState)

      if (!isPreview) {
        IconButton(
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            actions.onOpenExpandedEditor()
          },
          modifier = Modifier.testTag("quick_notes_expand_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.OpenInFull,
            contentDescription = stringResource(R.string.quick_notes_expand_cd),
            tint = glass.textPrimary,
            modifier = Modifier.size(17.dp),
          )
        }
      }
    }

    // Spring-animated note switcher chip strip.
    AnimatedVisibility(
      visible = showSwitcher && !isPreview,
      enter = expandVertically(animationSpec = spring(dampingRatio = 0.86f, stiffness = QuickNotesSpringStiffness)) + fadeIn(),
      exit = shrinkVertically(animationSpec = spring(dampingRatio = 0.86f, stiffness = QuickNotesSpringStiffness)) + fadeOut(),
    ) {
      QuickNoteSwitcherStrip(
        notes = sortedNotes,
        activeNoteId = active.id,
        onSelectNote = {
          actions.onSelectNote(it)
          showSwitcher = false
        },
        onCreateNote = {
          actions.onCreateNote()
          showSwitcher = false
        },
      )
    }

    // Frosted inner writing well with spring AnimatedContent when switching notes.
    AnimatedContent(
      targetState = active.id,
      transitionSpec = {
        (fadeIn(spring(dampingRatio = 0.86f, stiffness = QuickNotesSpringStiffness)) +
          slideInHorizontally(spring(dampingRatio = 0.86f, stiffness = QuickNotesSpringStiffness)) { it / 8 })
          .togetherWith(
            fadeOut(spring(dampingRatio = 0.86f, stiffness = QuickNotesSpringStiffness)) +
              slideOutHorizontally(spring(dampingRatio = 0.86f, stiffness = QuickNotesSpringStiffness)) { -it / 8 },
          )
      },
      label = "quick_notes_body_switch",
    ) { targetId ->
      val bodyBg =
        Brush.verticalGradient(
          listOf(
            glass.glassFillColor.copy(alpha = 0.62f),
            glass.glassElevatedFillColor.copy(alpha = 0.42f),
          ),
        )
      if (isPreview) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .heightIn(min = 66.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(bodyBg)
              .border(0.75.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(16.dp))
              .padding(12.dp),
        ) {
          Text(
            text = active.content.ifBlank { stringResource(R.string.quick_notes_body_hint) },
            style = MaterialTheme.typography.bodySmall,
            color = if (active.content.isBlank()) glass.textMuted else glass.textPrimary,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
          )
        }
      } else {
        BasicTextField(
          value = if (targetId == active.id) draft else active.content,
          onValueChange = { text ->
            draft = text
            actions.onUpdateContent(text)
          },
          textStyle = MaterialTheme.typography.bodyMedium.copy(color = glass.textPrimary),
          cursorBrush = SolidColor(QuickNotesAmber),
          maxLines = 5,
          modifier =
            Modifier.fillMaxWidth()
              .heightIn(min = 68.dp, max = 128.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(bodyBg)
              .border(
                width = 0.8.dp,
                brush =
                  if (draft.isNotEmpty()) SolidColor(QuickNotesAmber.copy(alpha = 0.34f))
                  else glass.subtleFrostBorderBrush,
                shape = RoundedCornerShape(16.dp),
              )
              .padding(horizontal = 12.dp, vertical = 10.dp)
              .testTag("quick_notes_inline_input"),
          decorationBox = { inner ->
            if (draft.isEmpty()) {
              Text(
                text = stringResource(R.string.quick_notes_body_hint),
                style = MaterialTheme.typography.bodySmall,
                color = glass.textMuted,
                maxLines = 2,
              )
            }
            inner()
          },
        )
      }
    }

    // Compact bottom instant action rail: Pin, Voice, Copy, Clear/Undo, Char count.
    if (!isPreview) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(0.dp),
        ) {
          val pinScale by
            animateFloatAsState(
              targetValue = if (active.isPinned) 1.15f else 1.0f,
              animationSpec = QuickNotesSpring,
              label = "quick_note_pin_scale",
            )
          IconButton(
            onClick = {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              actions.onTogglePin(active.id)
            },
            modifier = Modifier.testTag("quick_notes_pin_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.PushPin,
              contentDescription = stringResource(if (active.isPinned) R.string.quick_notes_unpin else R.string.quick_notes_pin),
              tint = if (active.isPinned) QuickNotesAmber else glass.textSecondary,
              modifier = Modifier.size(18.dp).graphicsLayer { scaleX = pinScale; scaleY = pinScale },
            )
          }

          IconButton(
            onClick = {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              actions.onStartVoiceDictation()
            },
            modifier = Modifier.testTag("quick_notes_voice_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Mic,
              contentDescription = stringResource(R.string.quick_notes_voice_cd),
              tint = QuickNotesAmber,
              modifier = Modifier.size(18.dp),
            )
          }

          IconButton(
            onClick = {
              haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              actions.onCopyActive()
            },
            modifier = Modifier.testTag("quick_notes_copy_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = stringResource(R.string.quick_notes_copy),
              tint = glass.textSecondary,
              modifier = Modifier.size(17.dp),
            )
          }

          if (state.canUndoClearForActive) {
            Surface(
              onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                actions.onUndoClear()
              },
              shape = CircleShape,
              color = glass.accentCyan.copy(alpha = 0.20f),
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .border(0.8.dp, glass.accentCyan.copy(alpha = 0.52f), CircleShape)
                  .testTag("quick_notes_undo_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(Icons.Rounded.Undo, contentDescription = null, tint = glass.accentCyan, modifier = Modifier.size(14.dp))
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
              modifier = Modifier.testTag("quick_notes_clear_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.DeleteSweep,
                contentDescription = stringResource(R.string.quick_notes_clear),
                tint = glass.textMuted,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }

        Text(
          text = stringResource(R.string.quick_notes_char_count, draft.length),
          style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
          color = glass.textMuted,
        )
      }
    }
  }
}

/**
 * Compact 2×2 synced Quick Notes widget (`styleIndex == 2`) optimized for tight Home & Today slots.
 */
@Composable
fun QuickNotesCard2x2(
  state: QuickNotesUiState,
  actions: QuickNotesActions,
  isPreview: Boolean,
  modifier: Modifier = Modifier,
) {
  val glass = MonoGlass
  val haptics = LocalHapticFeedback.current
  val active = state.activeNote
  val hasMultiple = state.sortedNotes.size > 1

  var draft by remember(active.id) { mutableStateOf(active.content) }
  LaunchedEffect(active.id, active.content) {
    if (active.content != draft) draft = active.content
  }

  Column(
    modifier = modifier.fillMaxWidth().testTag("quick_notes_card_2x2"),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier.weight(1f),
      ) {
        Icon(
          imageVector = if (active.isPinned) Icons.Rounded.PushPin else Icons.Rounded.EditNote,
          contentDescription = null,
          tint = QuickNotesAmber,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = active.displayTitle,
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = glass.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (!isPreview) {
        IconButton(
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            actions.onOpenExpandedEditor()
          },
          modifier = Modifier.testTag("quick_notes_compact_expand_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.OpenInFull,
            contentDescription = stringResource(R.string.quick_notes_expand_cd),
            tint = glass.textSecondary,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }

    if (isPreview) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(glass.glassFillColor.copy(alpha = 0.56f))
            .border(0.75.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(14.dp))
            .padding(10.dp),
      ) {
        Text(
          text = active.content.ifBlank { stringResource(R.string.quick_notes_compact_hint) },
          style = MaterialTheme.typography.bodySmall,
          color = if (active.content.isBlank()) glass.textMuted else glass.textPrimary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    } else {
      BasicTextField(
        value = draft,
        onValueChange = {
          draft = it
          actions.onUpdateContent(it)
        },
        textStyle = MaterialTheme.typography.bodySmall.copy(color = glass.textPrimary),
        cursorBrush = SolidColor(QuickNotesAmber),
        maxLines = 3,
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(glass.glassFillColor.copy(alpha = 0.56f))
            .border(0.75.dp, glass.subtleFrostBorderBrush, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("quick_notes_compact_input"),
        decorationBox = { inner ->
          if (draft.isEmpty()) {
            Text(
              text = stringResource(R.string.quick_notes_compact_hint),
              style = MaterialTheme.typography.bodySmall,
              color = glass.textMuted,
              maxLines = 2,
            )
          }
          inner()
        },
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        QuickNoteSavedPulsePill(syncState = state.syncState)
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = { actions.onStartVoiceDictation() },
            modifier = Modifier.testTag("quick_notes_compact_voice_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Mic,
              contentDescription = stringResource(R.string.quick_notes_voice_cd),
              tint = QuickNotesAmber,
              modifier = Modifier.size(16.dp),
            )
          }
          IconButton(
            onClick = {
              if (hasMultiple) actions.onCycleNextNote() else actions.onCopyActive()
            },
            modifier = Modifier.testTag("quick_notes_compact_secondary_button"),
          ) {
            Icon(
              imageVector = if (hasMultiple) Icons.Rounded.SkipNext else Icons.Rounded.ContentCopy,
              contentDescription =
                stringResource(if (hasMultiple) R.string.quick_notes_next_cd else R.string.quick_notes_copy),
              tint = glass.textSecondary,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }
    }
  }
}
