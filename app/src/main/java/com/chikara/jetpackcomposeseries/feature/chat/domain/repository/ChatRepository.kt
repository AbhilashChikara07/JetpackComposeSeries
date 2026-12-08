package com.chikara.jetpackcomposeseries.feature.chat.domain.repository

import com.chikara.jetpackcomposeseries.core.common.DomainResult
import com.chikara.jetpackcomposeseries.feature.chat.domain.model.ChatMessage

interface ChatRepository {
    suspend fun getChatMessages(): DomainResult<List<ChatMessage>>
}
