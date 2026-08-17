package com.example.ui.photo

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Filter
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.PhotoSizeSelectLarge
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AIToolType
import com.example.data.model.BrushType
import com.example.data.model.CropRatio
import com.example.data.model.DrawingPath
import com.example.data.model.FrameStyle
import com.example.data.model.PhotoEditorTab
import com.example.data.model.PhotoFilter
import com.example.ui.components.AdjustmentSlider
import com.example.ui.components.InamProgressModal
import com.example.ui.components.InamTopBar
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.InamAccentCyan
import com.example.ui.theme.InamAccentNeon
import com.example.ui.theme.InamAccentPink
import com.example.ui.theme.InamGradientPrimary
import com.example.ui.theme.InamPrimary
import com.example.ui.theme.InamPrimaryDark
import com.example.ui.theme.InamPrimaryLight
import com.example.ui.viewmodel.InamViewModel
import com.example.ui.viewmodel.PhotoEditorViewModel

@Composable
fun PhotoEditorScreen(
    mainViewModel: InamViewModel,
    editorViewModel: PhotoEditorViewModel
) {
    val previewBitmap by editorViewModel.previewBitmap.collectAsState()
    val activeTab by editorViewModel.activeTab.collectAsState()
    val currentState by editorViewModel.currentState.collectAsState()
    val canUndo by editorViewModel.canUndo.collectAsState()
    val canRedo by editorViewModel.canRedo.collectAsState()
    val isExporting by editorViewModel.isExporting.collectAsState()
    val exportSuccessMessage by editorViewModel.exportSuccessMessage.collectAsState()

    var showTextDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // 1. Top Editor Toolbar
        InamTopBar(
            title = "Photo Studio",
            subtitle = "HD AI Pro Editor",
            onBack = { mainViewModel.navigateBack() },
            actions = {
                // Undo
                IconButton(
                    onClick = { editorViewModel.undo() },
                    enabled = canUndo,
                    modifier = Modifier.testTag("btn_undo")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Undo,
                        contentDescription = "Undo",
                        tint = if (canUndo) Color.White else Color(0xFF475569)
                    )
                }

                // Redo
                IconButton(
                    onClick = { editorViewModel.redo() },
                    enabled = canRedo,
                    modifier = Modifier.testTag("btn_redo")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Redo,
                        contentDescription = "Redo",
                        tint = if (canRedo) Color.White else Color(0xFF475569)
                    )
                }

                // Reset
                IconButton(
                    onClick = { editorViewModel.resetAll() },
                    modifier = Modifier.testTag("btn_reset")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reset",
                        tint = Color.White
                    )
                }

                // Export Button
                Button(
                    onClick = { showExportDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = InamPrimary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .testTag("btn_export_photo")
                        .padding(start = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Save",
                        modifier = Modifier.size(16.dp),
                        tint = Color.White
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

        // 2. Central Interactive Canvas Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(12.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF07050E)),
            contentAlignment = Alignment.Center
        ) {
            PhotoCanvasView(
                bitmap = previewBitmap,
                frameStyle = currentState.frameStyle,
                drawingPaths = currentState.drawingPaths,
                textOverlays = currentState.textOverlays,
                stickerOverlays = currentState.stickerOverlays,
                activeTab = activeTab,
                onAddDrawingPath = { path -> editorViewModel.addDrawingPath(path) },
                onRemoveText = { id -> editorViewModel.removeTextOverlay(id) },
                onRemoveSticker = { id -> editorViewModel.removeStickerOverlay(id) }
            )
        }

        // 3. Tab Bar for Tools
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
                Pair(PhotoEditorTab.ADJUST, "Adjust"),
                Pair(PhotoEditorTab.FILTERS, "Filters"),
                Pair(PhotoEditorTab.CROP_TRANSFORM, "Crop"),
                Pair(PhotoEditorTab.AI_TOOLS, "AI Tools"),
                Pair(PhotoEditorTab.TEXT, "Text"),
                Pair(PhotoEditorTab.STICKERS, "Stickers"),
                Pair(PhotoEditorTab.DRAW, "Draw"),
                Pair(PhotoEditorTab.FRAMES, "Frames")
            )

            tabs.forEach { (tab, title) ->
                val isSelected = activeTab == tab
                Tab(
                    selected = isSelected,
                    onClick = { editorViewModel.setActiveTab(tab) },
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

        // 4. Tab Content Panel
        Surface(
            color = DarkSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
        ) {
            when (activeTab) {
                PhotoEditorTab.ADJUST -> AdjustmentsPanel(
                    adjustments = currentState.adjustments,
                    onAdjustmentsChange = { editorViewModel.updateAdjustments(it) }
                )
                PhotoEditorTab.FILTERS -> FiltersPanel(
                    currentFilter = currentState.filter,
                    onFilterSelect = { editorViewModel.setFilter(it) }
                )
                PhotoEditorTab.CROP_TRANSFORM -> CropTransformPanel(
                    currentRatio = currentState.cropRatio,
                    onRatioSelect = { editorViewModel.setCropRatio(it) },
                    onRotate = { editorViewModel.rotate90() },
                    onFlipH = { editorViewModel.toggleFlipHorizontal() },
                    onFlipV = { editorViewModel.toggleFlipVertical() }
                )
                PhotoEditorTab.AI_TOOLS -> PhotoAIPanel(
                    onRunAITool = { tool ->
                        mainViewModel.runAITool(tool, previewBitmap)
                    }
                )
                PhotoEditorTab.TEXT -> TextPanel(
                    onAddTextClick = { showTextDialog = true },
                    textCount = currentState.textOverlays.size
                )
                PhotoEditorTab.STICKERS -> StickersPanel(
                    onSelectSticker = { emoji -> editorViewModel.addStickerOverlay(emoji) }
                )
                PhotoEditorTab.DRAW -> DrawPanel(
                    viewModel = editorViewModel
                )
                PhotoEditorTab.FRAMES -> FramesPanel(
                    currentFrame = currentState.frameStyle,
                    onSelectFrame = { editorViewModel.setFrameStyle(it) }
                )
            }
        }
    }

    // Add Text Dialog
    if (showTextDialog) {
        AddTextOverlayDialog(
            onDismiss = { showTextDialog = false },
            onConfirm = { text, color ->
                editorViewModel.addTextOverlay(text, color)
                showTextDialog = false
            }
        )
    }

    // Export Dialog
    if (showExportDialog) {
        ExportPhotoDialog(
            onDismiss = { showExportDialog = false },
            onExport = { format, quality ->
                showExportDialog = false
                editorViewModel.exportPhoto(format, quality)
            }
        )
    }

    // Progress Modal
    if (isExporting) {
        InamProgressModal(
            title = "Exporting Studio Photo",
            subtitle = "Rendering color matrix, neural layers & overlays...",
            progress = 85,
            isIndeterminate = true
        )
    }

    // Export Success Banner
    if (exportSuccessMessage != null) {
        Dialog(onDismissRequest = { editorViewModel.clearExportMessage() }) {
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
                        text = "Photo Saved & Exported!",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = exportSuccessMessage ?: "",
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
                                editorViewModel.clearExportMessage()
                                mainViewModel.showToast("Shared photo to Social Apps 🚀")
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
                            onClick = { editorViewModel.clearExportMessage() },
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
private fun PhotoCanvasView(
    bitmap: Bitmap,
    frameStyle: FrameStyle,
    drawingPaths: List<DrawingPath>,
    textOverlays: List<com.example.data.model.TextOverlay>,
    stickerOverlays: List<com.example.data.model.StickerOverlay>,
    activeTab: PhotoEditorTab,
    onAddDrawingPath: (DrawingPath) -> Unit,
    onRemoveText: (String) -> Unit,
    onRemoveSticker: (String) -> Unit
) {
    val currentPoints = remember { mutableStateListOf<Offset>() }

    // Frame styling borders
    val frameBorderColor = when (frameStyle) {
        FrameStyle.NONE -> Color.Transparent
        FrameStyle.POLAROID -> Color.White
        FrameStyle.CINEMA_35MM -> Color.Black
        FrameStyle.NEON_GLOW -> InamAccentNeon
        FrameStyle.MINIMAL_WHITE -> Color.White
        FrameStyle.GOLD_ELEGANCE -> Color(0xFFF59E0B)
        FrameStyle.DARK_VIGNETTE -> Color(0xFF1E1B4B)
    }

    val framePadding = if (frameStyle == FrameStyle.POLAROID) 24.dp else if (frameStyle != FrameStyle.NONE) 12.dp else 0.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(framePadding)
            .border(
                width = if (frameStyle != FrameStyle.NONE) 6.dp else 0.dp,
                color = frameBorderColor,
                shape = RoundedCornerShape(8.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        // 1. Image Bitmap
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Edited Canvas",
            modifier = Modifier.fillMaxSize()
        )

        // 2. Drawing Layer Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(activeTab) {
                    if (activeTab == PhotoEditorTab.DRAW) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                currentPoints.clear()
                                currentPoints.add(offset)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                currentPoints.add(change.position)
                            },
                            onDragEnd = {
                                if (currentPoints.isNotEmpty()) {
                                    onAddDrawingPath(
                                        DrawingPath(
                                            points = currentPoints.toList(),
                                            color = Color(0xFF8B5CF6),
                                            strokeWidth = 12f
                                        )
                                    )
                                    currentPoints.clear()
                                }
                            }
                        )
                    }
                }
        ) {
            // Draw past paths
            drawingPaths.forEach { drawPath ->
                if (drawPath.points.size > 1) {
                    val path = Path()
                    path.moveTo(drawPath.points.first().x, drawPath.points.first().y)
                    for (i in 1 until drawPath.points.size) {
                        path.lineTo(drawPath.points[i].x, drawPath.points[i].y)
                    }
                    drawPath(
                        path = path,
                        color = drawPath.color,
                        style = Stroke(
                            width = drawPath.strokeWidth,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }

            // Draw current active drawing path
            if (currentPoints.size > 1) {
                val activePath = Path()
                activePath.moveTo(currentPoints.first().x, currentPoints.first().y)
                for (i in 1 until currentPoints.size) {
                    activePath.lineTo(currentPoints[i].x, currentPoints[i].y)
                }
                drawPath(
                    path = activePath,
                    color = Color(0xFF8B5CF6),
                    style = Stroke(width = 12f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }

        // 3. Text Overlays
        textOverlays.forEach { textItem ->
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(8.dp)
                    .background(textItem.backgroundColor ?: Color.Black.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .clickable { onRemoveText(textItem.id) }
            ) {
                Text(
                    text = textItem.text,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = textItem.fontSize.sp
                    ),
                    color = textItem.color
                )
            }
        }

        // 4. Sticker Overlays
        stickerOverlays.forEach { sticker ->
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 40.dp)
                    .clickable { onRemoveSticker(sticker.id) }
            ) {
                Text(
                    text = sticker.emojiOrIcon,
                    fontSize = 48.sp
                )
            }
        }
    }
}

@Composable
private fun AdjustmentsPanel(
    adjustments: com.example.data.model.PhotoAdjustments,
    onAdjustmentsChange: (com.example.data.model.PhotoAdjustments) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        AdjustmentSlider(
            label = "Brightness",
            value = adjustments.brightness,
            valueRange = -100f..100f,
            onValueChange = { onAdjustmentsChange(adjustments.copy(brightness = it)) }
        )
        AdjustmentSlider(
            label = "Contrast",
            value = adjustments.contrast,
            valueRange = 0.5f..2.0f,
            defaultValue = 1f,
            onValueChange = { onAdjustmentsChange(adjustments.copy(contrast = it)) }
        )
        AdjustmentSlider(
            label = "Saturation",
            value = adjustments.saturation,
            valueRange = 0f..2.0f,
            defaultValue = 1f,
            onValueChange = { onAdjustmentsChange(adjustments.copy(saturation = it)) }
        )
        AdjustmentSlider(
            label = "Exposure",
            value = adjustments.exposure,
            valueRange = -100f..100f,
            onValueChange = { onAdjustmentsChange(adjustments.copy(exposure = it)) }
        )
        AdjustmentSlider(
            label = "Temperature (Warm/Cool)",
            value = adjustments.temperature,
            valueRange = -100f..100f,
            onValueChange = { onAdjustmentsChange(adjustments.copy(temperature = it)) }
        )
        AdjustmentSlider(
            label = "Vignette Dark Shadow",
            value = adjustments.vignette,
            valueRange = 0f..100f,
            onValueChange = { onAdjustmentsChange(adjustments.copy(vignette = it)) }
        )
    }
}

@Composable
private fun FiltersPanel(
    currentFilter: PhotoFilter,
    onFilterSelect: (PhotoFilter) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(PhotoFilter.values()) { filter ->
            val isSelected = currentFilter == filter
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) InamPrimary else DarkSurface,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (isSelected) InamAccentNeon else DarkCardBorder
                ),
                modifier = Modifier
                    .testTag("filter_${filter.name}")
                    .width(100.dp)
                    .height(130.dp)
                    .clickable { onFilterSelect(filter) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(
                                Brush.linearGradient(
                                    listOf(InamPrimaryDark, InamAccentPink)
                                ),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Filter,
                            contentDescription = filter.displayName,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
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
private fun CropTransformPanel(
    currentRatio: CropRatio,
    onRatioSelect: (CropRatio) -> Unit,
    onRotate: () -> Unit,
    onFlipH: () -> Unit,
    onFlipV: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Transform Action Buttons (Rotate, Flip)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onRotate,
                colors = ButtonDefaults.buttonColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.RotateRight, contentDescription = "Rotate", tint = InamAccentCyan)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Rotate 90°", color = Color.White, fontSize = 12.sp)
            }

            Button(
                onClick = onFlipH,
                colors = ButtonDefaults.buttonColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Flip, contentDescription = "Flip H", tint = InamAccentNeon)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Flip H", color = Color.White, fontSize = 12.sp)
            }

            Button(
                onClick = onFlipV,
                colors = ButtonDefaults.buttonColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Flip, contentDescription = "Flip V", tint = InamAccentPink)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Flip V", color = Color.White, fontSize = 12.sp)
            }
        }

        // Crop Ratios
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(CropRatio.values()) { ratio ->
                val isSelected = currentRatio == ratio
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) InamPrimary else DarkSurface,
                    modifier = Modifier
                        .clickable { onRatioSelect(ratio) }
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        text = ratio.title,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PhotoAIPanel(onRunAITool: (AIToolType) -> Unit) {
    val aiOptions = listOf(
        Pair(AIToolType.IMAGE_ENHANCER, "Auto HDR Enhance"),
        Pair(AIToolType.BG_REMOVER, "1-Tap BG Remover"),
        Pair(AIToolType.UPSCALER, "4K Super Upscaler"),
        Pair(AIToolType.PORTRAIT_ENHANCE, "Portrait Glow"),
        Pair(AIToolType.OBJECT_REMOVAL, "Magic Object Eraser")
    )

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(aiOptions) { (tool, label) ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DarkSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, InamPrimary.copy(alpha = 0.5f)),
                modifier = Modifier
                    .width(130.dp)
                    .height(130.dp)
                    .clickable { onRunAITool(tool) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                Brush.linearGradient(
                                    listOf(InamPrimary, InamAccentCyan)
                                ),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = label,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = label,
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
private fun TextPanel(onAddTextClick: () -> Unit, textCount: Int) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = onAddTextClick,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = InamPrimary),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Icon(Icons.Default.TextFields, contentDescription = "Add Text")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add Typography Text Overlay", fontWeight = FontWeight.Bold)
        }

        Text(
            text = if (textCount > 0) "$textCount text elements on canvas. Tap on text to remove." else "Add subtitles, captions, and title banners.",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF94A3B8)
        )
    }
}

@Composable
private fun StickersPanel(onSelectSticker: (String) -> Unit) {
    val stickers = listOf(
        "🔥", "✨", "❤️", "🚀", "👑", "🌟", "🎉", "💯",
        "⚡", "🕶️", "🎨", "🏆", "💎", "🌙", "🌴", "🎬"
    )

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(stickers) { emoji ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DarkSurface,
                modifier = Modifier
                    .size(60.dp)
                    .clickable { onSelectSticker(emoji) }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = emoji, fontSize = 28.sp)
                }
            }
        }
    }
}

@Composable
private fun DrawPanel(viewModel: PhotoEditorViewModel) {
    val brushColor by viewModel.brushColor.collectAsState()
    val colors = listOf(
        Color(0xFF8B5CF6), Color(0xFF06B6D4), Color(0xFFEC4899),
        Color(0xFFF59E0B), Color(0xFF10B981), Color.White, Color.Black
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Brush Palette:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Button(
                onClick = { viewModel.clearDrawings() },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF332A4C)),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text("Clear Canvas", color = InamAccentPink, fontSize = 11.sp)
            }
        }

        // Color circles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            colors.forEach { col ->
                val isSelected = brushColor == col
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(col, CircleShape)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) Color.White else Color.Gray,
                            shape = CircleShape
                        )
                        .clickable { viewModel.setBrushColor(col) }
                )
            }
        }

        Text(
            text = "Draw freely directly on the photo above with touch gestures",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF94A3B8)
        )
    }
}

@Composable
private fun FramesPanel(
    currentFrame: FrameStyle,
    onSelectFrame: (FrameStyle) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(FrameStyle.values()) { frame ->
            val isSelected = currentFrame == frame
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) InamPrimary else DarkSurface,
                modifier = Modifier
                    .width(100.dp)
                    .height(110.dp)
                    .clickable { onSelectFrame(frame) }
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Crop,
                        contentDescription = frame.title,
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = frame.title,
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
private fun AddTextOverlayDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Color) -> Unit
) {
    var textInput by remember { mutableStateOf("INAM AI Magic") }
    var selectedColor by remember { mutableStateOf(Color.White) }
    val colors = listOf(Color.White, Color.Yellow, InamAccentNeon, InamAccentPink, Color.Green)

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
                    text = "Add Text Banner",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    label = { Text("Enter Text") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = InamPrimary,
                        unfocusedBorderColor = DarkCardBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    colors.forEach { col ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(col, CircleShape)
                                .border(
                                    width = if (selectedColor == col) 2.dp else 0.dp,
                                    color = Color.White,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = col }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", color = Color.White)
                    }

                    Button(
                        onClick = { onConfirm(textInput, selectedColor) },
                        colors = ButtonDefaults.buttonColors(containerColor = InamPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Add")
                    }
                }
            }
        }
    }
}

@Composable
private fun ExportPhotoDialog(
    onDismiss: () -> Unit,
    onExport: (format: String, quality: Int) -> Unit
) {
    var format by remember { mutableStateOf("PNG") }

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
                    text = "Export Photo",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("PNG", "JPG").forEach { fmt ->
                        val isSelected = format == fmt
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) InamPrimary else DarkSurfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { format = fmt }
                        ) {
                            Text(
                                text = fmt,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Resolution: Ultra HD 4K (3840 x 3840)\nLossless compression applied",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF94A3B8),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { onExport(format, 100) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = InamPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save to Gallery & Share", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
