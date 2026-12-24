package com.example.model

import androidx.compose.runtime.Immutable
import java.util.UUID

/** Persisted single note entry inside the shared local Quick Notes store. */
@Immutable
data class QuickNoteItem(
  val id: String,
  val title: String = "",
  val content: String = "",
  val isPinned: Boolean = false,
  val updatedAtMillis: Long = System.currentTimeMillis(),
) {
  val displayTitle: String
    get() =
      title.trim().ifEmpty {
        content.lineSequence().firstOrNull { it.isNotBlank() }?.trim()?.take(24).orEmpty()
          .ifEmpty { "Untitled Note" }
      }

  val isBlank: Boolean
    get() = title.isBlank() && content.isBlank()

  companion object {
    const val MAX_TITLE_LENGTH = 60
    const val MAX_CONTENT_LENGTH = 4000
    const val MAX_NOTES = 24

    fun createDefault(): QuickNoteItem =
      QuickNoteItem(
        id = "note_default",
        title = "",
        content = "",
        isPinned = false,
        updatedAtMillis = 0L,
      )

    fun createNew(indexHint: Int): QuickNoteItem =
      QuickNoteItem(
        id = "note_${UUID.randomUUID().toString().take(10)}",
        title = "Note $indexHint",
        content = "",
        isPinned = false,
        updatedAtMillis = System.currentTimeMillis(),
      )

    fun sortedPinnedFirst(notes: List<QuickNoteItem>): List<QuickNoteItem> =
      notes.sortedWith(
        compareByDescending<QuickNoteItem> { it.isPinned }
          .thenByDescending { it.updatedAtMillis },
      )
  }
}

/** Auto-save indicator state shown on all Quick Notes cards and the expanded editor. */
enum class QuickNoteSyncState {
  IDLE,
  SAVING,
  SAVED,
}

/** Transient single-step backup used by the non-destructive Clear -> Undo action. */
@Immutable
data class ClearedQuickNoteBackup(
  val noteId: String,
  val title: String,
  val content: String,
)

/** Resolved live Quick Notes view snapshot shared identically across all launcher widgets. */
@Immutable
data class QuickNotesUiState(
  val notes: List<QuickNoteItem> = listOf(QuickNoteItem.createDefault()),
  val activeNoteId: String = "",
  val syncState: QuickNoteSyncState = QuickNoteSyncState.IDLE,
  val clearedBackup: ClearedQuickNoteBackup? = null,
) {
  val sortedNotes: List<QuickNoteItem>
    get() = QuickNoteItem.sortedPinnedFirst(notes.ifEmpty { listOf(QuickNoteItem.createDefault()) })

  val activeNote: QuickNoteItem
    get() =
      sortedNotes.firstOrNull { it.id == activeNoteId }
        ?: sortedNotes.first()

  val canUndoClearForActive: Boolean
    get() = clearedBackup != null && clearedBackup.noteId == activeNote.id
}
