package com.example.data.model

enum class AccentPreset(val key: String, val label: String) {
    CYAN("cyan", "Cyan"),
    EMERALD("emerald", "Emerald"),
    VIOLET("violet", "Violet"),
    AMBER("amber", "Amber"),
    ROSE("rose", "Rose");

    companion object {
        fun fromKey(key: String?): AccentPreset = entries.firstOrNull { it.key == key } ?: CYAN
    }
}

enum class SurfacePreset(val key: String, val label: String) {
    DEEP_NAVY("navy", "Deep Navy"),
    AMOLED("amoled", "True Black"),
    SLATE("slate", "Slate");

    companion object {
        fun fromKey(key: String?): SurfacePreset = entries.firstOrNull { it.key == key } ?: DEEP_NAVY
    }
}

enum class TextScalePreset(val key: String, val label: String, val factor: Float) {
    COMPACT("compact", "Compact", 0.92f),
    STANDARD("standard", "Standard", 1.0f),
    LARGE("large", "Large", 1.12f);

    companion object {
        fun fromKey(key: String?): TextScalePreset = entries.firstOrNull { it.key == key } ?: STANDARD
    }
}

data class AppSettings(
    val accentPreset: AccentPreset = AccentPreset.CYAN,
    val surfacePreset: SurfacePreset = SurfacePreset.DEEP_NAVY,
    val textScalePreset: TextScalePreset = TextScalePreset.STANDARD,
    val heroVideoEnabled: Boolean = true,
    val ambientEffectsEnabled: Boolean = false,
    val reduceMotion: Boolean = false,
    val hapticFeedback: Boolean = true,
    val showStreakBadge: Boolean = true,
    val autoShowExplanation: Boolean = true,
    val confirmQuizExit: Boolean = true,
    val autoCheckUpdates: Boolean = true,
    val lastUpdateCheckMillis: Long = 0L,
    val dismissedUpdateVersion: String = ""
)
