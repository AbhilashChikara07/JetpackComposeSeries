package com.chikara.jetpackcomposeseries.feature.chat.presentation

import com.chikara.jetpackcomposeseries.core.common.DomainError
import com.chikara.jetpackcomposeseries.feature.chat.domain.model.ChatMessage

data class ChatUiState(
    val isLoading: Boolean = true,
    val messages: List<ChatMessage> = emptyList(),
    val error: DomainError? = null
)
