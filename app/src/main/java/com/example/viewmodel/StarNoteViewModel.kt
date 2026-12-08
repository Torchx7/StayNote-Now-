package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.StarNoteRepository
import com.example.model.AppearanceSettings
import com.example.model.CategoryItem
import com.example.model.NoteItem
import com.example.model.ReminderItem
import com.example.model.SharedNoteItem
import com.example.model.ThemePreset
import com.example.model.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StarNoteViewModel(
    private val repository: StarNoteRepository,
    val currentUserId: String,
    val currentUserEmail: String,
    val currentUserName: String
) : ViewModel() {

    private val _feedback = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val feedback = _feedback.asSharedFlow()

    private fun <T> Flow<T>.toUiStateFlow(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val notesState: StateFlow<UiState<List<NoteItem>>> =
        repository.observeNotes(currentUserId).toUiStateFlow("notes")

    val categoriesState: StateFlow<UiState<List<CategoryItem>>> =
        repository.observeCategories(currentUserId).toUiStateFlow("categories")

    val remindersState: StateFlow<UiState<List<ReminderItem>>> =
        repository.observeReminders(currentUserId).toUiStateFlow("reminders")

    val sharedNotesState: StateFlow<UiState<List<SharedNoteItem>>> =
        repository.observeSharedNotes(currentUserId, currentUserEmail).toUiStateFlow("shared notes")

    val appearance: StateFlow<AppearanceSettings> =
        repository.observeAppearance(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing appearance", firestoreError ?: error)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = AppearanceSettings(userId = currentUserId)
            )

    init {
        viewModelScope.launch {
            repository.ensureDefaultCategories(currentUserId)
        }
    }

    fun saveNote(note: NoteItem, onSaved: (String) -> Unit = {}) {
        viewModelScope.launch {
            repository.saveNote(currentUserId, note)
                .onSuccess { id ->
                    _feedback.tryEmit("Note synced")
                    onSaved(id)
                }
                .onFailure { e ->
                    _feedback.tryEmit(e.localizedMessage ?: "Failed to save note")
                }
        }
    }

    fun toggleNotePinned(note: NoteItem) {
        viewModelScope.launch {
            repository.toggleNotePinned(currentUserId, note.id, !note.pinned)
                .onFailure { e -> _feedback.tryEmit(e.localizedMessage ?: "Failed to update pin") }
        }
    }

    fun deleteNote(noteId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteNote(currentUserId, noteId)
                .onSuccess {
                    _feedback.tryEmit("Note deleted")
                    onDeleted()
                }
                .onFailure { e -> _feedback.tryEmit(e.localizedMessage ?: "Failed to delete note") }
        }
    }

    fun saveCategory(category: CategoryItem) {
        viewModelScope.launch {
            repository.saveCategory(currentUserId, category)
                .onSuccess { _feedback.tryEmit("Category saved") }
                .onFailure { e -> _feedback.tryEmit(e.localizedMessage ?: "Failed to save category") }
        }
    }

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch {
            repository.deleteCategory(currentUserId, categoryId)
                .onSuccess { _feedback.tryEmit("Category removed") }
                .onFailure { e -> _feedback.tryEmit(e.localizedMessage ?: "Failed to remove category") }
        }
    }

    fun saveReminder(reminder: ReminderItem, onSaved: (ReminderItem) -> Unit = {}) {
        viewModelScope.launch {
            repository.saveReminder(currentUserId, reminder)
                .onSuccess { id ->
                    _feedback.tryEmit("Reminder saved")
                    onSaved(reminder.copy(id = id, userId = currentUserId))
                }
                .onFailure { e -> _feedback.tryEmit(e.localizedMessage ?: "Failed to save reminder") }
        }
    }

    fun toggleReminderCompleted(reminder: ReminderItem) {
        viewModelScope.launch {
            repository.toggleReminderCompleted(currentUserId, reminder.id, !reminder.completed)
                .onFailure { e -> _feedback.tryEmit(e.localizedMessage ?: "Failed to update reminder") }
        }
    }

    fun deleteReminder(reminderId: String) {
        viewModelScope.launch {
            repository.deleteReminder(currentUserId, reminderId)
                .onSuccess { _feedback.tryEmit("Reminder deleted") }
                .onFailure { e -> _feedback.tryEmit(e.localizedMessage ?: "Failed to delete reminder") }
        }
    }

    fun applyThemePreset(preset: ThemePreset) {
        val current = appearance.value
        updateAppearance(
            current.copy(
                userId = currentUserId,
                themeId = preset.id,
                primaryColorArgb = preset.primaryColorArgb,
                backgroundColorArgb = preset.backgroundColorArgb,
                surfaceColorArgb = preset.surfaceColorArgb,
                textColorArgb = preset.textColorArgb,
                useStrayKidsWallpaper = preset.useStrayKidsWallpaper,
                wallpaperOverlayAlpha = preset.wallpaperOverlayAlpha,
                cardOpacity = preset.cardOpacity
            )
        )
    }

    fun updateAppearance(settings: AppearanceSettings) {
        viewModelScope.launch {
            repository.saveAppearance(currentUserId, settings)
                .onFailure { e -> _feedback.tryEmit(e.localizedMessage ?: "Failed to save theme") }
        }
    }

    fun sharePersonalNote(
        note: NoteItem,
        collaboratorEmail: String,
        onCreated: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val cleanEmail = collaboratorEmail.trim().lowercase()
            val shared = SharedNoteItem(
                ownerId = currentUserId,
                ownerEmail = currentUserEmail,
                ownerName = currentUserName,
                memberUids = listOf(currentUserId),
                memberEmails = if (cleanEmail.isNotEmpty()) listOf(cleanEmail) else emptyList(),
                title = note.title.ifBlank { "Shared Note" },
                content = note.content,
                categoryName = note.categoryName.ifBlank { "Shared" },
                categoryColorArgb = note.categoryColorArgb,
                textColorArgb = note.textColorArgb,
                backgroundColorArgb = note.backgroundColorArgb,
                fontKey = note.fontKey,
                stickers = note.stickers,
                widgets = note.widgets,
                lastEditedBy = currentUserName
            )
            repository.createSharedNote(currentUserId, currentUserEmail, currentUserName, shared)
                .onSuccess { id ->
                    _feedback.tryEmit("Shared note created & synced!")
                    onCreated(id)
                }
                .onFailure { e ->
                    _feedback.tryEmit(e.localizedMessage ?: "Failed to share note")
                }
        }
    }

    fun createNewSharedNote(
        title: String,
        collaboratorEmail: String,
        onCreated: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val cleanEmail = collaboratorEmail.trim().lowercase()
            val currentStyle = appearance.value
            val shared = SharedNoteItem(
                ownerId = currentUserId,
                ownerEmail = currentUserEmail,
                ownerName = currentUserName,
                memberUids = listOf(currentUserId),
                memberEmails = if (cleanEmail.isNotEmpty()) listOf(cleanEmail) else emptyList(),
                title = title.ifBlank { "Untitled Shared Note" },
                content = "",
                categoryName = "Shared",
                categoryColorArgb = currentStyle.primaryColorArgb,
                textColorArgb = currentStyle.textColorArgb,
                backgroundColorArgb = currentStyle.surfaceColorArgb,
                fontKey = currentStyle.fontKey,
                lastEditedBy = currentUserName
            )
            repository.createSharedNote(currentUserId, currentUserEmail, currentUserName, shared)
                .onSuccess { id ->
                    _feedback.tryEmit("Shared note ready")
                    onCreated(id)
                }
                .onFailure { e -> _feedback.tryEmit(e.localizedMessage ?: "Failed to create shared note") }
        }
    }

    fun saveSharedNote(note: SharedNoteItem) {
        viewModelScope.launch {
            repository.updateSharedNote(note, currentUserName)
                .onSuccess { _feedback.tryEmit("Shared note updated") }
                .onFailure { e -> _feedback.tryEmit(e.localizedMessage ?: "Failed to update shared note") }
        }
    }

    fun inviteCollaborator(sharedNote: SharedNoteItem, email: String) {
        viewModelScope.launch {
            repository.inviteCollaborator(sharedNote.id, email, sharedNote.memberEmails)
                .onSuccess { _feedback.tryEmit("Invited $email") }
                .onFailure { e -> _feedback.tryEmit(e.localizedMessage ?: "Failed to invite collaborator") }
        }
    }

    fun deleteSharedNote(sharedNoteId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteSharedNote(sharedNoteId)
                .onSuccess {
                    _feedback.tryEmit("Shared note deleted")
                    onDeleted()
                }
                .onFailure { e -> _feedback.tryEmit(e.localizedMessage ?: "Failed to delete shared note") }
        }
    }

    private companion object {
        const val TAG = "StarNoteVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
