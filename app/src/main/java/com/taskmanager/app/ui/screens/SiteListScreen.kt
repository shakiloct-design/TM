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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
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
import com.taskmanager.app.BuildConfig
import com.taskmanager.app.data.local.entity.SiteEntity
import com.taskmanager.app.ui.components.ConfirmActionDialog
import com.taskmanager.app.ui.components.EmptyPlaceholder
import com.taskmanager.app.ui.theme.LocalTaskStatusColors
import com.taskmanager.app.ui.viewmodel.SiteListUiState

/**
 * Screen 4: Site List Screen with alphabetical sorting, search, add/edit, activate/deactivate, and delete.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiteListScreen(
    uiState: SiteListUiState,
    onSearchChange: (String) -> Unit,
    onOpenSiteDetail: (Long) -> Unit,
    onSaveSite: (
        existingId: Long,
        name: String,
        code: String,
        location: String,
        contactPerson: String,
        notes: String,
        isActive: Boolean
    ) -> Unit,
    onToggleActive: (SiteEntity) -> Unit,
    onDeleteSite: (SiteEntity) -> Unit,
    onSeedDemoSites: () -> Unit,
    onBack: () -> Unit
) {
    var editingSite by remember { mutableStateOf<SiteEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<SiteEntity?>(null) }

    val statusColors = LocalTaskStatusColors.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Sites", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${uiState.activeCount} active · ${uiState.totalCount} total",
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
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingSite = null
                    showEditor = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Site")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = uiState.query,
                onValueChange = onSearchChange,
                placeholder = { Text("Search sites by name, code, or location") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            if (uiState.sites.isEmpty()) {
                EmptyPlaceholder(
                    title = if (uiState.totalCount == 0) "No sites registered" else "No matching sites",
                    message = if (uiState.totalCount == 0) {
                        "Tap the + button to register your first site."
                    } else {
                        "Try a different search keyword."
                    },
                    actionLabel = if (uiState.totalCount == 0 && BuildConfig.DEMO_MODE_AVAILABLE) {
                        "Load 30 Demo Sites"
                    } else null,
                    onAction = onSeedDemoSites,
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.sites, key = { it.id }) { site ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenSiteDetail(site.id) },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = site.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (site.isActive) MaterialTheme.colorScheme.onSurface
                                        else statusColors.inactive
                                    )
                                    val meta = listOf(site.code, site.location, site.contactPerson)
                                        .filter { it.isNotBlank() }
                                        .joinToString(" · ")
                                    if (meta.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = meta,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (site.isActive) "Active · Counted on Dashboard"
                                        else "Inactive · Excluded from totals",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (site.isActive) statusColors.completed
                                        else statusColors.inactive
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        editingSite = site
                                        showEditor = true
                                    }
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit site")
                                }
                                IconButton(onClick = { pendingDelete = site }) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "Delete site",
                                        tint = statusColors.danger
                                    )
                                }
                                Switch(
                                    checked = site.isActive,
                                    onCheckedChange = { onToggleActive(site) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        SiteEditorDialog(
            initial = editingSite,
            onSave = { name, code, location, contact, notes, active ->
                onSaveSite(editingSite?.id ?: 0L, name, code, location, contact, notes, active)
                showEditor = false
            },
            onDismiss = { showEditor = false }
        )
    }

    pendingDelete?.let { site ->
        ConfirmActionDialog(
            title = "Delete site?",
            message = "Delete \"${site.name}\" and all its completion records for the current month? Consider deactivating instead if you only want to pause it.",
            confirmLabel = "Delete",
            isDestructive = true,
            onConfirm = {
                onDeleteSite(site)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun SiteEditorDialog(
    initial: SiteEntity?,
    onSave: (String, String, String, String, String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var code by remember { mutableStateOf(initial?.code ?: "") }
    var location by remember { mutableStateOf(initial?.location ?: "") }
    var contact by remember { mutableStateOf(initial?.contactPerson ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var isActive by remember { mutableStateOf(initial?.isActive ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Site" else "Edit Site") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Site Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Site Code (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = contact,
                    onValueChange = { contact = it },
                    label = { Text("Contact Person (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Active Site", style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = isActive, onCheckedChange = { isActive = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, code, location, contact, notes, isActive) },
                enabled = name.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
