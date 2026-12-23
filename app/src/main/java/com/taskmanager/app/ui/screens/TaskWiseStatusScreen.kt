package com.taskmanager.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.taskmanager.app.domain.model.TaskFilter
import com.taskmanager.app.domain.model.TaskSiteStatusItem
import com.taskmanager.app.ui.components.ConfirmActionDialog
import com.taskmanager.app.ui.components.EmptyPlaceholder
import com.taskmanager.app.ui.components.LargeChecklistRow
import com.taskmanager.app.ui.viewmodel.TaskWiseUiState

/**
 * Screen 6: Task-wise status screen showing all active sites with Pending / Completed / All filter.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskWiseStatusScreen(
    uiState: TaskWiseUiState,
    onFilterChange: (TaskFilter) -> Unit,
    onSetSiteTaskCompleted: (siteId: Long, isCompleted: Boolean) -> Unit,
    onBack: () -> Unit
) {
    var pendingUncheck by remember { mutableStateOf<TaskSiteStatusItem?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = uiState.task?.name ?: "Task Status",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1
                        )
                        Text(
                            text = "${uiState.pendingCount} pending · ${uiState.completedCount} completed",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val options = listOf(
                        TaskFilter.PENDING to "Pending (${uiState.pendingCount})",
                        TaskFilter.COMPLETED to "Done (${uiState.completedCount})",
                        TaskFilter.ALL to "All (${uiState.allItems.size})"
                    )
                    options.forEachIndexed { index, (filter, label) ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index, options.size),
                            selected = uiState.filter == filter,
                            onClick = { onFilterChange(filter) }
                        ) {
                            Text(label, maxLines = 1)
                        }
                    }
                }
            }

            if (uiState.filteredItems.isEmpty()) {
                EmptyPlaceholder(
                    title = when (uiState.filter) {
                        TaskFilter.PENDING -> "All active sites completed"
                        TaskFilter.COMPLETED -> "None completed yet"
                        TaskFilter.ALL -> "No active sites"
                    },
                    message = when (uiState.filter) {
                        TaskFilter.PENDING -> "Switch to Completed or All to review timestamps."
                        TaskFilter.COMPLETED -> "Mark sites complete from Pending to see them here."
                        TaskFilter.ALL -> "Add or activate sites in the Sites menu."
                    },
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.filteredItems, key = { it.siteId }) { item ->
                        val meta = listOf(item.siteCode, item.location)
                            .filter { it.isNotBlank() }
                            .joinToString(" · ")
                            .ifBlank { null }

                        LargeChecklistRow(
                            title = item.siteName,
                            subtitle = meta,
                            isCompleted = item.isCompleted,
                            completedAt = item.completedAt,
                            onToggle = {
                                if (item.isCompleted) {
                                    pendingUncheck = item
                                } else {
                                    onSetSiteTaskCompleted(item.siteId, true)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    pendingUncheck?.let { item ->
        ConfirmActionDialog(
            title = "Mark site as pending?",
            message = "Uncheck \"${uiState.task?.name}\" for ${item.siteName}?",
            confirmLabel = "Mark Pending",
            onConfirm = {
                onSetSiteTaskCompleted(item.siteId, false)
                pendingUncheck = null
            },
            onDismiss = { pendingUncheck = null }
        )
    }
}
