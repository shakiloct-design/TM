package com.taskmanager.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.taskmanager.app.data.local.entity.TaskDefinitionEntity
import com.taskmanager.app.domain.model.TaskType
import com.taskmanager.app.ui.components.ConfirmActionDialog
import com.taskmanager.app.ui.theme.LocalTaskStatusColors

/**
 * Screen 8: Manage Tasks screen.
 * Allows adding, renaming, reordering, enabling/disabling, and deleting tasks.
 * Protects default tasks (Tasks 1–8) with explicit confirmation dialogs.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageTasksScreen(
    tasks: List<TaskDefinitionEntity>,
    onAddTask: (String, TaskType) -> Unit,
    onRenameTask: (TaskDefinitionEntity, String) -> Unit,
    onToggleEnabled: (TaskDefinitionEntity) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onDeleteTask: (TaskDefinitionEntity) -> Unit,
    onBack: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskDefinitionEntity?>(null) }
    var pendingDefaultEditConfirm by remember { mutableStateOf<TaskDefinitionEntity?>(null) }
    var pendingDeleteTask by remember { mutableStateOf<TaskDefinitionEntity?>(null) }
    val statusColors = LocalTaskStatusColors.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Tasks", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Task")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(tasks, key = { _, item -> item.id }) { index, task ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${index + 1}. ${task.name}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (task.isEnabled) MaterialTheme.colorScheme.onSurface
                                    else statusColors.inactive
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = buildString {
                                        append(if (task.type == TaskType.GLOBAL) "Global Monthly" else "Site-wise")
                                        append(" · ")
                                        append(if (task.isDefault) "Default" else "Custom")
                                        if (!task.isEnabled) append(" · Disabled")
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = task.isEnabled,
                                onCheckedChange = { onToggleEnabled(task) }
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(
                                onClick = { onMoveUp(index) },
                                enabled = index > 0
                            ) {
                                Icon(Icons.Filled.ArrowUpward, contentDescription = "Move up")
                            }
                            IconButton(
                                onClick = { onMoveDown(index) },
                                enabled = index < tasks.lastIndex
                            ) {
                                Icon(Icons.Filled.ArrowDownward, contentDescription = "Move down")
                            }
                            IconButton(
                                onClick = {
                                    if (task.isDefault) {
                                        pendingDefaultEditConfirm = task
                                    } else {
                                        editingTask = task
                                    }
                                }
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "Rename task")
                            }
                            IconButton(onClick = { pendingDeleteTask = task }) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = "Delete task",
                                    tint = statusColors.danger
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddTaskDialog(
            onAdd = { name, type ->
                onAddTask(name, type)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }

    pendingDefaultEditConfirm?.let { task ->
        ConfirmActionDialog(
            title = "Edit default task?",
            message = "\"${task.name}\" is one of the 8 built-in recurring tasks. Are you sure you want to rename it?",
            confirmLabel = "Continue",
            onConfirm = {
                editingTask = task
                pendingDefaultEditConfirm = null
            },
            onDismiss = { pendingDefaultEditConfirm = null }
        )
    }

    editingTask?.let { task ->
        RenameTaskDialog(
            initialName = task.name,
            onSave = { newName ->
                onRenameTask(task, newName)
                editingTask = null
            },
            onDismiss = { editingTask = null }
        )
    }

    pendingDeleteTask?.let { task ->
        ConfirmActionDialog(
            title = if (task.isDefault) "Delete default task?" else "Delete custom task?",
            message = if (task.isDefault) {
                "\"${task.name}\" is a built-in default task. Deleting it removes all associated completion records permanently. Consider disabling it instead."
            } else {
                "Delete \"${task.name}\" and its completion records?"
            },
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = {
                onDeleteTask(task)
                pendingDeleteTask = null
            },
            onDismiss = { pendingDeleteTask = null }
        )
    }
}

@Composable
private fun AddTaskDialog(
    onAdd: (String, TaskType) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(TaskType.SITE_WISE) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Monthly Task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Task Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Task Scope", style = MaterialTheme.typography.labelLarge)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        selected = type == TaskType.SITE_WISE,
                        onClick = { type = TaskType.SITE_WISE }
                    ) {
                        Text("Site-wise")
                    }
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        selected = type == TaskType.GLOBAL,
                        onClick = { type = TaskType.GLOBAL }
                    ) {
                        Text("Global")
                    }
                }
                Text(
                    text = if (type == TaskType.SITE_WISE) {
                        "Applies separately to every active site."
                    } else {
                        "Applies once per month across all sites."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(name, type) },
                enabled = name.isNotBlank()
            ) {
                Text("Add Task")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun RenameTaskDialog(
    initialName: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rename Task") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Task Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onSave(name) }, enabled = name.isNotBlank()) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
