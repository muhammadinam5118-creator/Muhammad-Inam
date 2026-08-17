package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiAIService
import com.example.data.model.AudioTrackItem
import com.example.data.model.ExportFrameRate
import com.example.data.model.ExportResolution
import com.example.data.model.PhotoFilter
import com.example.data.model.VideoClip
import com.example.data.model.VideoEditorTab
import com.example.data.model.VideoSubtitle
import com.example.data.model.VideoTransition
import com.example.data.repository.InamRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class VideoEditorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = InamRepository(application)

    private val _activeTab = MutableStateFlow(VideoEditorTab.TIMELINE)
    val activeTab: StateFlow<VideoEditorTab> = _activeTab.asStateFlow()

    // Timeline state
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPositionMs = MutableStateFlow(0L)
    val currentPositionMs: StateFlow<Long> = _currentPositionMs.asStateFlow()

    private val _totalDurationMs = MutableStateFlow(16000L)
    val totalDurationMs: StateFlow<Long> = _totalDurationMs.asStateFlow()

    // Video clips track
    private val _clips = MutableStateFlow(
        listOf(
            VideoClip(id = "clip_1", title = "Scene 1: Intro Beat", durationMs = 6000L, trimStartMs = 0L, trimEndMs = 6000L),
            VideoClip(id = "clip_2", title = "Scene 2: AI Action", durationMs = 5000L, trimStartMs = 0L, trimEndMs = 5000L),
            VideoClip(id = "clip_3", title = "Scene 3: Outro Flare", durationMs = 5000L, trimStartMs = 0L, trimEndMs = 5000L)
        )
    )
    val clips: StateFlow<List<VideoClip>> = _clips.asStateFlow()

    private val _selectedClipIndex = MutableStateFlow(0)
    val selectedClipIndex: StateFlow<Int> = _selectedClipIndex.asStateFlow()

    // Music & Audio
    val availableMusicTracks = listOf(
        AudioTrackItem("music_1", "Cyber Synthwave 2088", "INAM SoundLab", 30f, "Electronic"),
        AudioTrackItem("music_2", "Lo-Fi Midnight Chill", "Lofi Dreams", 45f, "Lo-Fi"),
        AudioTrackItem("music_3", "Cinematic Epic Horizon", "Orchestra AI", 60f, "Cinematic"),
        AudioTrackItem("music_4", "Viral Trap Beat", "Metro Vibes", 25f, "Hip-Hop"),
        AudioTrackItem("music_5", "Aesthetic Pop Glow", "Summer Sun", 35f, "Pop")
    )

    private val _selectedMusic = MutableStateFlow<AudioTrackItem?>(availableMusicTracks.first())
    val selectedMusic: StateFlow<AudioTrackItem?> = _selectedMusic.asStateFlow()

    private val _musicVolume = MutableStateFlow(0.8f)
    val musicVolume: StateFlow<Float> = _musicVolume.asStateFlow()

    private val _isVoiceoverRecording = MutableStateFlow(false)
    val isVoiceoverRecording: StateFlow<Boolean> = _isVoiceoverRecording.asStateFlow()

    // Subtitles & AI Captions
    private val _subtitles = MutableStateFlow(
        listOf(
            VideoSubtitle(text = "✨ Create stunning videos with INAM AI", startMs = 0L, endMs = 4000L, styleColor = Color(0xFFFDE047)),
            VideoSubtitle(text = "⚡ Real-time neural filters & 4K transitions", startMs = 4000L, endMs = 9000L, styleColor = Color(0xFF38BDF8)),
            VideoSubtitle(text = "🔥 Export & dominate every social feed", startMs = 9000L, endMs = 15000L, styleColor = Color(0xFFF472B6))
        )
    )
    val subtitles: StateFlow<List<VideoSubtitle>> = _subtitles.asStateFlow()

    private val _isGeneratingAICaptions = MutableStateFlow(false)
    val isGeneratingAICaptions: StateFlow<Boolean> = _isGeneratingAICaptions.asStateFlow()

    // Active Filter & Transition
    private val _videoFilter = MutableStateFlow(PhotoFilter.CYBERPUNK)
    val videoFilter: StateFlow<PhotoFilter> = _videoFilter.asStateFlow()

    private val _activeTransition = MutableStateFlow(VideoTransition.CROSS_DISSOLVE)
    val activeTransition: StateFlow<VideoTransition> = _activeTransition.asStateFlow()

    // Export Options
    private val _selectedResolution = MutableStateFlow(ExportResolution.FHD_1080P)
    val selectedResolution: StateFlow<ExportResolution> = _selectedResolution.asStateFlow()

    private val _selectedFPS = MutableStateFlow(ExportFrameRate.FPS_60)
    val selectedFPS: StateFlow<ExportFrameRate> = _selectedFPS.asStateFlow()

    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    private val _exportProgress = MutableStateFlow(0)
    val exportProgress: StateFlow<Int> = _exportProgress.asStateFlow()

    private val _exportSuccess = MutableStateFlow<String?>(null)
    val exportSuccess: StateFlow<String?> = _exportSuccess.asStateFlow()

    private var playbackJob: Job? = null

    init {
        recalculateTotalDuration()
    }

    fun setActiveTab(tab: VideoEditorTab) {
        _activeTab.value = tab
    }

    fun selectClip(index: Int) {
        if (index in _clips.value.indices) {
            _selectedClipIndex.value = index
        }
    }

    fun togglePlayPause() {
        if (_isPlaying.value) {
            pausePlayback()
        } else {
            startPlayback()
        }
    }

    private fun startPlayback() {
        _isPlaying.value = true
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            while (isActive && _isPlaying.value) {
                delay(50)
                val nextPos = _currentPositionMs.value + 50
                if (nextPos >= _totalDurationMs.value) {
                    _currentPositionMs.value = 0
                } else {
                    _currentPositionMs.value = nextPos
                }
            }
        }
    }

    fun pausePlayback() {
        _isPlaying.value = false
        playbackJob?.cancel()
    }

    fun seekTo(positionMs: Long) {
        _currentPositionMs.value = positionMs.coerceIn(0L, _totalDurationMs.value)
    }

    fun updateClipSpeed(speed: Float) {
        val index = _selectedClipIndex.value
        if (index in _clips.value.indices) {
            val list = _clips.value.toMutableList()
            val clip = list[index]
            list[index] = clip.copy(speed = speed)
            _clips.value = list
            recalculateTotalDuration()
        }
    }

    fun updateClipVolume(volume: Float) {
        val index = _selectedClipIndex.value
        if (index in _clips.value.indices) {
            val list = _clips.value.toMutableList()
            val clip = list[index]
            list[index] = clip.copy(volume = volume, isMuted = volume == 0f)
            _clips.value = list
        }
    }

    fun toggleClipMute() {
        val index = _selectedClipIndex.value
        if (index in _clips.value.indices) {
            val list = _clips.value.toMutableList()
            val clip = list[index]
            list[index] = clip.copy(isMuted = !clip.isMuted)
            _clips.value = list
        }
    }

    fun splitCurrentClip() {
        val index = _selectedClipIndex.value
        if (index in _clips.value.indices) {
            val list = _clips.value.toMutableList()
            val clip = list[index]
            val midPoint = (clip.trimEndMs - clip.trimStartMs) / 2
            val clipA = clip.copy(id = "clip_${System.currentTimeMillis()}_a", trimEndMs = clip.trimStartMs + midPoint)
            val clipB = clip.copy(id = "clip_${System.currentTimeMillis()}_b", trimStartMs = clip.trimStartMs + midPoint)
            list[index] = clipA
            list.add(index + 1, clipB)
            _clips.value = list
            recalculateTotalDuration()
        }
    }

    fun deleteSelectedClip() {
        if (_clips.value.size > 1) {
            val list = _clips.value.toMutableList()
            list.removeAt(_selectedClipIndex.value)
            _clips.value = list
            _selectedClipIndex.value = (_selectedClipIndex.value - 1).coerceAtLeast(0)
            recalculateTotalDuration()
        }
    }

    fun setMusic(track: AudioTrackItem?) {
        _selectedMusic.value = track
    }

    fun setMusicVolume(volume: Float) {
        _musicVolume.value = volume
    }

    fun setVideoFilter(filter: PhotoFilter) {
        _videoFilter.value = filter
    }

    fun setTransition(transition: VideoTransition) {
        _activeTransition.value = transition
    }

    fun setResolution(res: ExportResolution) {
        _selectedResolution.value = res
    }

    fun setFPS(fps: ExportFrameRate) {
        _selectedFPS.value = fps
    }

    fun addSubtitle(text: String, startMs: Long, durationMs: Long = 3000L) {
        val newSub = VideoSubtitle(text = text, startMs = startMs, endMs = startMs + durationMs)
        _subtitles.value = _subtitles.value + newSub
    }

    fun removeSubtitle(id: String) {
        _subtitles.value = _subtitles.value.filterNot { it.id == id }
    }

    fun generateAICaptions() {
        viewModelScope.launch {
            _isGeneratingAICaptions.value = true
            val result = GeminiAIService.generateCaptionsForVideo("INAM AI Video Edit", "Dynamic social reel")
            if (result.isSuccess) {
                val generated = result.getOrDefault(emptyList()).map { pair ->
                    VideoSubtitle(
                        text = pair.first,
                        startMs = pair.second,
                        endMs = pair.second + 3000L,
                        styleColor = Color(0xFFFDE047)
                    )
                }
                _subtitles.value = generated
            }
            _isGeneratingAICaptions.value = false
        }
    }

    fun startExport() {
        viewModelScope.launch {
            _isExporting.value = true
            _exportProgress.value = 5
            pausePlayback()

            // Simulate frame rendering and FFmpeg encoding pipeline
            for (p in 10..100 step 10) {
                delay(200)
                _exportProgress.value = p
            }

            repository.incrementExports()
            _isExporting.value = false
            _exportSuccess.value = "Video successfully rendered and saved in ${_selectedResolution.value.title} at ${_selectedFPS.value.fps} fps!"
        }
    }

    fun clearExportSuccess() {
        _exportSuccess.value = null
    }

    private fun recalculateTotalDuration() {
        val total = _clips.value.sumOf { (it.trimEndMs - it.trimStartMs) / it.speed.toDouble() }.toLong()
        _totalDurationMs.value = total.coerceAtLeast(1000L)
    }
}
