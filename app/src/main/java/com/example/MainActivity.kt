package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.ui.graphics.Color
import com.example.ui.admin.AdminScreen
import com.example.ui.ai.AIToolDetailScreen
import com.example.ui.ai.AIToolsScreen
import com.example.ui.components.InamBottomNavBar
import com.example.ui.home.HomeScreen
import com.example.ui.photo.PhotoEditorScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.profile.SubscriptionScreen
import com.example.ui.projects.ProjectsScreen
import com.example.ui.templates.TemplateDetailScreen
import com.example.ui.templates.TemplatesScreen
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.video.VideoEditorScreen
import com.example.ui.viewmodel.InamViewModel
import com.example.ui.viewmodel.PhotoEditorViewModel
import com.example.ui.viewmodel.ScreenDestination
import com.example.ui.viewmodel.VideoEditorViewModel

class MainActivity : ComponentActivity() {

    private val mainViewModel: InamViewModel by viewModels()
    private val photoViewModel: PhotoEditorViewModel by viewModels()
    private val videoViewModel: VideoEditorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val currentScreen by mainViewModel.currentScreen.collectAsState()
                val toastMessage by mainViewModel.toastMessage.collectAsState()
                val snackbarHostState = remember { SnackbarHostState() }

                // Toast message observer
                LaunchedEffect(toastMessage) {
                    toastMessage?.let { msg ->
                        Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
                        mainViewModel.clearToast()
                    }
                }

                // Handle system back navigation
                BackHandler {
                    val handled = mainViewModel.navigateBack()
                    if (!handled) {
                        finish()
                    }
                }

                val showBottomNav = when (currentScreen) {
                    is ScreenDestination.Home,
                    is ScreenDestination.Templates,
                    is ScreenDestination.AITools,
                    is ScreenDestination.Projects,
                    is ScreenDestination.Profile -> true
                    else -> false
                }

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DarkBackground),
                    containerColor = DarkBackground,
                    contentColor = Color.White,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (showBottomNav) {
                            InamBottomNavBar(
                                currentDestination = currentScreen,
                                onNavigate = { destination ->
                                    mainViewModel.navigateTo(destination)
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (val dest = currentScreen) {
                            is ScreenDestination.Home -> HomeScreen(viewModel = mainViewModel)
                            is ScreenDestination.PhotoEditor -> PhotoEditorScreen(
                                mainViewModel = mainViewModel,
                                editorViewModel = photoViewModel
                            )
                            is ScreenDestination.VideoEditor -> VideoEditorScreen(
                                mainViewModel = mainViewModel,
                                videoViewModel = videoViewModel
                            )
                            is ScreenDestination.AITools -> AIToolsScreen(viewModel = mainViewModel)
                            is ScreenDestination.AIToolDetail -> AIToolDetailScreen(
                                toolType = dest.toolType,
                                viewModel = mainViewModel
                            )
                            is ScreenDestination.Templates -> TemplatesScreen(viewModel = mainViewModel)
                            is ScreenDestination.TemplateDetail -> TemplateDetailScreen(
                                template = dest.template,
                                viewModel = mainViewModel
                            )
                            is ScreenDestination.Projects -> ProjectsScreen(viewModel = mainViewModel)
                            is ScreenDestination.Profile -> ProfileScreen(viewModel = mainViewModel)
                            is ScreenDestination.Subscription -> SubscriptionScreen(viewModel = mainViewModel)
                            is ScreenDestination.AdminDashboard -> AdminScreen(viewModel = mainViewModel)
                            else -> HomeScreen(viewModel = mainViewModel)
                        }
                    }
                }
            }
        }
    }
}
