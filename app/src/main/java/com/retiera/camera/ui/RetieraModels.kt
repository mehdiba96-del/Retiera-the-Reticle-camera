package com.retiera.camera.ui

import androidx.compose.ui.graphics.Color

enum class AspectRatioPreset(val label: String, val ratio: Float) {
    RATIO_4_5("4:5", 4f / 5f),
    RATIO_9_16("9:16", 9f / 16f),
    RATIO_1_1("1:1", 1f),
    RATIO_3_4("3:4", 3f / 4f)
}

enum class OverlayMode {
    GHOST,
    EDGE
}

enum class EdgeColorOption(val color: Color) {
    WHITE(Color.White),
    GREEN(Color(0xFF39E675)),
    ORANGE(Color(0xFFFF8C2E)),
    BLACK(Color.Black)
}

data class TiltReading(
    val pitchDeg: Float = 0f,
    val rollDeg: Float = 0f
)

data class ReferenceProfile(
    val id: String,
    val name: String,
    val imagePath: String,
    val pitchDeg: Float,
    val rollDeg: Float,
    val createdAtMs: Long
)
