package com.example.ai

import android.util.Log
import com.example.model.CustomStickerItem
import com.example.model.StickerShape
import com.example.model.StickerSource
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

class StickerAiGenerator {
    private val stickerSchema = Schema.obj(
        properties = mapOf(
            "label" to Schema.string(description = "Short 1-2 word sticker label"),
            "primaryEmoji" to Schema.string(description = "Main expressive emoji character"),
            "accentEmoji" to Schema.string(description = "Optional small accent emoji or sparkle, empty string if none"),
            "shape" to Schema.enumeration(
                values = StickerShape.entries.map { it.name },
                description = "Die-cut sticker badge silhouette"
            ),
            "bgStartHex" to Schema.string(description = "6-character hex background start color like #38BDF8"),
            "bgEndHex" to Schema.string(description = "6-character hex background end color like #818CF8"),
            "borderHex" to Schema.string(description = "6-character hex outline color like #FFFFFF"),
            "tiltDeg" to Schema.integer(description = "Playful tilt angle between -14 and 14")
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = stickerSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val stickerSystemInstruction = content {
        text(
            "You design expressive Google-style emoji die-cut stickers for notes and calendar dates. " +
                "Pick vibrant, high-contrast pastel or neon gradient colors, a fitting primary emoji, " +
                "a fun mini accent emoji, a matching badge silhouette, and a short 1-2 word title."
        )
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = stickerSystemInstruction
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = stickerSystemInstruction
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun generateSticker(userId: String, prompt: String): CustomStickerItem {
        val cleanPrompt = prompt.trim().take(200)
        require(cleanPrompt.isNotEmpty()) { "Enter a sticker idea first." }

        val jsonString = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(
                "Create a die-cut sticker for a notebook and calendar inspired by: $cleanPrompt"
            ).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Google AI returned an empty response.")
        }

        val json = JSONObject(jsonString)
        val label = json.optString("label", cleanPrompt.take(16)).trim().ifBlank { "AI Sticker" }.take(24)
        val primaryEmoji = json.optString("primaryEmoji", "✨").trim().ifBlank { "✨" }.take(8)
        val accentEmoji = json.optString("accentEmoji", "").trim().take(8)
        val shape = StickerShape.fromRaw(json.optString("shape", StickerShape.SQUIRCLE.name)).name
        val bgStart = parseHexColor(json.optString("bgStartHex", "#38BDF8"), 0xFF38BDF8L)
        val bgEnd = parseHexColor(json.optString("bgEndHex", "#818CF8"), 0xFF818CF8L)
        val border = parseHexColor(json.optString("borderHex", "#FFFFFF"), 0xFFFFFFFFL)
        val tilt = json.optInt("tiltDeg", -4).coerceIn(-15, 15).toDouble()

        return CustomStickerItem(
            userId = userId,
            label = label,
            primaryEmoji = primaryEmoji,
            accentEmoji = accentEmoji,
            shape = shape,
            bgStartArgb = bgStart,
            bgEndArgb = bgEnd,
            borderArgb = border,
            tiltDeg = tilt,
            source = StickerSource.GOOGLE_AI.name
        )
    }

    private fun parseHexColor(raw: String, fallback: Long): Long {
        val cleaned = raw.trim().removePrefix("#")
        return try {
            when (cleaned.length) {
                6 -> (0xFF000000L or cleaned.toLong(16))
                8 -> cleaned.toLong(16)
                else -> fallback
            }
        } catch (_: NumberFormatException) {
            fallback
        }
    }

    private companion object {
        const val TAG = "StickerAiGen"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L
        val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded"
        )
    }
}
