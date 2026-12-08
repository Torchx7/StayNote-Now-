package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CustomStickerItem
import com.example.model.DrawingStroke
import com.example.model.StickerShape
import com.example.model.StickerSource
import com.example.ui.theme.toComposeColor
import com.example.viewmodel.AiStickerUiState

enum class StudioMode {
    DIY, GOOGLE_AI
}

private val DIY_PRIMARY_EMOJIS = listOf(
    "✨", "💖", "🌟", "🎧", "🧋", "🐱", "🐻", "🦋", "🌸", "🔥", "🎉", "📝", "☕", "🌙", "👑", "🍀"
)

private val DIY_ACCENT_EMOJIS = listOf(
    "", "✨", "💫", "💕", "🎵", "⚡", "🌸", "🌈", "🔥", "⭐"
)

private enum class StickerColorTarget {
    BG_START, BG_END, BORDER, DOODLE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomStickerStudioDialog(
    initialMode: StudioMode = StudioMode.DIY,
    aiStickerState: AiStickerUiState,
    onGenerateAiSticker: (String) -> Unit,
    onClearAiState: () -> Unit,
    onSaveAndSelectSticker: (CustomStickerItem) -> Unit,
    onDismiss: () -> Unit
) {
    var mode by remember(initialMode) { mutableStateOf(initialMode) }

    // DIY Studio State
    var label by remember { mutableStateOf("My Sticker") }
    var primaryEmoji by remember { mutableStateOf("✨") }
    var accentEmoji by remember { mutableStateOf("💕") }
    var shape by remember { mutableStateOf(StickerShape.SQUIRCLE) }
    var bgStartArgb by remember { mutableLongStateOf(0xFF38BDF8L) }
    var bgEndArgb by remember { mutableLongStateOf(0xFF818CF8L) }
    var borderArgb by remember { mutableLongStateOf(0xFFFFFFFFL) }
    var tiltDeg by remember { mutableDoubleStateOf(-4.0) }
    var doodleColorArgb by remember { mutableLongStateOf(0xFFFFFFFFL) }
    var doodleStrokes by remember { mutableStateOf<List<DrawingStroke>>(emptyList()) }
    var colorTarget by remember { mutableStateOf<StickerColorTarget?>(null) }

    // Google AI Prompt State
    var aiPrompt by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = {
            onClearAiState()
            onDismiss()
        },
        shape = RoundedCornerShape(26.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (mode == StudioMode.DIY) Icons.Rounded.Brush else Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Sticker Studio",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryTabRow(selectedTabIndex = mode.ordinal) {
                    Tab(
                        selected = mode == StudioMode.DIY,
                        onClick = { mode = StudioMode.DIY },
                        text = { Text("DIY Maker") }
                    )
                    Tab(
                        selected = mode == StudioMode.GOOGLE_AI,
                        onClick = { mode = StudioMode.GOOGLE_AI },
                        text = { Text("Google AI") }
                    )
                }

                if (mode == StudioMode.DIY) {
                    val previewSticker = CustomStickerItem(
                        label = label.ifBlank { "My Sticker" },
                        primaryEmoji = primaryEmoji,
                        accentEmoji = accentEmoji,
                        shape = shape.name,
                        bgStartArgb = bgStartArgb,
                        bgEndArgb = bgEndArgb,
                        borderArgb = borderArgb,
                        tiltDeg = tiltDeg,
                        doodleStrokes = doodleStrokes,
                        source = StickerSource.DIY.name
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.size(92.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                CustomStickerRender(sticker = previewSticker, size = 72.dp)
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = label,
                                onValueChange = { label = it.take(24) },
                                label = { Text("Sticker label") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "Mix emojis, pick colors, or draw a mini doodle!",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text("Main Emoji", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DIY_PRIMARY_EMOJIS.forEach { glyph ->
                            FilterChip(
                                selected = primaryEmoji == glyph,
                                onClick = { primaryEmoji = glyph },
                                label = { Text(glyph, fontSize = 18.sp) }
                            )
                        }
                    }

                    Text("Mini Accent", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DIY_ACCENT_EMOJIS.forEach { glyph ->
                            FilterChip(
                                selected = accentEmoji == glyph,
                                onClick = { accentEmoji = glyph },
                                label = { Text(if (glyph.isEmpty()) "None" else glyph, fontSize = 14.sp) }
                            )
                        }
                    }

                    Text("Badge Shape", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StickerShape.entries.forEach { option ->
                            FilterChip(
                                selected = shape == option,
                                onClick = { shape = option },
                                label = { Text(option.label) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ColorSwatchPill("Top", bgStartArgb, Modifier.weight(1f)) {
                            colorTarget = StickerColorTarget.BG_START
                        }
                        ColorSwatchPill("Bottom", bgEndArgb, Modifier.weight(1f)) {
                            colorTarget = StickerColorTarget.BG_END
                        }
                        ColorSwatchPill("Border", borderArgb, Modifier.weight(1f)) {
                            colorTarget = StickerColorTarget.BORDER
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Mini Doodle Pad", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(onClick = { colorTarget = StickerColorTarget.DOODLE }) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(doodleColorArgb.toComposeColor())
                                        .border(1.dp, Color.Gray, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ink")
                            }
                            if (doodleStrokes.isNotEmpty()) {
                                TextButton(onClick = { doodleStrokes = emptyList() }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Text("Clear")
                                }
                            }
                        }
                    }

                    var padWidth by remember { mutableStateOf(1f) }
                    var padHeight by remember { mutableStateOf(1f) }
                    var activePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                            .onSizeChanged {
                                padWidth = it.width.toFloat().coerceAtLeast(1f)
                                padHeight = it.height.toFloat().coerceAtLeast(1f)
                            }
                            .pointerInput(doodleColorArgb, padWidth, padHeight) {
                                detectDragGestures(
                                    onDragStart = { start -> activePoints = listOf(start) },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        activePoints = activePoints + change.position
                                    },
                                    onDragEnd = {
                                        if (activePoints.size >= 2) {
                                            val encoded = activePoints.take(60).joinToString(";") { pt ->
                                                val nx = (pt.x / padWidth).coerceIn(0f, 1f)
                                                val ny = (pt.y / padHeight).coerceIn(0f, 1f)
                                                "%.3f,%.3f".format(nx, ny)
                                            }
                                            doodleStrokes = (doodleStrokes + DrawingStroke(
                                                colorArgb = doodleColorArgb,
                                                strokeWidth = 6.0,
                                                alpha = 1.0,
                                                points = encoded
                                            )).take(40)
                                        }
                                        activePoints = emptyList()
                                    },
                                    onDragCancel = { activePoints = emptyList() }
                                )
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            doodleStrokes.forEach { s ->
                                val pts = s.points.split(";").mapNotNull { pair ->
                                    val c = pair.split(",")
                                    if (c.size == 2) {
                                        val x = c[0].toFloatOrNull()
                                        val y = c[1].toFloatOrNull()
                                        if (x != null && y != null) Offset(x * size.width, y * size.height) else null
                                    } else null
                                }
                                if (pts.size >= 2) {
                                    val p = Path().apply {
                                        moveTo(pts.first().x, pts.first().y)
                                        pts.drop(1).forEach { lineTo(it.x, it.y) }
                                    }
                                    drawPath(
                                        path = p,
                                        color = s.colorArgb.toComposeColor(),
                                        style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                    )
                                }
                            }
                            if (activePoints.size >= 2) {
                                val p = Path().apply {
                                    moveTo(activePoints.first().x, activePoints.first().y)
                                    activePoints.drop(1).forEach { lineTo(it.x, it.y) }
                                }
                                drawPath(
                                    path = p,
                                    color = doodleColorArgb.toComposeColor(),
                                    style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                        }
                        if (doodleStrokes.isEmpty() && activePoints.isEmpty()) {
                            Text(
                                text = "Draw sparkles or lines over your sticker here",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Describe any vibe, mood, or fandom sticker and Google AI will design a custom badge sticker for your notes & calendar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = aiPrompt,
                        onValueChange = { aiPrompt = it.take(180) },
                        label = { Text("Sticker idea (e.g., Stray Kids concert night)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_sticker_prompt_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Study coffee", "SKZ concert", "Exam luck", "Cozy rainy day").forEach { preset ->
                            FilterChip(
                                selected = aiPrompt == preset,
                                onClick = { aiPrompt = preset },
                                label = { Text(preset) }
                            )
                        }
                    }

                    Button(
                        onClick = { onGenerateAiSticker(aiPrompt) },
                        enabled = aiPrompt.isNotBlank() && aiStickerState !is AiStickerUiState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_ai_sticker_button")
                    ) {
                        if (aiStickerState is AiStickerUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Designing with Google AI...")
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate Sticker")
                        }
                    }

                    when (aiStickerState) {
                        is AiStickerUiState.Success -> {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    CustomStickerRender(sticker = aiStickerState.sticker, size = 68.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = aiStickerState.sticker.label,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Shape: ${StickerShape.fromRaw(aiStickerState.sticker.shape).label}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        is AiStickerUiState.Error -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = aiStickerState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        else -> Unit
                    }
                }
            }
        },
        confirmButton = {
            if (mode == StudioMode.DIY) {
                Button(
                    onClick = {
                        onSaveAndSelectSticker(
                            CustomStickerItem(
                                label = label.trim().ifBlank { "My Sticker" },
                                primaryEmoji = primaryEmoji,
                                accentEmoji = accentEmoji,
                                shape = shape.name,
                                bgStartArgb = bgStartArgb,
                                bgEndArgb = bgEndArgb,
                                borderArgb = borderArgb,
                                tiltDeg = tiltDeg,
                                doodleStrokes = doodleStrokes,
                                source = StickerSource.DIY.name
                            )
                        )
                        onClearAiState()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("save_diy_sticker_button")
                ) {
                    Text("Save & Use")
                }
            } else if (aiStickerState is AiStickerUiState.Success) {
                Button(
                    onClick = {
                        onSaveAndSelectSticker(aiStickerState.sticker)
                        onClearAiState()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("save_ai_sticker_button")
                ) {
                    Text("Save & Use")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onClearAiState()
                    onDismiss()
                }
            ) {
                Text("Cancel")
            }
        }
    )

    colorTarget?.let { target ->
        val initialArgb = when (target) {
            StickerColorTarget.BG_START -> bgStartArgb
            StickerColorTarget.BG_END -> bgEndArgb
            StickerColorTarget.BORDER -> borderArgb
            StickerColorTarget.DOODLE -> doodleColorArgb
        }
        ColorWheelDialog(
            title = "Sticker Color",
            initialColorArgb = initialArgb,
            onDismiss = { colorTarget = null },
            onColorSelected = { chosen ->
                when (target) {
                    StickerColorTarget.BG_START -> bgStartArgb = chosen
                    StickerColorTarget.BG_END -> bgEndArgb = chosen
                    StickerColorTarget.BORDER -> borderArgb = chosen
                    StickerColorTarget.DOODLE -> doodleColorArgb = chosen
                }
            }
        )
    }
}

@Composable
private fun ColorSwatchPill(
    label: String,
    argb: Long,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(argb.toComposeColor())
                .border(1.dp, Color.Gray, CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(3.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}
