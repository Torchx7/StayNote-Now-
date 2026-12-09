package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CustomStickerItem
import com.example.model.StickerPlacement
import com.example.model.StickerShape
import com.example.model.StickerPlacement as StickerPlacementModel
import com.example.ui.theme.toComposeColor
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

val LocalCustomStickers = compositionLocalOf<List<CustomStickerItem>> { emptyList() }

data class StickerSpec(
    val key: String,
    val label: String,
    val pack: String,
    val icon: ImageVector? = null,
    val emoji: String? = null,
    @param:DrawableRes val imageRes: Int? = null,
    val bgStart: Color = Color(0xFFFFFFFF),
    val bgEnd: Color = Color(0xFFF1F5F9),
    val tint: Color = Color(0xFF0F172A),
    val tiltDeg: Float = 0f
)

object StickerCatalog {
    val googleArt = listOf(
        StickerSpec(
            key = "g_star",
            label = "StarBuddy",
            pack = "Google Studio",
            imageRes = R.drawable.google_star_sticker_1796769479918,
            tiltDeg = -4f
        ),
        StickerSpec(
            key = "g_coffee",
            label = "Iced Latte",
            pack = "Google Studio",
            imageRes = R.drawable.google_coffee_sticker_1796769480067,
            tiltDeg = 4f
        ),
        StickerSpec(
            key = "g_bear",
            label = "Stay Bear",
            pack = "Google Studio",
            imageRes = R.drawable.google_bear_sticker_1796769480616,
            tiltDeg = -3f
        ),
        StickerSpec(
            key = "g_planner",
            label = "Planner",
            pack = "Google Studio",
            imageRes = R.drawable.google_planner_sticker_1796769481109,
            tiltDeg = 3f
        )
    )

    val googleEmojis = listOf(
        StickerSpec("em_party", "Celebrate", "Google Emoji", emoji = "🎉", bgStart = Color(0xFFFFEDD5), bgEnd = Color(0xFFFED7AA), tiltDeg = -5f),
        StickerSpec("em_heart_eyes", "Adore", "Google Emoji", emoji = "😍", bgStart = Color(0xFFFFE4E6), bgEnd = Color(0xFFFECDD3), tiltDeg = 5f),
        StickerSpec("em_sparkles", "Magic", "Google Emoji", emoji = "✨", bgStart = Color(0xFFFEF9C3), bgEnd = Color(0xFFFEF08A), tiltDeg = -4f),
        StickerSpec("em_boba", "Boba", "Google Emoji", emoji = "🧋", bgStart = Color(0xFFEDE9FE), bgEnd = Color(0xFFDDD6FE), tiltDeg = 6f),
        StickerSpec("em_cat", "Kitty", "Google Emoji", emoji = "🐱", bgStart = Color(0xFFFFF7ED), bgEnd = Color(0xFFFFEDD5), tiltDeg = -4f),
        StickerSpec("em_cake", "Birthday", "Google Emoji", emoji = "🎂", bgStart = Color(0xFFFCE7F3), bgEnd = Color(0xFFFBCFE8), tiltDeg = 4f),
        StickerSpec("em_fire", "Lit", "Google Emoji", emoji = "🔥", bgStart = Color(0xFFFEE2E2), bgEnd = Color(0xFFFECACA), tiltDeg = -6f),
        StickerSpec("em_rainbow", "Dream", "Google Emoji", emoji = "🌈", bgStart = Color(0xFFE0F2FE), bgEnd = Color(0xFFBAE6FD), tiltDeg = 5f),
        StickerSpec("em_cherry", "Cherry", "Google Emoji", emoji = "🌸", bgStart = Color(0xFFFDF2F8), bgEnd = Color(0xFFFCE7F3), tiltDeg = -5f),
        StickerSpec("em_music", "Concert", "Google Emoji", emoji = "🎤", bgStart = Color(0xFFEEF2FF), bgEnd = Color(0xFFE0E7FF), tiltDeg = 7f),
        StickerSpec("em_books", "Study", "Google Emoji", emoji = "📚", bgStart = Color(0xFFECFDF5), bgEnd = Color(0xFFD1FAE5), tiltDeg = -4f),
        StickerSpec("em_plane", "Trip", "Google Emoji", emoji = "✈️", bgStart = Color(0xFFF0F9FF), bgEnd = Color(0xFFE0F2FE), tiltDeg = 5f),
        StickerSpec("em_moon", "Sleepy", "Google Emoji", emoji = "🌙", bgStart = Color(0xFF312E81), bgEnd = Color(0xFF4338CA), tiltDeg = -6f),
        StickerSpec("em_trophy", "Win", "Google Emoji", emoji = "🏆", bgStart = Color(0xFFFEF3C7), bgEnd = Color(0xFFFDE68A), tiltDeg = 4f),
        StickerSpec("em_clover", "Lucky", "Google Emoji", emoji = "🍀", bgStart = Color(0xFFDCFCE7), bgEnd = Color(0xFFBBF7D0), tiltDeg = -5f),
        StickerSpec("em_crown", "King", "Google Emoji", emoji = "👑", bgStart = Color(0xFFFEF9C3), bgEnd = Color(0xFFFDE047), tiltDeg = 5f),
        StickerSpec("em_butterfly", "Glow", "Google Emoji", emoji = "🦋", bgStart = Color(0xFFE0E7FF), bgEnd = Color(0xFFC7D2FE), tiltDeg = -4f),
        StickerSpec("em_camera", "Snap", "Google Emoji", emoji = "📸", bgStart = Color(0xFFF1F5F9), bgEnd = Color(0xFFE2E8F0), tiltDeg = 6f),
        StickerSpec("em_bolt", "Hype", "Google Emoji", emoji = "⚡", bgStart = Color(0xFFFEF08A), bgEnd = Color(0xFFFACC15), tiltDeg = -7f),
        StickerSpec("em_heart", "Heart", "Google Emoji", emoji = "💖", bgStart = Color(0xFFFCE7F3), bgEnd = Color(0xFFF9A8D4), tiltDeg = 4f),
        StickerSpec("em_gem", "Gem", "Google Emoji", emoji = "💎", bgStart = Color(0xFFCFFAFE), bgEnd = Color(0xFFA5F3FC), tiltDeg = -5f),
        StickerSpec("em_ribbon", "Ribbon", "Google Emoji", emoji = "🎀", bgStart = Color(0xFFFFE4E6), bgEnd = Color(0xFFFDA4AF), tiltDeg = 5f),
        StickerSpec("em_rocket", "Launch", "Google Emoji", emoji = "🚀", bgStart = Color(0xFFE0F2FE), bgEnd = Color(0xFF93C5FD), tiltDeg = -6f),
        StickerSpec("em_check", "Done!", "Google Emoji", emoji = "✅", bgStart = Color(0xFFDCFCE7), bgEnd = Color(0xFF86EFAC), tiltDeg = 3f)
    )

    val classicIcons = listOf(
        StickerSpec("compass_star", "Compass", "SKZ & Music", Icons.Rounded.Explore, null, null, Color(0xFF1D4ED8), Color(0xFF38BDF8), Color.White, -8f),
        StickerSpec("lightstick", "Lightstick", "SKZ & Music", Icons.Rounded.FlashOn, null, null, Color(0xFFBE123C), Color(0xFFFB7185), Color(0xFFFFF1F2), 6f),
        StickerSpec("crown_star", "Star Stamp", "SKZ & Music", Icons.Rounded.Star, null, null, Color(0xFFF59E0B), Color(0xFFFDE047), Color(0xFF451A03), -5f),
        StickerSpec("music_note", "Melody", "SKZ & Music", Icons.Rounded.MusicNote, null, null, Color(0xFF7C3AED), Color(0xFFC084FC), Color.White, 8f),
        StickerSpec("headphones", "Replay", "SKZ & Music", Icons.Rounded.Headphones, null, null, Color(0xFF0F766E), Color(0xFF2DD4BF), Color.White, -6f),
        StickerSpec("polaroid", "Snapshot", "SKZ & Music", Icons.Rounded.PhotoCamera, null, null, Color(0xFF334155), Color(0xFF64748B), Color(0xFFF8FAFC), 4f),
        StickerSpec("pushpin", "Pin It", "Stationery", Icons.Rounded.PushPin, null, null, Color(0xFFDC2626), Color(0xFFF87171), Color.White, -12f),
        StickerSpec("pen_nib", "Ink Nib", "Stationery", Icons.Rounded.Create, null, null, Color(0xFF1E293B), Color(0xFF475569), Color(0xFFFEF3C7), 7f),
        StickerSpec("ribbon", "Bookmark", "Stationery", Icons.Rounded.Bookmark, null, null, Color(0xFFD97706), Color(0xFFFBBF24), Color.White, -4f),
        StickerSpec("coffee", "Cafe Note", "Stationery", Icons.Rounded.Coffee, null, null, Color(0xFF78350F), Color(0xFFB45309), Color(0xFFFEF3C7), 5f),
        StickerSpec("heartbeat", "Love It", "Moods", Icons.Rounded.Favorite, null, null, Color(0xFFE11D48), Color(0xFFF472B6), Color.White, -7f),
        StickerSpec("sparkles", "Sparkle", "Moods", Icons.Rounded.AutoAwesome, null, null, Color(0xFF4F46E5), Color(0xFF818CF8), Color(0xFFFEF9C3), 9f),
        StickerSpec("sunburst", "Sunny", "Moods", Icons.Rounded.WbSunny, null, null, Color(0xFFEA580C), Color(0xFFFACC15), Color.White, -3f),
        StickerSpec("moon", "Night Owl", "Moods", Icons.Rounded.NightsStay, null, null, Color(0xFF312E81), Color(0xFF6366F1), Color(0xFFE0E7FF), 10f),
        StickerSpec("clover", "Lucky", "Moods", Icons.Rounded.LocalFlorist, null, null, Color(0xFF15803D), Color(0xFF4ADE80), Color.White, -6f)
    )

    val allBuiltIn = googleArt + googleEmojis + classicIcons

    fun byKey(key: String): StickerSpec = allBuiltIn.firstOrNull { it.key == key } ?: googleArt.first()

    fun labelForKey(key: String, customStickers: List<CustomStickerItem> = emptyList()): String {
        val customMatch = CustomStickerItem.fromPortableKey(key)
            ?: customStickers.firstOrNull { it.id == key }
        if (customMatch != null) return customMatch.label
        return byKey(key).label
    }
}

@Composable
fun StickerBadge(
    stickerKey: String,
    size: Dp = 52.dp,
    modifier: Modifier = Modifier
) {
    val customPool = LocalCustomStickers.current
    val customItem = remember(stickerKey, customPool) {
        val portable = CustomStickerItem.fromPortableKey(stickerKey)
        if (portable != null) {
            customPool.firstOrNull { it.id.isNotBlank() && it.id == portable.id } ?: portable
        } else {
            customPool.firstOrNull { it.id == stickerKey }
        }
    }

    if (customItem != null) {
        CustomStickerRender(sticker = customItem, size = size, modifier = modifier)
        return
    }

    val spec = StickerCatalog.byKey(stickerKey)
    when {
        spec.imageRes != null -> {
            Box(
                modifier = modifier
                    .size(size)
                    .rotate(spec.tiltDeg)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = spec.imageRes),
                    contentDescription = spec.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        spec.emoji != null -> {
            val fontSizeSp = (size.value * 0.56f).coerceIn(10f, 44f).sp
            Box(
                modifier = modifier
                    .size(size)
                    .rotate(spec.tiltDeg)
                    .shadow(3.dp, RoundedCornerShape(size * 0.34f))
                    .clip(RoundedCornerShape(size * 0.34f))
                    .background(Brush.linearGradient(listOf(spec.bgStart, spec.bgEnd)))
                    .border(2.dp, Color.White, RoundedCornerShape(size * 0.34f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = spec.emoji,
                    fontSize = fontSizeSp,
                    textAlign = TextAlign.Center
                )
            }
        }
        else -> {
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
                    if (spec.icon != null) {
                        Icon(
                            imageVector = spec.icon,
                            contentDescription = spec.label,
                            tint = spec.tint,
                            modifier = Modifier.size(size * 0.46f)
                        )
                    }
                    if (size >= 36.dp) {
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
        }
    }
}

@Composable
fun CustomStickerRender(
    sticker: CustomStickerItem,
    size: Dp = 52.dp,
    modifier: Modifier = Modifier
) {
    val shapeType = StickerShape.fromRaw(sticker.shape)
    val bgBrush = Brush.linearGradient(
        listOf(sticker.bgStartArgb.toComposeColor(), sticker.bgEndArgb.toComposeColor())
    )
    val borderColor = sticker.borderArgb.toComposeColor()
    val cornerShape = when (shapeType) {
        StickerShape.CIRCLE -> CircleShape
        StickerShape.PILL -> RoundedCornerShape(50)
        else -> RoundedCornerShape(size * 0.30f)
    }

    Box(
        modifier = modifier
            .size(size)
            .rotate(sticker.tiltDeg.toFloat()),
        contentAlignment = Alignment.Center
    ) {
        if (shapeType == StickerShape.STAR || shapeType == StickerShape.HEART) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val path = if (shapeType == StickerShape.STAR) {
                    buildStarPath(this.size)
                } else {
                    buildHeartPath(this.size)
                }
                drawPath(path = path, brush = bgBrush)
                drawPath(path = path, color = borderColor, style = Stroke(width = (this.size.minDimension * 0.06f).coerceAtLeast(2f)))
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(3.dp, cornerShape)
                    .clip(cornerShape)
                    .background(bgBrush)
                    .border(2.dp, borderColor, cornerShape)
            )
        }

        if (sticker.doodleStrokes.isNotEmpty()) {
            Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                sticker.doodleStrokes.forEach { stroke ->
                    val pts = stroke.points.split(";").mapNotNull { pair ->
                        val coords = pair.split(",")
                        if (coords.size == 2) {
                            val px = coords[0].toFloatOrNull()
                            val py = coords[1].toFloatOrNull()
                            if (px != null && py != null) {
                                Offset(px * this.size.width, py * this.size.height)
                            } else null
                        } else null
                    }
                    if (pts.size >= 2) {
                        val path = Path().apply {
                            moveTo(pts.first().x, pts.first().y)
                            pts.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(
                            path = path,
                            color = stroke.colorArgb.toComposeColor(),
                            alpha = stroke.alpha.toFloat().coerceIn(0.1f, 1f),
                            style = Stroke(
                                width = (stroke.strokeWidth.toFloat() * (this.size.minDimension / 140f)).coerceAtLeast(1.5f),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }
            }
        }

        val emojiSize = (size.value * 0.50f).coerceIn(9f, 40f).sp
        Text(
            text = sticker.primaryEmoji.ifBlank { "✨" },
            fontSize = emojiSize,
            textAlign = TextAlign.Center
        )

        if (sticker.accentEmoji.isNotBlank() && size >= 24.dp) {
            val accentSize = (size.value * 0.28f).coerceIn(7f, 20f).sp
            Text(
                text = sticker.accentEmoji,
                fontSize = accentSize,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 2.dp, bottom = 1.dp)
            )
        }
    }
}

private fun buildStarPath(canvasSize: Size): Path {
    val cx = canvasSize.width / 2f
    val cy = canvasSize.height / 2f
    val outer = canvasSize.minDimension * 0.47f
    val inner = outer * 0.58f
    val path = Path()
    val points = 16
    for (i in 0 until points) {
        val angle = (i * Math.PI / (points / 2)) - Math.PI / 2.0
        val r = if (i % 2 == 0) outer else inner
        val x = cx + (cos(angle) * r).toFloat()
        val y = cy + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun buildHeartPath(canvasSize: Size): Path {
    val w = canvasSize.width
    val h = canvasSize.height
    return Path().apply {
        moveTo(w * 0.5f, h * 0.88f)
        cubicTo(w * 0.10f, h * 0.62f, w * 0.04f, h * 0.25f, w * 0.28f, h * 0.16f)
        cubicTo(w * 0.42f, h * 0.11f, w * 0.49f, h * 0.24f, w * 0.50f, h * 0.30f)
        cubicTo(w * 0.51f, h * 0.24f, w * 0.58f, h * 0.11f, w * 0.72f, h * 0.16f)
        cubicTo(w * 0.96f, h * 0.25f, w * 0.90f, h * 0.62f, w * 0.50f, h * 0.88f)
        close()
    }
}

@Composable
fun FullNoteStickerOverlay(
    stickers: List<StickerPlacementModel>,
    interactive: Boolean,
    selectedStickerId: String?,
    onSelectSticker: (String?) -> Unit,
    onMoveSticker: (id: String, newX: Double, newY: Double) -> Unit,
    onResizeSticker: (id: String, newScale: Double) -> Unit,
    onRemoveSticker: (id: String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (stickers.isEmpty()) return

    val density = LocalDensity.current
    val baseSize = 58.dp

    BoxWithConstraints(modifier = modifier.padding(6.dp)) {
        val maxWidthPx = with(density) { maxWidth.toPx() }
        val maxHeightPx = with(density) { maxHeight.toPx() }

        stickers.forEach { placement ->
            val scale = placement.scale.toFloat().coerceIn(0.6f, 1.85f)
            val stickerSize = baseSize * scale
            val stickerPx = with(density) { stickerSize.toPx() }
            val usableW = (maxWidthPx - stickerPx).coerceAtLeast(1f)
            val usableH = (maxHeightPx - stickerPx).coerceAtLeast(1f)
            val offsetX = (placement.x.toFloat().coerceIn(0f, 1f) * usableW).roundToInt()
            val offsetY = (placement.y.toFloat().coerceIn(0f, 1f) * usableH).roundToInt()
            val isSelected = interactive && selectedStickerId == placement.id
            val latestPlacement by rememberUpdatedState(placement)

            val gestureModifier = if (interactive) {
                Modifier
                    .pointerInput(placement.id, isSelected) {
                        detectTapGestures {
                            onSelectSticker(if (isSelected) null else placement.id)
                        }
                    }
                    .pointerInput(placement.id, usableW, usableH) {
                        var currentX = 0f
                        var currentY = 0f
                        detectDragGestures(
                            onDragStart = {
                                currentX = latestPlacement.x.toFloat()
                                currentY = latestPlacement.y.toFloat()
                                onSelectSticker(placement.id)
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                currentX = (currentX + dragAmount.x / usableW).coerceIn(0f, 1f)
                                currentY = (currentY + dragAmount.y / usableH).coerceIn(0f, 1f)
                                onMoveSticker(placement.id, currentX.toDouble(), currentY.toDouble())
                            }
                        )
                    }
            } else {
                Modifier
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .offset { IntOffset(offsetX, offsetY) }
                    .then(gestureModifier)
                    .testTag("placed_sticker_${placement.id}")
            ) {
                Box(
                    modifier = if (isSelected) {
                        Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                            .padding(3.dp)
                    } else {
                        Modifier
                    }
                ) {
                    StickerBadge(
                        stickerKey = placement.stickerKey,
                        size = stickerSize
                    )
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0F172A))
                                .clickable { onRemoveSticker(placement.id) }
                                .testTag("remove_sticker_${placement.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Remove sticker",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                if (isSelected) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF0F172A).copy(alpha = 0.88f),
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        onResizeSticker(placement.id, (scale - 0.18).coerceIn(0.6, 1.85))
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "Shrink sticker",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        onResizeSticker(placement.id, (scale + 0.18).coerceIn(0.6, 1.85))
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Enlarge sticker",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StickerPickerDialog(
    title: String = "Add Sticker",
    customStickers: List<CustomStickerItem>,
    onDismiss: () -> Unit,
    onSelectStickerKey: (String) -> Unit,
    onOpenDiyCreator: () -> Unit,
    onOpenAiCreator: () -> Unit,
    onDeleteCustomSticker: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Google", "Emojis", "My Stickers")

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SecondaryTabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { index, tabLabel ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    text = tabLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenDiyCreator()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_diy_sticker_maker"),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Brush, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("DIY Make", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }

                    Button(
                        onClick = {
                            onDismiss()
                            onOpenAiCreator()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_ai_sticker_maker"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Google AI", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }

                when (selectedTab) {
                    0 -> {
                        val googleCombined = StickerCatalog.googleArt + StickerCatalog.classicIcons
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            contentPadding = PaddingValues(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(270.dp)
                        ) {
                            items(googleCombined, key = { it.key }) { spec ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            onSelectStickerKey(spec.key)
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
                    }

                    1 -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            contentPadding = PaddingValues(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(270.dp)
                        ) {
                            items(StickerCatalog.googleEmojis, key = { it.key }) { spec ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            onSelectStickerKey(spec.key)
                                            onDismiss()
                                        }
                                        .testTag("sticker_option_${spec.key}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        StickerBadge(stickerKey = spec.key, size = 42.dp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = spec.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 10.sp,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        if (customStickers.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "No custom stickers yet",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Tap 'DIY Make' to craft an emoji sticker or 'Google AI' to generate one!",
                                        style = MaterialTheme.typography.bodySmall,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                contentPadding = PaddingValues(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(270.dp)
                            ) {
                                items(customStickers, key = { it.id }) { custom ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable {
                                                onSelectStickerKey(custom.toPortableKey())
                                                onDismiss()
                                            }
                                            .testTag("custom_sticker_${custom.id}")
                                    ) {
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                CustomStickerRender(sticker = custom, size = 48.dp)
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = custom.label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(4.dp)
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.Black.copy(alpha = 0.55f))
                                                    .clickable { onDeleteCustomSticker(custom.id) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Delete custom sticker",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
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
