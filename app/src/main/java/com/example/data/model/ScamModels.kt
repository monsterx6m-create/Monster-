package com.example.data.model

data class ScamAnalysisResult(
    val riskScore: Int, // 0 to 100
    val riskLevel: String, // SAFE, SUSPICIOUS, DANGEROUS
    val scamType: String,
    val summary: String,
    val explanation: String,
    val safetyAdvice: String,
    val redFlags: List<String> = emptyList(),
    val rawResponse: String = ""
)

data class NewsArticle(
    val id: String,
    val title: String,
    val category: String,
    val summary: String,
    val fullContent: String,
    val date: String,
    val region: String,
    val language: String = "en"
)

data class BankHelpline(
    val name: String,
    val phone: String,
    val category: String, // Bank, Cybercell, Payment Gateway
    val website: String = ""
)

data class AppLanguage(
    val code: String,
    val name: String,
    val localName: String
)
