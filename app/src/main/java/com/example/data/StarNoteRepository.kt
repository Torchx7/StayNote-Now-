package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AppearanceSettings
import com.example.model.CalendarDaySticker
import com.example.model.CategoryItem
import com.example.model.CustomStickerItem
import com.example.model.NoteItem
import com.example.model.ReminderItem
import com.example.model.SharedNoteItem
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class StarNoteRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun handleStreamError(error: Throwable, uid: String, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
    }

    // --- PERSONAL NOTES ---
    fun observeNotes(userId: String): Flow<List<NoteItem>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/notes"
        emitAll(
            db.collection("users").document(userId).collection("notes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(NoteItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<NoteItem> { it.pinned }
                                .thenByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                        )
                }
                .catch { error ->
                    handleStreamError(error, userId, path)
                    throw error
                }
        )
    }

    suspend fun saveNote(userId: String, note: NoteItem): Result<String> {
        var docPath = "users/$userId/notes"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val notesCol = db.collection("users").document(uid).collection("notes")
            val isNew = note.id.isBlank()
            val docRef = if (isNew) notesCol.document() else notesCol.document(note.id)
            docPath = docRef.path

            val safeTitle = note.title.take(200)
            val safeContent = note.content.take(20000)
            val safeStickers = note.stickers.take(30).map { it.toMap() }
            val safeWidgets = note.widgets.take(20).map { it.toMap() }
            val safeStyle = note.noteThemeStyle.ifBlank { "SOLID" }.take(30)
            val safeStrokes = note.drawingStrokes.take(120).map { it.toMap() }

            if (isNew) {
                val payload = mapOf(
                    "userId" to uid,
                    "title" to safeTitle,
                    "content" to safeContent,
                    "categoryId" to note.categoryId.take(128),
                    "categoryName" to note.categoryName.take(60),
                    "categoryColorArgb" to note.categoryColorArgb,
                    "textColorArgb" to note.textColorArgb,
                    "backgroundColorArgb" to note.backgroundColorArgb,
                    "fontKey" to note.fontKey.ifBlank { "plus_jakarta" }.take(40),
                    "pinned" to note.pinned,
                    "stickers" to safeStickers,
                    "widgets" to safeWidgets,
                    "noteThemeStyle" to safeStyle,
                    "drawingStrokes" to safeStrokes,
                    "linkedDate" to note.linkedDate.take(20),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to safeTitle,
                        "content" to safeContent,
                        "categoryId" to note.categoryId.take(128),
                        "categoryName" to note.categoryName.take(60),
                        "categoryColorArgb" to note.categoryColorArgb,
                        "textColorArgb" to note.textColorArgb,
                        "backgroundColorArgb" to note.backgroundColorArgb,
                        "fontKey" to note.fontKey.ifBlank { "plus_jakarta" }.take(40),
                        "pinned" to note.pinned,
                        "stickers" to safeStickers,
                        "widgets" to safeWidgets,
                        "noteThemeStyle" to safeStyle,
                        "drawingStrokes" to safeStrokes,
                        "linkedDate" to note.linkedDate.take(20),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (note.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleNotePinned(userId: String, noteId: String, pinned: Boolean): Result<Unit> {
        val docPath = "users/$userId/notes/$noteId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(noteId.isNotBlank())
            db.collection("users").document(uid).collection("notes").document(noteId)
                .update(mapOf("pinned" to pinned, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(userId: String, noteId: String): Result<Unit> {
        val docPath = "users/$userId/notes/$noteId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(noteId.isNotBlank())
            db.collection("users").document(uid).collection("notes").document(noteId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- CATEGORIES ---
    fun observeCategories(userId: String): Flow<List<CategoryItem>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/categories"
        emitAll(
            db.collection("users").document(userId).collection("categories")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CategoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    handleStreamError(error, userId, path)
                    throw error
                }
        )
    }

    suspend fun ensureDefaultCategories(userId: String): Result<Unit> {
        val path = "users/$userId/categories"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val col = db.collection("users").document(uid).collection("categories")
            val existing = col.limit(1).get().await()
            if (existing.isEmpty) {
                val defaults = listOf(
                    Triple("cat_personal", "Personal", 0xFF38BDF8L),
                    Triple("cat_work", "Work", 0xFF6366F1L),
                    Triple("cat_ideas", "Ideas", 0xFFFBBF24L),
                    Triple("cat_skz", "SKZ & Fandom", 0xFFFB7185L),
                    Triple("cat_study", "Study", 0xFF34D399L)
                )
                val batch = db.batch()
                defaults.forEach { (id, name, color) ->
                    batch.set(
                        col.document(id),
                        mapOf(
                            "userId" to uid,
                            "name" to name,
                            "colorArgb" to color,
                            "iconKey" to "label",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveCategory(userId: String, category: CategoryItem): Result<String> {
        var docPath = "users/$userId/categories"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeName = category.name.trim().take(40)
            require(safeName.isNotEmpty()) { "Category name cannot be empty" }
            val col = db.collection("users").document(uid).collection("categories")
            val isNew = category.id.isBlank()
            val docRef = if (isNew) col.document() else col.document(category.id)
            docPath = docRef.path

            if (isNew) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "name" to safeName,
                        "colorArgb" to category.colorArgb,
                        "iconKey" to category.iconKey.ifBlank { "label" }.take(40),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "name" to safeName,
                        "colorArgb" to category.colorArgb,
                        "iconKey" to category.iconKey.ifBlank { "label" }.take(40),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(userId: String, categoryId: String): Result<Unit> {
        val docPath = "users/$userId/categories/$categoryId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(categoryId.isNotBlank())
            db.collection("users").document(uid).collection("categories").document(categoryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- REMINDERS ---
    fun observeReminders(userId: String): Flow<List<ReminderItem>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/reminders"
        emitAll(
            db.collection("users").document(userId).collection("reminders")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ReminderItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<ReminderItem> { it.dateKey }.thenBy { it.timeMinutes })
                }
                .catch { error ->
                    handleStreamError(error, userId, path)
                    throw error
                }
        )
    }

    suspend fun saveReminder(userId: String, reminder: ReminderItem): Result<String> {
        var docPath = "users/$userId/reminders"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeTitle = reminder.title.trim().take(200)
            require(safeTitle.isNotEmpty()) { "Reminder title cannot be empty" }
            require(reminder.dateKey.length == 10) { "dateKey must be YYYY-MM-DD" }
            val safeMinutes = reminder.timeMinutes.coerceIn(0L, 1439L)
            val col = db.collection("users").document(uid).collection("reminders")
            val isNew = reminder.id.isBlank()
            val docRef = if (isNew) col.document() else col.document(reminder.id)
            docPath = docRef.path

            if (isNew) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to safeTitle,
                        "description" to reminder.description.take(1000),
                        "dateKey" to reminder.dateKey,
                        "timeMinutes" to safeMinutes,
                        "colorArgb" to reminder.colorArgb,
                        "completed" to reminder.completed,
                        "repeatRule" to reminder.repeatRule.ifBlank { "NONE" },
                        "linkedNoteId" to reminder.linkedNoteId.take(128),
                        "stickerKey" to reminder.stickerKey.take(400),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to safeTitle,
                        "description" to reminder.description.take(1000),
                        "dateKey" to reminder.dateKey,
                        "timeMinutes" to safeMinutes,
                        "colorArgb" to reminder.colorArgb,
                        "completed" to reminder.completed,
                        "repeatRule" to reminder.repeatRule.ifBlank { "NONE" },
                        "linkedNoteId" to reminder.linkedNoteId.take(128),
                        "stickerKey" to reminder.stickerKey.take(400),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleReminderCompleted(userId: String, reminderId: String, completed: Boolean): Result<Unit> {
        val docPath = "users/$userId/reminders/$reminderId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(reminderId.isNotBlank())
            db.collection("users").document(uid).collection("reminders").document(reminderId)
                .update(mapOf("completed" to completed, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteReminder(userId: String, reminderId: String): Result<Unit> {
        val docPath = "users/$userId/reminders/$reminderId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(reminderId.isNotBlank())
            db.collection("users").document(uid).collection("reminders").document(reminderId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- CUSTOM STICKERS ---
    fun observeCustomStickers(userId: String): Flow<List<CustomStickerItem>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/custom_stickers"
        emitAll(
            db.collection("users").document(userId).collection("custom_stickers")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CustomStickerItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    handleStreamError(error, userId, path)
                    throw error
                }
        )
    }

    suspend fun saveCustomSticker(userId: String, sticker: CustomStickerItem): Result<CustomStickerItem> {
        var docPath = "users/$userId/custom_stickers"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeLabel = sticker.label.trim().ifBlank { "My Sticker" }.take(32)
            val safePrimary = sticker.primaryEmoji.trim().ifBlank { "✨" }.take(16)
            val safeAccent = sticker.accentEmoji.trim().take(16)
            val safeShape = sticker.shape.ifBlank { "SQUIRCLE" }
            val safeSource = sticker.source.ifBlank { "DIY" }
            val safeStrokes = sticker.doodleStrokes.take(40).map { it.toMap() }
            val col = db.collection("users").document(uid).collection("custom_stickers")
            val isNew = sticker.id.isBlank()
            val docRef = if (isNew) col.document() else col.document(sticker.id)
            docPath = docRef.path

            if (isNew) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "label" to safeLabel,
                        "primaryEmoji" to safePrimary,
                        "accentEmoji" to safeAccent,
                        "shape" to safeShape,
                        "bgStartArgb" to sticker.bgStartArgb,
                        "bgEndArgb" to sticker.bgEndArgb,
                        "borderArgb" to sticker.borderArgb,
                        "tiltDeg" to sticker.tiltDeg.coerceIn(-25.0, 25.0),
                        "doodleStrokes" to safeStrokes,
                        "source" to safeSource,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "label" to safeLabel,
                        "primaryEmoji" to safePrimary,
                        "accentEmoji" to safeAccent,
                        "shape" to safeShape,
                        "bgStartArgb" to sticker.bgStartArgb,
                        "bgEndArgb" to sticker.bgEndArgb,
                        "borderArgb" to sticker.borderArgb,
                        "tiltDeg" to sticker.tiltDeg.coerceIn(-25.0, 25.0),
                        "doodleStrokes" to safeStrokes,
                        "source" to safeSource,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(
                sticker.copy(
                    id = docRef.id,
                    userId = uid,
                    label = safeLabel,
                    primaryEmoji = safePrimary,
                    accentEmoji = safeAccent
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomSticker(userId: String, stickerId: String): Result<Unit> {
        val docPath = "users/$userId/custom_stickers/$stickerId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(stickerId.isNotBlank())
            db.collection("users").document(uid).collection("custom_stickers").document(stickerId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- CALENDAR DAY STICKERS ---
    fun observeCalendarDayStickers(userId: String): Flow<List<CalendarDaySticker>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/calendar_stickers"
        emitAll(
            db.collection("users").document(userId).collection("calendar_stickers")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CalendarDaySticker::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleStreamError(error, userId, path)
                    throw error
                }
        )
    }

    suspend fun saveCalendarDayStickers(
        userId: String,
        dateKey: String,
        stickerKeys: List<String>
    ): Result<Unit> {
        val docPath = "users/$userId/calendar_stickers/$dateKey"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(dateKey.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$"))) { "Invalid dateKey" }
            val safeKeys = stickerKeys.map { it.trim().take(400) }.filter { it.isNotEmpty() }.distinct().take(3)
            val docRef = db.collection("users").document(uid).collection("calendar_stickers").document(dateKey)
            if (safeKeys.isEmpty()) {
                docRef.delete().await()
            } else {
                val existing = docRef.get().await()
                if (existing.exists()) {
                    docRef.update(
                        mapOf(
                            "stickerKeys" to safeKeys,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    docRef.set(
                        mapOf(
                            "userId" to uid,
                            "stickerKeys" to safeKeys,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- APPEARANCE SETTINGS ---
    fun observeAppearance(userId: String): Flow<AppearanceSettings> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/settings/appearance"
        emitAll(
            db.collection("users").document(userId).collection("settings").document("appearance")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(AppearanceSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: AppearanceSettings(userId = userId)
                }
                .catch { error ->
                    handleStreamError(error, userId, path)
                    throw error
                }
        )
    }

    suspend fun saveAppearance(userId: String, settings: AppearanceSettings): Result<Unit> {
        val docPath = "users/$userId/settings/appearance"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(uid).collection("settings").document("appearance")
            val existing = docRef.get().await()
            val updateFields = mapOf(
                "themeId" to settings.themeId.ifBlank { "stray_kids" }.take(40),
                "fontKey" to settings.fontKey.ifBlank { "plus_jakarta" }.take(40),
                "primaryColorArgb" to settings.primaryColorArgb,
                "backgroundColorArgb" to settings.backgroundColorArgb,
                "surfaceColorArgb" to settings.surfaceColorArgb,
                "textColorArgb" to settings.textColorArgb,
                "useStrayKidsWallpaper" to settings.useStrayKidsWallpaper,
                "wallpaperOverlayAlpha" to settings.wallpaperOverlayAlpha.coerceIn(0.0, 1.0),
                "cardOpacity" to settings.cardOpacity.coerceIn(0.3, 1.0),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existing.exists()) {
                docRef.update(updateFields).await()
            } else {
                docRef.set(
                    updateFields + mapOf(
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- SHARED COLLABORATIVE NOTES ---
    fun observeSharedNotes(userId: String, userEmail: String?): Flow<List<SharedNoteItem>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "shared_notes"
        val uidFlow = db.collection(path)
            .whereArrayContains("memberUids", userId)
            .snapshots()
            .map { it.toObjects(SharedNoteItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

        val cleanEmail = userEmail?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }
        val combinedFlow = if (cleanEmail != null) {
            val emailFlow = db.collection(path)
                .whereArrayContains("memberEmails", cleanEmail)
                .snapshots()
                .map { it.toObjects(SharedNoteItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            combine(uidFlow, emailFlow) { byUid, byEmail ->
                (byUid + byEmail)
                    .distinctBy { it.id }
                    .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            }
        } else {
            uidFlow.map { list ->
                list.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            }
        }

        emitAll(
            combinedFlow.catch { error ->
                handleStreamError(error, userId, path)
                throw error
            }
        )
    }

    suspend fun createSharedNote(
        userId: String,
        ownerEmail: String,
        ownerName: String,
        note: SharedNoteItem
    ): Result<String> {
        var docPath = "shared_notes"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("shared_notes").document()
            docPath = docRef.path
            val cleanEmails = note.memberEmails.map { it.trim().lowercase() }.filter { it.isNotEmpty() }.distinct().take(20)
            val payload = mapOf(
                "ownerId" to uid,
                "ownerEmail" to ownerEmail.trim().lowercase().take(120),
                "ownerName" to ownerName.ifBlank { "StayNote User" }.take(80),
                "memberUids" to listOf(uid),
                "memberEmails" to cleanEmails,
                "title" to note.title.take(200),
                "content" to note.content.take(20000),
                "categoryName" to note.categoryName.ifBlank { "Shared" }.take(60),
                "categoryColorArgb" to note.categoryColorArgb,
                "textColorArgb" to note.textColorArgb,
                "backgroundColorArgb" to note.backgroundColorArgb,
                "fontKey" to note.fontKey.ifBlank { "plus_jakarta" }.take(40),
                "stickers" to note.stickers.take(30).map { it.toMap() },
                "widgets" to note.widgets.take(20).map { it.toMap() },
                "noteThemeStyle" to note.noteThemeStyle.ifBlank { "SOLID" }.take(30),
                "drawingStrokes" to note.drawingStrokes.take(120).map { it.toMap() },
                "lastEditedBy" to ownerName.ifBlank { "StayNote User" }.take(80),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateSharedNote(
        note: SharedNoteItem,
        editorName: String
    ): Result<Unit> {
        val docPath = "shared_notes/${note.id}"
        return try {
            val uid = requireUserId()
            require(note.id.isNotBlank())
            val docRef = db.collection("shared_notes").document(note.id)
            // Ensure current user is in memberUids if invited by email before content update
            if (uid !in note.memberUids) {
                val updatedUids = (note.memberUids + uid).distinct().take(20)
                docRef.update(
                    mapOf(
                        "memberUids" to updatedUids,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            docRef.update(
                mapOf(
                    "title" to note.title.take(200),
                    "content" to note.content.take(20000),
                    "categoryName" to note.categoryName.ifBlank { "Shared" }.take(60),
                    "categoryColorArgb" to note.categoryColorArgb,
                    "textColorArgb" to note.textColorArgb,
                    "backgroundColorArgb" to note.backgroundColorArgb,
                    "fontKey" to note.fontKey.ifBlank { "plus_jakarta" }.take(40),
                    "stickers" to note.stickers.take(30).map { it.toMap() },
                    "widgets" to note.widgets.take(20).map { it.toMap() },
                    "noteThemeStyle" to note.noteThemeStyle.ifBlank { "SOLID" }.take(30),
                    "drawingStrokes" to note.drawingStrokes.take(120).map { it.toMap() },
                    "lastEditedBy" to editorName.ifBlank { "Collaborator" }.take(80),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun inviteCollaborator(sharedNoteId: String, collaboratorEmail: String, currentEmails: List<String>): Result<Unit> {
        val docPath = "shared_notes/$sharedNoteId"
        return try {
            requireUserId()
            val clean = collaboratorEmail.trim().lowercase()
            require(clean.contains("@") && clean.length <= 120) { "Enter a valid Google email address" }
            val updated = (currentEmails + clean).distinct().take(20)
            db.collection("shared_notes").document(sharedNoteId)
                .update(
                    mapOf(
                        "memberEmails" to updated,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSharedNote(sharedNoteId: String): Result<Unit> {
        val docPath = "shared_notes/$sharedNoteId"
        return try {
            requireUserId()
            require(sharedNoteId.isNotBlank())
            db.collection("shared_notes").document(sharedNoteId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
