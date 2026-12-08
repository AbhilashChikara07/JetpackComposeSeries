package com.chikara.jetpackcomposeseries.feature.chat.domain.repository

import com.chikara.jetpackcomposeseries.core.network.NetworkResult
import com.chikara.jetpackcomposeseries.feature.chat.domain.model.ChatMessage

interface ChatRepository {
    suspend fun getChatMessages(): NetworkResult<List<ChatMessage>>
}
