package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ProjectType {
    PHOTO,
    VIDEO,
    TEMPLATE,
    AI_ENHANCE,
    SLIDESHOW
}

enum class ProjectStatus {
    DRAFT,
    PROCESSING,
    COMPLETED,
    FAILED
}

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val type: ProjectType = ProjectType.PHOTO,
    val thumbnailUri: String? = null,
    val fileUri: String? = null,
    val canvasDataJson: String? = null,
    val durationSeconds: Float = 0f,
    val width: Int = 1080,
    val height: Int = 1080,
    val aspectRatio: String = "1:1",
    val status: ProjectStatus = ProjectStatus.COMPLETED,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val exportCount: Int = 0,
    val filterName: String? = "Original",
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val blur: Float = 0f,
    val vignette: Float = 0f
)
