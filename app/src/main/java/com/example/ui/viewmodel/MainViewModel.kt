package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiService
import com.example.data.db.AppDatabase
import com.example.data.db.CommunityScamEntity
import com.example.data.db.ScanHistoryEntity
import com.example.data.model.AppLanguage
import com.example.data.model.BankHelpline
import com.example.data.model.NewsArticle
import com.example.data.model.ScamAnalysisResult
import com.example.data.repository.ScamRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChatMessage(
    val sender: String, // "USER" or "AI"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ScamRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = ScamRepository(db.scamDao())
    }

    val scanHistory: StateFlow<List<ScanHistoryEntity>> = repository.scanHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val communityScams: StateFlow<List<CommunityScamEntity>> = repository.communityScams
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val blockedCount: StateFlow<Int> = repository.blockedThreatsCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 14)

    // UI State
    private val _isSeniorMode = MutableStateFlow(false)
    val isSeniorMode: StateFlow<Boolean> = _isSeniorMode.asStateFlow()

    private val _selectedLanguage = MutableStateFlow(
        AppLanguage("en", "English", "English")
    )
    val selectedLanguage: StateFlow<AppLanguage> = _selectedLanguage.asStateFlow()

    private val _analysisResult = MutableStateFlow<ScamAnalysisResult?>(null)
    val analysisResult: StateFlow<ScamAnalysisResult?> = _analysisResult.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage("AI", "Namaste! I am ScamShield AI. Ask me anything about suspicious messages, calls, UPI IDs, or online threats.")
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val availableLanguages = listOf(
        AppLanguage("en", "English", "English"),
        AppLanguage("hi", "Hindi", "हिन्दी"),
        AppLanguage("bn", "Bengali", "বাংলা"),
        AppLanguage("ta", "Tamil", "தமிழ்"),
        AppLanguage("te", "Telugu", "తెలుగు"),
        AppLanguage("ml", "Malayalam", "മലയാളം"),
        AppLanguage("kn", "Kannada", "கன்னட"),
        AppLanguage("mr", "Marathi", "मराठी"),
        AppLanguage("gu", "Gujarati", "ગુજરાતી"),
        AppLanguage("pa", "Punjabi", "ਪੰਜਾਬੀ")
    )

    fun toggleSeniorMode() {
        _isSeniorMode.value = !_isSeniorMode.value
    }

    fun setLanguage(language: AppLanguage) {
        _selectedLanguage.value = language
    }

    fun analyzeText(text: String, contextType: String = "SMS / Chat Text") {
        if (text.isBlank()) return
        viewModelScope.launch {
            _isAnalyzing.value = true
            val result = repository.analyzeText(text, contextType, _selectedLanguage.value.name)
            _analysisResult.value = result
            _isAnalyzing.value = false
        }
    }

    fun analyzeUrl(url: String) {
        if (url.isBlank()) return
        viewModelScope.launch {
            _isAnalyzing.value = true
            val result = repository.analyzeUrl(url, _selectedLanguage.value.name)
            _analysisResult.value = result
            _isAnalyzing.value = false
        }
    }

    fun analyzeUpi(upiId: String) {
        if (upiId.isBlank()) return
        viewModelScope.launch {
            _isAnalyzing.value = true
            val result = repository.analyzeUpi(upiId, _selectedLanguage.value.name)
            _analysisResult.value = result
            _isAnalyzing.value = false
        }
    }

    fun clearAnalysis() {
        _analysisResult.value = null
    }

    fun sendChatMessage(userText: String) {
        if (userText.isBlank()) return
        val currentList = _chatMessages.value.toMutableList()
        currentList.add(ChatMessage("USER", userText))
        _chatMessages.value = currentList

        viewModelScope.launch {
            _isChatLoading.value = true
            val aiResponse = GeminiService.generateChatResponse(userText)
            val updatedList = _chatMessages.value.toMutableList()
            updatedList.add(ChatMessage("AI", aiResponse))
            _chatMessages.value = updatedList
            _isChatLoading.value = false
        }
    }

    fun reportScam(target: String, type: String, scamType: String, description: String) {
        viewModelScope.launch {
            repository.reportScam(target, type, scamType, description)
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun getBankHelplines(): List<BankHelpline> = repository.getBankHelplines()

    fun getKnowledgeArticles(): List<NewsArticle> = repository.getKnowledgeArticles()
}
