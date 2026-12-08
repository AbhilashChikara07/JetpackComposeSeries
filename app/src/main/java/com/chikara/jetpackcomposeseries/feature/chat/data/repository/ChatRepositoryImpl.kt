package com.chikara.jetpackcomposeseries.feature.chat.data.repository

import com.chikara.jetpackcomposeseries.core.common.Logger
import com.chikara.jetpackcomposeseries.core.network.NetworkResult
import com.chikara.jetpackcomposeseries.feature.chat.data.local.ChatLocalDataSource
import com.chikara.jetpackcomposeseries.feature.chat.domain.model.ChatMessage
import com.chikara.jetpackcomposeseries.feature.chat.domain.repository.ChatRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ChatRepositoryImpl(
    private val localDataSource: ChatLocalDataSource
) : ChatRepository {

    override suspend fun getChatMessages(): NetworkResult<List<ChatMessage>> =
        withContext(Dispatchers.IO) {
            try {
                NetworkResult.Success(localDataSource.getMessages())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("ChatRepositoryImpl", "Failed to load chat messages", e)
                NetworkResult.Error(message = e.localizedMessage)
            }
        }
}
