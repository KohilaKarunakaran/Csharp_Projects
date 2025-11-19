package com.example.web.newui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.web.data.FinnaRepository
import com.example.web.data.FinnaResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface UiState {
    object Loading : UiState
    data class Success(val data: FinnaResponse) : UiState
    data class Error(val message: String) : UiState
}

class BooksViewModel(
    private val repo: FinnaRepository = FinnaRepository()
) : ViewModel() {

    private val _state = MutableStateFlow<UiState>(UiState.Loading)
    val state: StateFlow<UiState> = _state

    private val _query = MutableStateFlow("") // empty = show all by default
    val query: StateFlow<String> = _query

    init {
        // default: load all books using wildcard "*"
        searchBooks("")
    }

    fun searchBooks(keyword: String) {
        _state.value = UiState.Loading
        _query.value = keyword
        viewModelScope.launch {
            try {
                val res = repo.searchBooksByTerm(keyword)
                _state.value = UiState.Success(res)
            } catch (e: Exception) {
                _state.value = UiState.Error(e.localizedMessage ?: "Unknown error")
            }
        }
    }

    fun clearSearch() {
        // reset input + reload all books
        searchBooks("")
    }
}

