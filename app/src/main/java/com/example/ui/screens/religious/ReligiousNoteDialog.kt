package com.example.ui.screens.religious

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
import androidx.compose.material3.Checkbox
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
import com.example.data.local.entities.ReligiousNoteEntity
import com.example.data.local.entities.ReligiousTopicEntity
import com.example.ui.theme.RoseError

@Composable
fun ReligiousNoteDialog(
    note: ReligiousNoteEntity?,
    topics: List<ReligiousTopicEntity>,
    onDismiss: () -> Unit,
    onSave: (ReligiousNoteEntity) -> Unit,
    onDelete: ((ReligiousNoteEntity) -> Unit)? = null
) {
    var title by remember { mutableStateOf(note?.title ?: "") }
    var body by remember { mutableStateOf(note?.body ?: "") }
    var topicName by remember { mutableStateOf(note?.topicName ?: topics.firstOrNull()?.name ?: "General") }
    var tags by remember { mutableStateOf(note?.tags ?: "") }
    var sourceTitle by remember { mutableStateOf(note?.sourceTitle ?: "") }
    var sourceUrl by remember { mutableStateOf(note?.sourceUrl ?: "") }
    var isPinned by remember { mutableStateOf(note?.isPinned ?: false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .testTag("religious_note_dialog")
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
                        text = if (note == null) "New Religious Note" else "Edit Reflection",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Note Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("religious_note_title_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = topicName,
                    onValueChange = { topicName = it },
                    label = { Text("Topic / Theme") },
                    placeholder = { Text("e.g. Istiqamah, Ikhlas, Du'a") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Personal Reflection / Notes *") },
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth().testTag("religious_note_body_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = sourceTitle,
                    onValueChange = { sourceTitle = it },
                    label = { Text("Source Attribution (Book, Hadith, Speaker)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = sourceUrl,
                    onValueChange = { sourceUrl = it },
                    label = { Text("Source URL (Optional)") },
                    placeholder = { Text("https://...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Tags (comma-separated)") },
                    placeholder = { Text("character, worship, ethics") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isPinned,
                        onCheckedChange = { isPinned = it }
                    )
                    Text(
                        text = "Pin this reflection at top",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (note != null && onDelete != null) {
                        IconButton(onClick = { onDelete(note); onDismiss() }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = RoseError)
                        }
                    } else {
                        Spacer(modifier = Modifier.padding(1.dp))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onDismiss) { Text("Cancel") }
                        Button(
                            onClick = {
                                if (title.isNotBlank() && body.isNotBlank()) {
                                    val newNote = note?.copy(
                                        title = title.trim(),
                                        body = body.trim(),
                                        topicName = topicName.trim(),
                                        sourceTitle = sourceTitle.trim(),
                                        sourceUrl = sourceUrl.trim(),
                                        tags = tags.trim(),
                                        isPinned = isPinned,
                                        updatedAt = System.currentTimeMillis()
                                    ) ?: ReligiousNoteEntity(
                                        title = title.trim(),
                                        body = body.trim(),
                                        topicName = topicName.trim(),
                                        sourceTitle = sourceTitle.trim(),
                                        sourceUrl = sourceUrl.trim(),
                                        tags = tags.trim(),
                                        isPinned = isPinned
                                    )
                                    onSave(newNote)
                                    onDismiss()
                                }
                            },
                            enabled = title.isNotBlank() && body.isNotBlank(),
                            modifier = Modifier.testTag("save_religious_note_button")
                        ) {
                            Text("Save Note")
                        }
                    }
                }
            }
        }
    }
}
