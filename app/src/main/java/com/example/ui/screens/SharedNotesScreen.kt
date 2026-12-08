package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.SharedNoteItem
import com.example.model.UiState
import com.example.ui.components.NotePaperBackground
import com.example.ui.components.StickerBadge
import com.example.ui.theme.AppFontOption
import com.example.ui.theme.LocalStarNotePalette
import com.example.ui.theme.isDark
import com.example.ui.theme.toComposeColor

@Composable
fun SharedNotesScreen(
    currentUserId: String,
    currentUserEmail: String,
    sharedNotesState: UiState<List<SharedNoteItem>>,
    onCreateSharedNote: (title: String, collaboratorEmail: String) -> Unit,
    onOpenSharedNote: (SharedNoteItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalStarNotePalette.current
    var showCreateDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Shared Notes",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Collaborate live with friends using their Google email",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f)
                )
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(palette.primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = palette.primary)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Your collaboration email",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.text.copy(alpha = 0.65f)
                            )
                            Text(
                                text = currentUserEmail.ifBlank { "Signed in with Google" },
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.text,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            when (sharedNotesState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = palette.primary)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = sharedNotesState.message,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    val notes = sharedNotesState.data
                    if (notes.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = palette.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        Icons.Rounded.Group,
                                        contentDescription = null,
                                        tint = palette.primary,
                                        modifier = Modifier.size(42.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "No shared notes yet",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.text,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Tap + to start a live shared notebook page with friends.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.text.copy(alpha = 0.72f)
                                    )
                                }
                            }
                        }
                    } else {
                        items(notes, key = { it.id }) { note ->
                            val bg = note.backgroundColorArgb.toComposeColor()
                            val txt = note.textColorArgb.toComposeColor()
                            val catColor = note.categoryColorArgb.toComposeColor()
                            val fontFamily = AppFontOption.fromKey(note.fontKey).fontFamily
                            val isOwner = note.ownerId == currentUserId

                            NotePaperBackground(
                                styleKey = note.noteThemeStyle,
                                backgroundColor = bg,
                                accentColor = catColor,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, catColor.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                                    .clickable { onOpenSharedNote(note) }
                                    .testTag("shared_note_card_${note.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = catColor.copy(alpha = 0.2f)
                                            ) {
                                                Text(
                                                    text = if (isOwner) "Owner" else "Shared by ${note.ownerName}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = txt,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                            Text(
                                                text = "Edited by ${note.lastEditedBy.ifBlank { note.ownerName }}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = txt.copy(alpha = 0.6f)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Text(
                                            text = note.title.ifBlank { "Untitled Shared Note" },
                                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = fontFamily),
                                            color = txt,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (note.content.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = note.content,
                                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = fontFamily),
                                                color = txt.copy(alpha = 0.78f),
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (note.memberEmails.isNotEmpty() || note.drawingStrokes.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                if (note.memberEmails.isNotEmpty()) {
                                                    Text(
                                                        text = "Invited: ${note.memberEmails.joinToString(", ")}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = catColor,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                }
                                                if (note.drawingStrokes.isNotEmpty()) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            Icons.Rounded.Brush,
                                                            contentDescription = "Has sketch",
                                                            tint = catColor,
                                                            modifier = Modifier.size(12.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(3.dp))
                                                        Text(
                                                            text = "${note.drawingStrokes.size}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = txt.copy(alpha = 0.72f)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (note.stickers.isNotEmpty()) {
                                        Spacer(modifier = Modifier.width(10.dp))
                                        StickerBadge(stickerKey = note.stickers.first().stickerKey, size = 44.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showCreateDialog = true },
            containerColor = palette.primary,
            contentColor = if (palette.primary.isDark()) Color.White else Color(0xFF0F172A),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 18.dp)
                .testTag("create_shared_note_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Create shared note")
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text("New Shared Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Note title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Invite friend's Google email (optional)") },
                        placeholder = { Text("friend@gmail.com") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCreateSharedNote(title.trim().ifBlank { "Shared Notebook" }, email.trim())
                        showCreateDialog = false
                    },
                    modifier = Modifier.testTag("confirm_create_shared_note")
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}
