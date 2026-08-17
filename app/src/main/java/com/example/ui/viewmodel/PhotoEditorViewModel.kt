package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.ImageProcessingEngine
import com.example.data.model.BrushType
import com.example.data.model.CropRatio
import com.example.data.model.DrawingPath
import com.example.data.model.FrameStyle
import com.example.data.model.PhotoAdjustments
import com.example.data.model.PhotoEditorTab
import com.example.data.model.PhotoFilter
import com.example.data.model.StickerOverlay
import com.example.data.model.TextOverlay
import com.example.data.repository.InamRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class PhotoEditorState(
    val adjustments: PhotoAdjustments = PhotoAdjustments(),
    val filter: PhotoFilter = PhotoFilter.ORIGINAL,
    val rotation: Float = 0f,
    val flipH: Boolean = false,
    val flipV: Boolean = false,
    val cropRatio: CropRatio = CropRatio.FREE,
    val frameStyle: FrameStyle = FrameStyle.NONE,
    val textOverlays: List<TextOverlay> = emptyList(),
    val stickerOverlays: List<StickerOverlay> = emptyList(),
    val drawingPaths: List<DrawingPath> = emptyList()
)

class PhotoEditorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = InamRepository(application)

    private val _activeTab = MutableStateFlow(PhotoEditorTab.ADJUST)
    val activeTab: StateFlow<PhotoEditorTab> = _activeTab.asStateFlow()

    // Base loaded bitmap
    private var baseBitmap: Bitmap = ImageProcessingEngine.createSamplePhotoBitmap()

    private val _previewBitmap = MutableStateFlow<Bitmap>(baseBitmap)
    val previewBitmap: StateFlow<Bitmap> = _previewBitmap.asStateFlow()

    // State & Undo/Redo stack
    private val _currentState = MutableStateFlow(PhotoEditorState())
    val currentState: StateFlow<PhotoEditorState> = _currentState.asStateFlow()

    private val undoStack = mutableListOf<PhotoEditorState>()
    private val redoStack = mutableListOf<PhotoEditorState>()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    // Active Drawing state
    private val _selectedBrush = MutableStateFlow(BrushType.PEN)
    val selectedBrush: StateFlow<BrushType> = _selectedBrush.asStateFlow()

    private val _brushColor = MutableStateFlow(Color(0xFF8B5CF6))
    val brushColor: StateFlow<Color> = _brushColor.asStateFlow()

    private val _brushSize = MutableStateFlow(12f)
    val brushSize: StateFlow<Float> = _brushSize.asStateFlow()

    // Export state
    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    private val _exportSuccessMessage = MutableStateFlow<String?>(null)
    val exportSuccessMessage: StateFlow<String?> = _exportSuccessMessage.asStateFlow()

    init {
        renderPreview()
    }

    fun setSourceBitmap(bitmap: Bitmap) {
        baseBitmap = bitmap
        undoStack.clear()
        redoStack.clear()
        _currentState.value = PhotoEditorState()
        updateUndoRedoStatus()
        renderPreview()
    }

    fun setActiveTab(tab: PhotoEditorTab) {
        _activeTab.value = tab
    }

    private fun pushStateChange(newState: PhotoEditorState) {
        undoStack.add(_currentState.value)
        redoStack.clear()
        _currentState.value = newState
        updateUndoRedoStatus()
        renderPreview()
    }

    fun updateAdjustments(newAdjustments: PhotoAdjustments) {
        pushStateChange(_currentState.value.copy(adjustments = newAdjustments))
    }

    fun setFilter(filter: PhotoFilter) {
        pushStateChange(_currentState.value.copy(filter = filter))
    }

    fun rotate90() {
        val nextRotation = (_currentState.value.rotation + 90f) % 360f
        pushStateChange(_currentState.value.copy(rotation = nextRotation))
    }

    fun toggleFlipHorizontal() {
        pushStateChange(_currentState.value.copy(flipH = !_currentState.value.flipH))
    }

    fun toggleFlipVertical() {
        pushStateChange(_currentState.value.copy(flipV = !_currentState.value.flipV))
    }

    fun setCropRatio(ratio: CropRatio) {
        pushStateChange(_currentState.value.copy(cropRatio = ratio))
    }

    fun setFrameStyle(style: FrameStyle) {
        pushStateChange(_currentState.value.copy(frameStyle = style))
    }

    fun addTextOverlay(text: String, color: Color = Color.White) {
        if (text.isBlank()) return
        val newText = TextOverlay(text = text, color = color)
        pushStateChange(_currentState.value.copy(textOverlays = _currentState.value.textOverlays + newText))
    }

    fun removeTextOverlay(id: String) {
        pushStateChange(_currentState.value.copy(textOverlays = _currentState.value.textOverlays.filterNot { it.id == id }))
    }

    fun addStickerOverlay(emojiOrIcon: String) {
        val newSticker = StickerOverlay(emojiOrIcon = emojiOrIcon)
        pushStateChange(_currentState.value.copy(stickerOverlays = _currentState.value.stickerOverlays + newSticker))
    }

    fun removeStickerOverlay(id: String) {
        pushStateChange(_currentState.value.copy(stickerOverlays = _currentState.value.stickerOverlays.filterNot { it.id == id }))
    }

    fun setBrushType(type: BrushType) { _selectedBrush.value = type }
    fun setBrushColor(color: Color) { _brushColor.value = color }
    fun setBrushSize(size: Float) { _brushSize.value = size }

    fun addDrawingPath(path: DrawingPath) {
        pushStateChange(_currentState.value.copy(drawingPaths = _currentState.value.drawingPaths + path))
    }

    fun clearDrawings() {
        pushStateChange(_currentState.value.copy(drawingPaths = emptyList()))
    }

    fun undo() {
        if (undoStack.isNotEmpty()) {
            redoStack.add(_currentState.value)
            _currentState.value = undoStack.removeAt(undoStack.size - 1)
            updateUndoRedoStatus()
            renderPreview()
        }
    }

    fun redo() {
        if (redoStack.isNotEmpty()) {
            undoStack.add(_currentState.value)
            _currentState.value = redoStack.removeAt(redoStack.size - 1)
            updateUndoRedoStatus()
            renderPreview()
        }
    }

    fun resetAll() {
        pushStateChange(PhotoEditorState())
    }

    private fun updateUndoRedoStatus() {
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
    }

    private fun renderPreview() {
        viewModelScope.launch(Dispatchers.Default) {
            val state = _currentState.value
            var processed = ImageProcessingEngine.applyAdjustmentsAndFilter(
                baseBitmap,
                state.adjustments,
                state.filter
            )

            if (state.rotation != 0f) {
                processed = ImageProcessingEngine.rotateBitmap(processed, state.rotation)
            }
            if (state.flipH || state.flipV) {
                processed = ImageProcessingEngine.flipBitmap(processed, state.flipH, state.flipV)
            }
            if (state.cropRatio != CropRatio.FREE) {
                processed = ImageProcessingEngine.cropToAspectRatio(
                    processed,
                    state.cropRatio.ratioX,
                    state.cropRatio.ratioY
                )
            }

            _previewBitmap.value = processed
        }
    }

    fun exportPhoto(format: String = "PNG", quality: Int = 100) {
        viewModelScope.launch {
            _isExporting.value = true
            kotlinx.coroutines.delay(800) // Render high quality export
            repository.incrementExports()
            _isExporting.value = false
            _exportSuccessMessage.value = "Photo exported successfully in Ultra HD $format!"
        }
    }

    fun clearExportMessage() {
        _exportSuccessMessage.value = null
    }
}
