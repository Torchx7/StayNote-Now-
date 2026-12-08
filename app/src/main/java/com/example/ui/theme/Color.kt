package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

val SkyBlueAccent = Color(0xFF38BDF8)
val CoralRoseAccent = Color(0xFFFB7185)
val WarmCreamPaper = Color(0xFFFAF6EE)
val DeepIndigoNight = Color(0xFF0F172A)
val SoftLavenderTint = Color(0xFFF3E8FF)
val MatchaGreen = Color(0xFF34D399)
val AmberGold = Color(0xFFFBBF24)

fun Color.isDark(): Boolean = this.luminance() < 0.42f

fun Long.toComposeColor(): Color = Color(this.toInt())

fun Color.toArgbLong(): Long {
    val a = (alpha * 255f).toInt().coerceIn(0, 255)
    val r = (red * 255f).toInt().coerceIn(0, 255)
    val g = (green * 255f).toInt().coerceIn(0, 255)
    val b = (blue * 255f).toInt().coerceIn(0, 255)
    val argb = (a shl 24) or (r shl 16) or (g shl 8) or b
    return argb.toLong() and 0xFFFFFFFFL
}

fun Color.toHexString(): String {
    val r = (red * 255f).toInt().coerceIn(0, 255)
    val g = (green * 255f).toInt().coerceIn(0, 255)
    val b = (blue * 255f).toInt().coerceIn(0, 255)
    return String.format("#%02X%02X%02X", r, g, b)
}
