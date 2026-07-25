package com.example.ui.navigation

sealed class Screen(val route: String, val title: String, val iconName: String) {
    object Dashboard : Screen("dashboard", "Shield", "Shield")
    object SmsScanner : Screen("sms_scanner", "Text Scan", "Message")
    object LinkScanner : Screen("link_scanner", "Link Scan", "Link")
    object CallProtection : Screen("call_protection", "Calls", "Phone")
    object UpiScanner : Screen("upi_scanner", "UPI Safety", "Payment")
    object QrScanner : Screen("qr_scanner", "QR Safety", "QrCode")
    object ScreenshotAnalyzer : Screen("screenshot_analyzer", "Screenshot", "Image")
    object KnowledgeHub : Screen("knowledge_hub", "Scam Hub", "MenuBook")
    object EmergencyMode : Screen("emergency_mode", "SOS 1930", "Warning")
    object AiChat : Screen("ai_chat", "AI Assistant", "SmartToy")
    object CommunityDb : Screen("community_db", "Scam DB", "Group")
    object Settings : Screen("settings", "Settings", "Settings")
}
