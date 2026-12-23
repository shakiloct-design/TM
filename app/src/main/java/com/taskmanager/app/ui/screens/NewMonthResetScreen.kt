package com.taskmanager.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
import com.taskmanager.app.domain.usecase.CalculateDashboardUseCase
import com.taskmanager.app.ui.components.ConfirmActionDialog
import com.taskmanager.app.ui.theme.LocalTaskStatusColors
import java.time.YearMonth

/**
 * Screen 10: New Month / Reset Confirmation Screen.
 * Keeps only one active monthly cycle of completion records locally while preserving all sites and task definitions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewMonthResetScreen(
    currentMonthIso: String,
    onConfirmReset: (newMonthIso: String) -> Unit,
    onBack: () -> Unit
) {
    val baseMonth = remember(currentMonthIso) {
        try {
            YearMonth.parse(currentMonthIso)
        } catch (_: Exception) {
            YearMonth.now().minusMonths(1)
        }
    }

    val candidateMonths = remember(baseMonth) {
        (-2..3).map { offset -> baseMonth.plusMonths(offset.toLong()).toString() }
    }

    var selectedMonth by remember { mutableStateOf(baseMonth.plusMonths(1).toString()) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    val statusColors = LocalTaskStatusColors.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Start New Month", style = MaterialTheme.typography.titleLarge) },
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
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "One month stored locally",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Work for a selected month is usually performed during the 1st to 12th of the next calendar month (for example, January work tracks December data). Starting a new month resets task completions only — all registered sites stay saved.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Select Work Month", style = MaterialTheme.typography.titleMedium)
                }

                items(candidateMonths) { iso ->
                    val (label, hint) = CalculateDashboardUseCase.formatMonthLabels(iso)
                    val isSelected = iso == selectedMonth
                    val isCurrent = iso == currentMonthIso
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedMonth = iso },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedMonth = iso }
                            )
                            Column(modifier = Modifier.padding(start = 8.dp)) {
                                Text(
                                    text = if (isCurrent) "$label (Current)" else label,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = hint,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { showConfirmDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = statusColors.danger),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(54.dp)
            ) {
                Text("Start Selected Month & Reset Tasks")
            }
        }
    }

    if (showConfirmDialog) {
        val (targetLabel, _) = CalculateDashboardUseCase.formatMonthLabels(selectedMonth)
        ConfirmActionDialog(
            title = "Start $targetLabel?",
            message = "Starting a new month will permanently remove the previous month’s task records. All saved sites and task definitions will remain intact.",
            confirmLabel = "Confirm Reset",
            isDestructive = true,
            onConfirm = {
                showConfirmDialog = false
                onConfirmReset(selectedMonth)
            },
            onDismiss = { showConfirmDialog = false }
        )
    }
}
