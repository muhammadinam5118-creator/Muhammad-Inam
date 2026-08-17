package com.example.data.model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

data class PhotoAdjustments(
    val brightness: Float = 0f,       // -100 to 100
    val contrast: Float = 1f,         // 0.5 to 2.0
    val saturation: Float = 1f,       // 0.0 to 2.0
    val exposure: Float = 0f,         // -100 to 100
    val sharpness: Float = 0f,        // 0 to 100
    val highlights: Float = 0f,       // -100 to 100
    val shadows: Float = 0f,          // -100 to 100
    val temperature: Float = 0f,      // -100 (cool/blue) to +100 (warm/orange)
    val blur: Float = 0f,             // 0 to 50
    val vignette: Float = 0f          // 0 to 100
)

enum class PhotoFilter(val displayName: String, val colorMatrix: FloatArray? = null) {
    ORIGINAL("Original"),
    VIVID("Vivid"),
    CYBERPUNK("Cyber Neon"),
    GOLDEN_HOUR("Golden Hour"),
    FILM_NOIR("Film Noir"),
    EMERALD("Emerald Tone"),
    RETRO_90S("Vintage 90s"),
    PASTEL("Pastel Dream"),
    WARM_SUNSET("Sunset Glow"),
    CINEMATIC("Cinematic Teal"),
    DRAMA("Drama HDR"),
    MONOCHROME("B&W Classic")
}

enum class CropRatio(val title: String, val ratioX: Float, val ratioY: Float) {
    FREE("Free", 0f, 0f),
    SQUARE_1_1("1:1 Square", 1f, 1f),
    PORTRAIT_4_5("4:5 Insta", 4f, 5f),
    STORY_9_16("9:16 Story", 9f, 16f),
    LANDSCAPE_16_9("16:9 Cinema", 16f, 9f),
    CLASSIC_3_4("3:4 Photo", 3f, 4f)
}

enum class FrameStyle(val title: String) {
    NONE("None"),
    POLAROID("Polaroid"),
    CINEMA_35MM("35mm Film"),
    NEON_GLOW("Neon Cyber"),
    MINIMAL_WHITE("Studio White"),
    GOLD_ELEGANCE("Gold Border"),
    DARK_VIGNETTE("Dark Shadow")
}

data class DrawPoint(
    val offset: Offset
)

enum class BrushType {
    PEN,
    NEON,
    HIGHLIGHTER,
    ERASER
}

data class DrawingPath(
    val points: List<Offset>,
    val color: Color,
    val strokeWidth: Float = 8f,
    val brushType: BrushType = BrushType.PEN
)

data class TextOverlay(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val color: Color = Color.White,
    val backgroundColor: Color? = null,
    val fontSize: Float = 28f,
    val isBold: Boolean = true,
    val offset: Offset = Offset(200f, 300f),
    val scale: Float = 1f,
    val rotation: Float = 0f
)

data class StickerOverlay(
    val id: String = java.util.UUID.randomUUID().toString(),
    val emojiOrIcon: String,
    val offset: Offset = Offset(200f, 200f),
    val scale: Float = 1f,
    val rotation: Float = 0f
)

enum class PhotoEditorTab {
    ADJUST,
    FILTERS,
    CROP_TRANSFORM,
    AI_TOOLS,
    TEXT,
    STICKERS,
    DRAW,
    FRAMES
}
