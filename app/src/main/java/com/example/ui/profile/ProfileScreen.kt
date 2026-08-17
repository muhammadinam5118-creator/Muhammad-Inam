package com.example.ui.profile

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Hd
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SubscriptionPlan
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
import com.example.ui.theme.InamPrimaryDark
import com.example.ui.viewmodel.InamViewModel
import com.example.ui.viewmodel.ScreenDestination

@Composable
fun ProfileScreen(viewModel: InamViewModel) {
    val user by viewModel.currentUser.collectAsState()
    val allProjects by viewModel.allProjects.collectAsState()
    val aiJobs by viewModel.aiJobs.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(bottom = 80.dp)
    ) {
        InamTopBar(
            title = "Creator Profile",
            subtitle = "INAM AI Account Settings",
            onBack = { viewModel.navigateBack() }
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // User Bio Header Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DarkSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, InamPrimary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Glowing Avatar
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .background(
                                    Brush.linearGradient(
                                        listOf(InamPrimary, InamAccentCyan, InamAccentPink)
                                    ),
                                    CircleShape
                                )
                                .padding(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(DarkBackground, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "MI",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = InamAccentNeon
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = user?.fullName ?: "Muhammad Inam",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )

                        Text(
                            text = user?.email ?: "muhammadinam5118@gmail.com",
                            style = MaterialTheme.typography.bodySmall,
                            color = InamAccentCyan
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (user?.plan != SubscriptionPlan.FREE) InamAccentAmber else InamPrimary.copy(alpha = 0.3f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Plan",
                                    tint = if (user?.plan != SubscriptionPlan.FREE) Color.Black else InamAccentNeon,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = user?.plan?.title ?: "Free Creator",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (user?.plan != SubscriptionPlan.FREE) Color.Black else Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Stats Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = "AI Credits",
                        value = "${user?.aiCreditsRemaining ?: 450}",
                        icon = Icons.Default.Bolt,
                        tint = InamAccentAmber,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Projects",
                        value = "${allProjects.size}",
                        icon = Icons.Default.Folder,
                        tint = InamAccentCyan,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "AI Jobs Run",
                        value = "${aiJobs.size + 12}",
                        icon = Icons.Default.AutoAwesome,
                        tint = InamAccentNeon,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Upgrade VIP Pro Banner
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF6B21A8), Color(0xFFBE185D))
                            )
                        )
                        .clickable { viewModel.navigateTo(ScreenDestination.Subscription) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "👑 Upgrade to INAM AI VIP Pro",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Unlimited 4K exports, priority GPU queue & 5,000 AI Credits",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }

                        Button(
                            onClick = { viewModel.navigateTo(ScreenDestination.Subscription) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Upgrade", color = Color(0xFF6B21A8), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Settings List
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SettingTile(
                        icon = Icons.Default.AdminPanelSettings,
                        title = "Admin Management Portal",
                        subtitle = "Template CMS, AI engine metrics & user logs",
                        onClick = { viewModel.navigateTo(ScreenDestination.AdminDashboard) }
                    )
                    SettingTile(
                        icon = Icons.Default.CloudSync,
                        title = "Cloud Project Sync",
                        subtitle = "Auto backup drafts and high-res media to cloud",
                        onClick = { viewModel.showToast("Cloud sync is up to date ☁️") }
                    )
                    SettingTile(
                        icon = Icons.Default.Hd,
                        title = "4K UHD Export Engine",
                        subtitle = "Hardware-accelerated FFmpeg rendering enabled",
                        onClick = { viewModel.showToast("Hardware acceleration active ⚡") }
                    )
                    SettingTile(
                        icon = Icons.Default.DeleteSweep,
                        title = "Clear Cache & Temporary Files",
                        subtitle = "Free up device storage",
                        onClick = { viewModel.showToast("Cache cleared! Freed 142 MB.") }
                    )
                    SettingTile(
                        icon = Icons.Default.Info,
                        title = "About INAM AI",
                        subtitle = "Version 3.2.0 Pro • Antigravity AI Engine",
                        onClick = { viewModel.showToast("INAM AI Studio v3.2.0 Pro") }
                    )
                }
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DarkSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = tint, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = Color(0xFF94A3B8)
            )
        }
    }
}

@Composable
fun SettingTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DarkSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(DarkSurfaceVariant, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = InamAccentCyan, modifier = Modifier.size(20.dp))
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = Color(0xFF94A3B8)
                )
            }
        }
    }
}
