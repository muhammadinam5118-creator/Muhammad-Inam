package com.example.data.model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

enum class VideoEditorTab {
    TIMELINE,
    TRIM_SPLIT,
    AUDIO_MUSIC,
    SPEED,
    FILTERS,
    TRANSITIONS,
    SUBTITLES_AI,
    TEXT_STICKERS,
    EXPORT
}

enum class VideoTransition(val title: String) {
    NONE("None"),
    CROSS_DISSOLVE("Dissolve"),
    FADE_BLACK("Fade Black"),
    SLIDE_LEFT("Slide Left"),
    ZOOM_WIPE("Zoom Wipe"),
    GLITCH_SHIFT("Glitch")
}

data class AudioTrackItem(
    val id: String,
    val title: String,
    val artist: String,
    val durationSeconds: Float,
    val category: String,
    val volume: Float = 1.0f
)

data class VideoSubtitle(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val styleColor: Color = Color.Yellow,
    val animated: Boolean = true
)

data class VideoClip(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String = "Clip",
    val uri: String? = null,
    val durationMs: Long = 10000L,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 10000L,
    val speed: Float = 1.0f,
    val isMuted: Boolean = false,
    val volume: Float = 1.0f,
    val isReversed: Boolean = false,
    val rotationAngle: Float = 0f,
    val transition: VideoTransition = VideoTransition.NONE,
    val filter: PhotoFilter = PhotoFilter.ORIGINAL
)

enum class ExportResolution(
    val title: String,
    val label: String,
    val width: Int,
    val height: Int,
    val estimatedBitrateMbps: Float,
    val isPro: Boolean = false
) {
    SD_480P("480p", "SD • 854x480 (Fast export)", 854, 480, 2.5f),
    HD_720P("720p", "HD • 1280x720 (Standard)", 1280, 720, 5.0f),
    FHD_1080P("1080p", "Full HD • 1920x1080 (Recommended)", 1920, 1080, 10.0f),
    UHD_4K("4K Ultra", "4K UHD • 3840x2160 (Pro Cinema)", 3840, 2160, 28.0f, isPro = true)
}

enum class ExportFrameRate(val fps: Int, val title: String) {
    FPS_24(24, "24 fps (Cinematic Film)"),
    FPS_30(30, "30 fps (Standard Smooth)"),
    FPS_60(60, "60 fps (Ultra Smooth / Gaming)")
}
