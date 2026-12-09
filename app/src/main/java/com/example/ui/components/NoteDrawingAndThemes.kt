package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.material.icons.rounded.AutoFixHigh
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
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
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
import kotlin.math.hypot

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
fun NoteDrawingToolbar(
    strokesCount: Int,
    brushColorArgb: Long,
    selectedBrushWidth: Double,
    selectedBrushAlpha: Double,
    isEraserActive: Boolean,
    onBrushColorSelected: (Long) -> Unit,
    onBrushPresetSelected: (width: Double, alpha: Double) -> Unit,
    onToggleEraser: (Boolean) -> Unit,
    onUndo: () -> Unit,
    onClearAll: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showBrushColorWheel by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, brushColorArgb.toComposeColor().copy(alpha = 0.45f), RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                        text = if (isEraserActive) "Eraser — drag over strokes" else "Draw directly on your note",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onUndo,
                        enabled = strokesCount > 0,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("drawing_undo_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo stroke")
                    }
                    IconButton(
                        onClick = onClearAll,
                        enabled = strokesCount > 0,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("drawing_clear_button")
                    ) {
                        Icon(
                            Icons.Rounded.DeleteSweep,
                            contentDescription = "Clear drawing",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                    TextButton(
                        onClick = onDone,
                        modifier = Modifier.testTag("drawing_done_button")
                    ) {
                        Text("Done", fontWeight = FontWeight.Bold)
                    }
                }
            }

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
                        .border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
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
                    val selected = !isEraserActive &&
                        selectedBrushWidth == preset.width &&
                        selectedBrushAlpha == preset.alpha
                    FilterChip(
                        selected = selected,
                        onClick = {
                            onToggleEraser(false)
                            onBrushPresetSelected(preset.width, preset.alpha)
                        },
                        label = { Text(preset.label) }
                    )
                }

                FilterChip(
                    selected = isEraserActive,
                    onClick = { onToggleEraser(!isEraserActive) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.AutoFixHigh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text("Eraser") },
                    modifier = Modifier.testTag("drawing_eraser_chip")
                )
            }
        }
    }

    if (showBrushColorWheel) {
        ColorWheelDialog(
            title = "Brush Color",
            initialColorArgb = brushColorArgb,
            onDismiss = { showBrushColorWheel = false },
            onColorSelected = {
                onToggleEraser(false)
                onBrushColorSelected(it)
            }
        )
    }
}

@Composable
fun FullNoteDrawingOverlay(
    strokes: List<DrawingStroke>,
    isDrawingActive: Boolean,
    isEraserActive: Boolean,
    brushColorArgb: Long,
    brushWidth: Double,
    brushAlpha: Double,
    onStrokesChanged: (List<DrawingStroke>) -> Unit,
    modifier: Modifier = Modifier
) {
    val activePoints = remember { mutableStateListOf<Offset>() }

    val pointerModifier = if (isDrawingActive) {
        Modifier.pointerInput(brushColorArgb, brushWidth, brushAlpha, isEraserActive, strokes) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                down.consume()

                val w = size.width.toFloat().coerceAtLeast(1f)
                val h = size.height.toFloat().coerceAtLeast(1f)
                fun toNormalized(pos: Offset): Offset = Offset(
                    (pos.x / w).coerceIn(0f, 1f),
                    (pos.y / h).coerceIn(0f, 1f)
                )

                var workingStrokes = strokes
                val startPt = toNormalized(down.position)
                if (isEraserActive) {
                    val filtered = eraseStrokesNear(workingStrokes, startPt)
                    if (filtered.size != workingStrokes.size) {
                        workingStrokes = filtered
                        onStrokesChanged(workingStrokes)
                    }
                } else {
                    activePoints.clear()
                    activePoints.add(startPt)
                }

                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (change.changedToUpIgnoreConsumed()) {
                        change.consume()
                        break
                    }
                    if (change.positionChange() != Offset.Zero) {
                        change.consume()
                        val pt = toNormalized(change.position)
                        if (isEraserActive) {
                            val filtered = eraseStrokesNear(workingStrokes, pt)
                            if (filtered.size != workingStrokes.size) {
                                workingStrokes = filtered
                                onStrokesChanged(workingStrokes)
                            }
                        } else {
                            activePoints.add(pt)
                        }
                    }
                }

                if (!isEraserActive && activePoints.isNotEmpty()) {
                    val encoded = encodePoints(activePoints)
                    val newStroke = DrawingStroke(
                        colorArgb = brushColorArgb,
                        strokeWidth = brushWidth,
                        alpha = brushAlpha,
                        points = encoded
                    )
                    onStrokesChanged((workingStrokes + newStroke).take(150))
                    activePoints.clear()
                }
            }
        }
    } else {
        Modifier
    }

    Canvas(
        modifier = modifier
            .then(pointerModifier)
            .testTag("note_drawing_canvas")
    ) {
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
                color = brushColorArgb.toComposeColor().copy(alpha = brushAlpha.toFloat().coerceIn(0.1f, 1f)),
                strokeWidthPx = brushWidth.toFloat().dp.toPx()
            )
        }
    }
}

@Composable
fun NoteMiniDrawingPreview(
    strokes: List<DrawingStroke>,
    modifier: Modifier = Modifier
) {
    if (strokes.isEmpty()) return
    Canvas(modifier = modifier) {
        strokes.forEach { stroke ->
            val pts = decodePoints(stroke.points)
            drawNormalizedStroke(
                points = pts,
                color = stroke.colorArgb.toComposeColor().copy(
                    alpha = (stroke.alpha.toFloat() * 0.72f).coerceIn(0.1f, 0.9f)
                ),
                strokeWidthPx = (stroke.strokeWidth.toFloat() * 0.42f).coerceAtLeast(1.2f).dp.toPx()
            )
        }
    }
}

internal fun eraseStrokesNear(
    strokes: List<DrawingStroke>,
    targetNorm: Offset,
    threshold: Float = 0.045f
): List<DrawingStroke> {
    if (strokes.isEmpty()) return strokes
    return strokes.filterNot { stroke ->
        val pts = decodePoints(stroke.points)
        pts.any { pt -> hypot(pt.x - targetNorm.x, pt.y - targetNorm.y) <= threshold }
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

internal fun decodePoints(encoded: String): List<Offset> {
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
