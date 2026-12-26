package com.bermuda.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bermuda.app.core.model.AccentPreset
import com.bermuda.app.core.model.AppLanguage
import com.bermuda.app.core.model.AppSettings
import com.bermuda.app.core.model.FontChoice
import com.bermuda.app.core.model.OrientationPreference
import com.bermuda.app.core.model.ThemeMode
import com.bermuda.app.ui.components.ColorSwatchRow
import com.bermuda.app.ui.components.GlassCard
import com.bermuda.app.ui.components.ScreenHeader

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onExportBackup: (Uri) -> Unit,
    onRestoreBackup: (Uri) -> Unit,
    onBack: () -> Unit
) {
    val isAr = settings.language == AppLanguage.ARABIC

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> if (uri != null) onExportBackup(uri) }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onRestoreBackup(uri) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        ScreenHeader(
            title = if (isAr) "الإعدادات والتخصيص" else "Settings",
            subtitle = "BERMUDA v1.0.0 • Offline-First",
            trailing = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Language & Theme
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(if (isAr) "اللغة والمظهر" else "Language & Appearance", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = settings.language == lang,
                                onClick = { onUpdateSettings { it.copy(language = lang) } },
                                label = { Text(if (lang == AppLanguage.ARABIC) lang.labelAr else lang.labelEn) }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { onUpdateSettings { it.copy(themeMode = mode) } },
                                label = { Text(if (isAr) mode.labelAr else mode.labelEn) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(if (isAr) "لون الهوية" else "Accent Color", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(6.dp))
                    ColorSwatchRow(
                        colors = AccentPreset.entries.map { it.hex },
                        selectedHex = settings.customAccentHex ?: settings.accentPreset.hex,
                        onSelect = { hex ->
                            val preset = AccentPreset.entries.find { it.hex == hex } ?: AccentPreset.FOREST
                            onUpdateSettings { it.copy(accentPreset = preset, customAccentHex = hex) }
                        }
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(if (isAr) "الخط العام" else "App Font", style = MaterialTheme.typography.bodyMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(FontChoice.entries) { font ->
                            FilterChip(
                                selected = settings.fontChoice == font,
                                onClick = { onUpdateSettings { it.copy(fontChoice = font) } },
                                label = { Text(if (isAr) font.labelAr else font.labelEn) }
                            )
                        }
                    }
                }
            }

            // Display & Orientation
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(if (isAr) "الشاشة والاتجاه" else "Screen & Orientation", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    SettingSwitch(if (isAr) "إظهار المهام في الرئيسية" else "Show tasks on home", settings.showHomeTasks) { v ->
                        onUpdateSettings { it.copy(showHomeTasks = v) }
                    }
                    SettingSwitch(if (isAr) "إظهار التحكم بالصوت في الرئيسية" else "Show audio controls on home", settings.showHomeAudioControls) { v ->
                        onUpdateSettings { it.copy(showHomeAudioControls = v) }
                    }
                    SettingSwitch(if (isAr) "وضع ملء الشاشة" else "Immersive fullscreen", settings.immersiveFullScreen) { v ->
                        onUpdateSettings { it.copy(immersiveFullScreen = v) }
                    }
                    SettingSwitch(if (isAr) "إبقاء الشاشة مضاءة (اختياري)" else "Keep screen on (battery impact)", settings.keepScreenOn) { v ->
                        onUpdateSettings { it.copy(keepScreenOn = v) }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(if (isAr) "اتجاه الشاشة" else "Orientation", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OrientationPreference.entries.forEach { orient ->
                            FilterChip(
                                selected = settings.orientationPreference == orient,
                                onClick = { onUpdateSettings { it.copy(orientationPreference = orient) } },
                                label = { Text(if (isAr) orient.labelAr else orient.labelEn) }
                            )
                        }
                    }
                }
            }

            // Audio & Battery
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(if (isAr) "الصوت والبطارية" else "Audio & Battery", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    SettingSwitch(if (isAr) "تشغيل آخر خلطة عند فتح التطبيق" else "Auto-play sound on open", settings.autoPlaySoundOnOpen) { v ->
                        onUpdateSettings { it.copy(autoPlaySoundOnOpen = v) }
                    }
                    SettingSwitch(if (isAr) "توفير البطارية (إيقاف الحركات)" else "Battery saver (disable animations)", settings.batterySaverAnimations) { v ->
                        onUpdateSettings { it.copy(batterySaverAnimations = v) }
                    }
                    SettingSwitch(if (isAr) "تفعيل الإشعارات" else "Enable notifications", settings.notificationsEnabled) { v ->
                        onUpdateSettings { it.copy(notificationsEnabled = v) }
                    }
                }
            }

            // Backup & Privacy
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(if (isAr) "النسخ الاحتياطي والخصوصية" else "Backup & Privacy", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isAr) {
                            "تُحفظ جميع المهام والملاحظات والخلطات والإعدادات محليًا دون إنترنت. حذف التطبيق نفسه قد يحذف البيانات المحلية ما لم تصدّر نسخة احتياطية خارجية."
                        } else {
                            "All tasks, notes, mixes, and settings are stored offline on this device. Uninstalling the app may erase local data unless you export a backup file."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { exportLauncher.launch("bermuda-backup.json") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (isAr) "تصدير نسخة" else "Export Backup")
                        }
                        OutlinedButton(
                            onClick = { restoreLauncher.launch(arrayOf("application/json", "text/*")) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (isAr) "استعادة نسخة" else "Restore Backup")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
