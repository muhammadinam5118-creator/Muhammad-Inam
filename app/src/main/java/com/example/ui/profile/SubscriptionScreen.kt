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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Hd
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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

@Composable
fun SubscriptionScreen(viewModel: InamViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    var selectedPlan by remember { mutableStateOf(SubscriptionPlan.PRO_ANNUAL) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        InamTopBar(
            title = "INAM AI VIP Pro",
            subtitle = "Unlock Cinema 4K & Unlimited Neural Power",
            onBack = { viewModel.navigateBack() }
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Crown Hero
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(
                                Brush.linearGradient(
                                    listOf(InamAccentAmber, Color(0xFFEA580C))
                                ),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = "VIP",
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Supercharge Your Creativity",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Join thousands of creators producing viral reels & 4K master photos",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Benefits List
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DarkSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BenefitRow("Prism 4K Ultra HD Export & 60 FPS")
                        BenefitRow("Unlimited AI Background Removal & Super Upscaling")
                        BenefitRow("5,000 Monthly AI Generation Credits")
                        BenefitRow("Access all 100+ Pro Video Templates & Music")
                        BenefitRow("No Watermarks & Priority GPU Cloud Queue")
                    }
                }
            }

            // Plan Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Annual Plan
                    PlanCard(
                        title = "Pro Annual (Best Value)",
                        price = "$49.99 / Year",
                        badge = "SAVE 60%",
                        credits = "5,000 AI Credits/Mo",
                        isSelected = selectedPlan == SubscriptionPlan.PRO_ANNUAL,
                        onSelect = { selectedPlan = SubscriptionPlan.PRO_ANNUAL }
                    )

                    // Monthly Plan
                    PlanCard(
                        title = "Pro Monthly",
                        price = "$9.99 / Month",
                        badge = "FLEXIBLE",
                        credits = "500 AI Credits/Mo",
                        isSelected = selectedPlan == SubscriptionPlan.PRO_MONTHLY,
                        onSelect = { selectedPlan = SubscriptionPlan.PRO_MONTHLY }
                    )
                }
            }

            // CTA Button
            item {
                Button(
                    onClick = {
                        viewModel.upgradePlan(selectedPlan)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = InamPrimary),
                    modifier = Modifier
                        .testTag("btn_upgrade_confirm")
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = "Upgrade")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Upgrade to ${selectedPlan.title}",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun BenefitRow(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .background(InamAccentNeon.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Check, contentDescription = "Check", tint = InamAccentNeon, modifier = Modifier.size(14.dp))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = Color.White
        )
    }
}

@Composable
private fun PlanCard(
    title: String,
    price: String,
    badge: String,
    credits: String,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) Color(0xFF2E1065) else DarkSurface,
        border = androidx.compose.foundation.BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) InamAccentNeon else DarkCardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (isSelected) InamAccentNeon else DarkSurfaceVariant
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            ),
                            color = if (isSelected) Color.Black else Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = credits, style = MaterialTheme.typography.bodySmall, color = InamAccentCyan)
            }

            Text(
                text = price,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = if (isSelected) InamAccentNeon else Color.White
            )
        }
    }
}
