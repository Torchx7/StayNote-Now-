package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CategoryItem
import com.example.model.NoteItem
import com.example.model.UiState
import com.example.ui.components.NoteMiniDrawingPreview
import com.example.ui.components.NotePaperBackground
import com.example.ui.components.StickerBadge
import com.example.ui.components.UpdateAvailableBanner
import com.example.ui.theme.AppFontOption
import com.example.ui.theme.LocalStarNotePalette
import com.example.ui.theme.isDark
import com.example.ui.theme.toComposeColor
import com.example.update.ApkDownloadState
import com.example.update.AppUpdateStatus
import com.example.update.GitHubReleaseInfo
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun NotesHomeScreen(
    notesState: UiState<List<NoteItem>>,
    categoriesState: UiState<List<CategoryItem>>,
    onCreateNote: () -> Unit,
    onOpenNote: (NoteItem) -> Unit,
    onTogglePin: (NoteItem) -> Unit,
    onManageCategories: () -> Unit,
    updateStatus: AppUpdateStatus = AppUpdateStatus.Idle,
    downloadState: ApkDownloadState = ApkDownloadState.Idle,
    dismissedUpdateTag: String = "",
    onDownloadUpdate: (GitHubReleaseInfo) -> Unit = {},
    onInstallReadyApk: (String) -> Unit = {},
    onOpenInstallPermission: () -> Unit = {},
    onOpenReleaseInBrowser: (GitHubReleaseInfo) -> Unit = {},
    onDismissUpdate: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = LocalStarNotePalette.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var isGridView by remember { mutableStateOf(true) }

    val categories = (categoriesState as? UiState.Success)?.data ?: emptyList()

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        shadowElevation = 3.dp,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.staynote_icon_1796769165540),
                            contentDescription = "StayNote logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column {
                        Text(
                            text = "StayNote",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Synced across all your devices",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = palette.surface,
                        modifier = Modifier.size(44.dp)
                    ) {
                        IconButton(
                            onClick = { isGridView = !isGridView },
                            modifier = Modifier.testTag("toggle_layout_button")
                        ) {
                            Icon(
                                imageVector = if (isGridView) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                                contentDescription = "Toggle grid or list view",
                                tint = palette.text
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            UpdateAvailableBanner(
                status = updateStatus,
                downloadState = downloadState,
                dismissedTag = dismissedUpdateTag,
                onDownloadUpdate = onDownloadUpdate,
                onInstallReadyApk = onInstallReadyApk,
                onOpenInstallPermission = onOpenInstallPermission,
                onOpenReleaseInBrowser = onOpenReleaseInBrowser,
                onDismiss = onDismissUpdate,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search notes, categories, or dates...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.surface,
                    unfocusedContainerColor = palette.surface,
                    focusedTextColor = palette.text,
                    unfocusedTextColor = palette.text,
                    focusedBorderColor = palette.primary,
                    unfocusedBorderColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("notes_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = selectedCategoryId == null,
                    onClick = { selectedCategoryId = null },
                    label = { Text("All Notes") },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = palette.surface,
                        labelColor = palette.text,
                        selectedContainerColor = palette.primary,
                        selectedLabelColor = if (palette.primary.isDark()) Color.White else Color(0xFF0F172A)
                    )
                )

                categories.forEach { category ->
                    val catColor = category.colorArgb.toComposeColor()
                    val isSelected = selectedCategoryId == category.id
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedCategoryId = if (isSelected) null else category.id
                        },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) Color.White else catColor)
                            )
                        },
                        label = { Text(category.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = palette.surface,
                            labelColor = palette.text,
                            selectedContainerColor = catColor,
                            selectedLabelColor = if (catColor.isDark()) Color.White else Color(0xFF0F172A)
                        ),
                        modifier = Modifier.testTag("category_chip_${category.name}")
                    )
                }

                FilterChip(
                    selected = false,
                    onClick = onManageCategories,
                    label = { Text("+ Category") },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = palette.surface,
                        labelColor = palette.primary
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (notesState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = palette.primary)
                    }
                }
                is UiState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = notesState.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                is UiState.Success -> {
                    val filtered = remember(notesState.data, searchQuery, selectedCategoryId) {
                        notesState.data.filter { note ->
                            val matchesCat = selectedCategoryId == null || note.categoryId == selectedCategoryId
                            val q = searchQuery.trim().lowercase()
                            val matchesQuery = q.isEmpty() ||
                                note.title.lowercase().contains(q) ||
                                note.content.lowercase().contains(q) ||
                                note.categoryName.lowercase().contains(q)
                            matchesCat && matchesQuery
                        }
                    }

                    if (filtered.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = palette.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 24.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = palette.primary,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = if (searchQuery.isNotBlank() || selectedCategoryId != null) {
                                        "No matching notes found"
                                    } else {
                                        "Start your first notebook page"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.text,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Add stickers, custom widgets, fonts, and colors from the color wheel.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.text.copy(alpha = 0.72f)
                                )
                            }
                        }
                    } else if (isGridView) {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 160.dp),
                            contentPadding = PaddingValues(bottom = 96.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filtered, key = { it.id }) { note ->
                                NotePreviewCard(
                                    note = note,
                                    onClick = { onOpenNote(note) },
                                    onTogglePin = { onTogglePin(note) }
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 96.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filtered, key = { it.id }) { note ->
                                NotePreviewCard(
                                    note = note,
                                    onClick = { onOpenNote(note) },
                                    onTogglePin = { onTogglePin(note) }
                                )
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onCreateNote,
            containerColor = palette.primary,
            contentColor = if (palette.primary.isDark()) Color.White else Color(0xFF0F172A),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 18.dp)
                .testTag("create_note_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Create new note")
        }
    }
}

@Composable
private fun NotePreviewCard(
    note: NoteItem,
    onClick: () -> Unit,
    onTogglePin: () -> Unit
) {
    val cardBg = note.backgroundColorArgb.toComposeColor()
    val cardText = note.textColorArgb.toComposeColor()
    val catColor = note.categoryColorArgb.toComposeColor()
    val fontFamily = AppFontOption.fromKey(note.fontKey).fontFamily
    val dateLabel = remember(note.updatedAt, note.createdAt) {
        val ts = note.updatedAt ?: note.createdAt
        ts?.toDate()?.let { SimpleDateFormat("MMM d", Locale.getDefault()).format(it) } ?: "Now"
    }

    NotePaperBackground(
        styleKey = note.noteThemeStyle,
        backgroundColor = cardBg,
        accentColor = catColor,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, catColor.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("note_card_${note.id}")
    ) {
        NoteMiniDrawingPreview(
            strokes = note.drawingStrokes,
            modifier = Modifier.matchParentSize()
        )
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = catColor.copy(alpha = 0.18f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(catColor)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = note.categoryName.ifBlank { "General" },
                            style = MaterialTheme.typography.labelSmall,
                            color = cardText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onTogglePin,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = if (note.pinned) "Unpin note" else "Pin note",
                        tint = if (note.pinned) catColor else cardText.copy(alpha = 0.32f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = note.title.ifBlank { "Untitled Note" },
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = fontFamily),
                        color = cardText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (note.content.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = note.content,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = fontFamily),
                            color = cardText.copy(alpha = 0.78f),
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (note.stickers.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    StickerBadge(
                        stickerKey = note.stickers.first().stickerKey,
                        size = 40.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = cardText.copy(alpha = 0.55f)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (note.linkedDate.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.CalendarToday,
                                contentDescription = null,
                                tint = catColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = note.linkedDate.takeLast(5),
                                style = MaterialTheme.typography.labelSmall,
                                color = cardText.copy(alpha = 0.7f)
                            )
                        }
                    }
                    if (note.widgets.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Widgets,
                                contentDescription = null,
                                tint = catColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${note.widgets.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = cardText.copy(alpha = 0.7f)
                            )
                        }
                    }
                    if (note.drawingStrokes.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Brush,
                                contentDescription = "Has sketch",
                                tint = catColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${note.drawingStrokes.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = cardText.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }
    }
}
