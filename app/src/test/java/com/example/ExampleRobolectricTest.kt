package com.example

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import androidx.core.content.FileProvider
import androidx.test.core.app.ApplicationProvider
import com.example.notifications.ReminderScheduler
import com.example.ui.components.StickerCatalog
import com.example.update.AppUpdateChecker
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches StayNote`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("StayNote", appName)
    }

    @Test
    fun `notification channel and calendar intent build cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        ReminderScheduler.ensureChannel(context)

        val intent = ReminderScheduler.buildSystemCalendarIntent(
            title = "StayNote Review",
            description = "Sync notes and reminders",
            dateKey = "2026-12-20",
            timeMinutes = 540L
        )
        assertEquals(Intent.ACTION_INSERT, intent.action)
        assertEquals(CalendarContract.Events.CONTENT_URI, intent.data)
        assertEquals("StayNote Review", intent.getStringExtra(CalendarContract.Events.TITLE))
    }

    @Test
    fun `built-in Google sticker drawables resolve`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        StickerCatalog.googleArt.forEach { spec ->
            val resId = spec.imageRes ?: 0
            assertNotEquals("Missing drawable for ${spec.key}", 0, resId)
            val drawable = context.getDrawable(resId)
            assertTrue("Failed to load drawable for ${spec.key}", drawable != null)
        }
    }

    @Test
    fun `github release json parser extracts apk download url`() {
        val sampleJson = """
            {
              "tag_name": "v1.0.7",
              "name": "StayNote v1.0.7",
              "body": "Bug fixes and new stickers",
              "html_url": "https://github.com/Torchx7/StayNote/releases/tag/v1.0.7",
              "published_at": "2026-12-08T15:00:00Z",
              "assets": [
                {
                  "name": "checksums.txt",
                  "size": 128,
                  "browser_download_url": "https://github.com/Torchx7/StayNote/releases/download/v1.0.7/checksums.txt"
                },
                {
                  "name": "StayNote.apk",
                  "size": 31457280,
                  "browser_download_url": "https://github.com/Torchx7/StayNote/releases/download/v1.0.7/StayNote.apk"
                }
              ]
            }
        """.trimIndent()

        val info = AppUpdateChecker.parseReleaseJson(sampleJson)
        assertEquals("v1.0.7", info?.tagName)
        assertEquals("1.0.7", info?.versionLabel)
        assertEquals("https://github.com/Torchx7/StayNote/releases/download/v1.0.7/StayNote.apk", info?.downloadUrl)
        assertEquals(31457280L, info?.apkSizeBytes)
        assertEquals("30.0 MB", AppUpdateChecker.formatApkSize(info?.apkSizeBytes ?: 0L))
        assertTrue(info?.isDirectApk == true)
    }

    @Test
    fun `release list parser skips drafts and extracts apk asset`() {
        val json = """
            [
              {"tag_name": "v1.0.9", "draft": true, "html_url": "https://example.com/draft"},
              {
                "tag_name": "v1.0.8",
                "draft": false,
                "prerelease": true,
                "name": "StayNote v1.0.8",
                "html_url": "https://github.com/Torchx7/StayNote/releases/tag/v1.0.8",
                "assets": [
                  {"name": "StayNote.apk", "browser_download_url": "https://github.com/Torchx7/StayNote/releases/download/v1.0.8/StayNote.apk", "size": 31457280}
                ]
              }
            ]
        """.trimIndent()
        val parsed = AppUpdateChecker.parseReleaseListJson(json)
        assertEquals("1.0.8", parsed?.versionLabel)
        assertTrue(parsed?.isDirectApk == true)
        assertEquals(31457280L, parsed?.apkSizeBytes)
    }

    @Test
    fun `apk file validator and file provider work cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val validApk = File(updatesDir, "valid.apk").apply {
            writeBytes(byteArrayOf(0x50, 0x4B, 0x03, 0x04, 0x14, 0x00))
        }
        val badApk = File(updatesDir, "bad.apk").apply {
            writeText("<html>not an apk</html>")
        }

        assertTrue(AppUpdateChecker.isValidApkFile(validApk))
        assertFalse(AppUpdateChecker.isValidApkFile(badApk))

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", validApk)
        assertEquals("content", uri.scheme)
        assertTrue(uri.toString().contains("apk_updates"))

        validApk.delete()
        badApk.delete()
    }
}
