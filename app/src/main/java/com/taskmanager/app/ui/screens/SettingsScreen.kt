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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.taskmanager.app.domain.model.ThemeMode
import com.taskmanager.app.domain.usecase.CalculateDashboardUseCase
import com.taskmanager.app.security.BiometricAvailability
import com.taskmanager.app.ui.theme.LocalTaskStatusColors
import com.taskmanager.app.ui.viewmodel.SettingsUiState

/**
 * Screen 9: Settings screen.
 * Houses Theme selector, password-gated biometric login toggle, Manage Tasks,
 * Monthly Cycle Reset, and Erase All App Data.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    feedback: String?,
    onClearFeedback: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onVerifyAndToggleBiometric: (password: String, enable: Boolean, onResult: (Boolean) -> Unit) -> Unit,
    onChangePassword: (current: String, next: String, onResult: (Boolean) -> Unit) -> Unit,
    onOpenManageTasks: () -> Unit,
    onOpenNewMonthReset: () -> Unit,
    onOpenEraseAll: () -> Unit,
    onLockNow: () -> Unit,
    onBack: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val statusColors = LocalTaskStatusColors.current

    var pendingBiometricState by remember { mutableStateOf<Boolean?>(null) }
    var showChangePassword by remember { mutableStateOf(false) }

    LaunchedEffect(feedback) {
        if (feedback != null) {
            snackbarHostState.showSnackbar(feedback)
            onClearFeedback()
        }
    }

    val (monthLabel, _) = CalculateDashboardUseCase.formatMonthLabels(uiState.currentMonthIso)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Appearance
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Appearance", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            val modes = listOf(
                                ThemeMode.LIGHT to "Light",
                                ThemeMode.DARK to "Dark",
                                ThemeMode.SYSTEM to "System"
                            )
                            modes.forEachIndexed { index, (mode, label) ->
                                SegmentedButton(
                                    shape = SegmentedButtonDefaults.itemShape(index, modes.size),
                                    selected = uiState.themeMode == mode,
                                    onClick = { onThemeChange(mode) }
                                ) {
                                    Text(label)
                                }
                            }
                        }
                    }
                }
            }

            // Security
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Security", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Biometric Unlock", style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = when (uiState.biometricAvailability) {
                                        BiometricAvailability.AVAILABLE -> "Password required to change setting"
                                        BiometricAvailability.NOT_ENROLLED -> "Enroll fingerprint/face in Android Settings"
                                        BiometricAvailability.UNAVAILABLE -> "Biometric hardware unavailable"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = uiState.biometricEnabled,
                                enabled = uiState.biometricAvailability == BiometricAvailability.AVAILABLE,
                                onCheckedChange = { target ->
                                    pendingBiometricState = target
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsNavRow(
                            title = "Change App Password",
                            subtitle = "Stored securely with PBKDF2 + random salt",
                            onClick = { showChangePassword = true }
                        )
                        SettingsNavRow(
                            title = "Lock App Now",
                            subtitle = "Immediately return to unlock screen",
                            onClick = onLockNow
                        )
                    }
                }
            }

            // Tasks & Monthly Cycle
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Workflow", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsNavRow(
                            title = "Manage Tasks",
                            subtitle = "Add, rename, reorder, enable or disable tasks",
                            onClick = onOpenManageTasks
                        )
                        SettingsNavRow(
                            title = "Start New Month",
                            subtitle = "Current work month: $monthLabel",
                            onClick = onOpenNewMonthReset
                        )
                    }
                }
            }

            // Danger Zone
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, statusColors.danger.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Data Reset",
                            style = MaterialTheme.typography.titleMedium,
                            color = statusColors.danger
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        SettingsNavRow(
                            title = "Erase All App Data",
                            subtitle = "Permanently deletes sites, records, tasks, and password",
                            isDanger = true,
                            onClick = onOpenEraseAll
                        )
                    }
                }
            }
        }
    }

    pendingBiometricState?.let { target ->
        PasswordPromptDialog(
            title = if (target) "Enable Biometric Unlock" else "Disable Biometric Unlock",
            message = "Enter your app password to confirm this security change.",
            onConfirm = { pw ->
                onVerifyAndToggleBiometric(pw, target) { ok ->
                    if (ok) pendingBiometricState = null
                }
            },
            onDismiss = { pendingBiometricState = null }
        )
    }

    if (showChangePassword) {
        ChangePasswordDialog(
            onSave = { current, next ->
                onChangePassword(current, next) { ok ->
                    if (ok) showChangePassword = false
                }
            },
            onDismiss = { showChangePassword = false }
        )
    }
}

@Composable
private fun SettingsNavRow(
    title: String,
    subtitle: String,
    isDanger: Boolean = false,
    onClick: () -> Unit
) {
    val statusColors = LocalTaskStatusColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isDanger) statusColors.danger else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PasswordPromptDialog(
    title: String,
    message: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(message, style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("App Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(password) }, enabled = password.isNotBlank()) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ChangePasswordDialog(
    onSave: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var current by remember { mutableStateOf("") }
    var next by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Change Password") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = current,
                    onValueChange = { current = it; error = null },
                    label = { Text("Current Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = next,
                    onValueChange = { next = it; error = null },
                    label = { Text("New Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { confirm = it; error = null },
                    label = { Text("Confirm New Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        next.length < 4 -> error = "New password must be at least 4 characters."
                        next != confirm -> error = "Passwords do not match."
                        else -> onSave(current, next)
                    }
                }
            ) {
                Text("Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
