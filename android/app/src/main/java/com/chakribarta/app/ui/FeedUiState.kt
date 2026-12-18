package com.chakribarta.app.ui

import com.chakribarta.app.data.Notice

data class FeedUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val notices: List<Notice> = emptyList(),
    val errorMessage: String? = null
)
