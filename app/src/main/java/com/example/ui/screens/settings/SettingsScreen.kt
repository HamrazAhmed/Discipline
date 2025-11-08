package com.example.ui.screens.settings

import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entities.UserSettingsEntity
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.viewmodel.DisciplineViewModel

@Composable
fun SettingsScreen(
    viewModel: DisciplineViewModel,
    onOpenExport: () -> Unit
) {
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()
    val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()

    var displayName by remember(settings) { mutableStateOf(settings?.displayName ?: "Engineer") }
    var email by remember(settings) { mutableStateOf(settings?.email ?: "user@discipline.local") }
    var timezone by remember(settings) { mutableStateOf(settings?.timezone ?: "UTC") }

    val currentSettings = settings ?: UserSettingsEntity()
    val context = LocalContext.current
    var showDriveDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // User Profile Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "User Identity & Context",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = displayName,
                        onValueChange = {
                            displayName = it
                            viewModel.updateSettings(currentSettings.copy(displayName = it))
                        },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("settings_display_name")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            viewModel.updateSettings(currentSettings.copy(email = it))
                        },
                        label = { Text("Account Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = timezone,
                        onValueChange = {
                            timezone = it
                            viewModel.updateSettings(currentSettings.copy(timezone = it))
                        },
                        label = { Text("IANA Timezone (e.g. UTC, America/New_York)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Dashboard Widget Toggles
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Today Dashboard Widgets",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Toggle what appears on your primary execution view.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    WidgetToggleRow(
                        title = "Tasks Widget",
                        description = "Show daily action checklist and due items",
                        checked = currentSettings.showTasksWidget,
                        onCheckedChange = { viewModel.updateSettings(currentSettings.copy(showTasksWidget = it)) }
                    )

                    WidgetToggleRow(
                        title = "Daily Prayers Widget",
                        description = "Show 5 prayer cards on the home view",
                        checked = currentSettings.showPrayerWidget,
                        onCheckedChange = { viewModel.updateSettings(currentSettings.copy(showPrayerWidget = it)) }
                    )

                    WidgetToggleRow(
                        title = "Learning Journal Widget",
                        description = "Show today's session logs and quick continuation",
                        checked = currentSettings.showLearningWidget,
                        onCheckedChange = { viewModel.updateSettings(currentSettings.copy(showLearningWidget = it)) }
                    )

                    WidgetToggleRow(
                        title = "Social Channels Widget",
                        description = "Show daily operations checklists per channel",
                        checked = currentSettings.showSocialWidget,
                        onCheckedChange = { viewModel.updateSettings(currentSettings.copy(showSocialWidget = it)) }
                    )
                }
            }
        }

        // Sync & Backend Architecture
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Sync & Local Durability",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Status: ${syncStatus.state} (${syncStatus.lastSyncTime})",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldSuccess
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.syncNow() },
                        modifier = Modifier.fillMaxWidth().testTag("sync_now_button")
                    ) {
                        Icon(imageVector = Icons.Default.CloudSync, contentDescription = "Sync", modifier = Modifier.padding(end = 6.dp))
                        Text("Trigger Cloud Sync Now")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showDriveDialog = true },
                        modifier = Modifier.fillMaxWidth().testTag("drive_backup_button")
                    ) {
                        Icon(imageVector = Icons.Default.CloudSync, contentDescription = "Drive", modifier = Modifier.padding(end = 6.dp))
                        Text("Google Drive Cloud Backup")
                    }
                }
            }
        }

        // Data Rights & Export
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Data Sovereignty & Portability",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Export all user-owned records (tasks, learning logs, prayers, and reflections) as standard JSON.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = onOpenExport,
                        modifier = Modifier.fillMaxWidth().testTag("export_data_button")
                    ) {
                        Icon(imageVector = Icons.Default.Download, contentDescription = "Export", modifier = Modifier.padding(end = 6.dp))
                        Text("Export All Data (JSON)")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(60.dp)) }
    }

    if (showDriveDialog) {
        var passphrase by remember { mutableStateOf("") }
        var tokenInput by remember { mutableStateOf("") }
        var isWorking by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!isWorking) showDriveDialog = false },
            title = { Text("Google Drive Cloud Sync", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Upload or restore an AES-256-GCM encrypted backup of your tasks, learning entries, and prayer records directly linked to Google Drive (Discipline_Encrypted_Backup.pvault).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = passphrase,
                        onValueChange = { passphrase = it },
                        label = { Text("Master Passphrase (min 6 chars)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tokenInput,
                        onValueChange = { tokenInput = it },
                        label = { Text("Google OAuth Token (optional for local cache)") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        enabled = !isWorking && passphrase.length >= 6,
                        onClick = {
                            isWorking = true
                            val tok = tokenInput.trim().ifEmpty { null }
                            viewModel.pushBackupToGoogleDrive(context, passphrase, tok) { res ->
                                isWorking = false
                                res.onSuccess {
                                    Toast.makeText(context, "Drive sync success: $it", Toast.LENGTH_LONG).show()
                                    showDriveDialog = false
                                }.onFailure { e ->
                                    Toast.makeText(context, "Sync failed: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    ) {
                        Text("Push to Drive")
                    }
                    OutlinedButton(
                        enabled = !isWorking && passphrase.length >= 6,
                        onClick = {
                            isWorking = true
                            val tok = tokenInput.trim().ifEmpty { null }
                            viewModel.restoreBackupFromGoogleDrive(context, passphrase, tok) { res ->
                                isWorking = false
                                res.onSuccess { count ->
                                    Toast.makeText(context, "Restored $count records from Drive!", Toast.LENGTH_LONG).show()
                                    showDriveDialog = false
                                }.onFailure { e ->
                                    Toast.makeText(context, "Restore failed: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    ) {
                        Text("Restore")
                    }
                }
            },
            dismissButton = {
                TextButton(enabled = !isWorking, onClick = { showDriveDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun WidgetToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
