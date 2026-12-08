package com.chikara.jetpackcomposeseries.feature.chat.domain.usecase

import com.chikara.jetpackcomposeseries.core.common.DomainResult
import com.chikara.jetpackcomposeseries.feature.chat.domain.model.ChatMessage
import com.chikara.jetpackcomposeseries.feature.chat.domain.repository.ChatRepository

class GetChatMessagesUseCase(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(): DomainResult<List<ChatMessage>> = repository.getChatMessages()
}
