package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AIToolType(
    val title: String,
    val description: String,
    val iconName: String,
    val isVideoTool: Boolean = false,
    val isPro: Boolean = false
) {
    BG_REMOVER("AI Background Remover", "Isolate subjects cleanly with 1-tap transparent cutout", "scissors"),
    BG_REPLACEMENT("AI Background Replacement", "Replace background with scenery, studio, or AI fantasy", "image_sync"),
    IMAGE_ENHANCER("AI Image Enhancer", "Boost clarity, sharpness, lighting and HDR balance", "sparkles"),
    UPSCALER("AI 4K Super Upscaler", "Upscale low-res photos to crisp 2K / 4K UHD", "hd"),
    OBJECT_REMOVAL("AI Magic Object Eraser", "Brush away unwanted people, blemishes and objects", "eraser"),
    IMAGE_RESTORATION("AI Image Restoration", "Revitalize vintage, scratched or blurry old photos", "history"),
    PORTRAIT_ENHANCE("AI Portrait Beauty", "Smooth skin, brighten eyes and enhance facial tone", "face"),
    RELIGHTING("AI Studio Relighting", "Add studio key light, sunset glow, or neon rim lighting", "wb_incandescent"),
    IMAGE_TO_IMAGE("AI Style Transfer", "Transform photos into Cyberpunk, Anime, or Oil Painting", "palette"),
    COLOR_ENHANCE("AI Smart Colorist", "Intelligent dynamic color balancing and tone mapping", "gradient"),

    // Video AI Tools
    VIDEO_ENHANCE("AI Video Enhancer", "Super-sample video frames and denoise cinematic footage", "movie_filter", isVideoTool = true),
    AUTO_SUBTITLES("AI Auto Subtitles", "Generate word-sync animated captions with 99% accuracy", "subtitles", isVideoTool = true),
    SPEECH_TO_TEXT("Speech to Text", "Transcribe multi-language audio to editable transcriptions", "mic", isVideoTool = true),
    TEXT_TO_SPEECH("AI Voiceover (TTS)", "Generate realistic studio voiceovers from custom script", "record_voice_over", isVideoTool = true),
    VIDEO_BG_REMOVER("AI Video Masking", "Remove green screen or studio backgrounds from moving video", "layers", isVideoTool = true, isPro = true),
    PHOTO_TO_VIDEO("AI Photo to Motion", "Animate still portraits into moving cinematic 3D motion", "animation", isVideoTool = true)
}

enum class AIJobStatus {
    QUEUED,
    PROCESSING,
    COMPLETED,
    FAILED
}

@Entity(tableName = "ai_jobs")
data class AIJobEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val toolType: AIToolType,
    val title: String,
    val inputUri: String? = null,
    val outputUri: String? = null,
    val prompt: String = "",
    val status: AIJobStatus = AIJobStatus.COMPLETED,
    val progress: Int = 100,
    val error: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val executionTimeMs: Long = 0
)
