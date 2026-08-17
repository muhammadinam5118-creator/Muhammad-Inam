package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.ImageProcessingEngine
import com.example.data.model.AIJobEntity
import com.example.data.model.AIToolType
import com.example.data.model.ProjectEntity
import com.example.data.model.ProjectType
import com.example.data.model.SubscriptionPlan
import com.example.data.model.TemplateCategory
import com.example.data.model.TemplateEntity
import com.example.data.model.UserEntity
import com.example.data.repository.InamRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class ScreenDestination {
    object Home : ScreenDestination()
    object PhotoEditor : ScreenDestination()
    object VideoEditor : ScreenDestination()
    object AITools : ScreenDestination()
    data class AIToolDetail(val toolType: AIToolType) : ScreenDestination()
    object Templates : ScreenDestination()
    data class TemplateDetail(val template: TemplateEntity) : ScreenDestination()
    object Projects : ScreenDestination()
    object Profile : ScreenDestination()
    object Subscription : ScreenDestination()
    object AdminDashboard : ScreenDestination()
    object Auth : ScreenDestination()
}

class InamViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = InamRepository(application)

    // Current navigation destination
    private val _currentScreen = MutableStateFlow<ScreenDestination>(ScreenDestination.Home)
    val currentScreen: StateFlow<ScreenDestination> = _currentScreen.asStateFlow()

    // Navigation history stack for back button support
    private val backStack = mutableListOf<ScreenDestination>()

    // Selected template for customizer
    private val _selectedTemplate = MutableStateFlow<TemplateEntity?>(null)
    val selectedTemplate: StateFlow<TemplateEntity?> = _selectedTemplate.asStateFlow()

    // User profile state
    val currentUser: StateFlow<UserEntity?> = repository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Projects state
    val allProjects: StateFlow<List<ProjectEntity>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Templates state
    private val _selectedCategory = MutableStateFlow(TemplateCategory.ALL)
    val selectedCategory: StateFlow<TemplateCategory> = _selectedCategory.asStateFlow()

    val templates: StateFlow<List<TemplateEntity>> = combine(
        repository.allTemplates,
        _selectedCategory
    ) { allTpls, cat ->
        if (cat == TemplateCategory.ALL) allTpls else allTpls.filter { it.category == cat }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI Jobs history
    val aiJobs: StateFlow<List<AIJobEntity>> = repository.allAIJobs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active AI Tool processing state
    private val _isAIProcessing = MutableStateFlow(false)
    val isAIProcessing: StateFlow<Boolean> = _isAIProcessing.asStateFlow()

    private val _aiProgress = MutableStateFlow(0)
    val aiProgress: StateFlow<Int> = _aiProgress.asStateFlow()

    private val _aiResultBitmap = MutableStateFlow<Bitmap?>(null)
    val aiResultBitmap: StateFlow<Bitmap?> = _aiResultBitmap.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun navigateTo(destination: ScreenDestination) {
        if (_currentScreen.value != destination) {
            backStack.add(_currentScreen.value)
            _currentScreen.value = destination
        }
    }

    fun navigateBack(): Boolean {
        if (backStack.isNotEmpty()) {
            _currentScreen.value = backStack.removeAt(backStack.size - 1)
            return true
        }
        if (_currentScreen.value !is ScreenDestination.Home) {
            _currentScreen.value = ScreenDestination.Home
            return true
        }
        return false
    }

    fun selectCategory(category: TemplateCategory) {
        _selectedCategory.value = category
    }

    fun selectTemplate(template: TemplateEntity) {
        _selectedTemplate.value = template
        navigateTo(ScreenDestination.TemplateDetail(template))
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun deleteProject(id: Long) {
        viewModelScope.launch {
            repository.deleteProject(id)
            showToast("Project deleted")
        }
    }

    fun duplicateProject(project: ProjectEntity) {
        viewModelScope.launch {
            val copy = project.copy(
                id = 0,
                title = "${project.title} (Copy)",
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            repository.saveProject(copy)
            showToast("Project duplicated successfully")
        }
    }

    fun createNewProject(type: ProjectType, title: String = "Untitled Project") {
        viewModelScope.launch {
            val newProj = ProjectEntity(
                title = title,
                type = type
            )
            val id = repository.saveProject(newProj)
            if (type == ProjectType.PHOTO) {
                navigateTo(ScreenDestination.PhotoEditor)
            } else {
                navigateTo(ScreenDestination.VideoEditor)
            }
        }
    }

    fun runAITool(toolType: AIToolType, sourceBitmap: Bitmap, prompt: String = "") {
        viewModelScope.launch {
            _isAIProcessing.value = true
            _aiProgress.value = 5
            _aiResultBitmap.value = null

            val result = repository.runAIJob(
                toolType = toolType,
                sourceBitmap = sourceBitmap,
                prompt = prompt,
                onProgress = { p -> _aiProgress.value = p }
            )

            _isAIProcessing.value = false
            if (result.isSuccess) {
                _aiResultBitmap.value = result.getOrNull()
                showToast("✨ ${toolType.title} finished successfully!")
            } else {
                showToast("AI processing error: ${result.exceptionOrNull()?.message}")
            }
        }
    }

    fun upgradePlan(plan: SubscriptionPlan) {
        viewModelScope.launch {
            repository.updateSubscriptionPlan(plan)
            showToast("Upgraded to ${plan.title} 🎉")
        }
    }

    fun addNewTemplate(
        title: String,
        category: TemplateCategory,
        desc: String,
        music: String,
        duration: Int
    ) {
        viewModelScope.launch {
            val tpl = TemplateEntity(
                id = "tpl_custom_${System.currentTimeMillis()}",
                title = title,
                category = category,
                previewGradientHex = "#8B5CF6",
                durationSeconds = duration,
                description = desc,
                musicTitle = music,
                photoSlotsCount = 5,
                isPro = false,
                useCount = 1
            )
            repository.insertTemplate(tpl)
            showToast("Template '$title' created!")
        }
    }

    fun deleteTemplate(id: String) {
        viewModelScope.launch {
            repository.deleteTemplate(id)
            showToast("Template deleted")
        }
    }
}
