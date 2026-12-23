package com.taskmanager.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material3.OutlinedTextField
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
import com.taskmanager.app.ui.theme.LocalTaskStatusColors

/**
 * Screen 11: Permanent Erase-All-Data Confirmation Screen.
 * Deletes sites, completions, custom tasks, settings, password/biometric config, and the Room DB file.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EraseAllDataScreen(
    onConfirmEraseAll: () -> Unit,
    onBack: () -> Unit
) {
    var phrase by remember { mutableStateOf("") }
    val statusColors = LocalTaskStatusColors.current
    val phraseMatches = phrase == "DELETE"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Erase All App Data", style = MaterialTheme.typography.titleLarge) },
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
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, statusColors.danger)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "This action cannot be undone",
                        style = MaterialTheme.typography.titleLarge,
                        color = statusColors.danger
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Erasing all app data will permanently delete:\n" +
                            "• All saved sites\n" +
                            "• All monthly completion records\n" +
                            "• All custom task definitions\n" +
                            "• App settings and theme preferences\n" +
                            "• App lock password and biometric configuration\n" +
                            "• The entire local Room database",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Deleted data cannot be recovered. After deletion, the app will return to first-time setup.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = statusColors.danger
                    )
                }
            }

            OutlinedTextField(
                value = phrase,
                onValueChange = { phrase = it },
                label = { Text("Type DELETE to permanently erase all data") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = onConfirmEraseAll,
                enabled = phraseMatches,
                colors = ButtonDefaults.buttonColors(containerColor = statusColors.danger),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text("Permanently Erase All App Data")
            }
        }
    }
}
