package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.RiskChip
import com.example.ui.navigation.Screen
import com.example.ui.theme.DangerousRed
import com.example.ui.theme.DangerousRedBg
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SafeGreenBg
import com.example.ui.theme.SafeGreenText
import com.example.ui.theme.ShieldBluePrimary
import com.example.ui.theme.ShieldBorderLight
import com.example.ui.theme.ShieldNavyDark
import com.example.ui.theme.ShieldSlateSubtle
import com.example.ui.viewmodel.MainViewModel

data class QuickToolItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String,
    val badgeColor: Color,
    val isPrimaryAccent: Boolean = false
)

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit
) {
    val isSeniorMode by viewModel.isSeniorMode.collectAsState()
    val scanHistory by viewModel.scanHistory.collectAsState()
    val blockedCount by viewModel.blockedCount.collectAsState()

    val quickTools = listOf(
        QuickToolItem("Scan Link", "Verify URL safety", Icons.Default.Link, Screen.LinkScanner.route, ShieldBluePrimary, isPrimaryAccent = true),
        QuickToolItem("Screenshot", "Analyze chat text", Icons.Default.Image, Screen.ScreenshotAnalyzer.route, Color(0xFFF59E0B)),
        QuickToolItem("UPI Check", "Verify payment ID", Icons.Default.Payment, Screen.UpiScanner.route, SafeGreen),
        QuickToolItem("SMS Scan", "Detect fraud SMS", Icons.Default.Message, Screen.SmsScanner.route, ShieldBluePrimary),
        QuickToolItem("Call Guard", "Spam & scam alert", Icons.Default.Phone, Screen.CallProtection.route, Color(0xFF38BDF8)),
        QuickToolItem("QR Safety", "Scan payment QR", Icons.Default.QrCode, Screen.QrScanner.route, Color(0xFFA855F7)),
        QuickToolItem("AI Assistant", "Ask ScamShield", Icons.Default.SmartToy, Screen.AiChat.route, ShieldBluePrimary),
        QuickToolItem("Scam Hub", "Regional news", Icons.Default.MenuBook, Screen.KnowledgeHub.route, Color(0xFF0EA5E9)),
        QuickToolItem("Community", "Search reported", Icons.Default.Group, Screen.CommunityDb.route, Color(0xFF6366F1))
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Professional Polish Hero Safety Score Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hero_status_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, ShieldBorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Safety Score",
                                fontSize = if (isSeniorMode) 16.sp else 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF64748B)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "98",
                                    fontSize = if (isSeniorMode) 44.sp else 38.sp,
                                    fontWeight = FontWeight.Black,
                                    color = ShieldNavyDark
                                )
                                Text(
                                    text = "/100",
                                    fontSize = if (isSeniorMode) 20.sp else 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF94A3B8),
                                    modifier = Modifier.padding(bottom = 6.dp, start = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SafeGreenBg,
                                border = androidx.compose.foundation.BorderStroke(1.dp, SafeGreen.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(SafeGreen)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Secure Device • AI Active",
                                        color = SafeGreenText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Circular Gauge Widget
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(ShieldSlateSubtle),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(ShieldBluePrimary.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = "Shield",
                                        tint = ShieldBluePrimary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Stats Bar inside Score Card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(ShieldSlateSubtle)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$blockedCount", fontWeight = FontWeight.Bold, color = SafeGreenText, fontSize = 16.sp)
                            Text("Blocked", color = Color(0xFF64748B), fontSize = 11.sp)
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(24.dp)
                                .background(ShieldBorderLight)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("24/7", fontWeight = FontWeight.Bold, color = ShieldBluePrimary, fontSize = 16.sp)
                            Text("Guard", color = Color(0xFF64748B), fontSize = 11.sp)
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(24.dp)
                                .background(ShieldBorderLight)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Verified", fontWeight = FontWeight.Bold, color = ShieldNavyDark, fontSize = 16.sp)
                            Text("UPI Shield", color = Color(0xFF64748B), fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // 2. High Emergency Alert Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onNavigate(Screen.EmergencyMode.route) }
                    .testTag("emergency_banner"),
                color = DangerousRedBg,
                border = androidx.compose.foundation.BorderStroke(1.dp, DangerousRed.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DangerousRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Alert",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "EMERGENCY FRAUD ASSIST (1930)",
                            fontWeight = FontWeight.Bold,
                            color = DangerousRed,
                            fontSize = if (isSeniorMode) 15.sp else 13.sp
                        )
                        Text(
                            text = "Lost money? Freeze bank cards & file cybercell complaint.",
                            fontSize = if (isSeniorMode) 13.sp else 12.sp,
                            color = ShieldNavyDark
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Open",
                        tint = DangerousRed
                    )
                }
            }
        }

        // 3. Quick Protection Tools Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Anti-Fraud Tools",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isSeniorMode) 22.sp else 18.sp,
                        color = ShieldNavyDark
                    )
                )
            }
        }

        // Tools Grid (using a Column with Rows)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                quickTools.chunked(3).forEach { rowTools ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowTools.forEach { tool ->
                            val cardBg = if (tool.isPrimaryAccent) ShieldBluePrimary else Color.White
                            val textColor = if (tool.isPrimaryAccent) Color.White else ShieldNavyDark
                            val subtextColor = if (tool.isPrimaryAccent) Color.White.copy(alpha = 0.8f) else Color(0xFF64748B)

                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(if (isSeniorMode) 115.dp else 105.dp)
                                    .clickable { onNavigate(tool.route) }
                                    .testTag("tool_${tool.route}"),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = cardBg
                                ),
                                border = if (!tool.isPrimaryAccent) androidx.compose.foundation.BorderStroke(1.dp, ShieldBorderLight) else null,
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(12.dp),
                                    horizontalAlignment = Alignment.Start,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (tool.isPrimaryAccent) Color.White.copy(alpha = 0.2f) else tool.badgeColor.copy(alpha = 0.12f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = tool.icon,
                                            contentDescription = tool.title,
                                            tint = if (tool.isPrimaryAccent) Color.White else tool.badgeColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = tool.title,
                                            fontWeight = FontWeight.Bold,
                                            color = textColor,
                                            fontSize = if (isSeniorMode) 13.sp else 12.sp,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = tool.subtitle,
                                            fontSize = 10.sp,
                                            color = subtextColor,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Live Cyber Scam Alert Flash
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(Screen.KnowledgeHub.route) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, ShieldBorderLight)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(ShieldBluePrimary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Alert",
                            tint = ShieldBluePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TRENDING FRAUD IN INDIA",
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = ShieldBluePrimary,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "'Digital Arrest' Video Call Scams rising. Police never demand online payments.",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = ShieldNavyDark
                        )
                    }
                }
            }
        }

        // 5. Recent Protection Activity Log
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Protection Activity",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isSeniorMode) 20.sp else 18.sp,
                        color = ShieldNavyDark
                    )
                )
            }
        }

        if (scanHistory.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ShieldBorderLight)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "No scans",
                            tint = ShieldBluePrimary,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No recent threat scans",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = ShieldNavyDark
                        )
                        Text(
                            text = "Run a Link, SMS or UPI check to start recording security logs.",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }
        } else {
            items(scanHistory.take(5)) { item ->
                val isDanger = item.riskLevel.equals("DANGEROUS", ignoreCase = true) || item.riskLevel.equals("SUSPICIOUS", ignoreCase = true)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ShieldBorderLight)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (isDanger) DangerousRedBg else SafeGreenBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isDanger) "!" else "✓",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = if (isDanger) DangerousRed else SafeGreenText
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = item.category,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = ShieldNavyDark
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = ShieldSlateSubtle
                                ) {
                                    Text(
                                        text = item.type,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF64748B),
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.target,
                                fontSize = 12.sp,
                                color = Color(0xFF64748B),
                                maxLines = 1
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))
                        RiskChip(level = item.riskLevel)
                    }
                }
            }
        }
    }
}

