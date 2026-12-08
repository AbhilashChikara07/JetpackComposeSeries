package com.chikara.jetpackcomposeseries.feature.home.presentation

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.chikara.jetpackcomposeseries.R
import com.chikara.jetpackcomposeseries.core.designsystem.components.BottomNavItemDataClass
import com.chikara.jetpackcomposeseries.core.designsystem.components.CommonBottomNavigationBar
import com.chikara.jetpackcomposeseries.core.di.AppContainer
import com.chikara.jetpackcomposeseries.feature.auth.presentation.AuthViewModel
import com.chikara.jetpackcomposeseries.feature.chat.presentation.ChatScreen
import com.chikara.jetpackcomposeseries.feature.chat.presentation.ChatViewModel
import com.chikara.jetpackcomposeseries.feature.chat.presentation.ChatViewModelFactory
import com.chikara.jetpackcomposeseries.feature.movies.presentation.MoviesScreen
import com.chikara.jetpackcomposeseries.feature.movies.presentation.MoviesViewModel
import com.chikara.jetpackcomposeseries.feature.movies.presentation.MoviesViewModelFactory
import com.chikara.jetpackcomposeseries.feature.profile.presentation.ProfileScreen
import com.chikara.jetpackcomposeseries.feature.profile.presentation.ProfileViewModel
import com.chikara.jetpackcomposeseries.feature.profile.presentation.ProfileViewModelFactory

@Composable
fun HomeScreen(
    appContainer: AppContainer,
    authViewModel: AuthViewModel,
    onSignedOut: () -> Unit
) {
    val statusBarColor = colorResource(R.color.purple_100)
    val context = LocalContext.current
    val activity = context as? Activity
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val moviesViewModel: MoviesViewModel = viewModel(
        factory = MoviesViewModelFactory(appContainer.moviesRepository)
    )
    val chatViewModel: ChatViewModel = viewModel(
        factory = ChatViewModelFactory(appContainer.chatRepository)
    )
    val profileViewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(appContainer.profileRepository)
    )

    val bottomItems = listOf(
        BottomNavItemDataClass(stringResource(R.string.tab_movie), icon = Icons.Default.Home),
        BottomNavItemDataClass(stringResource(R.string.tab_chat), icon = Icons.Default.Email),
        BottomNavItemDataClass(stringResource(R.string.tab_more), icon = Icons.Default.Settings)
    )

    BackHandler { activity?.finishAffinity() }

    Scaffold(
        bottomBar = {
            CommonBottomNavigationBar(
                items = bottomItems,
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(statusBarColor)
                .padding(paddingValues)
                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 0.dp),
            contentAlignment = Alignment.Center
        ) {
            when (selectedTab) {
                0 -> MoviesScreen(viewModel = moviesViewModel)
                1 -> ChatScreen(viewModel = chatViewModel)
                2 -> ProfileScreen(
                    viewModel = profileViewModel,
                    onSignOut = {
                        authViewModel.signOut()
                        onSignedOut()
                    }
                )
            }
        }
    }
}
