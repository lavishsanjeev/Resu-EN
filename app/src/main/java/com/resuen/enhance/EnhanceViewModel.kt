package com.resuen.enhance

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.resuen.core.utils.DiffUtils
import com.resuen.core.utils.FileExtractor
import com.resuen.core.utils.SecurePrefs
import com.resuen.history.ResumeHistory
import com.resuen.history.ResumeHistoryDao
import com.resuen.history.SupabaseApiService
import com.resuen.history.SupabaseRow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class EnhanceViewModel @Inject constructor(
    private val apiService: GeminiApiService,
    private val securePrefs: SecurePrefs,
    private val historyDao: ResumeHistoryDao,
    private val supabaseApiService: SupabaseApiService
) : ViewModel() {

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _originalText = MutableStateFlow("")
    val originalText: StateFlow<String> = _originalText

    private val _enhancedText = MutableStateFlow("")
    val enhancedText: StateFlow<String> = _enhancedText

    private val _fileName = MutableStateFlow("")
    val fileName: StateFlow<String> = _fileName

    private val _improvementScore = MutableStateFlow(0)
    val improvementScore: StateFlow<Int> = _improvementScore

    private val _isSaved = MutableStateFlow(false)
    val isSaved: StateFlow<Boolean> = _isSaved

    fun enhanceResume(context: Context, uri: Uri, onCompletion: () -> Unit) {
        val apiKey = securePrefs.getGeminiApiKey()
        if (apiKey.isBlank()) {
            _error.value = "Gemini API Key is missing. Please go to Profile -> Settings to configure your API key."
            return
        }

        val meta = FileExtractor.getFileMeta(context, uri)
        if (meta == null) {
            _error.value = "Failed to open document metadata."
            return
        }

        _fileName.value = meta.name
        _isProcessing.value = true
        _error.value = null
        _isSaved.value = false

        viewModelScope.launch {
            try {
                // 1. Extract text from file on-device on IO Dispatcher
                val extracted = withContext(Dispatchers.IO) {
                    FileExtractor.extractText(context, uri)
                }
                
                if (extracted.isBlank()) {
                    _error.value = "Extracted text is empty or could not be parsed."
                    _isProcessing.value = false
                    return@launch
                }
                
                _originalText.value = extracted

                // 2. Query Gemini REST API on IO Dispatcher
                val response = withContext(Dispatchers.IO) {
                    val request = GeminiRequest(
                        contents = listOf(
                            GeminiRequest.Content(
                                parts = listOf(GeminiRequest.Part(text = extracted))
                            )
                        ),
                        systemInstruction = GeminiRequest.SystemInstruction(
                            parts = listOf(GeminiRequest.Part(text = SYSTEM_PROMPT))
                        ),
                        generationConfig = GeminiRequest.GenerationConfig(temperature = 0.2f)
                    )
                    apiService.generateContent(apiKey, request)
                }

                val enhanced = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (enhanced.isNullOrBlank()) {
                    _error.value = "AI Enhancement failed. The model returned an empty response."
                    _isProcessing.value = false
                    return@launch
                }

                _enhancedText.value = enhanced

                // 3. Calculate Improvement Score
                _improvementScore.value = DiffUtils.calculateImprovementScore(extracted, enhanced)
                _isProcessing.value = false
                
                onCompletion()
            } catch (e: Exception) {
                e.printStackTrace()
                _error.value = "Enhancement error: ${e.localizedMessage ?: "Check connection and API key"}"
                _isProcessing.value = false
            }
        }
    }

    fun retryEnhance(context: Context, uri: Uri, onCompletion: () -> Unit) {
        enhanceResume(context, uri, onCompletion)
    }

    fun saveToHistory() {
        if (_originalText.value.isBlank() || _enhancedText.value.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val timestamp = System.currentTimeMillis()
                val entity = ResumeHistory(
                    fileName = _fileName.value,
                    dateEnhanced = timestamp,
                    improvementScore = _improvementScore.value,
                    originalText = _originalText.value,
                    enhancedText = _enhancedText.value
                )
                val insertedId = historyDao.insertHistory(entity)
                _isSaved.value = true

                // Background sync to Supabase database
                val supabaseKey = securePrefs.getSupabaseKey()
                if (supabaseKey.isNotBlank()) {
                    val row = SupabaseRow(
                        id = insertedId.toInt(),
                        fileName = _fileName.value,
                        dateEnhanced = timestamp,
                        improvementScore = _improvementScore.value,
                        originalText = _originalText.value,
                        enhancedText = _enhancedText.value
                    )
                    supabaseApiService.insertHistory(
                        apiKey = supabaseKey,
                        authorization = "Bearer $supabaseKey",
                        row = row
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    fun populateFromHistory(history: ResumeHistory) {
        _fileName.value = history.fileName
        _originalText.value = history.originalText
        _enhancedText.value = history.enhancedText
        _improvementScore.value = history.improvementScore
        _isSaved.value = true
    }

    fun clearError() {
        _error.value = null
    }

    companion object {
        private const val SYSTEM_PROMPT = """
You are a professional resume writer and career coach with 15 years of experience working with top companies.
The user will paste their resume text below. Your job is to enhance it for them using Resu EN's standards:

1. Fix all grammar, spelling, and punctuation errors
2. Rewrite every bullet point using powerful action verbs (Led, Built, Achieved, Delivered, Optimized, etc.)
3. Quantify accomplishments wherever reasonable (e.g., "Reduced load time by 40%", "Managed a team of 8")
4. Rewrite the professional summary to be compelling, confident, and concise (3–4 lines max)
5. Ensure consistent tone and tense throughout (past tense for old roles, present for current)
6. Add any clearly missing standard sections (e.g., Skills, Summary, Education) only if implied by context
7. Make the entire document ATS (Applicant Tracking System) optimized with relevant keywords
8. Return the full enhanced resume as clean plain text with section headers in ALL CAPS followed by a dashed divider

Important: Do NOT invent or add any fictional experience, companies, or skills. Only enhance what exists.
"""
    }
}
