package com.example.data.api

import com.example.BuildConfig
import com.example.data.model.ScamAnalysisResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun analyzeTextForScam(
        inputText: String,
        contextType: String = "SMS/Message",
        language: String = "English"
    ): ScamAnalysisResult = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext fallbackAnalysis(inputText, contextType)
        }

        val prompt = """
            You are "AI Scam Shield", an expert Indian cybersecurity and anti-fraud detector.
            Analyze the following $contextType for potential scams common in India (e.g. KYC update, Electricity bill, Digital Arrest, Custom/Courier, UPI collect, Job task scam, Lottery, Investment group).
            
            Content to analyze:
            "$inputText"
            
            Target Language for Explanation: $language.
            
            Return ONLY a JSON object with EXACTLY this structure (no markdown tags, no code fences):
            {
              "riskScore": <integer between 0 and 100 where 100 is extreme scam>,
              "riskLevel": "<SAFE or SUSPICIOUS or DANGEROUS>",
              "scamType": "<Short label e.g. Fake KYC, Digital Arrest, UPI Impersonation, Phishing Link, Safe>",
              "summary": "<1 sentence concise summary>",
              "explanation": "<2-3 sentence clear explanation tailored for Indian users>",
              "safetyAdvice": "<Specific actionable advice on what to do immediately>",
              "redFlags": ["<Red flag 1>", "<Red flag 2>", "<Red flag 3>"]
            }
        """.trimIndent()

        try {
            val jsonPayload = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
            }

            val requestBody = jsonPayload.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val responseString = response.body?.string() ?: ""

            if (!response.isSuccessful || responseString.isBlank()) {
                return@withContext fallbackAnalysis(inputText, contextType)
            }

            val rootJson = JSONObject(responseString)
            val candidates = rootJson.optJSONArray("candidates")
            val firstCandidate = candidates?.optJSONObject(0)
            val content = firstCandidate?.optJSONObject("content")
            val parts = content?.optJSONArray("parts")
            val rawText = parts?.optJSONObject(0)?.optString("text") ?: ""

            // Clean json response if wrapped in code blocks
            val cleanedJsonText = rawText.replace("```json", "").replace("```", "").trim()
            val parsedResult = JSONObject(cleanedJsonText)

            val redFlagsList = mutableListOf<String>()
            val flagsArray = parsedResult.optJSONArray("redFlags")
            if (flagsArray != null) {
                for (i in 0 until flagsArray.length()) {
                    redFlagsList.add(flagsArray.getString(i))
                }
            }

            ScamAnalysisResult(
                riskScore = parsedResult.optInt("riskScore", 50),
                riskLevel = parsedResult.optString("riskLevel", "SUSPICIOUS"),
                scamType = parsedResult.optString("scamType", "Suspicious Alert"),
                summary = parsedResult.optString("summary", "Potential fraud detected."),
                explanation = parsedResult.optString("explanation", "The message exhibits patterns frequently seen in digital scams."),
                safetyAdvice = parsedResult.optString("safetyAdvice", "Do not click links, share OTPs, or transfer money."),
                redFlags = redFlagsList,
                rawResponse = rawText
            )
        } catch (e: Exception) {
            fallbackAnalysis(inputText, contextType)
        }
    }

    suspend fun generateChatResponse(
        userMessage: String,
        chatHistory: List<Pair<String, String>> = emptyList()
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getOfflineChatFallback(userMessage)
        }

        val prompt = """
            You are "ScamShield AI", a friendly, knowledgeable cyber-safety assistant specializing in protecting Indian citizens from online financial scams, UPI fraud, fake job offers, and phishing.
            Answer in simple, empathetic, and clear language.
            
            User Question: "$userMessage"
        """.trimIndent()

        try {
            val jsonPayload = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
            }

            val requestBody = jsonPayload.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val responseString = response.body?.string() ?: ""

            if (!response.isSuccessful || responseString.isBlank()) {
                return@withContext getOfflineChatFallback(userMessage)
            }

            val rootJson = JSONObject(responseString)
            val candidates = rootJson.optJSONArray("candidates")
            val firstCandidate = candidates?.optJSONObject(0)
            val content = firstCandidate?.optJSONObject("content")
            val parts = content?.optJSONArray("parts")
            val text = parts?.optJSONObject(0)?.optString("text") ?: ""

            text.ifBlank { getOfflineChatFallback(userMessage) }
        } catch (e: Exception) {
            getOfflineChatFallback(userMessage)
        }
    }

    private fun fallbackAnalysis(inputText: String, contextType: String): ScamAnalysisResult {
        val lower = inputText.lowercase()
        val redFlags = mutableListOf<String>()

        var score = 15
        var level = "SAFE"
        var type = "Legitimate"

        if (lower.contains("kyc") || lower.contains("pancard") || lower.contains("aadhaar") || lower.contains("block")) {
            score += 45
            type = "Fake KYC Update"
            redFlags.add("Threatens account/SIM blockage")
            redFlags.add("Requests urgent detail verification")
        }

        if (lower.contains("apk") || lower.contains("download") || lower.contains("bit.ly") || lower.contains("tinyurl") || lower.contains(".xyz")) {
            score += 30
            redFlags.add("Contains unverified/suspicious shortened link or APK file")
        }

        if (lower.contains("otp") || lower.contains("pin") || lower.contains("cvv")) {
            score += 40
            type = "OTP / Financial Credentials Phishing"
            redFlags.add("Asks for sensitive OTP or PIN")
        }

        if (lower.contains("cbi") || lower.contains("police") || lower.contains("digital arrest") || lower.contains("customs") || lower.contains("fedex")) {
            score += 65
            type = "Digital Arrest / Impersonation Scam"
            redFlags.add("Claims police or law enforcement authority over phone/chat")
            redFlags.add("Demands money to avoid immediate arrest")
        }

        if (lower.contains("electricity") || lower.contains("power disconnection") || lower.contains("eb bill")) {
            score += 55
            type = "Electricity Bill Disconnection Scam"
            redFlags.add("Unofficial phone number claiming to be state electricity board")
        }

        if (lower.contains("part time") || lower.contains("telegram") || lower.contains("like youtube") || lower.contains("earn 5000")) {
            score += 60
            type = "Part-Time Task / Job Scam"
            redFlags.add("Promises unrealistically high earnings for simple online tasks")
        }

        if (lower.contains("upi") || lower.contains("collect") || lower.contains("paytm") || lower.contains("refund")) {
            score += 40
            type = "UPI Payment / Refund Fraud"
            redFlags.add("Asks you to enter UPI PIN to RECEIVE money (Entering PIN ALWAYS deducts money)")
        }

        score = score.coerceAtMost(98)
        if (score >= 65) {
            level = "DANGEROUS"
        } else if (score >= 35) {
            level = "SUSPICIOUS"
        } else {
            level = "SAFE"
            if (redFlags.isEmpty()) {
                redFlags.add("Standard message format detected")
            }
        }

        val advice = when (level) {
            "DANGEROUS" -> "DO NOT click any link, share OTP, or send money. Report immediately to 1930 Cybercrime Helpline or block the sender."
            "SUSPICIOUS" -> "Verify independently by calling the official customer support number from the official website. Do not call numbers provided in this text."
            else -> "Appears safe, but always practice caution when sharing personal details online."
        }

        return ScamAnalysisResult(
            riskScore = score,
            riskLevel = level,
            scamType = type,
            summary = "Heuristic detection evaluated risk score at $score/100.",
            explanation = "Analyzed text against known Indian fraud templates (KYC, Digital Arrest, Electricity, UPI Collect).",
            safetyAdvice = advice,
            redFlags = redFlags
        )
    }

    private fun getOfflineChatFallback(userMessage: String): String {
        val lower = userMessage.lowercase()
        return when {
            lower.contains("fake") || lower.contains("real") -> {
                "Always remember: Official banks, RBI, TRAI, and Police will NEVER ask for your OTP, UPI PIN, or demand funds via video calls or personal UPI IDs. If a message threatens immediate account block or arrest, it is 99% a scam!"
            }
            lower.contains("pay") || lower.contains("money") || lower.contains("transfer") -> {
                "NEVER pay money to claim a refund, prize, or job. Also, entering your UPI PIN is ONLY required to SEND money. You never need to enter a PIN to receive money!"
            }
            lower.contains("digital arrest") || lower.contains("police") || lower.contains("cbi") -> {
                "Digital Arrest is a 100% FRAUD concept! Indian police, CBI, or Customs NEVER conduct arrests over WhatsApp/Skype video calls or demand money for bail. Disconnect immediately and call 1930."
            }
            else -> {
                "I am ScamShield AI! I can help you check suspicious SMS, phone numbers, links, UPI IDs, and chat screenshots. Feel free to copy and paste any message here to verify its safety!"
            }
        }
    }
}
