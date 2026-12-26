package com.bermuda.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.bermuda.app.core.model.AppLanguage
import com.bermuda.app.core.model.AppSettings
import com.bermuda.app.core.model.TaskFilter
import com.bermuda.app.core.model.TaskPriority
import com.bermuda.app.core.util.DateTimeUtils
import com.bermuda.app.data.local.TaskEntity
import com.bermuda.app.ui.components.GlassCard
import com.bermuda.app.ui.components.ScreenHeader

@Composable
fun TasksScreen(
    settings: AppSettings,
    tasks: List<TaskEntity>,
    onAddTask: (String, String, String, Long, Int?, TaskPriority, Boolean, String) -> Unit,
    onUpdateTask: (TaskEntity) -> Unit,
    onToggleComplete: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit
) {
    val isAr = settings.language == AppLanguage.ARABIC
    val accent = Color(settings.customAccentHex ?: settings.accentPreset.hex)
    val today = DateTimeUtils.todayEpochDay()

    var filter by remember { mutableStateOf(TaskFilter.TODAY) }
    var searchQuery by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }

    val filteredTasks = remember(tasks, filter, searchQuery, today) {
        tasks.filter { task ->
            val matchesQuery = searchQuery.isBlank() ||
                task.title.contains(searchQuery, ignoreCase = true) ||
                task.description.contains(searchQuery, ignoreCase = true)

            val matchesFilter = when (filter) {
                TaskFilter.TODAY -> !task.isCompleted && task.dueDateEpochDay == today
                TaskFilter.TOMORROW -> !task.isCompleted && task.dueDateEpochDay == today + 1
                TaskFilter.UPCOMING -> !task.isCompleted && task.dueDateEpochDay > today + 1
                TaskFilter.OVERDUE -> !task.isCompleted && task.dueDateEpochDay < today
                TaskFilter.COMPLETED -> task.isCompleted
                TaskFilter.ALL -> true
            }
            matchesQuery && matchesFilter
        }.sortedWith(
            compareBy<TaskEntity> { it.isCompleted }
                .thenByDescending { runCatching { TaskPriority.valueOf(it.priority).rank }.getOrDefault(1) }
                .thenBy { it.dueDateEpochDay }
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingTask = null; showDialog = true },
                containerColor = accent,
                contentColor = Color(0xFF071210),
                modifier = Modifier.padding(bottom = 78.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add task")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = padding.calculateBottomPadding())
        ) {
            ScreenHeader(
                title = if (isAr) "المهام اليومية" else "Tasks Manager",
                subtitle = if (isAr) "محفوظة دائمًا باستخدام Room Database" else "Stored persistently offline with Room"
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(if (isAr) "ابحث في المهام..." else "Search tasks...") },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(10.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(TaskFilter.entries) { item ->
                    FilterChip(
                        selected = filter == item,
                        onClick = { filter = item },
                        label = { Text(if (isAr) item.labelAr else item.labelEn) }
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            if (filteredTasks.isEmpty()) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = if (isAr) "لا توجد مهام في هذا القسم حاليًا." else "No tasks in this category.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 150.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredTasks, key = { it.id }) { task ->
                        val priority = runCatching { TaskPriority.valueOf(task.priority) }.getOrDefault(TaskPriority.MEDIUM)
                        val priorityColor = when (priority) {
                            TaskPriority.HIGH -> Color(0xFFE57373)
                            TaskPriority.MEDIUM -> Color(0xFFD69F59)
                            TaskPriority.LOW -> accent
                        }
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                IconButton(onClick = { onToggleComplete(task) }) {
                                    Icon(
                                        imageVector = if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = "Complete",
                                        tint = if (task.isCompleted) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    if (task.description.isNotBlank()) {
                                        Text(
                                            text = task.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = DateTimeUtils.formatDate(task.dueDateEpochDay, isAr),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = if (isAr) priority.labelAr else priority.labelEn,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = priorityColor
                                        )
                                    }
                                    if (task.notes.isNotBlank()) {
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = task.notes,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = accent.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                                Row {
                                    IconButton(onClick = { editingTask = task; showDialog = true }) {
                                        Icon(Icons.Rounded.Edit, null)
                                    }
                                    IconButton(onClick = { onDeleteTask(task) }) {
                                        Icon(Icons.Rounded.Delete, null)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        TaskEditorDialog(
            isAr = isAr,
            existing = editingTask,
            onDismiss = { showDialog = false },
            onSave = { title, desc, notes, dayOffset, priority, reminder, tag ->
                val targetDay = today + dayOffset
                if (editingTask == null) {
                    onAddTask(title, desc, notes, targetDay, 9 * 60, priority, reminder, tag)
                } else {
                    onUpdateTask(
                        editingTask!!.copy(
                            title = title,
                            description = desc,
                            notes = notes,
                            dueDateEpochDay = targetDay,
                            priority = priority.name,
                            reminderEnabled = reminder,
                            categoryTag = tag
                        )
                    )
                }
                showDialog = false
            }
        )
    }
}

@Composable
private fun TaskEditorDialog(
    isAr: Boolean,
    existing: TaskEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int, TaskPriority, Boolean, String) -> Unit
) {
    val today = DateTimeUtils.todayEpochDay()
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var dayOffset by remember {
        mutableIntStateOf(existing?.let { (it.dueDateEpochDay - today).toInt().coerceIn(0, 30) } ?: 0)
    }
    var priority by remember {
        mutableStateOf(existing?.let { runCatching { TaskPriority.valueOf(it.priority) }.getOrNull() } ?: TaskPriority.MEDIUM)
    }
    var reminder by remember { mutableStateOf(existing?.reminderEnabled ?: false) }
    var tag by remember { mutableStateOf(existing?.categoryTag ?: "General") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (existing == null) {
                    if (isAr) "مهمة جديدة" else "New Task"
                } else {
                    if (isAr) "تعديل المهمة" else "Edit Task"
                }
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isAr) "اسم المهمة" else "Title") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(if (isAr) "الوصف" else "Description") }
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(if (isAr) "ملاحظات إضافية" else "Notes") }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0 to (if (isAr) "اليوم" else "Today"), 1 to (if (isAr) "غدًا" else "Tomorrow"), 3 to (if (isAr) "+3 أيام" else "+3d"))
                        .forEach { (offset, label) ->
                            FilterChip(
                                selected = dayOffset == offset,
                                onClick = { dayOffset = offset },
                                label = { Text(label) }
                            )
                        }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TaskPriority.entries.forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(if (isAr) p.labelAr else p.labelEn) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isAr) "تذكير" else "Reminder")
                    Switch(checked = reminder, onCheckedChange = { reminder = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, description, notes, dayOffset, priority, reminder, tag) },
                enabled = title.isNotBlank()
            ) { Text(if (isAr) "حفظ" else "Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (isAr) "إلغاء" else "Cancel") }
        }
    )
}
