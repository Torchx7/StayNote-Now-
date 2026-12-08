package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddReaction
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.model.CalendarDaySticker
import com.example.model.CustomStickerItem
import com.example.model.DateUtils
import com.example.model.NoteItem
import com.example.model.ReminderItem
import com.example.model.RepeatRule
import com.example.model.UiState
import com.example.notifications.ReminderScheduler
import com.example.ui.components.ColorWheelDialog
import com.example.ui.components.CustomStickerStudioDialog
import com.example.ui.components.StickerBadge
import com.example.ui.components.StickerCatalog
import com.example.ui.components.StickerPickerDialog
import com.example.ui.components.StudioMode
import com.example.ui.theme.LocalStarNotePalette
import com.example.ui.theme.isDark
import com.example.ui.theme.toArgbLong
import com.example.ui.theme.toComposeColor
import com.example.viewmodel.AiStickerUiState
import java.util.Calendar
import java.util.Locale

private sealed interface CalendarStickerTarget {
    data class CalendarDate(val dateKey: String) : CalendarStickerTarget
    data class ReminderDraft(val onSelected: (String) -> Unit) : CalendarStickerTarget
}

@Composable
fun CalendarScreen(
    remindersState: UiState<List<ReminderItem>>,
    notesState: UiState<List<NoteItem>>,
    calendarStickersState: UiState<List<CalendarDaySticker>>,
    customStickers: List<CustomStickerItem>,
    aiStickerState: AiStickerUiState,
    onSaveReminder: (ReminderItem, (ReminderItem) -> Unit) -> Unit,
    onToggleReminder: (ReminderItem) -> Unit,
    onDeleteReminder: (String) -> Unit,
    onSaveCalendarDayStickers: (String, List<String>) -> Unit,
    onGenerateAiSticker: (String) -> Unit,
    onClearAiState: () -> Unit,
    onSaveCustomSticker: (CustomStickerItem, (CustomStickerItem) -> Unit) -> Unit,
    onDeleteCustomSticker: (String) -> Unit,
    onOpenNote: (NoteItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalStarNotePalette.current
    val nowCal = remember { Calendar.getInstance() }
    var currentYear by remember { mutableIntStateOf(nowCal.get(Calendar.YEAR)) }
    var currentMonthZero by remember { mutableIntStateOf(nowCal.get(Calendar.MONTH)) }
    var selectedDateKey by remember { mutableStateOf(DateUtils.todayKey()) }
    var showReminderDialog by remember { mutableStateOf(false) }

    var activeStickerTarget by remember { mutableStateOf<CalendarStickerTarget?>(null) }
    var studioRequest by remember { mutableStateOf<Pair<StudioMode, CalendarStickerTarget>?>(null) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {}
    )

    val allReminders = (remindersState as? UiState.Success)?.data ?: emptyList()
    val allNotes = (notesState as? UiState.Success)?.data ?: emptyList()
    val allCalendarStickers = (calendarStickersState as? UiState.Success)?.data ?: emptyList()

    val remindersByDate = remember(allReminders) {
        allReminders.groupBy { it.dateKey }
    }
    val notesByDate = remember(allNotes) {
        allNotes.filter { it.linkedDate.isNotBlank() }.groupBy { it.linkedDate }
    }
    val dayStickersMap = remember(allCalendarStickers) {
        allCalendarStickers.associate { it.dateKey to it.stickerKeys }
    }

    val dayReminders = remindersByDate[selectedDateKey].orEmpty()
    val dayNotes = notesByDate[selectedDateKey].orEmpty()
    val selectedDayStickers = dayStickersMap[selectedDateKey].orEmpty()
    val todayKey = DateUtils.todayKey()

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Calendar & Reminders",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Add stickers, schedule reminders & view linked notes",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f)
                        )
                    }
                    TextButton(onClick = {
                        val cal = Calendar.getInstance()
                        currentYear = cal.get(Calendar.YEAR)
                        currentMonthZero = cal.get(Calendar.MONTH)
                        selectedDateKey = DateUtils.todayKey()
                    }) {
                        Text("Today", color = palette.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = palette.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(onClick = {
                                if (currentMonthZero == 0) {
                                    currentMonthZero = 11
                                    currentYear -= 1
                                } else {
                                    currentMonthZero -= 1
                                }
                            }) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous month", tint = palette.text)
                            }
                            Text(
                                text = DateUtils.monthYearLabel(currentYear, currentMonthZero),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.text,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = {
                                if (currentMonthZero == 11) {
                                    currentMonthZero = 0
                                    currentYear += 1
                                } else {
                                    currentMonthZero += 1
                                }
                            }) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next month", tint = palette.text)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("M", "T", "W", "T", "F", "S", "S").forEach { dow ->
                                Text(
                                    text = dow,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.text.copy(alpha = 0.55f),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        val offsetDays = DateUtils.firstDayMondayOffset(currentYear, currentMonthZero)
                        val daysInMonth = DateUtils.daysInMonth(currentYear, currentMonthZero)
                        val totalCells = ((offsetDays + daysInMonth + 6) / 7) * 7

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (rowStart in 0 until totalCells step 7) {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    for (col in 0 until 7) {
                                        val cellIndex = rowStart + col
                                        val dayNum = cellIndex - offsetDays + 1
                                        if (dayNum in 1..daysInMonth) {
                                            val key = DateUtils.dateKeyFor(currentYear, currentMonthZero, dayNum)
                                            val isSelected = key == selectedDateKey
                                            val isToday = key == todayKey
                                            val dayRems = remindersByDate[key].orEmpty()
                                            val hasNotes = !notesByDate[key].isNullOrEmpty()
                                            val cellStickerKey = dayStickersMap[key]?.firstOrNull()
                                                ?: dayRems.firstOrNull { it.stickerKey.isNotBlank() }?.stickerKey

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(0.92f)
                                                    .padding(2.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(
                                                        when {
                                                            isSelected -> palette.primary
                                                            isToday -> palette.primary.copy(alpha = 0.16f)
                                                            else -> Color.Transparent
                                                        }
                                                    )
                                                    .clickable { selectedDateKey = key }
                                                    .testTag("calendar_day_$dayNum"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    Text(
                                                        text = dayNum.toString(),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = if (isSelected) {
                                                            if (palette.primary.isDark()) Color.White else Color(0xFF0F172A)
                                                        } else {
                                                            palette.text
                                                        },
                                                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal
                                                    )
                                                    if (cellStickerKey != null) {
                                                        Spacer(modifier = Modifier.height(1.dp))
                                                        StickerBadge(stickerKey = cellStickerKey, size = 18.dp)
                                                    } else if (dayRems.isNotEmpty() || hasNotes) {
                                                        Spacer(modifier = Modifier.height(3.dp))
                                                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                            dayRems.take(3).forEach { rem ->
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(5.dp)
                                                                        .clip(CircleShape)
                                                                        .background(if (isSelected) Color.White else rem.colorArgb.toComposeColor())
                                                                )
                                                            }
                                                            if (hasNotes && dayRems.size < 3) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(5.dp)
                                                                        .clip(CircleShape)
                                                                        .background(if (isSelected) Color.White else palette.primary)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Day Stickers Strip for Selected Date
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = palette.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Day Stickers • $selectedDateKey",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.text,
                                fontWeight = FontWeight.Bold
                            )
                            if (selectedDayStickers.isEmpty()) {
                                Text(
                                    text = "Pin Google, emoji, or DIY stickers to this date",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.text.copy(alpha = 0.65f)
                                )
                            } else {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    selectedDayStickers.forEach { sKey ->
                                        Box {
                                            StickerBadge(stickerKey = sKey, size = 40.dp)
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF0F172A))
                                                    .clickable {
                                                        onSaveCalendarDayStickers(
                                                            selectedDateKey,
                                                            selectedDayStickers.filterNot { it == sKey }
                                                        )
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Remove day sticker",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        TextButton(
                            onClick = {
                                activeStickerTarget = CalendarStickerTarget.CalendarDate(selectedDateKey)
                            },
                            enabled = selectedDayStickers.size < 3,
                            modifier = Modifier.testTag("add_calendar_day_sticker_button")
                        ) {
                            Icon(Icons.Rounded.AddReaction, contentDescription = null, modifier = Modifier.size(18.dp), tint = palette.primary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (selectedDayStickers.size >= 3) "Full (3)" else "Add",
                                color = palette.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Agenda • $selectedDateKey",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { showReminderDialog = true }) {
                        Text("+ Add Reminder", color = palette.primary)
                    }
                }
            }

            if (dayReminders.isEmpty() && dayNotes.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = palette.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Nothing scheduled for $selectedDateKey",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.text,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Tap + to add a reminder with a sticker or link a note.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.text.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            items(dayReminders, key = { it.id }) { reminder ->
                val remColor = reminder.colorArgb.toComposeColor()
                val hour = (reminder.timeMinutes / 60).toInt()
                val min = (reminder.timeMinutes % 60).toInt()
                val timeFormatted = String.format(Locale.US, "%02d:%02d", hour, min)

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, remColor.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = reminder.completed,
                            onCheckedChange = { onToggleReminder(reminder) }
                        )
                        if (reminder.stickerKey.isNotBlank()) {
                            StickerBadge(stickerKey = reminder.stickerKey, size = 34.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(remColor)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$timeFormatted • ${RepeatRule.fromRaw(reminder.repeatRule).label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = remColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = reminder.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.text,
                                fontWeight = FontWeight.Bold,
                                textDecoration = if (reminder.completed) TextDecoration.LineThrough else TextDecoration.None
                            )
                            if (reminder.description.isNotBlank()) {
                                Text(
                                    text = reminder.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.text.copy(alpha = 0.72f)
                                )
                            }
                        }
                        IconButton(onClick = {
                            val intent = ReminderScheduler.buildSystemCalendarIntent(
                                title = reminder.title,
                                description = reminder.description,
                                dateKey = reminder.dateKey,
                                timeMinutes = reminder.timeMinutes
                            )
                            runCatching { context.startActivity(intent) }
                        }) {
                            Icon(Icons.Rounded.EventAvailable, contentDescription = "Export to device calendar", tint = remColor)
                        }
                        IconButton(onClick = { onDeleteReminder(reminder.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete reminder", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            items(dayNotes, key = { "note_${it.id}" }) { note ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = note.backgroundColorArgb.toComposeColor(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, note.categoryColorArgb.toComposeColor(), RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenNote(note) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = note.categoryColorArgb.toComposeColor()
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = note.title.ifBlank { "Linked Note" },
                                style = MaterialTheme.typography.titleSmall,
                                color = note.textColorArgb.toComposeColor(),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = note.categoryName,
                                style = MaterialTheme.typography.labelSmall,
                                color = note.textColorArgb.toComposeColor().copy(alpha = 0.7f)
                            )
                        }
                        if (note.stickers.isNotEmpty()) {
                            StickerBadge(stickerKey = note.stickers.first().stickerKey, size = 34.dp)
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showReminderDialog = true },
            containerColor = palette.primary,
            contentColor = if (palette.primary.isDark()) Color.White else Color(0xFF0F172A),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 18.dp)
                .testTag("add_reminder_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Add reminder")
        }
    }

    if (showReminderDialog) {
        NewReminderDialog(
            dateKey = selectedDateKey,
            defaultColorArgb = palette.primary.toArgbLong(),
            onRequestPickSticker = { onPicked ->
                activeStickerTarget = CalendarStickerTarget.ReminderDraft(onPicked)
            },
            onDismiss = { showReminderDialog = false },
            onSave = { title, desc, minutes, repeatRule, colorArgb, stickerKey ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!granted) {
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
                onSaveReminder(
                    ReminderItem(
                        title = title,
                        description = desc,
                        dateKey = selectedDateKey,
                        timeMinutes = minutes.toLong(),
                        colorArgb = colorArgb,
                        completed = false,
                        repeatRule = repeatRule.name,
                        stickerKey = stickerKey
                    )
                ) { saved ->
                    ReminderScheduler.scheduleReminderNotification(context, saved)
                }
                showReminderDialog = false
            }
        )
    }

    activeStickerTarget?.let { target ->
        StickerPickerDialog(
            title = when (target) {
                is CalendarStickerTarget.CalendarDate -> "Calendar Sticker (${target.dateKey})"
                is CalendarStickerTarget.ReminderDraft -> "Reminder Sticker"
            },
            customStickers = customStickers,
            onDismiss = { activeStickerTarget = null },
            onSelectStickerKey = { chosenKey ->
                when (target) {
                    is CalendarStickerTarget.CalendarDate -> {
                        val existing = dayStickersMap[target.dateKey].orEmpty()
                        onSaveCalendarDayStickers(target.dateKey, (existing + chosenKey).distinct().take(3))
                    }
                    is CalendarStickerTarget.ReminderDraft -> {
                        target.onSelected(chosenKey)
                    }
                }
            },
            onOpenDiyCreator = { studioRequest = StudioMode.DIY to target },
            onOpenAiCreator = { studioRequest = StudioMode.GOOGLE_AI to target },
            onDeleteCustomSticker = onDeleteCustomSticker
        )
    }

    studioRequest?.let { (mode, target) ->
        CustomStickerStudioDialog(
            initialMode = mode,
            aiStickerState = aiStickerState,
            onGenerateAiSticker = onGenerateAiSticker,
            onClearAiState = onClearAiState,
            onSaveAndSelectSticker = { newCustom ->
                onSaveCustomSticker(newCustom) { saved ->
                    val portableKey = saved.toPortableKey()
                    when (target) {
                        is CalendarStickerTarget.CalendarDate -> {
                            val existing = dayStickersMap[target.dateKey].orEmpty()
                            onSaveCalendarDayStickers(target.dateKey, (existing + portableKey).distinct().take(3))
                        }
                        is CalendarStickerTarget.ReminderDraft -> {
                            target.onSelected(portableKey)
                        }
                    }
                }
            },
            onDismiss = { studioRequest = null }
        )
    }
}

@Composable
private fun NewReminderDialog(
    dateKey: String,
    defaultColorArgb: Long,
    onRequestPickSticker: ((String) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onSave: (String, String, Int, RepeatRule, Long, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var hour by remember { mutableIntStateOf(9) }
    var minute by remember { mutableIntStateOf(0) }
    var repeatRule by remember { mutableStateOf(RepeatRule.NONE) }
    var colorArgb by remember { mutableLongStateOf(defaultColorArgb) }
    var stickerKey by remember { mutableStateOf("") }
    var showColorWheel by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("New Reminder ($dateKey)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Reminder title") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reminder_title_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Details (optional)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = String.format(Locale.US, "Time: %02d:%02d", hour, minute),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = { hour = (hour + 1) % 24 }) { Text("+1h") }
                        TextButton(onClick = { minute = (minute + 15) % 60 }) { Text("+15m") }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RepeatRule.entries.forEach { rule ->
                        FilterChip(
                            selected = repeatRule == rule,
                            onClick = { repeatRule = rule },
                            label = { Text(rule.label) }
                        )
                    }
                }

                OutlinedButton(
                    onClick = { onRequestPickSticker { chosen -> stickerKey = chosen } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pick_reminder_sticker_button")
                ) {
                    if (stickerKey.isNotBlank()) {
                        StickerBadge(stickerKey = stickerKey, size = 24.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sticker: ${StickerCatalog.labelForKey(stickerKey)}")
                    } else {
                        Icon(Icons.Rounded.AddReaction, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Reminder Sticker")
                    }
                }

                OutlinedButton(
                    onClick = { showColorWheel = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(colorArgb.toComposeColor())
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Rounded.Palette, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pick Reminder Color")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val clean = title.trim()
                    if (clean.isNotEmpty()) {
                        onSave(clean, description.trim(), hour * 60 + minute, repeatRule, colorArgb, stickerKey)
                    }
                },
                modifier = Modifier.testTag("save_reminder_button")
            ) {
                Text("Save Reminder")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    if (showColorWheel) {
        ColorWheelDialog(
            title = "Reminder Color",
            initialColorArgb = colorArgb,
            onDismiss = { showColorWheel = false },
            onColorSelected = { colorArgb = it }
        )
    }
}
