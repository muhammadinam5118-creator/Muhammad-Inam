package com.example.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Hd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AIToolType
import com.example.data.model.ProjectEntity
import com.example.data.model.ProjectType
import com.example.data.model.TemplateEntity
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceNav
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.DarkTextSecondary
import com.example.ui.theme.DarkTextTertiary
import com.example.ui.theme.InamAccentAmber
import com.example.ui.theme.InamAccentCyan
import com.example.ui.theme.InamAccentNeon
import com.example.ui.theme.InamAccentOrange
import com.example.ui.theme.InamAccentPink
import com.example.ui.theme.InamGradientCard
import com.example.ui.theme.InamGradientPrimary
import com.example.ui.theme.InamGradientPurplePink
import com.example.ui.theme.InamPrimary
import com.example.ui.theme.InamPrimaryDark
import com.example.ui.theme.InamPrimaryLight
import com.example.ui.viewmodel.InamViewModel
import com.example.ui.viewmodel.ScreenDestination

@Composable
fun HomeScreen(viewModel: InamViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allProjects by viewModel.allProjects.collectAsState()
    val templates by viewModel.templates.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(bottom = 80.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        // 1. Header & Welcome
        item {
            HeaderSection(
                userName = currentUser?.fullName ?: "Creator",
                credits = currentUser?.aiCreditsRemaining ?: 450,
                onSubscriptionClick = { viewModel.navigateTo(ScreenDestination.Subscription) },
                onProfileClick = { viewModel.navigateTo(ScreenDestination.Profile) }
            )
        }

        // 2. Primary Action Hero & Cards
        item {
            MainActionCards(
                onCreatePhoto = { viewModel.navigateTo(ScreenDestination.PhotoEditor) },
                onCreateVideo = { viewModel.navigateTo(ScreenDestination.VideoEditor) },
                onAITools = { viewModel.navigateTo(ScreenDestination.AITools) }
            )
        }

        // 3. AI Magic Quick Tools Grid
        item {
            SectionHeader(
                title = "AI Neural Studio",
                subtitle = "State-of-the-art Generative & Neural Cutouts",
                actionText = "See All",
                onActionClick = { viewModel.navigateTo(ScreenDestination.AITools) }
            )
            AIToolsQuickGrid(
                onToolClick = { tool ->
                    viewModel.navigateTo(ScreenDestination.AIToolDetail(tool))
                }
            )
        }

        // 4. Recent Projects Carousel
        if (allProjects.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Recent Projects",
                    subtitle = "Continue your creative drafts",
                    actionText = "View All",
                    onActionClick = { viewModel.navigateTo(ScreenDestination.Projects) }
                )
                RecentProjectsRow(
                    projects = allProjects,
                    onOpenProject = { proj ->
                        if (proj.type == ProjectType.PHOTO) {
                            viewModel.navigateTo(ScreenDestination.PhotoEditor)
                        } else {
                            viewModel.navigateTo(ScreenDestination.VideoEditor)
                        }
                    }
                )
            }
        }

        // 5. Popular Templates Carousel
        item {
            SectionHeader(
                title = "Trending Templates",
                subtitle = "Viral Reels, TikTok & Cinematic presets",
                actionText = "Explore",
                onActionClick = { viewModel.navigateTo(ScreenDestination.Templates) }
            )
            TemplatesQuickRow(
                templates = templates.take(6),
                onSelectTemplate = { tpl -> viewModel.selectTemplate(tpl) }
            )
        }

        // 6. Quick Utility Tools
        item {
            SectionHeader(
                title = "Quick Utilities",
                subtitle = "Fast single-purpose media processors"
            )
            QuickUtilitiesGrid(
                onPhotoEditor = { viewModel.navigateTo(ScreenDestination.PhotoEditor) },
                onVideoEditor = { viewModel.navigateTo(ScreenDestination.VideoEditor) },
                onAITools = { viewModel.navigateTo(ScreenDestination.AITools) }
            )
        }
    }
}

@Composable
private fun HeaderSection(
    userName: String,
    credits: Int,
    onSubscriptionClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "GOOD MORNING",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        letterSpacing = 1.8.sp
                    ),
                    color = DarkTextTertiary
                )
                Text(
                    text = "INAM AI",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 26.sp,
                        letterSpacing = (-0.5).sp
                    ),
                    color = DarkTextPrimary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // AI Credits Pill
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DarkSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                    modifier = Modifier
                        .testTag("btn_credits")
                        .clickable { onSubscriptionClick() }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "Credits",
                            tint = InamAccentAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$credits",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = DarkTextPrimary
                        )
                    }
                }

                // Profile Avatar Button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(DarkSurface, CircleShape)
                        .border(1.dp, DarkCardBorder, CircleShape)
                        .clickable { onProfileClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = DarkTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MainActionCards(
    onCreatePhoto: () -> Unit,
    onCreateVideo: () -> Unit,
    onAITools: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Card: New Video Project
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = DarkSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
            modifier = Modifier
                .testTag("btn_create_video")
                .fillMaxWidth()
                .height(130.dp)
                .clickable { onCreateVideo() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(DarkSurfaceVariant, RoundedCornerShape(16.dp))
                            .border(1.dp, DarkCardBorder, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Movie,
                            contentDescription = "Video Project",
                            tint = DarkTextPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "New Video Project",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                letterSpacing = (-0.3).sp
                            ),
                            color = DarkTextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "4K, 60FPS Support",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                            color = DarkTextSecondary
                        )
                    }
                }

                // Plus Action Button
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(InamPrimary, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Create",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Sub Actions: Photo Editor & AI Tools side by side
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Photo Editor Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = DarkSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier
                    .testTag("btn_create_photo")
                    .weight(1f)
                    .height(115.dp)
                    .clickable { onCreatePhoto() }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(DarkSurfaceVariant, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Photo,
                            contentDescription = "Photo Editor",
                            tint = DarkTextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Photo Editor",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                            color = DarkTextPrimary
                        )
                        Text(
                            text = "RAW & Filters",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = DarkTextSecondary
                        )
                    }
                }
            }

            // AI Tools Card (Brand Royal Purple Accent)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = InamPrimary,
                modifier = Modifier
                    .testTag("btn_home_ai_tools")
                    .weight(1f)
                    .height(115.dp)
                    .clickable { onAITools() }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI Tools",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "AI Tools",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "Enhance & BG",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    letterSpacing = (-0.3).sp
                ),
                color = DarkTextPrimary
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = DarkTextSecondary
                )
            }
        }

        if (actionText != null && onActionClick != null) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = InamPrimary,
                modifier = Modifier
                    .clickable { onActionClick() }
                    .padding(vertical = 4.dp, horizontal = 4.dp)
            )
        }
    }
}

@Composable
private fun AIToolsQuickGrid(onToolClick: (AIToolType) -> Unit) {
    val quickTools = listOf(
        AIToolType.BG_REMOVER,
        AIToolType.IMAGE_ENHANCER,
        AIToolType.UPSCALER,
        AIToolType.OBJECT_REMOVAL,
        AIToolType.PORTRAIT_ENHANCE,
        AIToolType.AUTO_SUBTITLES
    )

    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(top = 6.dp)
    ) {
        items(quickTools) { tool ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DarkSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier
                    .testTag("tool_card_${tool.name}")
                    .width(155.dp)
                    .height(135.dp)
                    .clickable { onToolClick(tool) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(
                                InamPrimary.copy(alpha = 0.15f),
                                RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = tool.title,
                            tint = InamPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column {
                        Text(
                            text = tool.title,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            ),
                            color = DarkTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tool.description,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = DarkTextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentProjectsRow(
    projects: List<ProjectEntity>,
    onOpenProject: (ProjectEntity) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(top = 6.dp)
    ) {
        items(projects) { proj ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DarkSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier
                    .testTag("project_item_${proj.id}")
                    .width(160.dp)
                    .height(140.dp)
                    .clickable { onOpenProject(proj) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (proj.type == ProjectType.PHOTO) InamPrimary.copy(alpha = 0.2f) else InamAccentOrange.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = proj.type.name,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp
                                ),
                                color = if (proj.type == ProjectType.PHOTO) InamPrimaryLight else InamAccentOrange,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Text(
                            text = proj.aspectRatio,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = DarkTextTertiary
                        )
                    }

                    Column {
                        Text(
                            text = proj.title,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = DarkTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Filter: ${proj.filterName ?: "Original"}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = InamPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TemplatesQuickRow(
    templates: List<TemplateEntity>,
    onSelectTemplate: (TemplateEntity) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(top = 6.dp)
    ) {
        items(templates) { tpl ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DarkSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier
                    .testTag("template_card_${tpl.id}")
                    .width(170.dp)
                    .height(180.dp)
                    .clickable { onSelectTemplate(tpl) }
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(95.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        InamPrimaryDark,
                                        Color(0xFF1E1B2E)
                                    )
                                )
                            )
                            .padding(8.dp)
                    ) {
                        if (tpl.isPro) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = InamAccentAmber,
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Text(
                                    text = "PRO",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
                                    ),
                                    color = Color.Black,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = "${tpl.durationSeconds}s • ${tpl.aspectRatio}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            ),
                            color = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.align(Alignment.BottomStart)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    ) {
                        Text(
                            text = tpl.title,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = DarkTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "🎵 ${tpl.musicTitle}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = InamPrimaryLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickUtilitiesGrid(
    onPhotoEditor: () -> Unit,
    onVideoEditor: () -> Unit,
    onAITools: () -> Unit
) {
    val utils = listOf(
        Triple("Crop & Aspect", Icons.Default.Crop, onPhotoEditor),
        Triple("Speed Ramp", Icons.Default.Speed, onVideoEditor),
        Triple("Speech-to-Text", Icons.Default.Mic, onAITools),
        Triple("Portrait Retouch", Icons.Default.Face, onAITools)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        utils.forEach { (name, icon, onClick) ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = DarkSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onClick() }
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = name,
                        tint = InamPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = name,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = DarkTextPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

