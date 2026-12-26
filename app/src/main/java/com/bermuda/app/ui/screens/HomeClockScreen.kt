package com.bermuda.app.ui.screens

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bermuda.app.audio.AudioEngineState
import com.bermuda.app.core.model.AppLanguage
import com.bermuda.app.core.model.AppSettings
import com.bermuda.app.core.model.ClockPosition
import com.bermuda.app.core.util.DateTimeUtils
import com.bermuda.app.data.local.TaskEntity
import com.bermuda.app.ui.components.BermudaClockDisplay
import com.bermuda.app.ui.components.GlassCard
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun HomeClockScreen(
    settings: AppSettings,
    tasks: List<TaskEntity>,
    audioState: AudioEngineState,
    onToggleTask: (TaskEntity) -> Unit,
    onTogglePlayPauseAudio: () -> Unit,
    onStopAudio: () -> Unit,
    onToggleMinimalMode: () -> Unit,
    onToggleImmersive: () -> Unit,
    onNavigateClockLibrary: () -> Unit,
    onNavigateWallpapers: () -> Unit,
    onNavigateScenes: () -> Unit,
    onNavigateNotes: () -> Unit,
    onNavigateSettings: () -> Unit,
    onNavigateSounds: () -> Unit
) {
    val isAr = settings.language == AppLanguage.ARABIC
    val accent = Color(settings.customAccentHex ?: settings.accentPreset.hex)
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    var currentTime by remember { mutableStateOf(LocalTime.now()) }
    var currentDate by remember { mutableStateOf(LocalDate.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = LocalTime.now()
            currentDate = LocalDate.now()
            delay(500L)
        }
    }

    val todayEpoch = DateTimeUtils.todayEpochDay()
    val todayTasks = remember(tasks, todayEpoch) {
        tasks.filter { !it.isCompleted && it.dueDateEpochDay <= todayEpoch }.take(3)
    }

    val clockAlignment = when (settings.clockConfig.position) {
        ClockPosition.TOP -> Alignment.TopCenter
        ClockPosition.CENTER -> Alignment.Center
        ClockPosition.BOTTOM -> Alignment.BottomCenter
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                if (settings.minimalClockOnlyMode) onToggleMinimalMode()
            }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .statusBarsPadding()
    ) {
        // Top Quick Action Bar (hidden in Clock-Only Stand Mode)
        AnimatedVisibility(
            visible = !settings.minimalClockOnlyMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "BERMUDA",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White.copy(alpha = 0.92f),
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (isAr) "وقتك. مساحتك. هدوؤك." else "Your time. Your space. Your calm.",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onToggleImmersive) {
                            Icon(
                                imageVector = if (settings.immersiveFullScreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                contentDescription = "Fullscreen",
                                tint = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        IconButton(onClick = onNavigateNotes) {
                            Icon(
                                imageVector = Icons.Rounded.EditNote,
                                contentDescription = "Notes",
                                tint = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        IconButton(onClick = onNavigateSettings) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings",
                                tint = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        AssistChip(
                            onClick = onNavigateClockLibrary,
                            label = { Text(if (isAr) "الساعات" else "Clocks") },
                            leadingIcon = { Icon(Icons.Rounded.Schedule, null, Modifier.size(16.dp)) }
                        )
                    }
                    item {
                        AssistChip(
                            onClick = onNavigateWallpapers,
                            label = { Text(if (isAr) "الخلفيات" else "Wallpapers") },
                            leadingIcon = { Icon(Icons.Rounded.Wallpaper, null, Modifier.size(16.dp)) }
                        )
                    }
                    item {
                        AssistChip(
                            onClick = onNavigateScenes,
                            label = { Text(if (isAr) "المشاهد" else "Scenes") },
                            leadingIcon = { Icon(Icons.Rounded.AutoAwesome, null, Modifier.size(16.dp)) }
                        )
                    }
                    item {
                        AssistChip(
                            onClick = onToggleMinimalMode,
                            label = { Text(if (isAr) "وضع الساعة فقط" else "Clock Only") }
                        )
                    }
                }
            }
        }

        // Responsive Landscape vs Portrait main content
        if (isLandscape && !settings.minimalClockOnlyMode) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 82.dp, bottom = 76.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BermudaClockDisplay(
                    time = currentTime,
                    date = currentDate,
                    config = settings.clockConfig,
                    accentColor = accent,
                    isArabic = isAr,
                    modifier = Modifier.weight(1.2f)
                )
                Column(
                    modifier = Modifier
                        .weight(0.9f)
                        .padding(start = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (settings.showHomeAudioControls) {
                        HomeAudioMiniCard(
                            isAr = isAr,
                            audioState = audioState,
                            accent = accent,
                            onTogglePlayPause = onTogglePlayPauseAudio,
                            onStop = onStopAudio,
                            onOpenMixer = onNavigateSounds
                        )
                    }
                    if (settings.showHomeTasks && todayTasks.isNotEmpty()) {
                        HomeTasksPreviewCard(
                            isAr = isAr,
                            tasks = todayTasks,
                            onToggleTask = onToggleTask
                        )
                    }
                }
            }
        } else {
            // Portrait or Minimal Clock-Only Stand Mode
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = if (settings.minimalClockOnlyMode) 24.dp else 108.dp,
                        bottom = if (settings.minimalClockOnlyMode) 24.dp else 180.dp
                    ),
                contentAlignment = clockAlignment
            ) {
                BermudaClockDisplay(
                    time = currentTime,
                    date = currentDate,
                    config = settings.clockConfig,
                    accentColor = accent,
                    isArabic = isAr
                )
            }

            // Bottom Cards (hidden in Clock-Only Stand Mode)
            AnimatedVisibility(
                visible = !settings.minimalClockOnlyMode,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 86.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (settings.showHomeTasks && todayTasks.isNotEmpty()) {
                        HomeTasksPreviewCard(
                            isAr = isAr,
                            tasks = todayTasks,
                            onToggleTask = onToggleTask
                        )
                    }
                    if (settings.showHomeAudioControls) {
                        HomeAudioMiniCard(
                            isAr = isAr,
                            audioState = audioState,
                            accent = accent,
                            onTogglePlayPause = onTogglePlayPauseAudio,
                            onStop = onStopAudio,
                            onOpenMixer = onNavigateSounds
                        )
                    }
                }
            }
        }

        if (settings.minimalClockOnlyMode) {
            Text(
                text = if (isAr) "المس الشاشة لإظهار العناصر" else "Tap anywhere to show controls",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.45f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
            )
        }
    }
}

@Composable
private fun HomeAudioMiniCard(
    isAr: Boolean,
    audioState: AudioEngineState,
    accent: Color,
    onTogglePlayPause: () -> Unit,
    onStop: () -> Unit,
    onOpenMixer: () -> Unit
) {
    GlassCard(onClick = onOpenMixer, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isAr) "الأصوات المحيطة" else "Ambient Mixer",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val subtitle = when {
                    audioState.activeEntries.isEmpty() -> if (isAr) "اضغط لاختيار الأصوات" else "Tap to choose sounds"
                    audioState.isPlaying -> if (isAr) "${audioState.activeEntries.size} أصوات تعمل الآن" else "${audioState.activeEntries.size} active tracks"
                    else -> if (isAr) "متوقف مؤقتًا" else "Paused"
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = accent
                )
            }
            if (audioState.activeEntries.isNotEmpty()) {
                Row {
                    IconButton(onClick = onTogglePlayPause) {
                        Icon(
                            imageVector = if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = accent
                        )
                    }
                    IconButton(onClick = onStop) {
                        Icon(
                            imageVector = Icons.Rounded.Stop,
                            contentDescription = "Stop",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTasksPreviewCard(
    isAr: Boolean,
    tasks: List<TaskEntity>,
    onToggleTask: (TaskEntity) -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = if (isAr) "مهام اليوم" else "Today's Focus",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        tasks.forEach { task ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleTask(task) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (task.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
