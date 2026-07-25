package com.example.data.repository

import com.example.data.api.GeminiService
import com.example.data.db.CommunityScamEntity
import com.example.data.db.ScanHistoryEntity
import com.example.data.db.ScamDao
import com.example.data.model.BankHelpline
import com.example.data.model.NewsArticle
import com.example.data.model.ScamAnalysisResult
import kotlinx.coroutines.flow.Flow

class ScamRepository(private val scamDao: ScamDao) {

    val scanHistory: Flow<List<ScanHistoryEntity>> = scamDao.getAllScanHistory()
    val communityScams: Flow<List<CommunityScamEntity>> = scamDao.getAllCommunityScams()
    val blockedThreatsCount: Flow<Int> = scamDao.getBlockedThreatsCount()

    suspend fun analyzeText(text: String, contextType: String, language: String): ScamAnalysisResult {
        val result = GeminiService.analyzeTextForScam(text, contextType, language)
        // Save to scan history
        val entity = ScanHistoryEntity(
            type = contextType,
            target = if (text.length > 40) text.take(40) + "..." else text,
            riskScore = result.riskScore,
            riskLevel = result.riskLevel,
            category = result.scamType,
            summary = result.summary,
            advice = result.safetyAdvice
        )
        scamDao.insertScanHistory(entity)
        return result
    }

    suspend fun analyzeUrl(url: String, language: String): ScamAnalysisResult {
        val cleanUrl = url.trim()
        val context = "Website URL/Link: $cleanUrl"
        val result = GeminiService.analyzeTextForScam(context, "URL/Link", language)
        val entity = ScanHistoryEntity(
            type = "LINK",
            target = cleanUrl,
            riskScore = result.riskScore,
            riskLevel = result.riskLevel,
            category = result.scamType,
            summary = result.summary,
            advice = result.safetyAdvice
        )
        scamDao.insertScanHistory(entity)
        return result
    }

    suspend fun analyzeUpi(upiId: String, language: String): ScamAnalysisResult {
        val cleanUpi = upiId.trim()
        val context = "UPI VPA / ID: $cleanUpi. Check if this handles fraudulent impersonation or suspicious receiver patterns."
        val result = GeminiService.analyzeTextForScam(context, "UPI ID", language)
        val entity = ScanHistoryEntity(
            type = "UPI",
            target = cleanUpi,
            riskScore = result.riskScore,
            riskLevel = result.riskLevel,
            category = result.scamType,
            summary = result.summary,
            advice = result.safetyAdvice
        )
        scamDao.insertScanHistory(entity)
        return result
    }

    suspend fun reportScam(target: String, type: String, scamType: String, description: String) {
        val entity = CommunityScamEntity(
            target = target,
            type = type,
            scamType = scamType,
            description = description,
            verified = true
        )
        scamDao.insertCommunityScam(entity)
    }

    fun searchCommunity(query: String): Flow<List<CommunityScamEntity>> {
        return scamDao.searchCommunityScams(query)
    }

    fun getBankHelplines(): List<BankHelpline> {
        return listOf(
            BankHelpline("National Cyber Crime Portal", "1930", "Cybercell", "https://cybercrime.gov.in"),
            BankHelpline("State Bank of India (SBI)", "18001234 / 18002100", "Bank", "https://sbi.co.in"),
            BankHelpline("HDFC Bank", "18001600 / 18002026161", "Bank", "https://hdfcbank.com"),
            BankHelpline("ICICI Bank", "18001080", "Bank", "https://icicibank.com"),
            BankHelpline("Axis Bank", "18004195959", "Bank", "https://axisbank.com"),
            BankHelpline("Punjab National Bank (PNB)", "18001802222", "Bank", "https://pnbindia.in"),
            BankHelpline("Bank of Baroda", "18005700", "Bank", "https://bankofbaroda.in"),
            BankHelpline("Kotak Mahindra Bank", "18602662666", "Bank", "https://kotak.com"),
            BankHelpline("NPCI / BHIM UPI Fraud", "18001201740", "Payment Gateway", "https://npci.org.in")
        )
    }

    fun getKnowledgeArticles(): List<NewsArticle> {
        return listOf(
            NewsArticle(
                id = "1",
                title = "Beware of 'Digital Arrest' Scams on Skype and WhatsApp",
                category = "Police Impersonation",
                summary = "Scammers posing as CBI or Narcotics Bureau force victims into video calls claiming illegal packages or SIM cards.",
                fullContent = "Cybercriminals call claiming a courier package containing illegal items was seized in your name. They put victims under 'Digital Arrest' via video calls and demand lakhs of rupees into 'secret government verification accounts'. Note: Indian Law Enforcement NEVER conducts online arrests or asks for money transfer!",
                date = "Today",
                region = "National"
            ),
            NewsArticle(
                id = "2",
                title = "Electricity Disconnection SMS Fraud Alert",
                category = "Utility Scam",
                summary = "SMS claiming your power supply will be cut at 9:30 PM due to unpaid bills is fake.",
                fullContent = "Messages like 'Dear Customer, your electricity connection will be disconnected tonight at 9:30 PM by EB officer. Call immediately on 98xxxxxxxx' are fraudulent. Power disconnections are never triggered via personal WhatsApp/mobile numbers. Always check via your official state DISCOM portal or bill.",
                date = "Yesterday",
                region = "North & South India"
            ),
            NewsArticle(
                id = "3",
                title = "Part-Time Task & YouTube Like Scams",
                category = "Job / Investment Fraud",
                summary = "Offers promising Rs 5,000/day for liking videos lead to huge crypto and Telegram investment traps.",
                fullContent = "Victims receive WhatsApp messages promising money for liking YouTube videos or rating Google maps. Initial small rewards (Rs 150-300) are paid to gain trust. Then victims are lured into 'prepaid crypto trading tasks' on Telegram where they lose savings.",
                date = "3 days ago",
                region = "Metros"
            ),
            NewsArticle(
                id = "4",
                title = "FedEx Customs Duty & Parcel Holding Fraud",
                category = "Courier Scam",
                summary = "Calls claiming international courier held at Mumbai customs containing fake passports.",
                fullContent = "Automated IVR call says 'Your parcel from FedEx has been returned due to illegal contents'. Connecting to an agent puts you through a fake police officer who threatens arrest unless you pay clearance fees. FedEx confirmed they never demand money over personal phone transfers.",
                date = "4 days ago",
                region = "National"
            ),
            NewsArticle(
                id = "5",
                title = "Fake APK Download Links via WhatsApp",
                category = "Malware / Banking Fraud",
                summary = "Harmless-looking APK files (e.g. 'RTO_Fine.apk', 'PM_Kisan_Bonus.apk') steal banking OTPs.",
                fullContent = "Scammers share malicious Android APK files over WhatsApp disguised as official updates or gift vouchers. Once installed, these APKs read incoming SMS OTPs and silently drain bank accounts. Only install apps directly from Google Play Store!",
                date = "5 days ago",
                region = "Pan-India"
            )
        )
    }
}
