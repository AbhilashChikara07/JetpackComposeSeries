package com.chikara.jetpackcomposeseries.feature.chat.data.local

import com.chikara.jetpackcomposeseries.feature.chat.domain.model.ChatMessage

class ChatLocalDataSource {

    fun getMessages(): List<ChatMessage> = listOf(
        ChatMessage(id = "1", sender = "John", message = "Hey there!"),
        ChatMessage(id = "2", sender = "Lisa", message = "Let's meet tomorrow"),
        ChatMessage(id = "3", sender = "David", message = "Got it!"),
        ChatMessage(id = "4", sender = "Emma", message = "Thanks!")
    )
}
