package com.chikara.jetpackcomposeseries.feature.chat.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.chikara.jetpackcomposeseries.feature.chat.domain.repository.ChatRepository
import com.chikara.jetpackcomposeseries.feature.chat.domain.usecase.GetChatMessagesUseCase

class ChatViewModelFactory(
    private val repository: ChatRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
            return ChatViewModel(
                getChatMessagesUseCase = GetChatMessagesUseCase(repository)
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
