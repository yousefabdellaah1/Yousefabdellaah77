package com.bermuda.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bermuda.app.audio.AudioEngineState
import com.bermuda.app.core.model.AppLanguage
import com.bermuda.app.core.model.AppSettings
import com.bermuda.app.core.model.SoundCategory
import com.bermuda.app.core.util.DateTimeUtils
import com.bermuda.app.data.local.SoundEntity
import com.bermuda.app.data.local.SoundMixEntity
import com.bermuda.app.ui.components.GlassCard
import com.bermuda.app.ui.components.ScreenHeader

@Composable
fun SoundsMixerScreen(
    settings: AppSettings,
    sounds: List<SoundEntity>,
    mixes: List<SoundMixEntity>,
    audioState: AudioEngineState,
    onToggleSound: (SoundEntity) -> Unit,
    onSetVolume: (String, Float) -> Unit,
    onToggleMute: (String) -> Unit,
    onRemoveTrack: (String) -> Unit,
    onTogglePlayPause: () -> Unit,
    onStopAll: () -> Unit,
    onSaveMix: (String) -> Unit,
    onApplyMix: (SoundMixEntity) -> Unit,
    onDeleteMix: (SoundMixEntity) -> Unit,
    onImportAudio: (Uri) -> Unit,
    onUpdateSound: (SoundEntity) -> Unit,
    onDeleteCustomSound: (SoundEntity) -> Unit,
    onStartSleepTimer: (Int) -> Unit,
    onCancelSleepTimer: () -> Unit
) {
    val isAr = settings.language == AppLanguage.ARABIC
    val accent = Color(settings.customAccentHex ?: settings.accentPreset.hex)

    var selectedCategory by remember { mutableStateOf<SoundCategory?>(null) }
    var showSaveMixDialog by remember { mutableStateOf(false) }
    var mixNameInput by remember { mutableStateOf("") }
    var showSleepDialog by remember { mutableStateOf(false) }
    var renamingSound by remember { mutableStateOf<SoundEntity?>(null) }
    var renameText by remember { mutableStateOf("") }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportAudio(uri) }

    val filteredSounds = remember(sounds, selectedCategory) {
        if (selectedCategory == null) sounds else sounds.filter { it.category == selectedCategory?.name }
    }

    val soundMap = remember(sounds) { sounds.associateBy { it.id } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        ScreenHeader(
            title = if (isAr) "الأصوات وخلاط المشاهد" else "Sounds & Mixer",
            subtitle = if (isAr) "ادمج أصوات الطبيعة أو استورد ملفاتك" else "Mix ambient layers or import your audio",
            trailing = {
                Row {
                    IconButton(onClick = { showSleepDialog = true }) {
                        Icon(Icons.Rounded.Timer, contentDescription = "Sleep timer", tint = if (audioState.sleepTimerRemainingSeconds != null) accent else MaterialTheme.colorScheme.onBackground)
                    }
                    IconButton(onClick = { audioPicker.launch(arrayOf("audio/*")) }) {
                        Icon(Icons.Rounded.AudioFile, contentDescription = "Import audio", tint = accent)
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Active Mixer Card
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isAr) "الخلاط النشط (${audioState.activeEntries.size})" else "Active Mixer (${audioState.activeEntries.size})",
                                style = MaterialTheme.typography.titleMedium
                            )
                            audioState.sleepTimerRemainingSeconds?.let { rem ->
                                Text(
                                    text = "${if (isAr) "الإيقاف التلقائي بعد" else "Sleep timer"}: ${DateTimeUtils.formatDurationSeconds(rem)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = accent
                                )
                            }
                        }
                        Row {
                            if (audioState.activeEntries.isNotEmpty()) {
                                IconButton(onClick = { showSaveMixDialog = true }) {
                                    Icon(Icons.Rounded.Save, contentDescription = "Save mix", tint = accent)
                                }
                                IconButton(onClick = onTogglePlayPause) {
                                    Icon(
                                        if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Play/Pause",
                                        tint = accent
                                    )
                                }
                                IconButton(onClick = onStopAll) {
                                    Icon(Icons.Rounded.Stop, contentDescription = "Stop")
                                }
                            }
                        }
                    }

                    if (audioState.activeEntries.isEmpty()) {
                        Text(
                            text = if (isAr) "اضغط على أي صوت بالأسفل لبدء الدمج وتشغيله في الخلفية." else "Tap any sound below to start mixing in the background.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Spacer(Modifier.height(8.dp))
                        audioState.activeEntries.forEach { entry ->
                            val snd = soundMap[entry.soundId] ?: return@forEach
                            val label = if (isAr) snd.nameAr else snd.nameEn
                            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "$label • ${(entry.volume * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium)
                                    Row {
                                        IconButton(onClick = { onToggleMute(entry.soundId) }) {
                                            Icon(
                                                if (entry.isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                                null,
                                                tint = if (entry.isMuted) MaterialTheme.colorScheme.error else accent
                                            )
                                        }
                                        IconButton(onClick = { onRemoveTrack(entry.soundId) }) {
                                            Icon(Icons.Rounded.Close, null)
                                        }
                                    }
                                }
                                Slider(
                                    value = entry.volume,
                                    onValueChange = { onSetVolume(entry.soundId, it) },
                                    valueRange = 0f..1f
                                )
                            }
                        }
                    }
                }
            }

            // Saved Mixes
            if (mixes.isNotEmpty()) {
                item {
                    Text(if (isAr) "الخلطات المحفوظة" else "Saved Mixes", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(mixes, key = { it.id }) { mix ->
                            GlassCard(onClick = { onApplyMix(mix) }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.GraphicEq, null, tint = accent)
                                    Spacer(Modifier.width(6.dp))
                                    Text(mix.name, style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.width(6.dp))
                                    IconButton(onClick = { onDeleteMix(mix) }) {
                                        Icon(Icons.Rounded.Delete, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Import custom audio CTA
            item {
                OutlinedButton(
                    onClick = { audioPicker.launch(arrayOf("audio/*")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Add, null)
                    Text(if (isAr) " استيراد صوت من الهاتف (MP3 / WAV / M4A / OGG)" else " Import Audio (MP3 / WAV / M4A / OGG)")
                }
            }

            // Category Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text(if (isAr) "الكل" else "All") }
                        )
                    }
                    items(SoundCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(if (isAr) cat.labelAr else cat.labelEn) }
                        )
                    }
                }
            }

            // Sound list
            items(filteredSounds, key = { it.id }) { sound ->
                val active = audioState.activeEntries.any { it.soundId == sound.id }
                val label = if (isAr) sound.nameAr else sound.nameEn
                GlassCard(
                    onClick = { onToggleSound(sound) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (active) Modifier.border(1.8.dp, accent, RoundedCornerShape(20.dp))
                            else Modifier
                        )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (active) accent else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (sound.isCustom) {
                                    if (isAr) "ملف مستورد محليًا" else "Imported local audio"
                                } else {
                                    val cat = runCatching { SoundCategory.valueOf(sound.category) }.getOrNull()
                                    if (isAr) cat?.labelAr ?: "" else cat?.labelEn ?: ""
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row {
                            IconButton(onClick = { onUpdateSound(sound.copy(isFavorite = !sound.isFavorite)) }) {
                                Icon(
                                    if (sound.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    null,
                                    tint = if (sound.isFavorite) Color(0xFFE57373) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (sound.isCustom) {
                                IconButton(onClick = {
                                    renamingSound = sound
                                    renameText = sound.nameAr
                                }) {
                                    Icon(Icons.Rounded.Edit, null)
                                }
                                IconButton(onClick = { onDeleteCustomSound(sound) }) {
                                    Icon(Icons.Rounded.Delete, null)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSaveMixDialog) {
        AlertDialog(
            onDismissRequest = { showSaveMixDialog = false },
            title = { Text(if (isAr) "حفظ خلطة الأصوات" else "Save Sound Mix") },
            text = {
                OutlinedTextField(
                    value = mixNameInput,
                    onValueChange = { mixNameInput = it },
                    label = { Text(if (isAr) "اسم الخلطة" else "Mix name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSaveMix(mixNameInput)
                    mixNameInput = ""
                    showSaveMixDialog = false
                }) { Text(if (isAr) "حفظ" else "Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveMixDialog = false }) { Text(if (isAr) "إلغاء" else "Cancel") }
            }
        )
    }

    if (showSleepDialog) {
        AlertDialog(
            onDismissRequest = { showSleepDialog = false },
            title = { Text(if (isAr) "مؤقت إيقاف الصوت تلقائيًا" else "Audio Sleep Timer") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(10, 20, 30, 45, 60, 90).forEach { mins ->
                        OutlinedButton(
                            onClick = { onStartSleepTimer(mins); showSleepDialog = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isAr) "$mins دقيقة" else "$mins minutes")
                        }
                    }
                    if (audioState.sleepTimerRemainingSeconds != null) {
                        TextButton(
                            onClick = { onCancelSleepTimer(); showSleepDialog = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isAr) "إلغاء المؤقت" else "Cancel timer")
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showSleepDialog = false }) { Text(if (isAr) "إغلاق" else "Close") }
            }
        )
    }

    renamingSound?.let { target ->
        AlertDialog(
            onDismissRequest = { renamingSound = null },
            title = { Text(if (isAr) "إعادة تسمية الصوت" else "Rename Audio") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text(if (isAr) "الاسم الجديد" else "New name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateSound(target.copy(nameAr = renameText.trim().ifBlank { target.nameAr }, nameEn = renameText.trim().ifBlank { target.nameEn }))
                    renamingSound = null
                }) { Text(if (isAr) "حفظ" else "Save") }
            },
            dismissButton = {
                TextButton(onClick = { renamingSound = null }) { Text(if (isAr) "إلغاء" else "Cancel") }
            }
        )
    }
}
