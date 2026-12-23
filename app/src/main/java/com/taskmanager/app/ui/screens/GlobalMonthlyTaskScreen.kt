package com.taskmanager.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.taskmanager.app.ui.components.ConfirmActionDialog
import com.taskmanager.app.ui.components.formatTimestamp
import com.taskmanager.app.ui.theme.LocalTaskStatusColors
import com.taskmanager.app.ui.viewmodel.GlobalTaskUiState

/**
 * Screen 7: Global monthly task screen (e.g., Task 8: "Site Details Prepared").
 * Applies ONCE for all sites per monthly cycle.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalMonthlyTaskScreen(
    uiState: GlobalTaskUiState,
    onSetCompleted: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    var confirmUncheck by remember { mutableStateOf(false) }
    val statusColors = LocalTaskStatusColors.current
    val accent = if (uiState.isCompleted) statusColors.completed else statusColors.pending

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Global Monthly Task", style = MaterialTheme.typography.titleLarge) },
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
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    1.dp,
                    if (uiState.isCompleted) statusColors.completed.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.outline
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = if (uiState.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = uiState.task?.name ?: "Site Details Prepared",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Applies once for all sites · ${uiState.workMonthLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (uiState.processingHint.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = uiState.processingHint,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = if (uiState.isCompleted) "Completed" else "1 Pending",
                        style = MaterialTheme.typography.headlineMedium,
                        color = accent
                    )
                    if (uiState.isCompleted && uiState.completedAt != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Completed at ${formatTimestamp(uiState.completedAt)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (uiState.isCompleted) {
                OutlinedButton(
                    onClick = { confirmUncheck = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text("Mark as Pending")
                }
            } else {
                Button(
                    onClick = { onSetCompleted(true) },
                    colors = ButtonDefaults.buttonColors(containerColor = statusColors.completed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text("Mark Completed")
                }
            }
        }
    }

    if (confirmUncheck) {
        ConfirmActionDialog(
            title = "Mark global task as pending?",
            message = "Uncheck \"${uiState.task?.name ?: "Site Details Prepared"}\" for ${uiState.workMonthLabel}? The completion timestamp will be cleared.",
            confirmLabel = "Mark Pending",
            onConfirm = {
                onSetCompleted(false)
                confirmUncheck = false
            },
            onDismiss = { confirmUncheck = false }
        )
    }
}
