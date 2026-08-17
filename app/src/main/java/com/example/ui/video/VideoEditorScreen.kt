package com.example.ui.video

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Filter
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AudioTrackItem
import com.example.data.model.ExportFrameRate
import com.example.data.model.ExportResolution
import com.example.data.model.PhotoFilter
import com.example.data.model.VideoClip
import com.example.data.model.VideoEditorTab
import com.example.data.model.VideoTransition
import com.example.ui.components.AdjustmentSlider
import com.example.ui.components.InamProgressModal
import com.example.ui.components.InamTopBar
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.InamAccentAmber
import com.example.ui.theme.InamAccentCyan
import com.example.ui.theme.InamAccentNeon
import com.example.ui.theme.InamAccentPink
import com.example.ui.theme.InamGradientCyanBlue
import com.example.ui.theme.InamGradientPrimary
import com.example.ui.theme.InamGradientPurplePink
import com.example.ui.theme.InamPrimary
import com.example.ui.theme.InamPrimaryDark
import com.example.ui.viewmodel.InamViewModel
import com.example.ui.viewmodel.VideoEditorViewModel

@Composable
fun VideoEditorScreen(
    mainViewModel: InamViewModel,
    videoViewModel: VideoEditorViewModel
) {
    val isPlaying by videoViewModel.isPlaying.collectAsState()
    val currentPositionMs by videoViewModel.currentPositionMs.collectAsState()
    val totalDurationMs by videoViewModel.totalDurationMs.collectAsState()
    val clips by videoViewModel.clips.collectAsState()
    val selectedClipIndex by videoViewModel.selectedClipIndex.collectAsState()
    val activeTab by videoViewModel.activeTab.collectAsState()
    val selectedMusic by videoViewModel.selectedMusic.collectAsState()
    val subtitles by videoViewModel.subtitles.collectAsState()
    val isExporting by videoViewModel.isExporting.collectAsState()
    val exportProgress by videoViewModel.exportProgress.collectAsState()
    val exportSuccess by videoViewModel.exportSuccess.collectAsState()
    val isGeneratingAICaptions by videoViewModel.isGeneratingAICaptions.collectAsState()

    var showExportSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // 1. Top Bar
        InamTopBar(
            title = "Video Studio",
            subtitle = "4K Timeline Engine",
            onBack = {
                videoViewModel.pausePlayback()
                mainViewModel.navigateBack()
            },
            actions = {
                Button(
                    onClick = { showExportSheet = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = InamPrimary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("btn_export_video")
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Export Video",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Export",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        )

        // 2. Video Player Preview Area (Vertical 9:16 or 16:9 responsive frame)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF07050E))
                .border(1.dp, DarkCardBorder, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            VideoPreviewCanvas(
                isPlaying = isPlaying,
                currentPosMs = currentPositionMs,
                totalDurationMs = totalDurationMs,
                clips = clips,
                selectedClipIndex = selectedClipIndex,
                subtitles = subtitles,
                onPlayPauseToggle = { videoViewModel.togglePlayPause() }
            )
        }

        // 3. Multi-Track Timeline Scrubber
        TimelineScrubberTrack(
            currentPosMs = currentPositionMs,
            totalDurationMs = totalDurationMs,
            clips = clips,
            selectedClipIndex = selectedClipIndex,
            selectedMusic = selectedMusic,
            subtitles = subtitles,
            isPlaying = isPlaying,
            onSeek = { videoViewModel.seekTo(it) },
            onSelectClip = { videoViewModel.selectClip(it) },
            onPlayPause = { videoViewModel.togglePlayPause() }
        )

        // 4. Tab Navigation
        ScrollableTabRow(
            selectedTabIndex = activeTab.ordinal,
            containerColor = DarkSurface,
            contentColor = InamAccentNeon,
            edgePadding = 12.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab.ordinal]),
                    color = InamAccentNeon,
                    height = 3.dp
                )
            },
            divider = {}
        ) {
            val tabs = listOf(
                Pair(VideoEditorTab.TIMELINE, "Timeline"),
                Pair(VideoEditorTab.TRIM_SPLIT, "Trim / Split"),
                Pair(VideoEditorTab.AUDIO_MUSIC, "Music & Voice"),
                Pair(VideoEditorTab.SPEED, "Speed Ramp"),
                Pair(VideoEditorTab.FILTERS, "Filters"),
                Pair(VideoEditorTab.TRANSITIONS, "Transitions"),
                Pair(VideoEditorTab.SUBTITLES_AI, "AI Captions"),
                Pair(VideoEditorTab.EXPORT, "Quality")
            )

            tabs.forEach { (tab, title) ->
                val isSelected = activeTab == tab
                Tab(
                    selected = isSelected,
                    onClick = { videoViewModel.setActiveTab(tab) },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) InamAccentNeon else Color(0xFF94A3B8)
                        )
                    }
                )
            }
        }

        // 5. Tool Settings Panel
        Surface(
            color = DarkSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            when (activeTab) {
                VideoEditorTab.TIMELINE -> VideoTimelineControls(
                    onSplit = { videoViewModel.splitCurrentClip() },
                    onDelete = { videoViewModel.deleteSelectedClip() },
                    clipCount = clips.size
                )
                VideoEditorTab.TRIM_SPLIT -> VideoTrimControls(
                    clip = clips.getOrNull(selectedClipIndex),
                    onSplit = { videoViewModel.splitCurrentClip() }
                )
                VideoEditorTab.AUDIO_MUSIC -> VideoAudioControls(
                    viewModel = videoViewModel,
                    selectedMusic = selectedMusic
                )
                VideoEditorTab.SPEED -> VideoSpeedControls(
                    currentSpeed = clips.getOrNull(selectedClipIndex)?.speed ?: 1f,
                    onSelectSpeed = { videoViewModel.updateClipSpeed(it) }
                )
                VideoEditorTab.FILTERS -> VideoFiltersPanel(
                    currentFilter = videoViewModel.videoFilter.collectAsState().value,
                    onSelectFilter = { videoViewModel.setVideoFilter(it) }
                )
                VideoEditorTab.TRANSITIONS -> VideoTransitionsPanel(
                    currentTransition = videoViewModel.activeTransition.collectAsState().value,
                    onSelectTransition = { videoViewModel.setTransition(it) }
                )
                VideoEditorTab.SUBTITLES_AI -> VideoAICaptionsPanel(
                    isGenerating = isGeneratingAICaptions,
                    subtitles = subtitles,
                    onGenerate = { videoViewModel.generateAICaptions() }
                )
                VideoEditorTab.EXPORT -> VideoExportSettingsPanel(
                    viewModel = videoViewModel,
                    onStartExport = {
                        showExportSheet = false
                        videoViewModel.startExport()
                    }
                )
                else -> {}
            }
        }
    }

    // Export Dialog Sheet
    if (showExportSheet) {
        ExportVideoSheet(
            viewModel = videoViewModel,
            onDismiss = { showExportSheet = false },
            onExport = {
                showExportSheet = false
                videoViewModel.startExport()
            }
        )
    }

    // Export Progress Modal
    if (isExporting) {
        InamProgressModal(
            title = "Rendering 4K Cinema Video",
            subtitle = "Processing FFmpeg timeline, color grading & audio muxing...",
            progress = exportProgress
        )
    }

    // Export Success Dialog
    if (exportSuccess != null) {
        Dialog(onDismissRequest = { videoViewModel.clearExportSuccess() }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DarkSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, InamAccentCyan),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(InamPrimary.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Success",
                            tint = InamAccentNeon,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Video Render Complete!",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = exportSuccess ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                videoViewModel.clearExportSuccess()
                                mainViewModel.showToast("Exported to TikTok / Reels / YouTube 🚀")
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InamPrimary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share")
                        }

                        Button(
                            onClick = { videoViewModel.clearExportSuccess() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Done", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoPreviewCanvas(
    isPlaying: Boolean,
    currentPosMs: Long,
    totalDurationMs: Long,
    clips: List<VideoClip>,
    selectedClipIndex: Int,
    subtitles: List<com.example.data.model.VideoSubtitle>,
    onPlayPauseToggle: () -> Unit
) {
    val activeSubtitle = subtitles.find { currentPosMs in it.startMs..it.endMs }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(
                        Color(0xFF3B0764),
                        Color(0xFF1E1B4B),
                        Color(0xFF030712)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Video Visualizer Frame Simulator
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(InamPrimary.copy(alpha = 0.4f), InamAccentPink.copy(alpha = 0.4f))
                        ),
                        CircleShape
                    )
                    .border(2.dp, InamAccentCyan, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Movie,
                    contentDescription = "Preview",
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = clips.getOrNull(selectedClipIndex)?.title ?: "Cinema Scene",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )

            Text(
                text = "${formatTime(currentPosMs)} / ${formatTime(totalDurationMs)}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = InamAccentCyan
            )
        }

        // Active AI Subtitle Overlay
        if (activeSubtitle != null) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.Black.copy(alpha = 0.75f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp, start = 16.dp, end = 16.dp)
            ) {
                Text(
                    text = activeSubtitle.text,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    ),
                    color = activeSubtitle.styleColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        // Play / Pause Floating Overlay Button
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(64.dp)
                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                .clickable { onPlayPauseToggle() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = Color.White,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

@Composable
private fun TimelineScrubberTrack(
    currentPosMs: Long,
    totalDurationMs: Long,
    clips: List<VideoClip>,
    selectedClipIndex: Int,
    selectedMusic: AudioTrackItem?,
    subtitles: List<com.example.data.model.VideoSubtitle>,
    isPlaying: Boolean,
    onSeek: (Long) -> Unit,
    onSelectClip: (Int) -> Unit,
    onPlayPause: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DarkSurface)
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        // Scrubber progress slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onPlayPause,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = InamAccentNeon
                )
            }

            Slider(
                value = currentPosMs.toFloat(),
                onValueChange = { onSeek(it.toLong()) },
                valueRange = 0f..totalDurationMs.toFloat().coerceAtLeast(1f),
                colors = SliderDefaults.colors(
                    thumbColor = InamAccentCyan,
                    activeTrackColor = InamAccentCyan,
                    inactiveTrackColor = DarkCardBorder
                ),
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "${formatTime(currentPosMs)}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        // Track 1: Video Clips Strip
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            itemsIndexed(clips) { index, clip ->
                val isSelected = selectedClipIndex == index
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) InamPrimary else Color(0xFF332A4C),
                    border = androidx.compose.foundation.BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) InamAccentNeon else Color.Transparent
                    ),
                    modifier = Modifier
                        .width(110.dp)
                        .height(44.dp)
                        .clickable { onSelectClip(index) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = clip.title,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${clip.durationMs / 1000}s • ${clip.speed}x",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = InamAccentCyan
                        )
                    }
                }
            }
        }

        // Track 2: Audio Track Strip
        if (selectedMusic != null) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(0xFF0E7490),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .height(26.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Audiotrack,
                        contentDescription = "Music",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "🎵 ${selectedMusic.title} (${selectedMusic.artist})",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoTimelineControls(
    onSplit: () -> Unit,
    onDelete: () -> Unit,
    clipCount: Int
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onSplit,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = InamPrimary),
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Default.CallSplit, contentDescription = "Split")
            Spacer(modifier = Modifier.width(6.dp))
            Text("Split Clip")
        }

        Button(
            onClick = onDelete,
            enabled = clipCount > 1,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7F1D1D)),
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Delete Clip", color = Color.White)
        }
    }
}

@Composable
private fun VideoTrimControls(
    clip: VideoClip?,
    onSplit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Trimming: ${clip?.title ?: "Clip"}",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Duration: ${(clip?.durationMs ?: 0L) / 1000} seconds. Use timeline split marker to cut exact in and out frames.",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF94A3B8)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onSplit,
            colors = ButtonDefaults.buttonColors(containerColor = InamPrimary),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(Icons.Default.ContentCut, contentDescription = "Cut")
            Spacer(modifier = Modifier.width(6.dp))
            Text("Cut at Playhead Position")
        }
    }
}

@Composable
private fun VideoAudioControls(
    viewModel: VideoEditorViewModel,
    selectedMusic: AudioTrackItem?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Soundtrack Library:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(viewModel.availableMusicTracks) { track ->
                val isSelected = selectedMusic?.id == track.id
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) InamPrimary else DarkSurface,
                    modifier = Modifier
                        .clickable { viewModel.setMusic(track) }
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        text = "🎵 ${track.title}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { viewModel.toggleClipMute() },
                colors = ButtonDefaults.buttonColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.VolumeOff, contentDescription = "Mute", tint = InamAccentCyan)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Mute Original", fontSize = 11.sp, color = Color.White)
            }

            Button(
                onClick = { viewModel.setMusic(null) },
                colors = ButtonDefaults.buttonColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("Remove Music", fontSize = 11.sp, color = InamAccentPink)
            }
        }
    }
}

@Composable
private fun VideoSpeedControls(
    currentSpeed: Float,
    onSelectSpeed: (Float) -> Unit
) {
    val speeds = listOf(0.25f, 0.5f, 0.75f, 1.0f, 1.5f, 2.0f, 4.0f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Playback Speed / Slow-Motion:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(speeds) { speed ->
                val isSelected = currentSpeed == speed
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) InamPrimary else DarkSurface,
                    modifier = Modifier.clickable { onSelectSpeed(speed) }
                ) {
                    Text(
                        text = "${speed}x",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoFiltersPanel(
    currentFilter: PhotoFilter,
    onSelectFilter: (PhotoFilter) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(PhotoFilter.values()) { filter ->
            val isSelected = currentFilter == filter
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) InamPrimary else DarkSurface,
                modifier = Modifier
                    .width(95.dp)
                    .height(100.dp)
                    .clickable { onSelectFilter(filter) }
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Filter, contentDescription = filter.displayName, tint = Color.White)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = filter.displayName,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoTransitionsPanel(
    currentTransition: VideoTransition,
    onSelectTransition: (VideoTransition) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(VideoTransition.values()) { transition ->
            val isSelected = currentTransition == transition
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) InamPrimary else DarkSurface,
                modifier = Modifier
                    .width(105.dp)
                    .height(100.dp)
                    .clickable { onSelectTransition(transition) }
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Transform, contentDescription = transition.title, tint = Color.White)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = transition.title,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoAICaptionsPanel(
    isGenerating: Boolean,
    subtitles: List<com.example.data.model.VideoSubtitle>,
    onGenerate: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = onGenerate,
            enabled = !isGenerating,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = InamPrimary),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = "AI Captions")
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (isGenerating) "Transcribing Audio..." else "Generate AI Auto Subtitles")
        }

        Text(
            text = "${subtitles.size} animated subtitle lines active on video timeline.",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF94A3B8)
        )
    }
}

@Composable
private fun VideoExportSettingsPanel(
    viewModel: VideoEditorViewModel,
    onStartExport: () -> Unit
) {
    val res by viewModel.selectedResolution.collectAsState()
    val fps by viewModel.selectedFPS.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Export Preset:", color = Color.White, fontWeight = FontWeight.Bold)
            Text("${res.title} • ${fps.fps} FPS", color = InamAccentNeon, fontWeight = FontWeight.Bold)
        }

        Button(
            onClick = onStartExport,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = InamPrimary),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Download, contentDescription = "Export")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Render & Export Video", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ExportVideoSheet(
    viewModel: VideoEditorViewModel,
    onDismiss: () -> Unit,
    onExport: () -> Unit
) {
    val selectedRes by viewModel.selectedResolution.collectAsState()
    val selectedFps by viewModel.selectedFPS.collectAsState()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = DarkSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, InamPrimary),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Video Export Options",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text("Resolution:", color = Color(0xFF94A3B8), fontSize = 12.sp, modifier = Modifier.align(Alignment.Start))

                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(vertical = 6.dp)
                ) {
                    ExportResolution.values().forEach { res ->
                        val isSelected = selectedRes == res
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) InamPrimary else DarkSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.setResolution(res) }
                        ) {
                            Text(
                                text = res.label,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onExport,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = InamPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Start Fast 4K Render 🚀", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSec = ms / 1000
    val min = totalSec / 60
    val sec = totalSec % 60
    return String.format("%02d:%02d", min, sec)
}
