package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.viewmodel.KingdomViewModel

sealed class KingdomTab(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Dashboard : KingdomTab("dashboard", "Dashboard", Icons.Filled.Dashboard)
    object Library : KingdomTab("library", "Library", Icons.Filled.MenuBook)
    object ChapterVideos : KingdomTab("videos", "Classroom", Icons.Filled.PlayLesson)
    object LiveHub : KingdomTab("live", "Live Hub", Icons.Filled.LiveTv)
    object Savings : KingdomTab("saved", "Treasury", Icons.Filled.Casino) // Custom representation
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContainer(
    userEmail: String,
    viewModel: KingdomViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf<KingdomTab>(KingdomTab.Dashboard) }
    var initialLibraryType by remember { mutableStateOf("QUESTION_PAPER") }

    val activeVideo by viewModel.activeVideo.collectAsState()
    val activeLiveClass by viewModel.activeLiveClass.collectAsState()

    // Determine if we should show bottom navigation (immersion mode hides navigation when video is maximized)
    val showNavigation = activeVideo == null && activeLiveClass == null

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            if (showNavigation) {
                val isOfflineMode by viewModel.isOfflineMode.collectAsState()
                Column {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = if (isOfflineMode) "👑 CONCEPT KINGDOM (OFFLINE)" else "👑 CONCEPT KINGDOM",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                letterSpacing = 1.sp
                            )
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            titleContentColor = if (isOfflineMode) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    )
                    if (isOfflineMode) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Simulated Offline Mode Active • Viewing Only Local Files",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (showNavigation) {
                NavigationBar(
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .testTag("bottom_nav_bar")
                ) {
                    val tabs = listOf(
                        KingdomTab.Dashboard,
                        KingdomTab.Library,
                        KingdomTab.ChapterVideos,
                        KingdomTab.LiveHub,
                        KingdomTab.Savings
                    )

                    tabs.forEach { tab ->
                        val isSelected = activeTab == tab
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { activeTab = tab },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = "${tab.title} tab item"
                                )
                            },
                            label = {
                                Text(
                                    text = tab.title,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 11.sp
                                )
                            },
                            modifier = Modifier.testTag("nav_tab_${tab.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(if (showNavigation) innerPadding else PaddingValues(0.dp))
        ) {
            // Screen router state switcher
            AnimatedContent(
                targetState = activeTab,
                label = "nav_transition",
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                }
            ) { tab ->
                when (tab) {
                    KingdomTab.Dashboard -> {
                        DashboardScreen(
                            viewModel = viewModel,
                            onNavigateToLibrary = { typeFilter ->
                                initialLibraryType = typeFilter
                                activeTab = KingdomTab.Library
                            },
                            onNavigateToVideo = {
                                activeTab = KingdomTab.ChapterVideos
                            },
                            onNavigateToLive = { liveClass ->
                                viewModel.startLiveClassSession(liveClass)
                                activeTab = KingdomTab.LiveHub
                            }
                        )
                    }
                    KingdomTab.Library -> {
                        StudyMaterialScreen(
                            viewModel = viewModel,
                            initialTypeFilter = initialLibraryType
                        )
                    }
                    KingdomTab.ChapterVideos -> {
                        VideoTutorialScreen(
                            viewModel = viewModel
                        )
                    }
                    KingdomTab.LiveHub -> {
                        LiveClassesScreen(
                            viewModel = viewModel,
                            userEmail = userEmail
                        )
                    }
                    KingdomTab.Savings -> {
                        SavedKingdomScreen(
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }
}
