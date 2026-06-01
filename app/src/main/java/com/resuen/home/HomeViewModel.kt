package com.resuen.home

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import com.resuen.core.utils.FileExtractor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {

    private val _selectedUri = MutableStateFlow<Uri?>(null)
    val selectedUri: StateFlow<Uri?> = _selectedUri

    private val _fileMeta = MutableStateFlow<FileExtractor.FileMeta?>(null)
    val fileMeta: StateFlow<FileExtractor.FileMeta?> = _fileMeta

    private val _errorState = MutableStateFlow<String?>(null)
    val errorState: StateFlow<String?> = _errorState

    fun selectFile(uri: Uri?, context: Context) {
        if (uri == null) {
            _selectedUri.value = null
            _fileMeta.value = null
            return
        }

        val meta = FileExtractor.getFileMeta(context, uri)
        if (meta == null) {
            _errorState.value = "Failed to read file metadata."
            return
        }

        if (meta.extension != "pdf" && meta.extension != "docx") {
            _errorState.value = "Unsupported format. Only PDF and DOCX files are allowed."
            _selectedUri.value = null
            _fileMeta.value = null
            return
        }

        _selectedUri.value = uri
        _fileMeta.value = meta
        _errorState.value = null
    }

    fun clearSelectedFile() {
        _selectedUri.value = null
        _fileMeta.value = null
        _errorState.value = null
    }

    fun clearError() {
        _errorState.value = null
    }
}
