package com.example.ui.screens.social

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.entities.SocialAccountEntity
import com.example.ui.theme.RoseError

@Composable
fun SocialAccountDialog(
    account: SocialAccountEntity?,
    onDismiss: () -> Unit,
    onSave: (SocialAccountEntity) -> Unit,
    onDelete: ((SocialAccountEntity) -> Unit)? = null
) {
    val platforms = listOf("YouTube", "Instagram", "TikTok", "Facebook", "X / Twitter", "Custom")

    var platformName by remember { mutableStateOf(account?.platformName ?: "YouTube") }
    var displayName by remember { mutableStateOf(account?.displayName ?: "") }
    var handle by remember { mutableStateOf(account?.handle ?: "") }
    var profileUrl by remember { mutableStateOf(account?.profileUrl ?: "") }
    var niche by remember { mutableStateOf(account?.niche ?: "Cybersecurity") }
    var purpose by remember { mutableStateOf(account?.purpose ?: "") }
    var emailIdentityLabel by remember { mutableStateOf(account?.emailIdentityLabel ?: "Primary Tech Outreach Identity") }
    var creatorTools by remember { mutableStateOf(account?.creatorTools ?: "DaVinci Resolve, OBS Studio") }
    var notes by remember { mutableStateOf(account?.notes ?: "") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .testTag("social_account_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (account == null) "Register Channel" else "Edit Channel",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Platform",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    platforms.take(3).forEach { p ->
                        FilterChip(
                            selected = platformName == p,
                            onClick = { platformName = p },
                            label = { Text(p, fontSize = 10.sp) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    platforms.drop(3).forEach { p ->
                        FilterChip(
                            selected = platformName == p,
                            onClick = { platformName = p },
                            label = { Text(p, fontSize = 10.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Display Name *") },
                    placeholder = { Text("e.g. Tech Studio") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("social_display_name_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = handle,
                    onValueChange = { handle = it },
                    label = { Text("Handle / Username *") },
                    placeholder = { Text("e.g. @TechStudio") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("social_handle_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = niche,
                    onValueChange = { niche = it },
                    label = { Text("Niche(s)") },
                    placeholder = { Text("e.g. Cybersecurity, Cloud, Engineering") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = purpose,
                    onValueChange = { purpose = it },
                    label = { Text("Channel Purpose") },
                    placeholder = { Text("e.g. Long-form tutorials & community education") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = emailIdentityLabel,
                    onValueChange = { emailIdentityLabel = it },
                    label = { Text("Email Identity Label (Safe label only, NO passwords)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = creatorTools,
                    onValueChange = { creatorTools = it },
                    label = { Text("Associated Creator Tools") },
                    placeholder = { Text("e.g. DaVinci Resolve, OBS Studio, Canva") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (account != null && onDelete != null) {
                        IconButton(onClick = { onDelete(account); onDismiss() }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = RoseError)
                        }
                    } else {
                        Spacer(modifier = Modifier.padding(1.dp))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onDismiss) { Text("Cancel") }
                        Button(
                            onClick = {
                                if (displayName.isNotBlank() && handle.isNotBlank()) {
                                    val newAccount = account?.copy(
                                        platformName = platformName,
                                        displayName = displayName.trim(),
                                        handle = handle.trim(),
                                        profileUrl = profileUrl.trim(),
                                        niche = niche.trim(),
                                        purpose = purpose.trim(),
                                        emailIdentityLabel = emailIdentityLabel.trim(),
                                        creatorTools = creatorTools.trim(),
                                        notes = notes.trim()
                                    ) ?: SocialAccountEntity(
                                        platformName = platformName,
                                        displayName = displayName.trim(),
                                        handle = handle.trim(),
                                        profileUrl = profileUrl.trim(),
                                        niche = niche.trim(),
                                        purpose = purpose.trim(),
                                        emailIdentityLabel = emailIdentityLabel.trim(),
                                        creatorTools = creatorTools.trim(),
                                        notes = notes.trim()
                                    )
                                    onSave(newAccount)
                                    onDismiss()
                                }
                            },
                            enabled = displayName.isNotBlank() && handle.isNotBlank(),
                            modifier = Modifier.testTag("save_social_account_button")
                        ) {
                            Text("Save Channel")
                        }
                    }
                }
            }
        }
    }
}
