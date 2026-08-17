package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TemplateCategory(val displayName: String) {
    ALL("All"),
    BIRTHDAY("Birthday"),
    WEDDING("Wedding"),
    EID("Eid Mubarak"),
    RAMADAN("Ramadan"),
    TRAVEL("Travel Vlog"),
    BUSINESS("Business"),
    EDUCATION("Education"),
    INSTAGRAM("Instagram"),
    TIKTOK("TikTok"),
    YOUTUBE("YouTube"),
    REELS("Reels"),
    STATUS("Status")
}

@Entity(tableName = "templates")
data class TemplateEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val category: TemplateCategory,
    val previewGradientHex: String,
    val durationSeconds: Int,
    val aspectRatio: String = "9:16",
    val description: String,
    val musicTitle: String,
    val photoSlotsCount: Int,
    val isPro: Boolean = false,
    val useCount: Int = 1250,
    val defaultText: String = "Create with INAM AI"
)
