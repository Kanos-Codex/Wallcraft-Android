package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.WallpaperTarget
import com.example.ui.screens.DevicePreviewScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.PresetsScreen
import com.example.ui.screens.StudioScreen

enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    STUDIO("Studio", Icons.Filled.Tune, Icons.Outlined.Tune),
    PREVIEW("Preview", Icons.Filled.PhoneAndroid, Icons.Outlined.PhoneAndroid),
    PRESETS("Presets", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    HISTORY("History", Icons.Filled.History, Icons.Outlined.History)
}

@Composable
fun MainScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf(MainTab.STUDIO) }
    val snackbarHostState = remember { SnackbarHostState() }

    val selectedMedia by viewModel.selectedMedia.collectAsStateWithLifecycle()
    val filterSettings by viewModel.filterSettings.collectAsStateWithLifecycle()
    val liveSettings by viewModel.liveSettings.collectAsStateWithLifecycle()
    val previewTarget by viewModel.previewTarget.collectAsStateWithLifecycle()
    val isApplying by viewModel.isApplying.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val historyList by viewModel.historyList.collectAsStateWithLifecycle()
    val favoritesList by viewModel.favoritesList.collectAsStateWithLifecycle()

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    // Handle back button when on Preview or Presets screen to return to Studio
    if (currentTab != MainTab.STUDIO) {
        BackHandler {
            currentTab = MainTab.STUDIO
        }
    }

    // When on Device Preview, show full immersion without bottom navigation bar
    if (currentTab == MainTab.PREVIEW) {
        DevicePreviewScreen(
            mediaItem = selectedMedia,
            filterSettings = filterSettings,
            liveSettings = liveSettings,
            target = previewTarget,
            onTargetChange = { viewModel.setPreviewTarget(it) },
            onApplyWallpaper = { target -> viewModel.applyWallpaper(context, target) },
            onBack = { currentTab = MainTab.STUDIO }
        )
    } else {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                NavigationBar(modifier = Modifier.testTag("bottom_nav_bar")) {
                    MainTab.values().forEach { tab ->
                        val isSelected = currentTab == tab
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                Crossfade(targetState = currentTab, label = "tab_transition") { tab ->
                    when (tab) {
                        MainTab.STUDIO -> {
                            StudioScreen(
                                mediaItem = selectedMedia,
                                filterSettings = filterSettings,
                                liveSettings = liveSettings,
                                isApplying = isApplying,
                                onMediaSelected = { uri -> viewModel.loadMediaUri(context, uri) },
                                onUpdateFilters = { viewModel.updateFilters(it) },
                                onResetFilters = { viewModel.resetFilters() },
                                onUpdateLiveSettings = { viewModel.updateLiveSettings(it) },
                                onApplyWallpaper = { target -> viewModel.applyWallpaper(context, target) },
                                onNavigateToPreview = { currentTab = MainTab.PREVIEW }
                            )
                        }
                        MainTab.PRESETS -> {
                            PresetsScreen(
                                onSelectPreset = { preset ->
                                    viewModel.selectPreset(preset)
                                    currentTab = MainTab.STUDIO
                                }
                            )
                        }
                        MainTab.HISTORY -> {
                            HistoryScreen(
                                historyList = historyList,
                                favoritesList = favoritesList,
                                onSelectForReapply = { item ->
                                    viewModel.selectMedia(item)
                                    currentTab = MainTab.STUDIO
                                },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onDelete = { viewModel.deleteHistoryItem(it) },
                                onClearAll = { viewModel.clearAllHistory() }
                            )
                        }
                        MainTab.PREVIEW -> {
                            // Handled in full-bleed mode above
                        }
                    }
                }
            }
        }
    }
}
