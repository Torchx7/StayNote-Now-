package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class StickerPlacement(
    val id: String = "",
    val stickerKey: String = "compass_star",
    val x: Double = 0.5,
    val y: Double = 0.25,
    val scale: Double = 1.0
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "stickerKey" to stickerKey,
        "x" to x,
        "y" to y,
        "scale" to scale
    )
}

@Keep
@IgnoreExtraProperties
data class NoteWidget(
    val id: String = "",
    val type: String = WidgetType.CHECKLIST.name,
    val title: String = "",
    val data: String = "",
    val accentColorArgb: Long = 0xFF60A5FAL
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "type" to type,
        "title" to title,
        "data" to data,
        "accentColorArgb" to accentColorArgb
    )
}

@Keep
@IgnoreExtraProperties
data class DrawingStroke(
    val colorArgb: Long = 0xFF1E293BL,
    val strokeWidth: Double = 6.0,
    val alpha: Double = 1.0,
    val points: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "colorArgb" to colorArgb,
        "strokeWidth" to strokeWidth,
        "alpha" to alpha,
        "points" to points
    )
}

enum class NoteBackgroundStyle(
    val key: String,
    val label: String,
    val subtitle: String
) {
    SOLID("SOLID", "Classic Paper", "Clean solid custom color"),
    LINED("LINED", "Lined Notebook", "Ruled lines for handwriting & notes"),
    DOT_GRID("DOT_GRID", "Dot Grid", "Bullet-journal dotted canvas"),
    GRID("GRID", "Graph Grid", "Crisp square grid paper"),
    GRADIENT("GRADIENT", "Pastel Glow", "Soft blended gradient wash"),
    STRAY_KIDS("STRAY_KIDS", "Stray Kids", "Photo paper with soft readability tint");

    companion object {
        fun fromRaw(raw: String): NoteBackgroundStyle =
            entries.firstOrNull { it.key == raw } ?: SOLID
    }
}

enum class WidgetType(val label: String, val subtitle: String) {
    CHECKLIST("Checklist", "Interactive to-do tasks"),
    COUNTDOWN("Countdown", "Track days to an event"),
    MOOD_HABIT("Habit & Mood", "7-day check-in tracker"),
    TIMER("Focus Timer", "Built-in study & work timer"),
    CALLOUT("Highlight Card", "Styled quote or key note");

    companion object {
        fun fromRaw(raw: String): WidgetType =
            entries.firstOrNull { it.name == raw } ?: CHECKLIST
    }
}

enum class RepeatRule(val label: String) {
    NONE("One-time"),
    DAILY("Daily"),
    WEEKLY("Weekly");

    companion object {
        fun fromRaw(raw: String): RepeatRule =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

@Keep
@IgnoreExtraProperties
data class NoteItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val content: String = "",
    val categoryId: String = "",
    val categoryName: String = "Personal",
    val categoryColorArgb: Long = 0xFF60A5FAL,
    val textColorArgb: Long = 0xFF1E293BL,
    val backgroundColorArgb: Long = 0xFFFFFFFFL,
    val fontKey: String = "plus_jakarta",
    val pinned: Boolean = false,
    val stickers: List<StickerPlacement> = emptyList(),
    val widgets: List<NoteWidget> = emptyList(),
    val noteThemeStyle: String = NoteBackgroundStyle.SOLID.key,
    val drawingStrokes: List<DrawingStroke> = emptyList(),
    val linkedDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SharedNoteItem(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerEmail: String = "",
    val ownerName: String = "",
    val memberUids: List<String> = emptyList(),
    val memberEmails: List<String> = emptyList(),
    val title: String = "",
    val content: String = "",
    val categoryName: String = "Shared",
    val categoryColorArgb: Long = 0xFFFB7185L,
    val textColorArgb: Long = 0xFF1E293BL,
    val backgroundColorArgb: Long = 0xFFFFFBF2L,
    val fontKey: String = "plus_jakarta",
    val stickers: List<StickerPlacement> = emptyList(),
    val widgets: List<NoteWidget> = emptyList(),
    val noteThemeStyle: String = NoteBackgroundStyle.SOLID.key,
    val drawingStrokes: List<DrawingStroke> = emptyList(),
    val lastEditedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CategoryItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val colorArgb: Long = 0xFF60A5FAL,
    val iconKey: String = "folder",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class StickerShape(val label: String) {
    CIRCLE("Circle"),
    SQUIRCLE("Badge"),
    PILL("Pill"),
    STAR("Starburst"),
    HEART("Heart");

    companion object {
        fun fromRaw(raw: String): StickerShape =
            entries.firstOrNull { it.name.equals(raw.trim(), ignoreCase = true) } ?: SQUIRCLE
    }
}

enum class StickerSource(val label: String) {
    DIY("DIY Maker"),
    GOOGLE_AI("Google AI");

    companion object {
        fun fromRaw(raw: String): StickerSource =
            entries.firstOrNull { it.name.equals(raw.trim(), ignoreCase = true) } ?: DIY
    }
}

@Keep
@IgnoreExtraProperties
data class CustomStickerItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val label: String = "My Sticker",
    val primaryEmoji: String = "✨",
    val accentEmoji: String = "",
    val shape: String = StickerShape.SQUIRCLE.name,
    val bgStartArgb: Long = 0xFF38BDF8L,
    val bgEndArgb: Long = 0xFF818CF8L,
    val borderArgb: Long = 0xFFFFFFFFL,
    val tiltDeg: Double = -4.0,
    val doodleStrokes: List<DrawingStroke> = emptyList(),
    val source: String = StickerSource.DIY.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toPortableKey(): String {
        val cleanLabel = label.replace("|", " ").trim().ifBlank { "Custom" }.take(24)
        val cleanPrimary = primaryEmoji.replace("|", "").ifBlank { "✨" }.take(8)
        val cleanAccent = accentEmoji.replace("|", "").take(8)
        val startHex = (bgStartArgb and 0xFFFFFFFFL).toString(16).padStart(8, '0')
        val endHex = (bgEndArgb and 0xFFFFFFFFL).toString(16).padStart(8, '0')
        val borderHex = (borderArgb and 0xFFFFFFFFL).toString(16).padStart(8, '0')
        val cleanId = id.replace("|", "").take(48)
        return "custom|$cleanPrimary|$cleanAccent|$shape|$startHex|$endHex|$borderHex|${tiltDeg.toInt()}|$cleanLabel|$cleanId"
    }

    companion object {
        fun fromPortableKey(rawKey: String): CustomStickerItem? {
            if (!rawKey.startsWith("custom|")) return null
            val parts = rawKey.split("|")
            if (parts.size < 9) return null
            val startArgb = parts[4].toLongOrNull(16) ?: 0xFF38BDF8L
            val endArgb = parts[5].toLongOrNull(16) ?: 0xFF818CF8L
            val borderArgb = parts[6].toLongOrNull(16) ?: 0xFFFFFFFFL
            val tilt = parts[7].toDoubleOrNull() ?: 0.0
            val label = parts[8].ifBlank { "Custom" }
            val id = parts.getOrNull(9).orEmpty()
            return CustomStickerItem(
                id = id,
                label = label,
                primaryEmoji = parts[1].ifBlank { "✨" },
                accentEmoji = parts[2],
                shape = StickerShape.fromRaw(parts[3]).name,
                bgStartArgb = startArgb,
                bgEndArgb = endArgb,
                borderArgb = borderArgb,
                tiltDeg = tilt
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class CalendarDaySticker(
    @DocumentId val dateKey: String = "",
    val userId: String = "",
    val stickerKeys: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReminderItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val dateKey: String = "",
    val timeMinutes: Long = 540L,
    val colorArgb: Long = 0xFFFB7185L,
    val completed: Boolean = false,
    val repeatRule: String = RepeatRule.NONE.name,
    val linkedNoteId: String = "",
    val stickerKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppearanceSettings(
    @DocumentId val id: String = "",
    val userId: String = "",
    val themeId: String = "stray_kids",
    val fontKey: String = "plus_jakarta",
    val primaryColorArgb: Long = 0xFF38BDF8L,
    val backgroundColorArgb: Long = 0xFF0F172AL,
    val surfaceColorArgb: Long = 0xFFF8FAFFL,
    val textColorArgb: Long = 0xFF0F172AL,
    val useStrayKidsWallpaper: Boolean = true,
    val wallpaperOverlayAlpha: Double = 0.30,
    val cardOpacity: Double = 0.88,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class ThemePreset(
    val id: String,
    val name: String,
    val subtitle: String,
    val primaryColorArgb: Long,
    val backgroundColorArgb: Long,
    val surfaceColorArgb: Long,
    val textColorArgb: Long,
    val useStrayKidsWallpaper: Boolean,
    val wallpaperOverlayAlpha: Double,
    val cardOpacity: Double
)

object ThemePresets {
    val StrayKids = ThemePreset(
        id = "stray_kids",
        name = "Stray Kids Horizon",
        subtitle = "Official chat wallpaper with sky & coral glass",
        primaryColorArgb = 0xFF2563EBL,
        backgroundColorArgb = 0xFF0F172AL,
        surfaceColorArgb = 0xFFFAF8FFL,
        textColorArgb = 0xFF0F172AL,
        useStrayKidsWallpaper = true,
        wallpaperOverlayAlpha = 0.28,
        cardOpacity = 0.88
    )

    val BestNotePaper = ThemePreset(
        id = "bestnote_paper",
        name = "Pastel Paper",
        subtitle = "Warm stationery notebook & terracotta ink",
        primaryColorArgb = 0xFFD96B43L,
        backgroundColorArgb = 0xFFFAF6EEL,
        surfaceColorArgb = 0xFFFFFFFFL,
        textColorArgb = 0xFF1F2937L,
        useStrayKidsWallpaper = false,
        wallpaperOverlayAlpha = 0.0,
        cardOpacity = 0.96
    )

    val MidnightStudio = ThemePreset(
        id = "midnight_studio",
        name = "Midnight Studio",
        subtitle = "Deep obsidian canvas with cyan glow",
        primaryColorArgb = 0xFF22D3EEL,
        backgroundColorArgb = 0xFF0B1120L,
        surfaceColorArgb = 0xFF1E293BL,
        textColorArgb = 0xFFF1F5F9L,
        useStrayKidsWallpaper = false,
        wallpaperOverlayAlpha = 0.0,
        cardOpacity = 0.94
    )

    val MatchaGarden = ThemePreset(
        id = "matcha_garden",
        name = "Matcha Garden",
        subtitle = "Soft botanical cream & forest sage",
        primaryColorArgb = 0xFF2E6F40L,
        backgroundColorArgb = 0xFFF1F6F0L,
        surfaceColorArgb = 0xFFFFFFFFL,
        textColorArgb = 0xFF1C2D22L,
        useStrayKidsWallpaper = false,
        wallpaperOverlayAlpha = 0.0,
        cardOpacity = 0.96
    )

    val NeonPulse = ThemePreset(
        id = "neon_pulse",
        name = "Neon Pulse",
        subtitle = "Velvet night with electric rose & violet",
        primaryColorArgb = 0xFFF472B6L,
        backgroundColorArgb = 0xFF140B24L,
        surfaceColorArgb = 0xFF22153AL,
        textColorArgb = 0xFFF8F4FFL,
        useStrayKidsWallpaper = false,
        wallpaperOverlayAlpha = 0.0,
        cardOpacity = 0.94
    )

    val All = listOf(StrayKids, BestNotePaper, MidnightStudio, MatchaGarden, NeonPulse)

    fun byId(id: String): ThemePreset? = All.firstOrNull { it.id == id }
}
