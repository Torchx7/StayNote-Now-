package com.example

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import androidx.test.core.app.ApplicationProvider
import com.example.notifications.ReminderScheduler
import com.example.ui.components.StickerCatalog
import org.junit.Assert.assertEquals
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
}
