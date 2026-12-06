package com.example.todo_api_app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class TodoViewModel : ViewModel() {

    var todo by mutableStateOf<Todo?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun loadTodo() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                todo = TodoApi.retrofitService.getTodo()
            } catch (e: Exception) {
                errorMessage = "Virhe ladattaessa TODO-tietoa: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
}
