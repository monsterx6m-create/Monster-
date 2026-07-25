package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // SMS, LINK, CALL, UPI, QR, SCREENSHOT
    val target: String,
    val riskScore: Int, // 0 - 100
    val riskLevel: String, // SAFE, SUSPICIOUS, DANGEROUS
    val category: String, // Phishing, KYC Fraud, Digital Arrest, Job Scam, etc.
    val summary: String,
    val advice: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "community_scams")
data class CommunityScamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // NUMBER, UPI_ID, WEBSITE, TEXT
    val target: String, // e.g. +91 98765 43210 or scammer@upi
    val scamType: String, // e.g. Electricity Bill Scam, Digital Arrest
    val description: String,
    val reportCount: Int = 1,
    val verified: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
