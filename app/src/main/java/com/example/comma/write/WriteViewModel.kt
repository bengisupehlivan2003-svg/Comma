package com.example.comma.write

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.comma.data.FirebaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class WriteViewModel : ViewModel() {

    private val repository = FirebaseRepository()

    private val _writeState = MutableStateFlow<WriteState>(WriteState.Idle)
    val writeState: StateFlow<WriteState> = _writeState

    fun publish(title: String, body: String, category: String) {
        if (title.isBlank() || body.isBlank()) {
            _writeState.value = WriteState.Error("Title and body cannot be empty")
            return
        }
        viewModelScope.launch {
            _writeState.value = WriteState.Loading
            try {
                repository.publishArticle(title, body, category)
                _writeState.value = WriteState.Success
            } catch (e: Exception) {
                _writeState.value = WriteState.Error(e.message ?: "Publish failed")
            }
        }
    }
}

sealed class WriteState {
    object Idle : WriteState()
    object Loading : WriteState()
    object Success : WriteState()
    data class Error(val message: String) : WriteState()
}