package com.example.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.toArgbLong
import com.example.ui.theme.toComposeColor
import com.example.ui.theme.toHexString
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

val QuickColorSwatches = listOf(
    0xFF2563EBL, // Royal Sky
    0xFF38BDF8L, // Cyan Sky
    0xFFFB7185L, // Coral Pink
    0xFFA855F7L, // Vivid Violet
    0xFF34D399L, // Mint Emerald
    0xFFFBBF24L, // Warm Amber
    0xFFF97316L, // Tangerine
    0xFFFFFFFFL, // Pure Paper
    0xFFFAF6EEL, // Cream Paper
    0xFF1E293BL, // Slate Ink
    0xFF0F172AL  // Midnight
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorWheelPicker(
    selectedColorArgb: Long,
    onColorChanged: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val initialColor = remember(selectedColorArgb) { selectedColorArgb.toComposeColor() }
    val initialHsv = remember(selectedColorArgb) {
        val hsv = FloatArray(3)
        AndroidColor.colorToHSV(selectedColorArgb.toInt(), hsv)
        hsv
    }

    var hue by remember(selectedColorArgb) { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember(selectedColorArgb) { mutableFloatStateOf(initialHsv[1]) }
    var brightness by remember(selectedColorArgb) { mutableFloatStateOf(initialHsv[2]) }

    fun emitColor(h: Float, s: Float, v: Float) {
        val colorInt = AndroidColor.HSVToColor(floatArrayOf(h.coerceIn(0f, 360f), s.coerceIn(0f, 1f), v.coerceIn(0f, 1f)))
        onColorChanged(colorInt.toLong() and 0xFFFFFFFFL)
    }

    val currentColor = remember(hue, saturation, brightness) {
        Color(AndroidColor.HSVToColor(floatArrayOf(hue, saturation, brightness)))
    }

    val hueSweepColors = remember {
        listOf(
            Color(0xFFFF0000),
            Color(0xFFFFFF00),
            Color(0xFF00FF00),
            Color(0xFF00FFFF),
            Color(0xFF0000FF),
            Color(0xFFFF00FF),
            Color(0xFFFF0000)
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(210.dp)
                .testTag("color_wheel_canvas"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .size(204.dp)
                    .pointerInput(Unit) {
                        fun updateFromOffset(pos: Offset) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val radius = min(cx, cy)
                            val dx = pos.x - cx
                            val dy = pos.y - cy
                            val dist = hypot(dx, dy).coerceAtMost(radius)
                            val angleRad = atan2(dy, dx)
                            val deg = ((angleRad * 180.0 / PI) + 360.0) % 360.0
                            hue = deg.toFloat()
                            saturation = (dist / radius).coerceIn(0f, 1f)
                            emitColor(hue, saturation, brightness)
                        }

                        detectTapGestures { offset -> updateFromOffset(offset) }
                    }
                    .pointerInput(Unit) {
                        fun updateFromOffset(pos: Offset) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val radius = min(cx, cy)
                            val dx = pos.x - cx
                            val dy = pos.y - cy
                            val dist = hypot(dx, dy).coerceAtMost(radius)
                            val angleRad = atan2(dy, dx)
                            val deg = ((angleRad * 180.0 / PI) + 360.0) % 360.0
                            hue = deg.toFloat()
                            saturation = (dist / radius).coerceIn(0f, 1f)
                            emitColor(hue, saturation, brightness)
                        }

                        detectDragGestures { change, _ ->
                            change.consume()
                            updateFromOffset(change.position)
                        }
                    }
            ) {
                val radius = min(size.width, size.height) / 2f
                val center = Offset(size.width / 2f, size.height / 2f)

                drawCircle(
                    brush = Brush.sweepGradient(colors = hueSweepColors, center = center),
                    radius = radius,
                    center = center
                )

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, Color.Transparent),
                        center = center,
                        radius = radius
                    ),
                    radius = radius,
                    center = center
                )

                if (brightness < 1f) {
                    drawCircle(
                        color = Color.Black.copy(alpha = (1f - brightness).coerceIn(0f, 0.92f)),
                        radius = radius,
                        center = center
                    )
                }

                drawCircle(
                    color = Color.White.copy(alpha = 0.55f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )

                val angleRad = Math.toRadians(hue.toDouble())
                val selectorDist = saturation * radius
                val thumbX = center.x + (cos(angleRad) * selectorDist).toFloat()
                val thumbY = center.y + (sin(angleRad) * selectorDist).toFloat()

                drawCircle(
                    color = Color.Black.copy(alpha = 0.5f),
                    radius = 12.dp.toPx(),
                    center = Offset(thumbX, thumbY),
                    style = Stroke(width = 3.dp.toPx())
                )
                drawCircle(
                    color = currentColor,
                    radius = 9.dp.toPx(),
                    center = Offset(thumbX, thumbY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 10.dp.toPx(),
                    center = Offset(thumbX, thumbY),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(currentColor)
                        .border(2.dp, MaterialTheme.colorScheme.outline, CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = currentColor.toHexString(),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Brightness ${(brightness * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Slider(
            value = brightness,
            onValueChange = {
                brightness = it
                emitColor(hue, saturation, brightness)
            },
            valueRange = 0.08f..1f,
            colors = SliderDefaults.colors(
                thumbColor = currentColor,
                activeTrackColor = currentColor
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("color_wheel_brightness_slider")
        )

        Spacer(modifier = Modifier.height(6.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickColorSwatches.forEach { swatchArgb ->
                val swatchColor = swatchArgb.toComposeColor()
                val isSelected = swatchArgb == currentColor.toArgbLong()
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            shape = CircleShape
                        )
                        .clickable {
                            val hsv = FloatArray(3)
                            AndroidColor.colorToHSV(swatchArgb.toInt(), hsv)
                            hue = hsv[0]
                            saturation = hsv[1]
                            brightness = hsv[2]
                            onColorChanged(swatchArgb)
                        }
                )
            }
        }
    }
}

@Composable
fun ColorWheelDialog(
    title: String,
    initialColorArgb: Long,
    onDismiss: () -> Unit,
    onColorSelected: (Long) -> Unit
) {
    var pickedColorArgb by remember(initialColorArgb) {
        androidx.compose.runtime.mutableLongStateOf(initialColorArgb)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Surface(color = Color.Transparent) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    ColorWheelPicker(
                        selectedColorArgb = pickedColorArgb,
                        onColorChanged = { pickedColorArgb = it }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onColorSelected(pickedColorArgb)
                    onDismiss()
                },
                modifier = Modifier.testTag("color_wheel_confirm_button")
            ) {
                Text("Apply Color")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
