package com.chikara.jetpackcomposeseries.feature.chat.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chikara.jetpackcomposeseries.R
import com.chikara.jetpackcomposeseries.core.designsystem.components.LoadingIndicator
import com.chikara.jetpackcomposeseries.core.designsystem.components.toDisplayMessage
import com.chikara.jetpackcomposeseries.core.designsystem.theme.AppTypography

@Composable
fun ChatScreen(
    viewModel: ChatViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.chats),
            style = AppTypography.headlineLarge[28]!!,
            color = colorResource(R.color.purple_700),
        )
        Spacer(modifier = Modifier.height(8.dp))

        when {
            uiState.isLoading -> LoadingIndicator()
            uiState.error != null -> Text(
                text = uiState.error!!.toDisplayMessage(),
                style = AppTypography.bodyMedium[14]!!,
                color = colorResource(R.color.gray_700)
            )
            else -> LazyColumn {
                items(uiState.messages, key = { it.id }) { chat ->
                    Text(
                        text = stringResource(R.string.chat_message_format, chat.sender, chat.message),
                        style = AppTypography.headlineMedium[16]!!,
                        color = colorResource(R.color.gray_A700),
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
            }
        }
    }
}
