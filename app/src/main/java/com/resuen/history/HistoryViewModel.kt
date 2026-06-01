package com.resuen.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.resuen.core.utils.SecurePrefs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val historyDao: ResumeHistoryDao,
    private val securePrefs: SecurePrefs,
    private val supabaseApiService: SupabaseApiService
) : ViewModel() {

    // Automatically maps Room flow into Compose StateFlow, sorting by date descending
    val historyList: StateFlow<List<ResumeHistory>> = historyDao.getAllHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var recentlyDeletedItem: ResumeHistory? = null

    fun deleteHistory(item: ResumeHistory) {
        recentlyDeletedItem = item
        viewModelScope.launch(Dispatchers.IO) {
            historyDao.deleteHistory(item)
            try {
                val supabaseKey = securePrefs.getSupabaseKey()
                if (supabaseKey.isNotBlank()) {
                    supabaseApiService.deleteHistory(
                        apiKey = supabaseKey,
                        authorization = "Bearer $supabaseKey",
                        idFilter = "eq.${item.id}"
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun restoreRecentlyDeleted() {
        recentlyDeletedItem?.let { item ->
            viewModelScope.launch(Dispatchers.IO) {
                historyDao.insertHistory(item)
                try {
                    val supabaseKey = securePrefs.getSupabaseKey()
                    if (supabaseKey.isNotBlank()) {
                        val row = SupabaseRow(
                            id = item.id,
                            fileName = item.fileName,
                            dateEnhanced = item.dateEnhanced,
                            improvementScore = item.improvementScore,
                            originalText = item.originalText,
                            enhancedText = item.enhancedText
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
            recentlyDeletedItem = null
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            historyDao.clearAllHistory()
            try {
                val supabaseKey = securePrefs.getSupabaseKey()
                if (supabaseKey.isNotBlank()) {
                    // Delete all records in the table (by matching ID greater than 0)
                    supabaseApiService.deleteHistory(
                        apiKey = supabaseKey,
                        authorization = "Bearer $supabaseKey",
                        idFilter = "gt.0"
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

