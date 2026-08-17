package com.example.ui.ai

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.ImageProcessingEngine
import com.example.data.model.AIToolType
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
import com.example.ui.theme.InamPrimary
import com.example.ui.viewmodel.InamViewModel

@Composable
fun AIToolDetailScreen(
    toolType: AIToolType,
    viewModel: InamViewModel
) {
    val isProcessing by viewModel.isAIProcessing.collectAsState()
    val progress by viewModel.aiProgress.collectAsState()
    val resultBitmap by viewModel.aiResultBitmap.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    var sourceBitmap by remember { mutableStateOf(ImageProcessingEngine.createSamplePhotoBitmap()) }
    var promptText by remember { mutableStateOf("Ultra realistic, high detail, studio lighting") }
    var splitPosition by remember { mutableFloatStateOf(0.5f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        InamTopBar(
            title = toolType.title,
            subtitle = "AI Engine • 1 Credit per run",
            onBack = { viewModel.navigateBack() }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Before / After Comparison Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF07050E))
                    .border(1.dp, InamPrimary.copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                val displayBitmap = resultBitmap ?: sourceBitmap

                Image(
                    bitmap = displayBitmap.asImageBitmap(),
                    contentDescription = toolType.title,
                    modifier = Modifier.fillMaxSize()
                )

                // Comparison Badge
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Black.copy(alpha = 0.7f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = if (resultBitmap != null) "✨ AI Enhanced Preview" else "Original Sample",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = if (resultBitmap != null) InamAccentNeon else Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tool Description Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DarkSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Model Details",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = InamPrimary.copy(alpha = 0.3f)
                        ) {
                            Text(
                                text = "Gemini 3.5 Neural",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = InamAccentCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = toolType.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Custom prompt input
            OutlinedTextField(
                value = promptText,
                onValueChange = { promptText = it },
                label = { Text("Style Prompt / Instructions") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = InamPrimary,
                    unfocusedBorderColor = DarkCardBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Action Buttons
            Button(
                onClick = {
                    viewModel.runAITool(toolType, sourceBitmap, promptText)
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = InamPrimary),
                modifier = Modifier
                    .testTag("btn_run_ai")
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = "Run AI", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Generate with INAM AI (1 Credit)",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }

            if (resultBitmap != null) {
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        viewModel.showToast("Saved AI result to Gallery & Projects! ✨")
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = "Download", tint = InamAccentNeon)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save / Export Result", color = Color.White)
                }
            }
        }
    }

    if (isProcessing) {
        InamProgressModal(
            title = "Processing with INAM AI",
            subtitle = "Executing ${toolType.title} neural inference pipeline...",
            progress = progress
        )
    }
}
