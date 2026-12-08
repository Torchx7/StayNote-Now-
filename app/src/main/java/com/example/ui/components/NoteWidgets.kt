package com.example.ui.components

import java.util.Locale
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.model.DateUtils
import com.example.model.NoteWidget
import com.example.model.WidgetType
import com.example.ui.theme.toComposeColor
import kotlinx.coroutines.delay

@Composable
fun NoteWidgetCard(
    widget: NoteWidget,
    onUpdateWidget: (NoteWidget) -> Unit,
    onRemoveWidget: () -> Unit,
    onRequestAccentColor: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = widget.accentColorArgb.toComposeColor()
    val type = WidgetType.fromRaw(widget.type)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.5.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = accent.copy(alpha = 0.10f)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = widget.title.ifBlank { type.label },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onRequestAccentColor, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "Widget color",
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onRemoveWidget, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Remove widget",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            when (type) {
                WidgetType.CHECKLIST -> ChecklistWidgetContent(widget, accent, onUpdateWidget)
                WidgetType.COUNTDOWN -> CountdownWidgetContent(widget, accent, onUpdateWidget)
                WidgetType.MOOD_HABIT -> MoodHabitWidgetContent(widget, accent, onUpdateWidget)
                WidgetType.TIMER -> FocusTimerWidgetContent(widget, accent, onUpdateWidget)
                WidgetType.CALLOUT -> CalloutWidgetContent(widget, accent, onUpdateWidget)
            }
        }
    }
}

@Composable
private fun ChecklistWidgetContent(
    widget: NoteWidget,
    accent: Color,
    onUpdateWidget: (NoteWidget) -> Unit
) {
    // Format: "0:Item A\n1:Item B"
    val entries = remember(widget.data) {
        widget.data.split("\n")
            .filter { it.isNotBlank() }
            .map { line ->
                val done = line.startsWith("1:")
                val label = line.removePrefix("1:").removePrefix("0:")
                done to label
            }
    }
    var newTaskText by remember { mutableStateOf("") }

    fun saveEntries(updated: List<Pair<Boolean, String>>) {
        val serialized = updated.joinToString("\n") { (done, text) ->
            "${if (done) "1" else "0"}:$text"
        }
        onUpdateWidget(widget.copy(data = serialized))
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        entries.forEachIndexed { index, (done, text) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        val mutable = entries.toMutableList()
                        mutable[index] = !done to text
                        saveEntries(mutable)
                    }
                    .padding(vertical = 4.dp, horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = done,
                    onCheckedChange = { checked ->
                        val mutable = entries.toMutableList()
                        mutable[index] = checked to text
                        saveEntries(mutable)
                    }
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        val mutable = entries.toMutableList()
                        mutable.removeAt(index)
                        saveEntries(mutable)
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Delete item", modifier = Modifier.size(16.dp))
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newTaskText,
                onValueChange = { newTaskText = it },
                placeholder = { Text("Add checklist item") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            FilledTonalButton(
                onClick = {
                    val trimmed = newTaskText.trim()
                    if (trimmed.isNotEmpty()) {
                        saveEntries(entries + (false to trimmed))
                        newTaskText = ""
                    }
                }
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add checklist item")
            }
        }
    }
}

@Composable
private fun CountdownWidgetContent(
    widget: NoteWidget,
    accent: Color,
    onUpdateWidget: (NoteWidget) -> Unit
) {
    // Format: "YYYY-MM-DD|Event note"
    val parts = widget.data.split("|")
    val rawDate = parts.getOrNull(0)?.takeIf { DateUtils.isValidDateKey(it) } ?: DateUtils.addDaysKey(14)
    val subtitle = parts.getOrNull(1) ?: "Days to go"
    val daysRemaining = DateUtils.daysBetweenTodayAnd(rawDate)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = when {
                    daysRemaining > 0 -> "$daysRemaining days left"
                    daysRemaining == 0L -> "Today!"
                    else -> "${-daysRemaining} days ago"
                },
                style = MaterialTheme.typography.headlineSmall,
                color = accent,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "$rawDate • $subtitle",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = {
                val updated = DateUtils.addDaysToKey(rawDate, -1) + "|" + subtitle
                onUpdateWidget(widget.copy(data = updated))
            }) { Text("-1d") }
            TextButton(onClick = {
                val updated = DateUtils.addDaysToKey(rawDate, 1) + "|" + subtitle
                onUpdateWidget(widget.copy(data = updated))
            }) { Text("+1d") }
        }
    }
}

@Composable
private fun MoodHabitWidgetContent(
    widget: NoteWidget,
    accent: Color,
    onUpdateWidget: (NoteWidget) -> Unit
) {
    // Format: "1011001|Happy"
    val parts = widget.data.split("|")
    val bitMask = (parts.getOrNull(0) ?: "0000000").padEnd(7, '0').take(7)
    val mood = parts.getOrNull(1) ?: "Focused"
    val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")
    val moods = listOf("Focused", "Excited", "Calm", "Tired", "Creative")

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            dayLabels.forEachIndexed { idx, label ->
                val checked = bitMask[idx] == '1'
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            val chars = bitMask.toCharArray()
                            chars[idx] = if (checked) '0' else '1'
                            onUpdateWidget(widget.copy(data = "${String(chars)}|$mood"))
                        }
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(if (checked) accent else accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (checked) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            moods.forEach { option ->
                val selected = mood == option
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) accent else accent.copy(alpha = 0.12f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            onUpdateWidget(widget.copy(data = "$bitMask|$option"))
                        }
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FocusTimerWidgetContent(
    widget: NoteWidget,
    accent: Color,
    onUpdateWidget: (NoteWidget) -> Unit
) {
    val totalMinutes = widget.data.toIntOrNull()?.coerceIn(1, 120) ?: 25
    var secondsLeft by remember(totalMinutes) { mutableIntStateOf(totalMinutes * 60) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        while (running && secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
            if (secondsLeft == 0) running = false
        }
    }

    val mins = secondsLeft / 60
    val secs = secondsLeft % 60

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = String.format(Locale.US, "%02d:%02d", mins, secs),
            style = MaterialTheme.typography.headlineMedium,
            color = accent,
            fontWeight = FontWeight.ExtraBold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf(15, 25, 45).forEach { preset ->
                TextButton(
                    onClick = {
                        running = false
                        secondsLeft = preset * 60
                        onUpdateWidget(widget.copy(data = preset.toString()))
                    }
                ) {
                    Text("${preset}m")
                }
            }
            IconButton(onClick = { running = !running }) {
                Icon(
                    imageVector = if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (running) "Pause timer" else "Start timer",
                    tint = accent
                )
            }
            IconButton(onClick = {
                running = false
                secondsLeft = totalMinutes * 60
            }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Reset timer")
            }
        }
    }
}

@Composable
private fun CalloutWidgetContent(
    widget: NoteWidget,
    accent: Color,
    onUpdateWidget: (NoteWidget) -> Unit
) {
    OutlinedTextField(
        value = widget.data,
        onValueChange = { onUpdateWidget(widget.copy(data = it)) },
        placeholder = { Text("Write a pinned quote, lyric, or key takeaway...") },
        modifier = Modifier.fillMaxWidth(),
        minLines = 2,
        maxLines = 5
    )
}

@Composable
fun AddWidgetDialog(
    onDismiss: () -> Unit,
    onAddWidget: (WidgetType, String) -> Unit
) {
    var selectedType by remember { mutableStateOf(WidgetType.CHECKLIST) }
    var customTitle by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Add Note Widget",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WidgetType.entries.forEach { type ->
                    val isSelected = selectedType == type
                    val icon = when (type) {
                        WidgetType.CHECKLIST -> Icons.Rounded.CheckBox
                        WidgetType.COUNTDOWN -> Icons.Rounded.Event
                        WidgetType.MOOD_HABIT -> Icons.Rounded.Mood
                        WidgetType.TIMER -> Icons.Rounded.Timer
                        WidgetType.CALLOUT -> Icons.Rounded.FormatQuote
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedType = type }
                            .testTag("widget_type_${type.name}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(type.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(type.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (isSelected) {
                                Icon(Icons.Rounded.CheckBox, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            } else {
                                Icon(Icons.Rounded.CheckBoxOutlineBlank, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = customTitle,
                    onValueChange = { customTitle = it },
                    label = { Text("Widget title (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onAddWidget(selectedType, customTitle.trim().ifEmpty { selectedType.label })
                    onDismiss()
                },
                modifier = Modifier.testTag("confirm_add_widget_button")
            ) {
                Text("Add Widget")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
