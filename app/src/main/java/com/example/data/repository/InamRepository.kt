package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import com.example.data.ai.GeminiAIService
import com.example.data.ai.ImageProcessingEngine
import com.example.data.local.InamDatabase
import com.example.data.model.AIJobEntity
import com.example.data.model.AIJobStatus
import com.example.data.model.AIToolType
import com.example.data.model.ProjectEntity
import com.example.data.model.ProjectType
import com.example.data.model.SubscriptionPlan
import com.example.data.model.TemplateCategory
import com.example.data.model.TemplateEntity
import com.example.data.model.UserEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class InamRepository(private val context: Context) {

    private val db = InamDatabase.getInstance(context)
    private val projectDao = db.projectDao()
    private val aiJobDao = db.aiJobDao()
    private val templateDao = db.templateDao()
    private val userDao = db.userDao()

    // Projects
    val allProjects: Flow<List<ProjectEntity>> = projectDao.getAllProjects()
    val favoriteProjects: Flow<List<ProjectEntity>> = projectDao.getFavoriteProjects()
    val projectCount: Flow<Int> = projectDao.getProjectCount()

    fun getProjectsByType(type: ProjectType): Flow<List<ProjectEntity>> =
        projectDao.getProjectsByType(type)

    suspend fun getProjectById(id: Long): ProjectEntity? = projectDao.getProjectById(id)

    suspend fun saveProject(project: ProjectEntity): Long {
        return if (project.id == 0L) {
            projectDao.insertProject(project.copy(createdAt = System.currentTimeMillis(), updatedAt = System.currentTimeMillis()))
        } else {
            projectDao.updateProject(project.copy(updatedAt = System.currentTimeMillis()))
            project.id
        }
    }

    suspend fun deleteProject(id: Long) = projectDao.deleteProjectById(id)

    // AI Jobs
    val allAIJobs: Flow<List<AIJobEntity>> = aiJobDao.getAllJobs()

    suspend fun runAIJob(
        toolType: AIToolType,
        sourceBitmap: Bitmap,
        prompt: String = "",
        onProgress: (Int) -> Unit = {}
    ): Result<Bitmap> {
        val job = AIJobEntity(
            toolType = toolType,
            title = toolType.title,
            prompt = prompt,
            status = AIJobStatus.PROCESSING,
            progress = 10
        )
        val jobId = aiJobDao.insertJob(job)

        val startTime = System.currentTimeMillis()
        val result = GeminiAIService.processPhotoTool(
            toolType = toolType,
            sourceBitmap = sourceBitmap,
            customPrompt = prompt,
            onProgress = { progress ->
                onProgress(progress)
            }
        )

        val timeTaken = System.currentTimeMillis() - startTime
        if (result.isSuccess) {
            aiJobDao.updateJob(
                job.copy(
                    id = jobId,
                    status = AIJobStatus.COMPLETED,
                    progress = 100,
                    completedAt = System.currentTimeMillis(),
                    executionTimeMs = timeTaken
                )
            )
            // Deduct AI credits
            userDao.deductAICredits(1)
        } else {
            aiJobDao.updateJob(
                job.copy(
                    id = jobId,
                    status = AIJobStatus.FAILED,
                    error = result.exceptionOrNull()?.message ?: "Processing error",
                    completedAt = System.currentTimeMillis(),
                    executionTimeMs = timeTaken
                )
            )
        }

        return result
    }

    // Templates
    val allTemplates: Flow<List<TemplateEntity>> = templateDao.getAllTemplates()

    fun getTemplatesByCategory(category: TemplateCategory): Flow<List<TemplateEntity>> {
        return if (category == TemplateCategory.ALL) {
            templateDao.getAllTemplates()
        } else {
            templateDao.getTemplatesByCategory(category)
        }
    }

    suspend fun insertTemplate(template: TemplateEntity) = templateDao.insertTemplate(template)
    suspend fun deleteTemplate(id: String) = templateDao.deleteTemplateById(id)

    // User & Profile
    val currentUser: Flow<UserEntity?> = userDao.getCurrentUserFlow()

    suspend fun updateUser(user: UserEntity) = userDao.updateUser(user)

    suspend fun updateSubscriptionPlan(plan: SubscriptionPlan) {
        val current = userDao.getCurrentUser() ?: return
        val newCredits = when (plan) {
            SubscriptionPlan.FREE -> current.aiCreditsRemaining
            SubscriptionPlan.PRO_MONTHLY -> current.aiCreditsRemaining + 500
            SubscriptionPlan.PRO_ANNUAL -> current.aiCreditsRemaining + 5000
        }
        userDao.updateUser(current.copy(plan = plan, aiCreditsRemaining = newCredits))
    }

    suspend fun incrementExports() = userDao.incrementExports()
}
