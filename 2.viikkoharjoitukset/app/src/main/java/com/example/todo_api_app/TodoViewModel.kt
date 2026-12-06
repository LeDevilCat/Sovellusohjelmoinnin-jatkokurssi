package com.example.todo_api_app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class TodoViewModel : ViewModel() {

    var todos by mutableStateOf<List<Todo>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun loadTodos() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                todos = TodoApi.retrofitService.getTodos().take(20)
            } catch (e: Exception) {
                errorMessage = "Virhe ladattaessa TODO-listaa: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
}
