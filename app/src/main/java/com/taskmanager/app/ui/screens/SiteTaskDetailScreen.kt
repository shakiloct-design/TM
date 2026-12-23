package com.taskmanager.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.taskmanager.app.domain.model.SiteTaskItem
import com.taskmanager.app.ui.components.ConfirmActionDialog
import com.taskmanager.app.ui.components.LargeChecklistRow
import com.taskmanager.app.ui.viewmodel.SiteDetailUiState

/**
 * Screen 5: Site-wise tracking screen.
 * Displays ONLY SITE_WISE tasks (Tasks 1–7 + enabled custom site-wise tasks).
 * Global tasks such as "Site Details Prepared" never repeat here.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiteTaskDetailScreen(
    uiState: SiteDetailUiState,
    onSetTaskCompleted: (taskId: Long, isCompleted: Boolean) -> Unit,
    onBack: () -> Unit
) {
    var pendingUncheck by remember { mutableStateOf<SiteTaskItem?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = uiState.site?.name ?: "Site Tasks",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "${uiState.completedCount} / ${uiState.totalCount} site tasks completed",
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(uiState.tasks, key = { it.taskId }) { item ->
                LargeChecklistRow(
                    title = item.taskName,
                    subtitle = if (item.isCompleted) "Tap to mark pending" else "Tap to mark completed",
                    isCompleted = item.isCompleted,
                    completedAt = item.completedAt,
                    onToggle = {
                        if (item.isCompleted) {
                            pendingUncheck = item
                        } else {
                            onSetTaskCompleted(item.taskId, true)
                        }
                    }
                )
            }
        }
    }

    pendingUncheck?.let { item ->
        ConfirmActionDialog(
            title = "Mark task as pending?",
            message = "Uncheck \"${item.taskName}\" for ${uiState.site?.name ?: "this site"}? The completion timestamp will be cleared.",
            confirmLabel = "Mark Pending",
            onConfirm = {
                onSetTaskCompleted(item.taskId, false)
                pendingUncheck = null
            },
            onDismiss = { pendingUncheck = null }
        )
    }
}
