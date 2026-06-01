package com.resuen.profile

import androidx.lifecycle.ViewModel
import com.resuen.core.utils.SecurePrefs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val securePrefs: SecurePrefs
) : ViewModel() {

    private val _geminiApiKey = MutableStateFlow("")
    val geminiApiKey: StateFlow<String> = _geminiApiKey

    private val _userEmail = MutableStateFlow("")
    val userEmail: StateFlow<String> = _userEmail

    private val _userName = MutableStateFlow("")
    val userName: StateFlow<String> = _userName

    init {
        loadProfileData()
    }

    fun loadProfileData() {
        _geminiApiKey.value = securePrefs.getGeminiApiKey()
        _userEmail.value = securePrefs.getUserEmail().ifBlank { "achiever@resuen.com" }
        _userName.value = securePrefs.getUserName().ifBlank { "Resu EN Achiever" }
    }

    fun saveGeminiApiKey(key: String) {
        securePrefs.saveGeminiApiKey(key)
        _geminiApiKey.value = key
    }
}
