package com.example

import androidx.compose.ui.geometry.Offset
import com.example.model.CustomStickerItem
import com.example.model.DateUtils
import com.example.model.DrawingStroke
import com.example.model.NoteBackgroundStyle
import com.example.model.RepeatRule
import com.example.model.StickerShape
import com.example.model.StickerSource
import com.example.model.ThemePresets
import com.example.ui.components.StickerCatalog
import com.example.ui.components.decodePoints
import com.example.ui.components.eraseStrokesNear
import com.example.update.AppUpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `date key validation rejects invalid dates and accepts leap day`() {
        assertTrue(DateUtils.isValidDateKey("2024-02-29"))
        assertFalse(DateUtils.isValidDateKey("2025-02-29"))
        assertFalse(DateUtils.isValidDateKey("2026-13-01"))
        assertFalse(DateUtils.isValidDateKey("not-a-date"))
    }

    @Test
    fun `date arithmetic adds days accurately across month boundaries`() {
        assertEquals("2026-03-01", DateUtils.addDaysToKey("2026-02-28", 1))
        assertEquals("2027-01-01", DateUtils.addDaysToKey("2026-12-31", 1))
    }

    @Test
    fun `custom sticker portable key round-trips cleanly`() {
        val original = CustomStickerItem(
            id = "stk_01",
            label = "SKZ|Concert",
            primaryEmoji = "🌟",
            accentEmoji = "🎤",
            shape = StickerShape.STAR.name,
            bgStartArgb = 0xFF38BDF8L,
            bgEndArgb = 0xFF818CF8L,
            borderArgb = 0xFFFFFFFFL,
            tiltDeg = -7.0,
            source = StickerSource.GOOGLE_AI.name
        )

        val portableKey = original.toPortableKey()
        val parsed = CustomStickerItem.fromPortableKey(portableKey)

        assertNotNull(parsed)
        assertEquals("SKZ Concert", parsed?.label)
        assertEquals("🌟", parsed?.primaryEmoji)
        assertEquals("🎤", parsed?.accentEmoji)
        assertEquals(StickerShape.STAR.name, parsed?.shape)
        assertEquals(0xFF38BDF8L, parsed?.bgStartArgb)
        assertEquals(0xFF818CF8L, parsed?.bgEndArgb)
        assertEquals(0xFFFFFFFFL, parsed?.borderArgb)
        assertEquals("stk_01", parsed?.id)
        assertNull(CustomStickerItem.fromPortableKey("g_star"))
    }

    @Test
    fun `enum fallbacks and theme presets resolve safely`() {
        assertEquals(StickerShape.SQUIRCLE, StickerShape.fromRaw("UNKNOWN"))
        assertEquals(NoteBackgroundStyle.SOLID, NoteBackgroundStyle.fromRaw("UNKNOWN"))
        assertEquals(RepeatRule.NONE, RepeatRule.fromRaw("INVALID"))
        assertNotNull(ThemePresets.byId("stray_kids"))
        assertTrue(StickerCatalog.googleArt.size == 4)
        assertTrue(StickerCatalog.googleEmojis.size >= 20)
    }

    @Test
    fun `github repo slug parser handles urls and slugs`() {
        assertEquals("Torchx7/StayNote", AppUpdateChecker.parseGitHubRepoSlug("Torchx7/StayNote"))
        assertEquals("Torchx7/StayNote", AppUpdateChecker.parseGitHubRepoSlug("https://github.com/Torchx7/StayNote"))
        assertEquals("Torchx7/StayNote", AppUpdateChecker.parseGitHubRepoSlug("https://github.com/Torchx7/StayNote/releases/latest"))
        assertEquals("Torchx7/StayNote", AppUpdateChecker.parseGitHubRepoSlug("https://github.com/Torchx7/StayNote?tab=readme-ov-file#top"))
        assertEquals("Torchx7/StayNote", AppUpdateChecker.parseGitHubRepoSlug("github.com/Torchx7/StayNote.git"))
        assertNull(AppUpdateChecker.parseGitHubRepoSlug("not-a-repo"))
        assertNull(AppUpdateChecker.parseGitHubRepoSlug(""))
    }

    @Test
    fun `version comparator detects newer github releases`() {
        assertTrue(AppUpdateChecker.compareVersions("1.0.0", "v1.0.5") < 0)
        assertTrue(AppUpdateChecker.compareVersions("1.0", "v1.0.1") < 0)
        assertEquals(0, AppUpdateChecker.compareVersions("1.0.5", "v1.0.5"))
        assertTrue(AppUpdateChecker.compareVersions("1.1.0", "v1.0.9") > 0)
    }

    @Test
    fun `drawing eraser removes nearby strokes while keeping distant strokes`() {
        val nearStroke = DrawingStroke(points = "0.100,0.100;0.120,0.120")
        val farStroke = DrawingStroke(points = "0.800,0.800;0.850,0.850")
        assertEquals(2, decodePoints(nearStroke.points).size)

        val remaining = eraseStrokesNear(listOf(nearStroke, farStroke), Offset(0.11f, 0.11f))
        assertEquals(1, remaining.size)
        assertEquals(farStroke, remaining.first())
    }
}
