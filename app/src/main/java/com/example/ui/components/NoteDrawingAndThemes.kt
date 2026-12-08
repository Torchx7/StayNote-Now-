package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.FormatColorText
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DrawingStroke
import com.example.model.NoteBackgroundStyle
import com.example.ui.theme.isDark
import com.example.ui.theme.toComposeColor
import java.util.Locale

@Composable
fun NotePaperBackground(
    styleKey: String,
    backgroundColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val style = NoteBackgroundStyle.fromRaw(styleKey)
    val lineColor = if (backgroundColor.isDark()) {
        Color.White.copy(alpha = 0.11f)
    } else {
        Color(0xFF1E293B).copy(alpha = 0.10f)
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
    ) {
        when (style) {
            NoteBackgroundStyle.SOLID -> Unit
            NoteBackgroundStyle.LINED -> {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val step = 28.dp.toPx()
                    var y = step
                    while (y < size.height) {
                        drawLine(
                            color = lineColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                        y += step
                    }
                    drawLine(
                        color = Color(0xFFFB7185).copy(alpha = 0.28f),
                        start = Offset(34.dp.toPx(), 0f),
                        end = Offset(34.dp.toPx(), size.height),
                        strokeWidth = 1.5.dp.toPx()
                    )
                }
            }
            NoteBackgroundStyle.DOT_GRID -> {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val step = 18.dp.toPx()
                    val radius = 1.3.dp.toPx()
                    var x = step / 2f
                    while (x < size.width) {
                        var y = step / 2f
                        while (y < size.height) {
                            drawCircle(
                                color = lineColor.copy(alpha = (lineColor.alpha * 1.6f).coerceAtMost(0.45f)),
                                radius = radius,
                                center = Offset(x, y)
                            )
                            y += step
                        }
                        x += step
                    }
                }
            }
            NoteBackgroundStyle.GRID -> {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val step = 22.dp.toPx()
                    var x = step
                    while (x < size.width) {
                        drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
                        x += step
                    }
                    var y = step
                    while (y < size.height) {
                        drawLine(lineColor, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                        y += step
                    }
                }
            }
            NoteBackgroundStyle.GRADIENT -> {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    backgroundColor,
                                    accentColor.copy(alpha = 0.24f),
                                    backgroundColor.copy(alpha = 0.94f)
                                )
                            )
                        )
                )
            }
            NoteBackgroundStyle.STRAY_KIDS -> {
                Image(
                    painter = painterResource(id = R.drawable.bg_theme_stray_kids),
                    contentDescription = stringResource(R.string.stray_kids_wallpaper_desc),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(backgroundColor.copy(alpha = 0.72f))
                )
            }
        }
        content()
    }
}

private enum class BrushPreset(
    val label: String,
    val width: Double,
    val alpha: Double
) {
    FINE("Fine", 3.5, 1.0),
    PEN("Pen", 7.0, 1.0),
    MARKER("Marker", 14.0, 1.0),
    HIGHLIGHTER("Glow", 24.0, 0.36)
}

@Composable
fun NoteDrawingPad(
    strokes: List<DrawingStroke>,
    isDrawingActive: Boolean,
    defaultBrushColorArgb: Long,
    onStrokesChanged: (List<DrawingStroke>) -> Unit,
    onRequestCloseDrawing: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isDrawingActive && strokes.isEmpty()) return

    var brushColorArgb by remember(defaultBrushColorArgb) { mutableLongStateOf(defaultBrushColorArgb) }
    var selectedPreset by remember { mutableStateOf(BrushPreset.PEN) }
    var showBrushColorWheel by remember { mutableStateOf(false) }

    val activePoints = remember { mutableStateListOf<Offset>() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.76f))
            .border(1.5.dp, brushColorArgb.toComposeColor().copy(alpha = 0.4f), RoundedCornerShape(18.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Brush,
                    contentDescription = null,
                    tint = brushColorArgb.toComposeColor(),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isDrawingActive) "Sketch Pad (draw below)" else "Sketch (${strokes.size} strokes)",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF0F172A),
                    fontWeight = FontWeight.Bold
                )
            }

            if (isDrawingActive) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (strokes.isNotEmpty()) {
                                onStrokesChanged(strokes.dropLast(1))
                            }
                        },
                        enabled = strokes.isNotEmpty(),
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("drawing_undo_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo stroke", tint = Color(0xFF0F172A))
                    }
                    IconButton(
                        onClick = { onStrokesChanged(emptyList()) },
                        enabled = strokes.isNotEmpty(),
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("drawing_clear_button")
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear drawing", tint = MaterialTheme.colorScheme.error)
                    }
                    TextButton(onClick = onRequestCloseDrawing) {
                        Text("Done")
                    }
                }
            }
        }

        if (isDrawingActive) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(brushColorArgb.toComposeColor())
                        .border(2.dp, Color(0xFF0F172A), CircleShape)
                        .clickable { showBrushColorWheel = true }
                        .testTag("drawing_color_wheel_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = "Brush color wheel",
                        tint = if (brushColorArgb.toComposeColor().isDark()) Color.White else Color(0xFF0F172A),
                        modifier = Modifier.size(16.dp)
                    )
                }

                BrushPreset.entries.forEach { preset ->
                    FilterChip(
                        selected = selectedPreset == preset,
                        onClick = { selectedPreset = preset },
                        label = { Text(preset.label) }
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isDrawingActive) 220.dp else 150.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.85f))
                .border(1.dp, Color(0xFF0F172A).copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                .testTag("note_drawing_canvas")
        ) {
            val canvasModifier = if (isDrawingActive) {
                Modifier
                    .fillMaxSize()
                    .pointerInput(brushColorArgb, selectedPreset, strokes) {
                        detectDragGestures(
                            onDragStart = { start ->
                                activePoints.clear()
                                val nx = (start.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                                val ny = (start.y / size.height.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                                activePoints.add(Offset(nx, ny))
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val pos = change.position
                                val nx = (pos.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                                val ny = (pos.y / size.height.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                                activePoints.add(Offset(nx, ny))
                            },
                            onDragEnd = {
                                if (activePoints.isNotEmpty()) {
                                    val encoded = encodePoints(activePoints)
                                    val newStroke = DrawingStroke(
                                        colorArgb = brushColorArgb,
                                        strokeWidth = selectedPreset.width,
                                        alpha = selectedPreset.alpha,
                                        points = encoded
                                    )
                                    onStrokesChanged((strokes + newStroke).take(120))
                                    activePoints.clear()
                                }
                            },
                            onDragCancel = { activePoints.clear() }
                        )
                    }
            } else {
                Modifier.fillMaxSize()
            }

            Canvas(modifier = canvasModifier) {
                strokes.forEach { stroke ->
                    val pts = decodePoints(stroke.points)
                    drawNormalizedStroke(
                        points = pts,
                        color = stroke.colorArgb.toComposeColor().copy(alpha = stroke.alpha.toFloat().coerceIn(0.1f, 1f)),
                        strokeWidthPx = stroke.strokeWidth.toFloat().dp.toPx()
                    )
                }
                if (activePoints.isNotEmpty()) {
                    drawNormalizedStroke(
                        points = activePoints,
                        color = brushColorArgb.toComposeColor().copy(alpha = selectedPreset.alpha.toFloat()),
                        strokeWidthPx = selectedPreset.width.toFloat().dp.toPx()
                    )
                }
            }

            if (strokes.isEmpty() && activePoints.isEmpty() && isDrawingActive) {
                Text(
                    text = "Draw with your finger here...",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B),
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }

    if (showBrushColorWheel) {
        ColorWheelDialog(
            title = "Brush Color",
            initialColorArgb = brushColorArgb,
            onDismiss = { showBrushColorWheel = false },
            onColorSelected = { brushColorArgb = it }
        )
    }
}

private fun DrawScope.drawNormalizedStroke(
    points: List<Offset>,
    color: Color,
    strokeWidthPx: Float
) {
    if (points.isEmpty()) return
    if (points.size == 1) {
        drawCircle(
            color = color,
            radius = strokeWidthPx / 2f,
            center = Offset(points[0].x * size.width, points[0].y * size.height)
        )
        return
    }
    val path = Path().apply {
        val first = points.first()
        moveTo(first.x * size.width, first.y * size.height)
        for (i in 1 until points.size) {
            val prev = points[i - 1]
            val curr = points[i]
            val px = prev.x * size.width
            val py = prev.y * size.height
            val cx = curr.x * size.width
            val cy = curr.y * size.height
            quadraticTo(px, py, (px + cx) / 2f, (py + cy) / 2f)
        }
        val last = points.last()
        lineTo(last.x * size.width, last.y * size.height)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = strokeWidthPx,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}

private fun encodePoints(points: List<Offset>): String {
    // Downsample if very dense to keep Firestore doc compact
    val step = (points.size / 90).coerceAtLeast(1)
    return points.filterIndexed { index, _ -> index % step == 0 || index == points.lastIndex }
        .joinToString(";") { pt ->
            String.format(Locale.US, "%.3f,%.3f", pt.x, pt.y)
        }
}

private fun decodePoints(encoded: String): List<Offset> {
    if (encoded.isBlank()) return emptyList()
    return encoded.split(";").mapNotNull { token ->
        val parts = token.split(",")
        if (parts.size != 2) return@mapNotNull null
        val x = parts[0].toFloatOrNull() ?: return@mapNotNull null
        val y = parts[1].toFloatOrNull() ?: return@mapNotNull null
        Offset(x, y)
    }
}

private data class NoteMoodPreset(
    val name: String,
    val style: NoteBackgroundStyle,
    val bgArgb: Long,
    val textArgb: Long
)

private val NoteMoodPresets = listOf(
    NoteMoodPreset("SKZ Photo", NoteBackgroundStyle.STRAY_KIDS, 0xFFFAF8FFL, 0xFF0F172AL),
    NoteMoodPreset("Cream Ruled", NoteBackgroundStyle.LINED, 0xFFFAF6EEL, 0xFF1E293BL),
    NoteMoodPreset("Sky Dots", NoteBackgroundStyle.DOT_GRID, 0xFFF0F9FFL, 0xFF0F172AL),
    NoteMoodPreset("Midnight Grid", NoteBackgroundStyle.GRID, 0xFF1E293BL, 0xFFF8FAFFL),
    NoteMoodPreset("Blush Glow", NoteBackgroundStyle.GRADIENT, 0xFFFFF1F2L, 0xFF4C0519L)
)

@Composable
fun NoteThemeCustomizerDialog(
    currentStyleKey: String,
    currentBgArgb: Long,
    currentTextArgb: Long,
    accentColorArgb: Long,
    onDismiss: () -> Unit,
    onApply: (styleKey: String, bgArgb: Long, textArgb: Long) -> Unit
) {
    var styleKey by remember(currentStyleKey) { mutableStateOf(currentStyleKey) }
    var bgArgb by remember(currentBgArgb) { mutableLongStateOf(currentBgArgb) }
    var textArgb by remember(currentTextArgb) { mutableLongStateOf(currentTextArgb) }
    var pickingBg by remember { mutableStateOf(false) }
    var pickingText by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Customize Note Theme") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NotePaperBackground(
                    styleKey = styleKey,
                    backgroundColor = bgArgb.toComposeColor(),
                    accentColor = accentColorArgb.toComposeColor(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .border(1.dp, accentColorArgb.toComposeColor().copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                ) {
                    Text(
                        text = "Live Note Paper Preview",
                        style = MaterialTheme.typography.titleMedium,
                        color = textArgb.toComposeColor(),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(horizontal = 16.dp)
                    )
                }

                Text("Quick Moods", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NoteMoodPresets.forEach { preset ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = preset.bgArgb.toComposeColor(),
                            modifier = Modifier
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    styleKey = preset.style.key
                                    bgArgb = preset.bgArgb
                                    textArgb = preset.textArgb
                                }
                        ) {
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = preset.textArgb.toComposeColor(),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Text("Paper Pattern", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    NoteBackgroundStyle.entries.forEach { option ->
                        val selected = styleKey == option.key
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { styleKey = option.key }
                                .testTag("note_style_${option.key}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(option.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(option.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (selected) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { pickingBg = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.FormatColorFill, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Paper")
                    }
                    OutlinedButton(
                        onClick = { pickingText = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.FormatColorText, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Text")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onApply(styleKey, bgArgb, textArgb)
                    onDismiss()
                },
                modifier = Modifier.testTag("apply_note_theme_button")
            ) {
                Text("Apply")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    if (pickingBg) {
        ColorWheelDialog(
            title = "Note Paper Color",
            initialColorArgb = bgArgb,
            onDismiss = { pickingBg = false },
            onColorSelected = { bgArgb = it }
        )
    }
    if (pickingText) {
        ColorWheelDialog(
            title = "Note Text Color",
            initialColorArgb = textArgb,
            onDismiss = { pickingText = false },
            onColorSelected = { textArgb = it }
        )
    }
}
