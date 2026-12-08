package com.chikara.jetpackcomposeseries.feature.chat.domain.model

data class ChatMessage(
    val id: String,
    val sender: String,
    val message: String
)
