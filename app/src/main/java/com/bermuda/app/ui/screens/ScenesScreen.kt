package com.bermuda.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bermuda.app.core.model.AppLanguage
import com.bermuda.app.core.model.AppSettings
import com.bermuda.app.data.local.SceneEntity
import com.bermuda.app.ui.components.GlassCard
import com.bermuda.app.ui.components.ScreenHeader

@Composable
fun ScenesScreen(
    settings: AppSettings,
    scenes: List<SceneEntity>,
    onApplyScene: (SceneEntity) -> Unit,
    onSaveCurrentScene: (String) -> Unit,
    onDeleteScene: (SceneEntity) -> Unit
) {
    val isAr = settings.language == AppLanguage.ARABIC
    var showCreateDialog by remember { mutableStateOf(false) }
    var sceneName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        ScreenHeader(
            title = if (isAr) "المشاهد المتكاملة" else "Scenes",
            subtitle = if (isAr) "خلفية + ساعة + أصوات + ألوان بضغطة واحدة" else "One-tap wallpaper, clock, sounds & colors",
            trailing = {
                Button(onClick = { showCreateDialog = true }) {
                    Icon(Icons.Rounded.Add, null)
                    Text(if (isAr) " حفظ الحالي" else " Save")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(scenes, key = { it.id }) { scene ->
                val sceneColor = Color(scene.accentHex)
                GlassCard(
                    onClick = { onApplyScene(scene) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(sceneColor.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, null, tint = sceneColor)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(scene.name, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    text = "${scene.clockStyle} • ${scene.liveEffect}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row {
                            IconButton(onClick = { onApplyScene(scene) }) {
                                Icon(Icons.Rounded.PlayArrow, null, tint = sceneColor)
                            }
                            if (!scene.isBuiltIn) {
                                IconButton(onClick = { onDeleteScene(scene) }) {
                                    Icon(Icons.Rounded.Delete, null)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text(if (isAr) "حفظ الإعداد الحالي كمشهد" else "Save Current Scene") },
            text = {
                OutlinedTextField(
                    value = sceneName,
                    onValueChange = { sceneName = it },
                    label = { Text(if (isAr) "اسم المشهد" else "Scene name") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSaveCurrentScene(sceneName)
                    sceneName = ""
                    showCreateDialog = false
                }) { Text(if (isAr) "حفظ" else "Save") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text(if (isAr) "إلغاء" else "Cancel") }
            }
        )
    }
}
