package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.AIJobStatus
import com.example.data.model.AIToolType
import com.example.data.model.ProjectStatus
import com.example.data.model.ProjectType
import com.example.data.model.SubscriptionPlan
import com.example.data.model.TemplateCategory

class InamTypeConverters {
    @TypeConverter
    fun fromProjectType(type: ProjectType): String = type.name

    @TypeConverter
    fun toProjectType(value: String): ProjectType = runCatching { ProjectType.valueOf(value) }.getOrDefault(ProjectType.PHOTO)

    @TypeConverter
    fun fromProjectStatus(status: ProjectStatus): String = status.name

    @TypeConverter
    fun toProjectStatus(value: String): ProjectStatus = runCatching { ProjectStatus.valueOf(value) }.getOrDefault(ProjectStatus.COMPLETED)

    @TypeConverter
    fun fromAIToolType(type: AIToolType): String = type.name

    @TypeConverter
    fun toAIToolType(value: String): AIToolType = runCatching { AIToolType.valueOf(value) }.getOrDefault(AIToolType.IMAGE_ENHANCER)

    @TypeConverter
    fun fromAIJobStatus(status: AIJobStatus): String = status.name

    @TypeConverter
    fun toAIJobStatus(value: String): AIJobStatus = runCatching { AIJobStatus.valueOf(value) }.getOrDefault(AIJobStatus.COMPLETED)

    @TypeConverter
    fun fromTemplateCategory(category: TemplateCategory): String = category.name

    @TypeConverter
    fun toTemplateCategory(value: String): TemplateCategory = runCatching { TemplateCategory.valueOf(value) }.getOrDefault(TemplateCategory.ALL)

    @TypeConverter
    fun fromSubscriptionPlan(plan: SubscriptionPlan): String = plan.name

    @TypeConverter
    fun toSubscriptionPlan(value: String): SubscriptionPlan = runCatching { SubscriptionPlan.valueOf(value) }.getOrDefault(SubscriptionPlan.FREE)
}
