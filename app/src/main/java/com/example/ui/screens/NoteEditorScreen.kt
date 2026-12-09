package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Label
import androidx.compose.material.icons.rounded.AddReaction
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.FormatColorText
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CategoryItem
import com.example.model.CustomStickerItem
import com.example.model.DateUtils
import com.example.model.NoteBackgroundStyle
import com.example.model.NoteItem
import com.example.model.NoteWidget
import com.example.model.SharedNoteItem
import com.example.model.StickerPlacement
import com.example.model.WidgetType
import com.example.notifications.ReminderScheduler
import com.example.ui.components.AddWidgetDialog
import com.example.ui.components.ColorWheelDialog
import com.example.ui.components.CustomStickerStudioDialog
import com.example.ui.components.FullNoteDrawingOverlay
import com.example.ui.components.FullNoteStickerOverlay
import com.example.ui.components.NoteDrawingToolbar
import com.example.ui.components.NotePaperBackground
import com.example.ui.components.NoteThemeCustomizerDialog
import com.example.ui.components.NoteWidgetCard
import com.example.ui.components.StickerPickerDialog
import com.example.ui.components.StudioMode
import com.example.ui.theme.AppFontOption
import com.example.ui.theme.LocalStarNotePalette
import com.example.ui.theme.isDark
import com.example.ui.theme.toComposeColor
import com.example.viewmodel.AiStickerUiState
import java.util.UUID

sealed interface EditorTarget {
    data class Personal(val note: NoteItem) : EditorTarget
    data class Shared(val note: SharedNoteItem, val isOwner: Boolean) : EditorTarget
}

private enum class ColorTarget {
    TEXT, BACKGROUND, WIDGET_ACCENT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    target: EditorTarget,
    categories: List<CategoryItem>,
    customStickers: List<CustomStickerItem>,
    aiStickerState: AiStickerUiState,
    onGenerateAiSticker: (String) -> Unit,
    onClearAiState: () -> Unit,
    onSaveCustomSticker: (CustomStickerItem, (CustomStickerItem) -> Unit) -> Unit,
    onDeleteCustomSticker: (String) -> Unit,
    onBack: () -> Unit,
    onSavePersonal: (NoteItem) -> Unit,
    onSaveShared: (SharedNoteItem) -> Unit,
    onSharePersonalAsCollab: (NoteItem, String) -> Unit,
    onInviteCollaborator: (SharedNoteItem, String) -> Unit,
    onDeletePersonal: (String) -> Unit,
    onDeleteShared: (String) -> Unit
) {
    val context = LocalContext.current
    val palette = LocalStarNotePalette.current

    val isShared = target is EditorTarget.Shared
    val isOwner = when (target) {
        is EditorTarget.Personal -> true
        is EditorTarget.Shared -> target.isOwner
    }

    var title by remember(target) {
        mutableStateOf(
            when (target) {
                is EditorTarget.Personal -> target.note.title
                is EditorTarget.Shared -> target.note.title
            }
        )
    }
    var content by remember(target) {
        mutableStateOf(
            when (target) {
                is EditorTarget.Personal -> target.note.content
                is EditorTarget.Shared -> target.note.content
            }
        )
    }
    var categoryId by remember(target) {
        mutableStateOf(if (target is EditorTarget.Personal) target.note.categoryId else "")
    }
    var categoryName by remember(target) {
        mutableStateOf(
            when (target) {
                is EditorTarget.Personal -> target.note.categoryName
                is EditorTarget.Shared -> target.note.categoryName
            }
        )
    }
    var categoryColorArgb by remember(target) {
        mutableLongStateOf(
            when (target) {
                is EditorTarget.Personal -> target.note.categoryColorArgb
                is EditorTarget.Shared -> target.note.categoryColorArgb
            }
        )
    }
    var textColorArgb by remember(target) {
        mutableLongStateOf(
            when (target) {
                is EditorTarget.Personal -> target.note.textColorArgb
                is EditorTarget.Shared -> target.note.textColorArgb
            }
        )
    }
    var backgroundColorArgb by remember(target) {
        mutableLongStateOf(
            when (target) {
                is EditorTarget.Personal -> target.note.backgroundColorArgb
                is EditorTarget.Shared -> target.note.backgroundColorArgb
            }
        )
    }
    var fontKey by remember(target) {
        mutableStateOf(
            when (target) {
                is EditorTarget.Personal -> target.note.fontKey
                is EditorTarget.Shared -> target.note.fontKey
            }
        )
    }
    var pinned by remember(target) {
        mutableStateOf(if (target is EditorTarget.Personal) target.note.pinned else false)
    }
    var stickers by remember(target) {
        mutableStateOf(
            when (target) {
                is EditorTarget.Personal -> target.note.stickers
                is EditorTarget.Shared -> target.note.stickers
            }
        )
    }
    var widgets by remember(target) {
        mutableStateOf(
            when (target) {
                is EditorTarget.Personal -> target.note.widgets
                is EditorTarget.Shared -> target.note.widgets
            }
        )
    }
    var noteThemeStyle by remember(target) {
        mutableStateOf(
            when (target) {
                is EditorTarget.Personal -> target.note.noteThemeStyle
                is EditorTarget.Shared -> target.note.noteThemeStyle
            }
        )
    }
    var drawingStrokes by remember(target) {
        mutableStateOf(
            when (target) {
                is EditorTarget.Personal -> target.note.drawingStrokes
                is EditorTarget.Shared -> target.note.drawingStrokes
            }
        )
    }
    var linkedDate by remember(target) {
        mutableStateOf(if (target is EditorTarget.Personal) target.note.linkedDate else "")
    }

    var showFontSheet by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showStickerDialog by remember { mutableStateOf(false) }
    var showWidgetDialog by remember { mutableStateOf(false) }
    var showCollabDialog by remember { mutableStateOf(false) }
    var showDateDialog by remember { mutableStateOf(false) }
    var showNoteThemeDialog by remember { mutableStateOf(false) }
    var studioModeToOpen by remember { mutableStateOf<StudioMode?>(null) }
    var isDrawingActive by remember { mutableStateOf(false) }
    var isEraserActive by remember { mutableStateOf(false) }
    var brushColorArgb by remember(target) { mutableLongStateOf(categoryColorArgb) }
    var brushWidth by remember { mutableDoubleStateOf(7.0) }
    var brushAlpha by remember { mutableDoubleStateOf(1.0) }
    var selectedStickerId by remember { mutableStateOf<String?>(null) }
    var activeColorTarget by remember { mutableStateOf<ColorTarget?>(null) }
    var editingWidgetColorId by remember { mutableStateOf<String?>(null) }
    val sheetScrollState = rememberScrollState()

    fun saveAndExit(closeAfter: Boolean) {
        when (target) {
            is EditorTarget.Personal -> {
                onSavePersonal(
                    target.note.copy(
                        title = title,
                        content = content,
                        categoryId = categoryId,
                        categoryName = categoryName,
                        categoryColorArgb = categoryColorArgb,
                        textColorArgb = textColorArgb,
                        backgroundColorArgb = backgroundColorArgb,
                        fontKey = fontKey,
                        pinned = pinned,
                        stickers = stickers,
                        widgets = widgets,
                        noteThemeStyle = noteThemeStyle,
                        drawingStrokes = drawingStrokes,
                        linkedDate = linkedDate
                    )
                )
            }
            is EditorTarget.Shared -> {
                onSaveShared(
                    target.note.copy(
                        title = title,
                        content = content,
                        categoryName = categoryName,
                        categoryColorArgb = categoryColorArgb,
                        textColorArgb = textColorArgb,
                        backgroundColorArgb = backgroundColorArgb,
                        fontKey = fontKey,
                        stickers = stickers,
                        widgets = widgets,
                        noteThemeStyle = noteThemeStyle,
                        drawingStrokes = drawingStrokes
                    )
                )
            }
        }
        if (closeAfter) onBack()
    }

    BackHandler {
        saveAndExit(closeAfter = true)
    }

    val noteBgColor = backgroundColorArgb.toComposeColor()
    val noteTextColor = textColorArgb.toComposeColor()
    val noteFontFamily = AppFontOption.fromKey(fontKey).fontFamily
    val catColor = categoryColorArgb.toComposeColor()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = palette.text,
                    navigationIconContentColor = palette.text,
                    actionIconContentColor = palette.text
                ),
                navigationIcon = {
                    IconButton(
                        onClick = { saveAndExit(closeAfter = true) },
                        modifier = Modifier.testTag("editor_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Save and go back")
                    }
                },
                title = {
                    Text(
                        text = if (isShared) "Shared Note" else "Notebook Page",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    if (!isShared) {
                        IconButton(onClick = { pinned = !pinned }) {
                            Icon(
                                Icons.Rounded.PushPin,
                                contentDescription = "Pin note",
                                tint = if (pinned) palette.primary else palette.text.copy(alpha = 0.55f)
                            )
                        }
                    }
                    IconButton(
                        onClick = { showCollabDialog = true },
                        modifier = Modifier.testTag("editor_share_button")
                    ) {
                        Icon(
                            imageVector = if (isShared) Icons.Rounded.GroupAdd else Icons.Rounded.Share,
                            contentDescription = "Share note"
                        )
                    }
                    if (isOwner) {
                        val existingId = when (target) {
                            is EditorTarget.Personal -> target.note.id
                            is EditorTarget.Shared -> target.note.id
                        }
                        if (existingId.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    when (target) {
                                        is EditorTarget.Personal -> onDeletePersonal(target.note.id)
                                        is EditorTarget.Shared -> onDeleteShared(target.note.id)
                                    }
                                },
                                modifier = Modifier.testTag("editor_delete_button")
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete note", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    IconButton(
                        onClick = { saveAndExit(closeAfter = true) },
                        modifier = Modifier.testTag("editor_save_button")
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = "Save note", tint = palette.primary)
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Rich Customization Toolbar
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = palette.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToolChip(
                    icon = Icons.Rounded.Brush,
                    label = if (isDrawingActive) "Drawing" else "Draw",
                    tint = if (isDrawingActive) Color(0xFFFB7185) else palette.primary,
                    onClick = {
                        isDrawingActive = !isDrawingActive
                        if (isDrawingActive) selectedStickerId = null
                    },
                    tag = "toolbar_draw_button"
                )
                ToolChip(
                    icon = Icons.Rounded.AutoAwesome,
                    label = NoteBackgroundStyle.fromRaw(noteThemeStyle).label,
                    tint = palette.primary,
                    onClick = { showNoteThemeDialog = true },
                    tag = "toolbar_note_theme_button"
                )
                ToolChip(
                    icon = Icons.Rounded.TextFields,
                    label = AppFontOption.fromKey(fontKey).displayName,
                    tint = palette.primary,
                    onClick = { showFontSheet = true },
                    tag = "toolbar_font_button"
                )
                ToolChip(
                    icon = Icons.Rounded.FormatColorText,
                    label = "Text",
                    tint = noteTextColor,
                    onClick = { activeColorTarget = ColorTarget.TEXT },
                    tag = "toolbar_text_color_button"
                )
                ToolChip(
                    icon = Icons.Rounded.FormatColorFill,
                    label = "Paper",
                    tint = palette.primary,
                    onClick = { activeColorTarget = ColorTarget.BACKGROUND },
                    tag = "toolbar_bg_color_button"
                )
                ToolChip(
                    icon = Icons.AutoMirrored.Rounded.Label,
                    label = categoryName.ifBlank { "Category" },
                    tint = catColor,
                    onClick = { showCategoryDialog = true },
                    tag = "toolbar_category_button"
                )
                ToolChip(
                    icon = Icons.Rounded.AddReaction,
                    label = "Stickers",
                    tint = palette.primary,
                    onClick = {
                        isDrawingActive = false
                        showStickerDialog = true
                    },
                    tag = "toolbar_sticker_button"
                )
                ToolChip(
                    icon = Icons.Rounded.Widgets,
                    label = "Widgets",
                    tint = palette.primary,
                    onClick = { showWidgetDialog = true },
                    tag = "toolbar_widget_button"
                )
                if (!isShared) {
                    ToolChip(
                        icon = Icons.Rounded.CalendarMonth,
                        label = linkedDate.ifBlank { "Date" },
                        tint = palette.primary,
                        onClick = { showDateDialog = true },
                        tag = "toolbar_date_button"
                    )
                }
            }
        }

        AnimatedVisibility(visible = isDrawingActive) {
            Column {
                Spacer(modifier = Modifier.height(8.dp))
                NoteDrawingToolbar(
                    strokesCount = drawingStrokes.size,
                    brushColorArgb = brushColorArgb,
                    selectedBrushWidth = brushWidth,
                    selectedBrushAlpha = brushAlpha,
                    isEraserActive = isEraserActive,
                    onBrushColorSelected = { brushColorArgb = it },
                    onBrushPresetSelected = { width, alpha ->
                        brushWidth = width
                        brushAlpha = alpha
                    },
                    onToggleEraser = { isEraserActive = it },
                    onUndo = {
                        if (drawingStrokes.isNotEmpty()) {
                            drawingStrokes = drawingStrokes.dropLast(1)
                        }
                    },
                    onClearAll = { drawingStrokes = emptyList() },
                    onDone = {
                        isDrawingActive = false
                        isEraserActive = false
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Main Styled Notebook Sheet with full-page drawing & interactive stickers on top of the note
        NotePaperBackground(
            styleKey = noteThemeStyle,
            backgroundColor = noteBgColor,
            accentColor = catColor,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxSize()
                .border(1.5.dp, catColor.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val viewportHeight = maxHeight
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(sheetScrollState, enabled = !isDrawingActive)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = viewportHeight)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = catColor.copy(alpha = 0.2f),
                        modifier = Modifier.clickable { showCategoryDialog = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(catColor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = categoryName.ifBlank { "Personal" },
                                style = MaterialTheme.typography.labelMedium,
                                color = noteTextColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (target is EditorTarget.Shared) {
                        Text(
                            text = "${target.note.memberEmails.size + 1} collaborators",
                            style = MaterialTheme.typography.labelSmall,
                            color = noteTextColor.copy(alpha = 0.65f)
                        )
                    } else if (linkedDate.isNotBlank()) {
                        Text(
                            text = "Linked: $linkedDate",
                            style = MaterialTheme.typography.labelSmall,
                            color = catColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                BasicTextField(
                    value = title,
                    onValueChange = { title = it },
                    enabled = !isDrawingActive,
                    textStyle = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = noteFontFamily,
                        color = noteTextColor,
                        fontWeight = FontWeight.Bold
                    ),
                    cursorBrush = SolidColor(catColor),
                    decorationBox = { inner ->
                        if (title.isEmpty()) {
                            Text(
                                text = "Note Title...",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = noteFontFamily,
                                    color = noteTextColor.copy(alpha = 0.35f)
                                )
                            )
                        }
                        inner()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_title_input")
                )

                BasicTextField(
                    value = content,
                    onValueChange = { content = it },
                    enabled = !isDrawingActive,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = noteFontFamily,
                        color = noteTextColor,
                        lineHeight = 25.sp
                    ),
                    cursorBrush = SolidColor(catColor),
                    decorationBox = { inner ->
                        if (content.isEmpty()) {
                            Text(
                                text = "Write your thoughts, plans, lyrics, or study notes here...",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = noteFontFamily,
                                    color = noteTextColor.copy(alpha = 0.38f)
                                )
                            )
                        }
                        inner()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 260.dp)
                        .testTag("editor_content_input")
                )

                if (widgets.isNotEmpty()) {
                    Text(
                        text = "Embedded Widgets",
                        style = MaterialTheme.typography.labelLarge,
                        color = noteTextColor.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Bold
                    )
                    widgets.forEach { widget ->
                        NoteWidgetCard(
                            widget = widget,
                            onUpdateWidget = { updated ->
                                widgets = widgets.map { if (it.id == updated.id) updated else it }
                            },
                            onRemoveWidget = {
                                widgets = widgets.filterNot { it.id == widget.id }
                            },
                            onRequestAccentColor = {
                                editingWidgetColorId = widget.id
                                activeColorTarget = ColorTarget.WIDGET_ACCENT
                            }
                        )
                    }
                }
                    }

                    FullNoteDrawingOverlay(
                        strokes = drawingStrokes,
                        isDrawingActive = isDrawingActive,
                        isEraserActive = isEraserActive,
                        brushColorArgb = brushColorArgb,
                        brushWidth = brushWidth,
                        brushAlpha = brushAlpha,
                        onStrokesChanged = { drawingStrokes = it },
                        modifier = Modifier.matchParentSize()
                    )

                    FullNoteStickerOverlay(
                        stickers = stickers,
                        interactive = !isDrawingActive,
                        selectedStickerId = selectedStickerId,
                        onSelectSticker = { selectedStickerId = it },
                        onMoveSticker = { id, nx, ny ->
                            stickers = stickers.map {
                                if (it.id == id) it.copy(x = nx, y = ny) else it
                            }
                        },
                        onResizeSticker = { id, newScale ->
                            stickers = stickers.map {
                                if (it.id == id) it.copy(scale = newScale) else it
                            }
                        },
                        onRemoveSticker = { id ->
                            stickers = stickers.filterNot { it.id == id }
                            if (selectedStickerId == id) selectedStickerId = null
                        },
                        modifier = Modifier.matchParentSize()
                    )
                }
            }
        }
    }

    // --- DIALOGS ---
    if (showNoteThemeDialog) {
        NoteThemeCustomizerDialog(
            currentStyleKey = noteThemeStyle,
            currentBgArgb = backgroundColorArgb,
            currentTextArgb = textColorArgb,
            accentColorArgb = categoryColorArgb,
            onDismiss = { showNoteThemeDialog = false },
            onApply = { newStyle, newBg, newText ->
                noteThemeStyle = newStyle
                backgroundColorArgb = newBg
                textColorArgb = newText
            }
        )
    }
    activeColorTarget?.let { cTarget ->
        val initial = when (cTarget) {
            ColorTarget.TEXT -> textColorArgb
            ColorTarget.BACKGROUND -> backgroundColorArgb
            ColorTarget.WIDGET_ACCENT -> widgets.firstOrNull { it.id == editingWidgetColorId }?.accentColorArgb ?: categoryColorArgb
        }
        val dialogTitle = when (cTarget) {
            ColorTarget.TEXT -> "Pick Note Text Color"
            ColorTarget.BACKGROUND -> "Pick Note Paper Color"
            ColorTarget.WIDGET_ACCENT -> "Pick Widget Accent Color"
        }
        ColorWheelDialog(
            title = dialogTitle,
            initialColorArgb = initial,
            onDismiss = { activeColorTarget = null },
            onColorSelected = { colorArgb ->
                when (cTarget) {
                    ColorTarget.TEXT -> textColorArgb = colorArgb
                    ColorTarget.BACKGROUND -> backgroundColorArgb = colorArgb
                    ColorTarget.WIDGET_ACCENT -> {
                        val wid = editingWidgetColorId
                        if (wid != null) {
                            widgets = widgets.map {
                                if (it.id == wid) it.copy(accentColorArgb = colorArgb) else it
                            }
                        }
                    }
                }
            }
        )
    }

    if (showFontSheet) {
        AlertDialog(
            onDismissRequest = { showFontSheet = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text("Choose Note Font") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppFontOption.entries.forEach { option ->
                        val selected = option.key == fontKey
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    fontKey = option.key
                                    showFontSheet = false
                                }
                                .testTag("font_option_${option.key}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = option.displayName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = option.fontFamily),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "The quick brown fox writes in ${option.displayName}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = option.fontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFontSheet = false }) { Text("Close") }
            }
        )
    }

    if (showCategoryDialog) {
        AlertDialog(
            onDismissRequest = { showCategoryDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text("Choose Category") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.forEach { cat ->
                        val cColor = cat.colorArgb.toComposeColor()
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = cColor.copy(alpha = 0.14f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    categoryId = cat.id
                                    categoryName = cat.name
                                    categoryColorArgb = cat.colorArgb
                                    showCategoryDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(cColor)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(cat.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCategoryDialog = false }) { Text("Close") }
            }
        )
    }

    if (showStickerDialog) {
        StickerPickerDialog(
            title = "Add Note Sticker",
            customStickers = customStickers,
            onDismiss = { showStickerDialog = false },
            onSelectStickerKey = { selectedKey ->
                val count = stickers.size
                val newId = UUID.randomUUID().toString().take(8)
                val scrollFraction = if (sheetScrollState.maxValue > 0) {
                    (sheetScrollState.value.toDouble() / sheetScrollState.maxValue.toDouble()).coerceIn(0.05, 0.78)
                } else {
                    0.18 + ((count % 4) * 0.14)
                }
                stickers = (stickers + StickerPlacement(
                    id = newId,
                    stickerKey = selectedKey,
                    x = (0.12 + ((count * 0.24) % 0.72)).coerceIn(0.05, 0.88),
                    y = scrollFraction,
                    scale = 1.0
                )).take(30)
                selectedStickerId = newId
            },
            onOpenDiyCreator = { studioModeToOpen = StudioMode.DIY },
            onOpenAiCreator = { studioModeToOpen = StudioMode.GOOGLE_AI },
            onDeleteCustomSticker = onDeleteCustomSticker
        )
    }

    studioModeToOpen?.let { initialStudioMode ->
        CustomStickerStudioDialog(
            initialMode = initialStudioMode,
            aiStickerState = aiStickerState,
            onGenerateAiSticker = onGenerateAiSticker,
            onClearAiState = onClearAiState,
            onSaveAndSelectSticker = { newCustom ->
                onSaveCustomSticker(newCustom) { saved ->
                    val count = stickers.size
                    val newId = UUID.randomUUID().toString().take(8)
                    val scrollFraction = if (sheetScrollState.maxValue > 0) {
                        (sheetScrollState.value.toDouble() / sheetScrollState.maxValue.toDouble()).coerceIn(0.05, 0.78)
                    } else {
                        0.18 + ((count % 4) * 0.14)
                    }
                    stickers = (stickers + StickerPlacement(
                        id = newId,
                        stickerKey = saved.toPortableKey(),
                        x = (0.12 + ((count * 0.24) % 0.72)).coerceIn(0.05, 0.88),
                        y = scrollFraction,
                        scale = 1.0
                    )).take(30)
                    selectedStickerId = newId
                }
            },
            onDismiss = { studioModeToOpen = null }
        )
    }

    if (showWidgetDialog) {
        AddWidgetDialog(
            onDismiss = { showWidgetDialog = false },
            onAddWidget = { type, widgetTitle ->
                val defaultData = when (type) {
                    WidgetType.CHECKLIST -> "0:First item"
                    WidgetType.COUNTDOWN -> "${DateUtils.addDaysKey(14)}|Upcoming event"
                    WidgetType.MOOD_HABIT -> "1010000|Focused"
                    WidgetType.TIMER -> "25"
                    WidgetType.CALLOUT -> "Key highlight or quote"
                }
                widgets = (widgets + NoteWidget(
                    id = UUID.randomUUID().toString().take(8),
                    type = type.name,
                    title = widgetTitle,
                    data = defaultData,
                    accentColorArgb = categoryColorArgb
                )).take(20)
            }
        )
    }

    if (showDateDialog) {
        var dateInput by remember(linkedDate) {
            mutableStateOf(linkedDate.ifBlank { DateUtils.todayKey() })
        }
        AlertDialog(
            onDismissRequest = { showDateDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text("Link Calendar Date") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dateInput,
                        onValueChange = { dateInput = it },
                        label = { Text("Date (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextButton(onClick = {
                        val intent = ReminderScheduler.buildSystemCalendarIntent(
                            title = title.ifBlank { "StayNote Event" },
                            description = content.take(300),
                            dateKey = dateInput.take(10),
                            timeMinutes = 540L
                        )
                        runCatching { context.startActivity(intent) }
                    }) {
                        Text("Open in Device Calendar")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val trimmed = dateInput.trim()
                    linkedDate = if (DateUtils.isValidDateKey(trimmed)) trimmed else ""
                    showDateDialog = false
                }) { Text("Save Date") }
            },
            dismissButton = {
                TextButton(onClick = {
                    linkedDate = ""
                    showDateDialog = false
                }) { Text("Clear") }
            }
        )
    }

    if (showCollabDialog) {
        var emailInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCollabDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text(if (isShared) "Invite Collaborator" else "Share Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Invite a friend by their Google email to collaborate live in real time, or send text via another app.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Collaborator Google email") },
                        placeholder = { Text("friend@gmail.com") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextButton(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, title.ifBlank { "StayNote" })
                                putExtra(Intent.EXTRA_TEXT, "$title\n\n$content")
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Note"))
                        }
                    ) {
                        Text("Send as Text via Share Sheet")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val clean = emailInput.trim().lowercase()
                    if (clean.contains("@")) {
                        when (target) {
                            is EditorTarget.Personal -> {
                                val updated = target.note.copy(
                                    title = title,
                                    content = content,
                                    categoryId = categoryId,
                                    categoryName = categoryName,
                                    categoryColorArgb = categoryColorArgb,
                                    textColorArgb = textColorArgb,
                                    backgroundColorArgb = backgroundColorArgb,
                                    fontKey = fontKey,
                                    pinned = pinned,
                                    stickers = stickers,
                                    widgets = widgets,
                                    noteThemeStyle = noteThemeStyle,
                                    drawingStrokes = drawingStrokes,
                                    linkedDate = linkedDate
                                )
                                onSharePersonalAsCollab(updated, clean)
                            }
                            is EditorTarget.Shared -> {
                                onInviteCollaborator(target.note, clean)
                            }
                        }
                        showCollabDialog = false
                    }
                }) {
                    Text("Share Live")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCollabDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun ToolChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = tint.copy(alpha = if (tint.isDark()) 0.14f else 0.22f),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}
