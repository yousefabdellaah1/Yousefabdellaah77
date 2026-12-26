package com.bermuda.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bermuda.app.core.model.AppLanguage
import com.bermuda.app.core.model.AppSettings
import com.bermuda.app.core.model.FocusMode
import com.bermuda.app.core.util.DateTimeUtils
import com.bermuda.app.data.local.FocusSessionEntity
import com.bermuda.app.ui.components.GlassCard
import com.bermuda.app.ui.components.ScreenHeader
import com.bermuda.app.ui.viewmodel.FocusTimerUiState
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun FocusTimerScreen(
    settings: AppSettings,
    focusState: FocusTimerUiState,
    sessions: List<FocusSessionEntity>,
    onSelectMode: (FocusMode) -> Unit,
    onStartPause: () -> Unit,
    onReset: () -> Unit,
    onConfigurePomodoro: (Int, Int, Int) -> Unit,
    onToggleChime: (Boolean) -> Unit
) {
    val isAr = settings.language == AppLanguage.ARABIC
    val accent = Color(settings.customAccentHex ?: settings.accentPreset.hex)

    val today = remember { LocalDate.now() }
    val weekAgo = remember { today.minusDays(6) }

    val todayMinutes = remember(sessions, today) {
        sessions.filter {
            Instant.ofEpochMilli(it.completedAt).atZone(ZoneId.systemDefault()).toLocalDate() == today
        }.sumOf { it.durationSeconds } / 60
    }
    val weeklyMinutes = remember(sessions, weekAgo) {
        sessions.filter {
            Instant.ofEpochMilli(it.completedAt).atZone(ZoneId.systemDefault()).toLocalDate() >= weekAgo
        }.sumOf { it.durationSeconds } / 60
    }

    val progress = remember(focusState) {
        when {
            focusState.mode == FocusMode.STOPWATCH -> (focusState.remainingOrElapsedSeconds % 60) / 60f
            focusState.targetSeconds > 0 -> focusState.remainingOrElapsedSeconds.toFloat() / focusState.targetSeconds.toFloat()
            else -> 0f
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        ScreenHeader(
            title = if (isAr) "مؤقت التركيز" else "Focus Timer",
            subtitle = if (isAr) "بومودورو، تنازلي، ومؤقت عادي مع إحصائيات" else "Pomodoro, countdown & stopwatch with stats"
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FocusMode.entries.forEach { mode ->
                        FilterChip(
                            selected = focusState.mode == mode,
                            onClick = { onSelectMode(mode) },
                            label = { Text(if (isAr) mode.labelAr else mode.labelEn) }
                        )
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (focusState.isBreakPhase) {
                                if (isAr) "وقت الراحة" else "Break Time"
                            } else {
                                if (isAr) "جلسة تركيز ${focusState.currentSessionIndex}/${focusState.totalSessions}"
                                else "Session ${focusState.currentSessionIndex}/${focusState.totalSessions}"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = accent
                        )
                        Spacer(Modifier.height(16.dp))
                        Box(contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.size(200.dp)) {
                                val stroke = 8.dp.toPx()
                                drawCircle(color = Color.White.copy(alpha = 0.12f), style = Stroke(width = stroke))
                                drawArc(
                                    color = if (focusState.isBreakPhase) Color(0xFF5FA8B8) else accent,
                                    startAngle = -90f,
                                    sweepAngle = progress * 360f,
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                text = DateTimeUtils.formatDurationSeconds(focusState.remainingOrElapsedSeconds),
                                fontSize = 42.sp,
                                fontWeight = FontWeight.Light,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(onClick = onStartPause) {
                                Icon(if (focusState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null)
                                Text(
                                    if (focusState.isRunning) {
                                        if (isAr) " إيقاف مؤقت" else " Pause"
                                    } else {
                                        if (isAr) " ابدأ" else " Start"
                                    }
                                )
                            }
                            OutlinedButton(onClick = onReset) {
                                Icon(Icons.Rounded.Refresh, null)
                                Text(if (isAr) " إعادة" else " Reset")
                            }
                        }
                    }
                }
            }

            // Pomodoro customization
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(if (isAr) "إعدادات المؤقت" else "Timer Settings", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("${if (isAr) "مدة التركيز" else "Focus duration"}: ${settings.focusWorkMinutes} ${if (isAr) "د" else "min"}")
                    Slider(
                        value = settings.focusWorkMinutes.toFloat(),
                        onValueChange = { onConfigurePomodoro(it.toInt(), settings.focusBreakMinutes, settings.focusTotalSessions) },
                        valueRange = 5f..90f
                    )
                    Text("${if (isAr) "مدة الراحة" else "Break duration"}: ${settings.focusBreakMinutes} ${if (isAr) "د" else "min"}")
                    Slider(
                        value = settings.focusBreakMinutes.toFloat(),
                        onValueChange = { onConfigurePomodoro(settings.focusWorkMinutes, it.toInt(), settings.focusTotalSessions) },
                        valueRange = 1f..30f
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (isAr) "صوت بداية وانتهاء الجلسة" else "Start / End chime")
                        Switch(checked = settings.focusChimeEnabled, onCheckedChange = onToggleChime)
                    }
                }
            }

            // Stats
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassCard(modifier = Modifier.weight(1f)) {
                        Text(if (isAr) "اليوم" else "Today", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$todayMinutes ${if (isAr) "دقيقة" else "min"}", style = MaterialTheme.typography.headlineMedium, color = accent)
                    }
                    GlassCard(modifier = Modifier.weight(1f)) {
                        Text(if (isAr) "الأسبوع" else "This Week", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$weeklyMinutes ${if (isAr) "دقيقة" else "min"}", style = MaterialTheme.typography.headlineMedium, color = accent)
                    }
                    GlassCard(modifier = Modifier.weight(1f)) {
                        Text(if (isAr) "الجلسات" else "Sessions", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${sessions.size}", style = MaterialTheme.typography.headlineMedium, color = accent)
                    }
                }
            }

            if (sessions.isNotEmpty()) {
                item {
                    Text(if (isAr) "سجل الجلسات السابقة" else "Recent Sessions", style = MaterialTheme.typography.titleMedium)
                }
                items(sessions.take(15), key = { it.id }) { session ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(session.label, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    DateTimeUtils.formatTimestamp(session.completedAt, isAr),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                DateTimeUtils.formatDurationSeconds(session.durationSeconds),
                                style = MaterialTheme.typography.titleMedium,
                                color = accent
                            )
                        }
                    }
                }
            }
        }
    }
}
