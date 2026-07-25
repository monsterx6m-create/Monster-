package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.RiskGauge
import com.example.ui.theme.DangerousRed
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.ShieldBluePrimary
import com.example.ui.theme.SuspiciousAmber
import com.example.ui.viewmodel.MainViewModel

data class ScamSample(val title: String, val text: String)

@Composable
fun SmsScannerScreen(
    viewModel: MainViewModel
) {
    val isSeniorMode by viewModel.isSeniorMode.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()
    val result by viewModel.analysisResult.collectAsState()

    var inputText by remember { mutableStateOf("") }
    val clipboardManager = LocalClipboardManager.current

    val samples = listOf(
        ScamSample("SBI KYC Suspend", "Dear customer, your SBI account is suspended due to pending KYC. Update immediately at http://sbi-kyc-login.online or call 9876543210"),
        ScamSample("Electricity Bill Cut", "Dear consumer, your electricity bill is unpaid. Power supply will be disconnected tonight at 9:30 PM by EB officer. Call 8976543210 immediately."),
        ScamSample("YouTube Like Job", "Earn Rs 3000-5000 daily working from home! Like YouTube videos and complete simple Telegram tasks. Reply YES to start."),
        ScamSample("FedEx Customs Parcel", "FedEx Alert: Parcel #IND9872 held at Mumbai Customs containing fake passports. Press 1 to connect to Narcotics Police officer."),
        ScamSample("Legitimate Bank SMS", "Rs 1500.00 debited from HDFC Bank A/C xx4821 via UPI. Available balance Rs 42,300. Ref 409218201.")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Message,
                        contentDescription = "Message Scan",
                        tint = ShieldBluePrimary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AI SMS & Message Scanner",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isSeniorMode) 24.sp else 20.sp
                        )
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Paste any suspicious SMS, WhatsApp message, or email to evaluate scam risk instantly.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = if (isSeniorMode) 15.sp else 13.sp
                )
            }
        }

        // Input Field Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .testTag("sms_input_field"),
                        placeholder = { Text("Paste message here... (e.g. 'Dear customer, your bank account is suspended...')") },
                        trailingIcon = {
                            if (inputText.isNotEmpty()) {
                                IconButton(onClick = { inputText = "" }) {
                                    Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ShieldBluePrimary.copy(alpha = 0.1f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    clipboardManager.getText()?.text?.let { inputText = it }
                                }
                                .testTag("paste_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentPaste,
                                    contentDescription = "Paste",
                                    tint = ShieldBluePrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Paste Copied Text",
                                    color = ShieldBluePrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.analyzeText(inputText, "SMS / Text") },
                            enabled = inputText.isNotBlank() && !isAnalyzing,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ShieldBluePrimary),
                            modifier = Modifier.testTag("analyze_button")
                        ) {
                            if (isAnalyzing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Analyzing...")
                            } else {
                                Icon(imageVector = Icons.Default.Search, contentDescription = "Search", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Scan Text", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Preset Samples Title
        item {
            Text(
                text = "Try Common Indian Scam Templates:",
                fontWeight = FontWeight.Bold,
                fontSize = if (isSeniorMode) 15.sp else 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Horizontal Row of Preset Samples
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(samples) { sample ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                inputText = sample.text
                                viewModel.analyzeText(sample.text, "SMS / Chat")
                            }
                            .testTag("sample_${sample.title}")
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

        // Analysis Result Display
        if (result != null) {
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.testTag("analysis_result_section")
                ) {
                    RiskGauge(score = result!!.riskScore, isSeniorMode = isSeniorMode)

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (result!!.riskScore >= 50) Icons.Default.Warning else Icons.Default.CheckCircle,
                                    contentDescription = "Status",
                                    tint = if (result!!.riskScore >= 65) DangerousRed else if (result!!.riskScore >= 35) SuspiciousAmber else SafeGreen
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = result!!.scamType,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (isSeniorMode) 18.sp else 16.sp
                                )
                            }

                            Text(
                                text = result!!.summary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = if (isSeniorMode) 15.sp else 13.sp
                            )

                            Text(
                                text = result!!.explanation,
                                fontSize = if (isSeniorMode) 14.sp else 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (result!!.redFlags.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = DangerousRed.copy(alpha = 0.08f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "🚩 Detected Red Flags:",
                                            fontWeight = FontWeight.Bold,
                                            color = DangerousRed,
                                            fontSize = 13.sp
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        result!!.redFlags.forEach { flag ->
                                            Text(
                                                text = "• $flag",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ShieldBluePrimary.copy(alpha = 0.08f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "💡 Safety Action Advice:",
                                        fontWeight = FontWeight.Bold,
                                        color = ShieldBluePrimary,
                                        fontSize = 13.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = result!!.safetyAdvice,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
