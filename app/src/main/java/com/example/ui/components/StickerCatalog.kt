package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.StickerPlacement
import kotlin.math.roundToInt

data class StickerSpec(
    val key: String,
    val label: String,
    val pack: String,
    val icon: ImageVector,
    val bgStart: Color,
    val bgEnd: Color,
    val tint: Color,
    val tiltDeg: Float
)

object StickerCatalog {
    val all = listOf(
        StickerSpec("compass_star", "Compass", "SKZ & Music", Icons.Rounded.Explore, Color(0xFF1D4ED8), Color(0xFF38BDF8), Color.White, -8f),
        StickerSpec("lightstick", "Lightstick", "SKZ & Music", Icons.Rounded.FlashOn, Color(0xFFBE123C), Color(0xFFFB7185), Color(0xFFFFF1F2), 6f),
        StickerSpec("crown_star", "Star Stamp", "SKZ & Music", Icons.Rounded.Star, Color(0xFFF59E0B), Color(0xFFFDE047), Color(0xFF451A03), -5f),
        StickerSpec("music_note", "Melody", "SKZ & Music", Icons.Rounded.MusicNote, Color(0xFF7C3AED), Color(0xFFC084FC), Color.White, 8f),
        StickerSpec("headphones", "Replay", "SKZ & Music", Icons.Rounded.Headphones, Color(0xFF0F766E), Color(0xFF2DD4BF), Color.White, -6f),
        StickerSpec("polaroid", "Snapshot", "SKZ & Music", Icons.Rounded.PhotoCamera, Color(0xFF334155), Color(0xFF64748B), Color(0xFFF8FAFC), 4f),

        StickerSpec("pushpin", "Pin It", "Stationery", Icons.Rounded.PushPin, Color(0xFFDC2626), Color(0xFFF87171), Color.White, -12f),
        StickerSpec("pen_nib", "Ink Nib", "Stationery", Icons.Rounded.Create, Color(0xFF1E293B), Color(0xFF475569), Color(0xFFFEF3C7), 7f),
        StickerSpec("ribbon", "Bookmark", "Stationery", Icons.Rounded.Bookmark, Color(0xFFD97706), Color(0xFFFBBF24), Color.White, -4f),
        StickerSpec("coffee", "Cafe Note", "Stationery", Icons.Rounded.Coffee, Color(0xFF78350F), Color(0xFFB45309), Color(0xFFFEF3C7), 5f),

        StickerSpec("heartbeat", "Love It", "Moods", Icons.Rounded.Favorite, Color(0xFFE11D48), Color(0xFFF472B6), Color.White, -7f),
        StickerSpec("sparkles", "Sparkle", "Moods", Icons.Rounded.AutoAwesome, Color(0xFF4F46E5), Color(0xFF818CF8), Color(0xFFFEF9C3), 9f),
        StickerSpec("sunburst", "Sunny", "Moods", Icons.Rounded.WbSunny, Color(0xFFEA580C), Color(0xFFFACC15), Color.White, -3f),
        StickerSpec("moon", "Night Owl", "Moods", Icons.Rounded.NightsStay, Color(0xFF312E81), Color(0xFF6366F1), Color(0xFFE0E7FF), 10f),
        StickerSpec("clover", "Lucky", "Moods", Icons.Rounded.LocalFlorist, Color(0xFF15803D), Color(0xFF4ADE80), Color.White, -6f)
    )

    fun byKey(key: String): StickerSpec = all.firstOrNull { it.key == key } ?: all.first()
}

@Composable
fun StickerBadge(
    stickerKey: String,
    size: Dp = 52.dp,
    modifier: Modifier = Modifier
) {
    val spec = StickerCatalog.byKey(stickerKey)
    Box(
        modifier = modifier
            .size(size)
            .rotate(spec.tiltDeg)
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(spec.bgStart, spec.bgEnd)))
            .border(2.dp, Color.White, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.18f),
                radius = this.size.minDimension * 0.32f,
                center = Offset(this.size.width * 0.25f, this.size.height * 0.22f)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = spec.icon,
                contentDescription = spec.label,
                tint = spec.tint,
                modifier = Modifier.size(size * 0.46f)
            )
            Text(
                text = spec.label.uppercase(),
                color = spec.tint,
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.4.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
fun DraggableStickerCanvas(
    stickers: List<StickerPlacement>,
    onMoveSticker: (id: String, newX: Double, newY: Double) -> Unit,
    onRemoveSticker: (id: String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (stickers.isEmpty()) return

    val density = LocalDensity.current
    val stickerSize = 54.dp
    val stickerPx = with(density) { stickerSize.toPx() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(128.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black.copy(alpha = 0.04f))
            .border(1.dp, Color.Black.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .padding(6.dp)
    ) {
        val maxWidthPx = with(density) { maxWidth.toPx() }
        val maxHeightPx = with(density) { maxHeight.toPx() }
        val usableW = (maxWidthPx - stickerPx).coerceAtLeast(1f)
        val usableH = (maxHeightPx - stickerPx).coerceAtLeast(1f)

        Text(
            text = "Sticker Board (drag to arrange, tap x to remove)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(4.dp)
        )

        stickers.forEach { placement ->
            val offsetX = (placement.x.toFloat().coerceIn(0f, 1f) * usableW).roundToInt()
            val offsetY = (placement.y.toFloat().coerceIn(0f, 1f) * usableH).roundToInt()

            Box(
                modifier = Modifier
                    .offset { IntOffset(offsetX, offsetY) }
                    .pointerInput(placement.id, usableW, usableH) {
                        var currentX = placement.x.toFloat()
                        var currentY = placement.y.toFloat()
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            currentX = (currentX + dragAmount.x / usableW).coerceIn(0f, 1f)
                            currentY = (currentY + dragAmount.y / usableH).coerceIn(0f, 1f)
                            onMoveSticker(placement.id, currentX.toDouble(), currentY.toDouble())
                        }
                    }
            ) {
                StickerBadge(
                    stickerKey = placement.stickerKey,
                    size = stickerSize
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0F172A))
                        .clickable { onRemoveSticker(placement.id) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Remove sticker",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StickerPickerDialog(
    onDismiss: () -> Unit,
    onSelectSticker: (StickerSpec) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Add Sticker",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
            ) {
                items(StickerCatalog.all, key = { it.key }) { spec ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                onSelectSticker(spec)
                                onDismiss()
                            }
                            .testTag("sticker_option_${spec.key}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            StickerBadge(stickerKey = spec.key, size = 48.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = spec.label,
                                style = MaterialTheme.typography.labelSmall,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
