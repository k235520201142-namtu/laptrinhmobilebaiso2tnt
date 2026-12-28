package com.tnt.studyflow.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tnt.studyflow.model.StudyFlowUiState
import com.tnt.studyflow.model.StudyTask
import com.tnt.studyflow.model.TaskFilter
import com.tnt.studyflow.model.TaskPriority
import com.tnt.studyflow.ui.theme.PriorityHighBgDark
import com.tnt.studyflow.ui.theme.PriorityHighBgLight
import com.tnt.studyflow.ui.theme.PriorityHighTextDark
import com.tnt.studyflow.ui.theme.PriorityHighTextLight
import com.tnt.studyflow.ui.theme.PriorityLowBgDark
import com.tnt.studyflow.ui.theme.PriorityLowBgLight
import com.tnt.studyflow.ui.theme.PriorityLowTextDark
import com.tnt.studyflow.ui.theme.PriorityLowTextLight
import com.tnt.studyflow.ui.theme.PriorityMediumBgDark
import com.tnt.studyflow.ui.theme.PriorityMediumBgLight
import com.tnt.studyflow.ui.theme.PriorityMediumTextDark
import com.tnt.studyflow.ui.theme.PriorityMediumTextLight

@Composable
fun TasksScreen(
    uiState: StudyFlowUiState,
    onSelectFilter: (TaskFilter) -> Unit,
    onToggleCompleted: (String) -> Unit,
    onAddTask: (String, String, TaskPriority) -> Unit,
    onUpdateTask: (String, String, String, TaskPriority) -> Unit,
    onDeleteTask: (String) -> Unit,
    onChooseTaskToStudy: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<StudyTask?>(null) }
    var deletingTask by remember { mutableStateOf<StudyTask?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Thêm nhiệm vụ"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskFilter.entries.forEach { filter ->
                    val count = when (filter) {
                        TaskFilter.ALL -> uiState.tasks.size
                        TaskFilter.ACTIVE -> uiState.tasks.count { !it.isCompleted }
                        TaskFilter.COMPLETED -> uiState.tasks.count { it.isCompleted }
                    }
                    FilterChip(
                        selected = uiState.taskFilter == filter,
                        onClick = { onSelectFilter(filter) },
                        label = {
                            Text(
                                text = "${filter.label} ($count)",
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (uiState.filteredTasks.isEmpty()) {
                EmptyTasksState(
                    filter = uiState.taskFilter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 88.dp)
                ) {
                    items(uiState.filteredTasks, key = { it.id }) { task ->
                        TaskItemCard(
                            task = task,
                            isDarkTheme = uiState.isDarkMode,
                            isCurrentlyFocused = task.id == uiState.selectedTaskId && !task.isCompleted,
                            onToggleCompleted = { onToggleCompleted(task.id) },
                            onEdit = { editingTask = task },
                            onDelete = { deletingTask = task },
                            onStudyNow = { onChooseTaskToStudy(task.id) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        TaskFormDialog(
            initialTask = null,
            onDismiss = { showAddDialog = false },
            onConfirm = { title, subject, priority ->
                onAddTask(title, subject, priority)
                showAddDialog = false
            }
        )
    }

    editingTask?.let { taskToEdit ->
        TaskFormDialog(
            initialTask = taskToEdit,
            onDismiss = { editingTask = null },
            onConfirm = { title, subject, priority ->
                onUpdateTask(taskToEdit.id, title, subject, priority)
                editingTask = null
            }
        )
    }

    deletingTask?.let { taskToDelete ->
        AlertDialog(
            onDismissRequest = { deletingTask = null },
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = "Xóa nhiệm vụ?",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Bạn có chắc muốn xóa \"${taskToDelete.title}\" khỏi danh sách học tập không?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteTask(taskToDelete.id)
                        deletingTask = null
                    }
                ) {
                    Text("Xóa", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingTask = null }) {
                    Text("Hủy")
                }
            }
        )
    }
}

@Composable
private fun TaskItemCard(
    task: StudyTask,
    isDarkTheme: Boolean,
    isCurrentlyFocused: Boolean,
    onToggleCompleted: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onStudyNow: () -> Unit
) {
    val (priorityBg, priorityFg) = priorityColors(task.priority, isDarkTheme)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top
            ) {
                Checkbox(
                    checked = task.isCompleted,
                    onCheckedChange = { onToggleCompleted() },
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.secondary,
                        uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                Spacer(modifier = Modifier.width(6.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (task.isCompleted) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        textDecoration = if (task.isCompleted) {
                            TextDecoration.LineThrough
                        } else {
                            TextDecoration.None
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.School,
                                    contentDescription = null,
                                    modifier = Modifier.size(13.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = task.subject,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = priorityBg
                        ) {
                            Text(
                                text = task.priority.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = priorityFg,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!task.isCompleted) {
                    FilledTonalButton(
                        onClick = onStudyNow,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isCurrentlyFocused) "Đang chọn học" else "Chọn học",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else {
                    Text(
                        text = "Đã hoàn thành",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(start = 10.dp)
                    )
                }

                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Sửa nhiệm vụ",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Xóa nhiệm vụ",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyTasksState(
    filter: TaskFilter,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.TaskAlt,
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            val message = when (filter) {
                TaskFilter.ALL -> "Chưa có nhiệm vụ nào. Nhấn nút + để thêm bài tập mới."
                TaskFilter.ACTIVE -> "Tuyệt vời! Bạn đã hoàn thành hết các nhiệm vụ."
                TaskFilter.COMPLETED -> "Chưa có nhiệm vụ nào được đánh dấu hoàn thành."
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TaskFormDialog(
    initialTask: StudyTask?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, TaskPriority) -> Unit
) {
    var title by remember { mutableStateOf(initialTask?.title ?: "") }
    var subject by remember { mutableStateOf(initialTask?.subject ?: "") }
    var priority by remember { mutableStateOf(initialTask?.priority ?: TaskPriority.MEDIUM) }
    var titleError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(
                text = if (initialTask == null) "Thêm nhiệm vụ mới" else "Chỉnh sửa nhiệm vụ",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (titleError && it.isNotBlank()) titleError = false
                    },
                    label = { Text("Tên nhiệm vụ *") },
                    placeholder = { Text("VD: Ôn tập chương 3 Android") },
                    isError = titleError,
                    supportingText = if (titleError) {
                        { Text("Vui lòng nhập tên nhiệm vụ") }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Môn học") },
                    placeholder = { Text("VD: Lập trình di động") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth()
                )

                Column {
                    Text(
                        text = "Mức độ ưu tiên",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TaskPriority.entries.forEach { item ->
                            val selected = priority == item
                            FilterChip(
                                selected = selected,
                                onClick = { priority = item },
                                label = { Text(item.label) },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().isEmpty()) {
                        titleError = true
                    } else {
                        onConfirm(title, subject, priority)
                    }
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (initialTask == null) "Thêm" else "Lưu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

@Composable
private fun priorityColors(priority: TaskPriority, darkTheme: Boolean): Pair<Color, Color> {
    return when (priority) {
        TaskPriority.HIGH -> if (darkTheme) PriorityHighBgDark to PriorityHighTextDark else PriorityHighBgLight to PriorityHighTextLight
        TaskPriority.MEDIUM -> if (darkTheme) PriorityMediumBgDark to PriorityMediumTextDark else PriorityMediumBgLight to PriorityMediumTextLight
        TaskPriority.LOW -> if (darkTheme) PriorityLowBgDark to PriorityLowTextDark else PriorityLowBgLight to PriorityLowTextLight
    }
}
