package com.chakribarta.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.chakribarta.app.data.FirestoreNoticeRepository
import com.chakribarta.app.data.NoticeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FeedViewModel(
    private val repository: NoticeRepository = FirestoreNoticeRepository(),
    autoLoad: Boolean = true
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    init {
        if (autoLoad) {
            loadInitial()
        }
    }

    fun loadInitial() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val notices = repository.fetchPublishedNotices(forceServer = true)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        notices = notices,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = e.localizedMessage ?: "Unknown error"
                    )
                }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
            try {
                val notices = repository.fetchPublishedNotices(forceServer = true)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        notices = notices,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = e.localizedMessage ?: "Unknown error"
                    )
                }
            }
        }
    }

    class Factory(private val repository: NoticeRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FeedViewModel(repository = repository) as T
        }
    }
}
