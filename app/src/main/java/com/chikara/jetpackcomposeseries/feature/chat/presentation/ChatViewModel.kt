package com.chikara.jetpackcomposeseries.feature.chat.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chikara.jetpackcomposeseries.core.common.DomainError
import com.chikara.jetpackcomposeseries.core.common.DomainResult
import com.chikara.jetpackcomposeseries.core.common.Logger
import com.chikara.jetpackcomposeseries.feature.chat.domain.usecase.GetChatMessagesUseCase
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChatViewModel(
    private val getChatMessagesUseCase: GetChatMessagesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Logger.e("ChatViewModel", "Unhandled chat coroutine exception", throwable)
        _uiState.update {
            it.copy(isLoading = false, error = DomainError.Unknown(throwable.localizedMessage))
        }
    }

    init {
        loadMessages()
    }

    fun loadMessages() {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch(exceptionHandler) {
            when (val result = getChatMessagesUseCase()) {
                is DomainResult.Success -> _uiState.update {
                    it.copy(isLoading = false, messages = result.data, error = null)
                }
                is DomainResult.Error -> _uiState.update {
                    it.copy(isLoading = false, error = result.error)
                }
            }
        }
    }
}
