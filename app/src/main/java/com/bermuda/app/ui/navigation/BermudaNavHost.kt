package com.bermuda.app.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bermuda.app.core.model.AppLanguage
import com.bermuda.app.ui.components.BermudaWallpaperBackground
import com.bermuda.app.ui.screens.ClockLibraryScreen
import com.bermuda.app.ui.screens.FocusTimerScreen
import com.bermuda.app.ui.screens.HomeClockScreen
import com.bermuda.app.ui.screens.NotesScreen
import com.bermuda.app.ui.screens.ScenesScreen
import com.bermuda.app.ui.screens.SettingsScreen
import com.bermuda.app.ui.screens.SoundsMixerScreen
import com.bermuda.app.ui.screens.TasksScreen
import com.bermuda.app.ui.screens.WallpapersScreen
import com.bermuda.app.ui.viewmodel.MainViewModel

sealed class BermudaRoute(val route: String, val labelAr: String, val labelEn: String, val icon: ImageVector? = null) {
    data object Home : BermudaRoute("home", "الرئيسية", "Clock", Icons.Rounded.Schedule)
    data object Sounds : BermudaRoute("sounds", "الأصوات", "Sounds", Icons.Rounded.GraphicEq)
    data object Tasks : BermudaRoute("tasks", "المهام", "Tasks", Icons.Rounded.CheckCircle)
    data object Focus : BermudaRoute("focus", "التركيز", "Focus", Icons.Rounded.Timer)
    data object Scenes : BermudaRoute("scenes", "المشاهد", "Scenes", Icons.Rounded.AutoAwesome)
    data object Clocks : BermudaRoute("clocks", "الساعات", "Clocks")
    data object Wallpapers : BermudaRoute("wallpapers", "الخلفيات", "Wallpapers")
    data object Notes : BermudaRoute("notes", "المفكرة", "Notes")
    data object Settings : BermudaRoute("settings", "الإعدادات", "Settings")
}

private val bottomTabs = listOf(
    BermudaRoute.Home,
    BermudaRoute.Sounds,
    BermudaRoute.Tasks,
    BermudaRoute.Focus,
    BermudaRoute.Scenes
)

@Composable
fun BermudaRoot(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: BermudaRoute.Home.route

    val settings by viewModel.settings.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val sounds by viewModel.sounds.collectAsState()
    val mixes by viewModel.mixes.collectAsState()
    val customWallpapers by viewModel.customWallpapers.collectAsState()
    val favoriteIds by viewModel.favoriteWallpaperIds.collectAsState()
    val focusState by viewModel.focusState.collectAsState()
    val focusSessions by viewModel.focusSessions.collectAsState()
    val scenes by viewModel.scenes.collectAsState()
    val audioState by viewModel.audioState.collectAsState()

    val isAr = settings.language == AppLanguage.ARABIC
    val accent = Color(settings.customAccentHex ?: settings.accentPreset.hex)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val showBottomBar = bottomTabs.any { it.route == currentRoute } && !settings.minimalClockOnlyMode

    Box(modifier = Modifier.fillMaxSize()) {
        // Persistent animated wallpaper layer behind all screens
        BermudaWallpaperBackground(
            activeWallpaperId = settings.activeWallpaperId,
            customWallpapers = customWallpapers,
            liveEffect = settings.liveEffect,
            dimAlpha = if (currentRoute == BermudaRoute.Home.route) settings.wallpaperDimAlpha else 0.72f,
            batterySaver = settings.batterySaverAnimations
        )

        NavHost(
            navController = navController,
            startDestination = BermudaRoute.Home.route,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(BermudaRoute.Home.route) {
                HomeClockScreen(
                    settings = settings,
                    tasks = tasks,
                    audioState = audioState,
                    onToggleTask = viewModel::toggleTaskComplete,
                    onTogglePlayPauseAudio = viewModel::togglePlayPauseAudio,
                    onStopAudio = viewModel::stopAllAudio,
                    onToggleMinimalMode = { viewModel.updateSettings { it.copy(minimalClockOnlyMode = !it.minimalClockOnlyMode) } },
                    onToggleImmersive = { viewModel.updateSettings { it.copy(immersiveFullScreen = !it.immersiveFullScreen) } },
                    onNavigateClockLibrary = { navController.navigate(BermudaRoute.Clocks.route) },
                    onNavigateWallpapers = { navController.navigate(BermudaRoute.Wallpapers.route) },
                    onNavigateScenes = { navController.navigate(BermudaRoute.Scenes.route) },
                    onNavigateNotes = { navController.navigate(BermudaRoute.Notes.route) },
                    onNavigateSettings = { navController.navigate(BermudaRoute.Settings.route) },
                    onNavigateSounds = { navController.navigate(BermudaRoute.Sounds.route) }
                )
            }

            composable(BermudaRoute.Sounds.route) {
                SoundsMixerScreen(
                    settings = settings,
                    sounds = sounds,
                    mixes = mixes,
                    audioState = audioState,
                    onToggleSound = viewModel::toggleSound,
                    onSetVolume = viewModel::setTrackVolume,
                    onToggleMute = viewModel::toggleTrackMute,
                    onRemoveTrack = viewModel::removeTrack,
                    onTogglePlayPause = viewModel::togglePlayPauseAudio,
                    onStopAll = viewModel::stopAllAudio,
                    onSaveMix = viewModel::saveCurrentMix,
                    onApplyMix = viewModel::applyMix,
                    onDeleteMix = viewModel::deleteMix,
                    onImportAudio = viewModel::importAudioFile,
                    onUpdateSound = viewModel::updateSound,
                    onDeleteCustomSound = viewModel::deleteCustomSound,
                    onStartSleepTimer = viewModel::startSleepTimer,
                    onCancelSleepTimer = viewModel::cancelSleepTimer
                )
            }

            composable(BermudaRoute.Tasks.route) {
                TasksScreen(
                    settings = settings,
                    tasks = tasks,
                    onAddTask = viewModel::addTask,
                    onUpdateTask = viewModel::updateTask,
                    onToggleComplete = viewModel::toggleTaskComplete,
                    onDeleteTask = viewModel::deleteTask
                )
            }

            composable(BermudaRoute.Focus.route) {
                FocusTimerScreen(
                    settings = settings,
                    focusState = focusState,
                    sessions = focusSessions,
                    onSelectMode = viewModel::setFocusMode,
                    onStartPause = viewModel::startPauseFocusTimer,
                    onReset = viewModel::resetFocusTimer,
                    onConfigurePomodoro = viewModel::configurePomodoro,
                    onToggleChime = { enabled -> viewModel.updateSettings { it.copy(focusChimeEnabled = enabled) } }
                )
            }

            composable(BermudaRoute.Scenes.route) {
                ScenesScreen(
                    settings = settings,
                    scenes = scenes,
                    onApplyScene = { scene ->
                        viewModel.applyScene(scene)
                        navController.navigate(BermudaRoute.Home.route) {
                            popUpTo(BermudaRoute.Home.route) { inclusive = true }
                        }
                    },
                    onSaveCurrentScene = viewModel::saveCurrentAsScene,
                    onDeleteScene = viewModel::deleteScene
                )
            }

            composable(BermudaRoute.Clocks.route) {
                ClockLibraryScreen(
                    settings = settings,
                    onUpdateClock = viewModel::updateClockConfig,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(BermudaRoute.Wallpapers.route) {
                WallpapersScreen(
                    settings = settings,
                    customWallpapers = customWallpapers,
                    favoriteIds = favoriteIds,
                    onSelectWallpaper = viewModel::selectWallpaper,
                    onToggleFavorite = viewModel::toggleWallpaperFavorite,
                    onImportWallpaper = viewModel::importWallpaper,
                    onDeleteCustomWallpaper = viewModel::deleteCustomWallpaper,
                    onUpdateLiveEffect = { eff -> viewModel.updateSettings { it.copy(liveEffect = eff) } },
                    onUpdateDimAlpha = { alpha -> viewModel.updateSettings { it.copy(wallpaperDimAlpha = alpha) } },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(BermudaRoute.Notes.route) {
                NotesScreen(
                    settings = settings,
                    notes = notes,
                    onSaveNote = viewModel::saveNote,
                    onTogglePin = viewModel::toggleNotePin,
                    onDeleteNote = viewModel::deleteNote,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(BermudaRoute.Settings.route) {
                SettingsScreen(
                    settings = settings,
                    onUpdateSettings = viewModel::updateSettings,
                    onExportBackup = viewModel::exportBackup,
                    onRestoreBackup = viewModel::restoreBackup,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        // Snackbar Host
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (showBottomBar) 88.dp else 20.dp)
        )

        // Floating Calm Bottom Navigation Bar
        AnimatedVisibility(
            visible = showBottomBar,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f))
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(26.dp))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                bottomTabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                navController.navigate(tab.route) {
                                    popUpTo(BermudaRoute.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        tab.icon?.let {
                            Icon(
                                imageVector = it,
                                contentDescription = tab.labelEn,
                                tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = if (isAr) tab.labelAr else tab.labelEn,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
