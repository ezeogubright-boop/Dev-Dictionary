package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.data.local.database.DevDictionaryDatabase
import com.example.data.repository.TermRepository
import com.example.ui.components.DictionaryBottomNav
import com.example.ui.navigation.Screen
import com.example.ui.screens.AddWordScreen
import com.example.ui.screens.DatasetsScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.TermDetailScreen
import com.example.ui.theme.DevDictionaryTheme
import com.example.ui.viewmodel.DictionaryViewModel

class MainActivity : ComponentActivity() {

    private val database by lazy { DevDictionaryDatabase.getDatabase(this) }
    private val repository by lazy { TermRepository(database.termDao()) }
    private val viewModel: DictionaryViewModel by viewModels {
        DictionaryViewModel.Factory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            DevDictionaryTheme {
                DevDictionaryApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun DevDictionaryApp(viewModel: DictionaryViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val snackbarMessage by viewModel.snackbarMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Intercept back navigation when on secondary screens
    BackHandler(enabled = currentScreen != Screen.Home) {
        viewModel.navigateBack()
    }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissSnackbar()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            // Show bottom navigation on all main tabs
            if (currentScreen !is Screen.TermDetail) {
                DictionaryBottomNav(
                    currentScreen = currentScreen,
                    onNavigate = { screen -> viewModel.navigateTo(screen) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    if (targetState is Screen.TermDetail) {
                        // Entering Detail: Slide in from right with fade
                        (slideInHorizontally(
                            animationSpec = tween(280, easing = FastOutSlowInEasing),
                            initialOffsetX = { fullWidth -> (fullWidth * 0.35f).toInt() }
                        ) + fadeIn(animationSpec = tween(220))) togetherWith (
                            slideOutHorizontally(
                                animationSpec = tween(220, easing = FastOutSlowInEasing),
                                targetOffsetX = { fullWidth -> -(fullWidth * 0.15f).toInt() }
                            ) + fadeOut(animationSpec = tween(180))
                        )
                    } else if (initialState is Screen.TermDetail) {
                        // Exiting Detail: Slide out to right with fade
                        (slideInHorizontally(
                            animationSpec = tween(220, easing = FastOutSlowInEasing),
                            initialOffsetX = { fullWidth -> -(fullWidth * 0.15f).toInt() }
                        ) + fadeIn(animationSpec = tween(180))) togetherWith (
                            slideOutHorizontally(
                                animationSpec = tween(260, easing = FastOutSlowInEasing),
                                targetOffsetX = { fullWidth -> (fullWidth * 0.35f).toInt() }
                            ) + fadeOut(animationSpec = tween(200))
                        )
                    } else {
                        // Tab navigation: Clean crossfade with subtle scale
                        (fadeIn(animationSpec = tween(200)) + slideInHorizontally(
                            animationSpec = tween(220, easing = FastOutSlowInEasing),
                            initialOffsetX = { fullWidth -> (fullWidth * 0.06f).toInt() }
                        )) togetherWith (
                            fadeOut(animationSpec = tween(160)) + slideOutHorizontally(
                                animationSpec = tween(180, easing = FastOutSlowInEasing),
                                targetOffsetX = { fullWidth -> -(fullWidth * 0.06f).toInt() }
                            )
                        )
                    }
                },
                label = "ScreenTransition"
            ) { targetScreen ->
                when (targetScreen) {
                    is Screen.Home -> HomeScreen(viewModel = viewModel)
                    is Screen.Saved -> SavedScreen(viewModel = viewModel)
                    is Screen.AddWord -> AddWordScreen(viewModel = viewModel)
                    is Screen.History -> HistoryScreen(viewModel = viewModel)
                    is Screen.Scanner -> ScannerScreen(viewModel = viewModel)
                    is Screen.Datasets -> DatasetsScreen(viewModel = viewModel)
                    is Screen.TermDetail -> TermDetailScreen(
                        termId = targetScreen.termId,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}
