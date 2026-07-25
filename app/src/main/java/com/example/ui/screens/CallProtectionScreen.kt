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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DangerousRed
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.ShieldBluePrimary
import com.example.ui.theme.SuspiciousAmber
import com.example.ui.viewmodel.MainViewModel

@Composable
fun CallProtectionScreen(viewModel: MainViewModel) {
    val isSeniorMode by viewModel.isSeniorMode.collectAsState()
    var phoneNumberInput by remember { mutableStateOf("") }
    var simulatedCallActive by remember { mutableStateOf(false) }
    var searchResult by remember { mutableStateOf<Pair<Int, String>?>(null) }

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
                        imageVector = Icons.Default.Phone,
                        contentDescription = "Call Protection",
                        tint = ShieldBluePrimary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Scam Call Shield",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isSeniorMode) 24.sp else 20.sp
                        )
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Warns before answering known fraud numbers, Digital Arrest police impersonators, and IVR package scams.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = if (isSeniorMode) 15.sp else 13.sp
                )
            }
        }

        // Live Call Protection Toggle / Simulator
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Live Call Guard Status", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(text = "Caller ID & Fraud Warning active", color = SafeGreen, fontSize = 12.sp)
                        }

                        Button(
                            onClick = { simulatedCallActive = !simulatedCallActive },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (simulatedCallActive) DangerousRed else ShieldBluePrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("simulate_call_button")
                        ) {
                            Text(if (simulatedCallActive) "End Test Call" else "Simulate Incoming Call")
                        }
                    }

                    if (simulatedCallActive) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = DangerousRed.copy(alpha = 0.15f),
                            border = androidx.compose.foundation.BorderStroke(2.dp, DangerousRed),
                            modifier = Modifier.fillMaxWidth().testTag("simulated_call_banner")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(imageVector = Icons.Default.Warning, contentDescription = "Alert", tint = DangerousRed, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("🚨 HIGH RISK SCAM CALL DETECTED", fontWeight = FontWeight.Bold, color = DangerousRed, fontSize = 15.sp)
                                Text("+91 98765 43210 (342 Community Fraud Reports)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Scam Type: Fake CBI Officer / Digital Arrest Threat", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("⚠️ DO NOT share OTPs or transfer money to 'verification accounts'!", color = DangerousRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // Phone Number Lookup
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "Lookup Unknown Number:", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                    OutlinedTextField(
                        value = phoneNumberInput,
                        onValueChange = { phoneNumberInput = it },
                        modifier = Modifier.fillMaxWidth().testTag("phone_lookup_field"),
                        placeholder = { Text("+91 98765 43210 or 022 6789 1000") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Phone, contentDescription = "Phone") },
                        shape = RoundedCornerShape(12.dp)
                    )

                    Button(
                        onClick = {
                            if (phoneNumberInput.length > 5) {
                                searchResult = if (phoneNumberInput.endsWith("0") || phoneNumberInput.endsWith("5")) {
                                    92 to "Reported 218 times for Electricity Disconnection Scam"
                                } else {
                                    15 to "Clean number. No community fraud reports found."
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("lookup_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ShieldBluePrimary)
                    ) {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Search", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Search Number in Fraud DB")
                    }

                    if (searchResult != null) {
                        val (score, info) = searchResult!!
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (score > 50) DangerousRed.copy(alpha = 0.1f) else SafeGreen.copy(alpha = 0.1f),
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = if (score > 50) "DANGEROUS NUMBER (Risk: $score/100)" else "SAFE NUMBER (Risk: $score/100)",
                                    fontWeight = FontWeight.Bold,
                                    color = if (score > 50) DangerousRed else SafeGreen
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = info, fontSize = 12.sp)

                                if (score > 50) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            viewModel.reportScam(phoneNumberInput, "NUMBER", "Scam Call", "Reported via Call Protection screen.")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = DangerousRed),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Block, contentDescription = "Block", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Block & Report to Community", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
