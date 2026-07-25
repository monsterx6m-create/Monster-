package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.RiskGauge
import com.example.ui.theme.DangerousRed
import com.example.ui.theme.ShieldBluePrimary
import com.example.ui.viewmodel.MainViewModel

data class ChatScreenshotSample(val title: String, val chatText: String)

@Composable
fun ScreenshotAnalyzerScreen(viewModel: MainViewModel) {
    val isSeniorMode by viewModel.isSeniorMode.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()
    val result by viewModel.analysisResult.collectAsState()

    var selectedSampleText by remember {
        mutableStateOf("WhatsApp Chat: 'Invest Rs 10,000 today in our stock VIP group to get guaranteed Rs 50,000 return in 2 hours. Send money to admin UPI: VIP.trade@ybl'")
    }

    val sampleScreenshots = listOf(
        ChatScreenshotSample("Stock VIP WhatsApp Group", "WhatsApp Chat: 'Invest Rs 10,000 today in our stock VIP group to get guaranteed Rs 50,000 return in 2 hours. Send money to admin UPI: VIP.trade@ybl'"),
        ChatScreenshotSample("Electricity Bill Threat", "SMS Chat: 'Consumer Alert: Power supply disconnection notice at 9:30 PM. Pay Rs 15 charge to EB Officer via link http://eb-pay.site'"),
        ChatScreenshotSample("Telegram Task Scam", "Telegram Chat: 'Task #4 Complete! Send Rs 3000 prepaid deposit to unlock your earnings of Rs 12,000. Contact @CryptoTaskAdmin'")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = "Screenshot Analyzer",
                        tint = ShieldBluePrimary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Screenshot Chat Analyzer",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isSeniorMode) 24.sp else 20.sp
                        )
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Upload or select chat screenshots (WhatsApp, Telegram, SMS) for OCR AI fraud detection.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = if (isSeniorMode) 15.sp else 13.sp
                )
            }
        }

        // Mock Screenshot Upload Area
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, ShieldBluePrimary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .testTag("upload_screenshot_area"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Upload",
                                tint = ShieldBluePrimary,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Tap to Select Chat Screenshot", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Supports WhatsApp, Telegram, Instagram & SMS", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Text("Extracted OCR Text:", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.align(Alignment.Start))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = selectedSampleText,
                            modifier = Modifier.padding(12.dp),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Button(
                        onClick = { viewModel.analyzeText(selectedSampleText, "Screenshot OCR") },
                        enabled = !isAnalyzing,
                        modifier = Modifier.fillMaxWidth().testTag("analyze_screenshot_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ShieldBluePrimary)
                    ) {
                        if (isAnalyzing) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Analyzing Screenshot...")
                        } else {
                            Icon(imageVector = Icons.Default.Search, contentDescription = "Analyze", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Analyze Screenshot with AI")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Select Sample Chat Screenshots:",
                fontWeight = FontWeight.Bold,
                fontSize = if (isSeniorMode) 15.sp else 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sampleScreenshots) { sample ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                selectedSampleText = sample.chatText
                                viewModel.analyzeText(sample.chatText, "Screenshot OCR")
                            }
                    ) {
                        Text(
                            text = sample.title,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        if (result != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    RiskGauge(score = result!!.riskScore, isSeniorMode = isSeniorMode)

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(text = "Extracted Threat Analysis: ${result!!.scamType}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(text = result!!.explanation, fontSize = 13.sp)

                            if (result!!.redFlags.isNotEmpty()) {
                                Column {
                                    Text("🚩 Extracted Red Flags:", fontWeight = FontWeight.Bold, color = DangerousRed, fontSize = 12.sp)
                                    result!!.redFlags.forEach { flag ->
                                        Text("• $flag", fontSize = 12.sp)
                                    }
                                }
                            }

                            Text("💡 Safety Advice: ${result!!.safetyAdvice}", fontWeight = FontWeight.SemiBold, color = ShieldBluePrimary, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}
