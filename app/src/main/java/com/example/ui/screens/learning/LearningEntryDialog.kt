package com.example.ui.screens.learning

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
import com.example.data.local.entities.CourseEntity
import com.example.data.local.entities.LearningAreaEntity
import com.example.data.local.entities.LearningEntryEntity
import com.example.data.local.entities.LearningSeriesEntity
import com.example.data.local.entities.ResourceEntity
import com.example.data.repository.DisciplineRepository
import com.example.ui.theme.RoseError

@Composable
fun LearningEntryDialog(
    entry: LearningEntryEntity?,
    areas: List<LearningAreaEntity>,
    courses: List<CourseEntity>,
    seriesList: List<LearningSeriesEntity>,
    onDismiss: () -> Unit,
    onSave: (LearningEntryEntity, List<ResourceEntity>) -> Unit,
    onDelete: ((LearningEntryEntity) -> Unit)? = null
) {
    var title by remember { mutableStateOf(entry?.title ?: "") }
    var sequenceLabel by remember { mutableStateOf(entry?.sequenceLabel ?: "Day 25") }
    var entryDate by remember { mutableStateOf(entry?.entryDate ?: DisciplineRepository.getTodayDateString()) }
    var durationMinutes by remember { mutableStateOf((entry?.durationMinutes ?: 60).toString()) }
    var summary by remember { mutableStateOf(entry?.summary ?: "") }
    var conceptsLearned by remember { mutableStateOf(entry?.conceptsLearned ?: "") }
    var practicalWork by remember { mutableStateOf(entry?.practicalWork ?: "") }
    var blockers by remember { mutableStateOf(entry?.blockers ?: "") }
    var confidence by remember { mutableStateOf(entry?.confidence ?: 4) }

    // Resource link
    var resourceTitle by remember { mutableStateOf("") }
    var resourceUrl by remember { mutableStateOf("") }

    var selectedAreaId by remember { mutableStateOf(entry?.learningAreaId ?: areas.firstOrNull()?.id ?: "") }
    var selectedCourseId by remember { mutableStateOf(entry?.courseId ?: courses.firstOrNull()?.id ?: "") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .testTag("learning_entry_dialog")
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
                        text = if (entry == null) "Log Learning Session" else "Edit Learning Log",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = sequenceLabel,
                        onValueChange = { sequenceLabel = it },
                        label = { Text("Seq Label") },
                        placeholder = { Text("Day 25") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = durationMinutes,
                        onValueChange = { durationMinutes = it },
                        label = { Text("Minutes") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Session Topic / Title *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("learning_title_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("Core Takeaway / Summary") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = conceptsLearned,
                    onValueChange = { conceptsLearned = it },
                    label = { Text("Concepts Mastered") },
                    placeholder = { Text("e.g. Asymmetric encryption, OAuth2 PKCE flow") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = practicalWork,
                    onValueChange = { practicalWork = it },
                    label = { Text("Practical Work / Exercises Done") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Confidence Level",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (1..5).forEach { star ->
                        FilterChip(
                            selected = confidence == star,
                            onClick = { confidence = star },
                            label = { Text("$star ★") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Attach Study Resource (Optional)",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedTextField(
                    value = resourceTitle,
                    onValueChange = { resourceTitle = it },
                    label = { Text("Resource Title / Source") },
                    placeholder = { Text("e.g. RFC 7636 PKCE Specification") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = resourceUrl,
                    onValueChange = { resourceUrl = it },
                    label = { Text("Resource URL") },
                    placeholder = { Text("https://...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (entry != null && onDelete != null) {
                        IconButton(onClick = { onDelete(entry); onDismiss() }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = RoseError)
                        }
                    } else {
                        Spacer(modifier = Modifier.padding(1.dp))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onDismiss) { Text("Cancel") }
                        Button(
                            onClick = {
                                if (title.isNotBlank()) {
                                    val duration = durationMinutes.toIntOrNull() ?: 60
                                    val newEntry = entry?.copy(
                                        title = title.trim(),
                                        sequenceLabel = sequenceLabel.trim(),
                                        durationMinutes = duration,
                                        summary = summary.trim(),
                                        conceptsLearned = conceptsLearned.trim(),
                                        practicalWork = practicalWork.trim(),
                                        blockers = blockers.trim(),
                                        confidence = confidence,
                                        updatedAt = System.currentTimeMillis()
                                    ) ?: LearningEntryEntity(
                                        title = title.trim(),
                                        sequenceLabel = sequenceLabel.trim(),
                                        entryDate = entryDate,
                                        durationMinutes = duration,
                                        summary = summary.trim(),
                                        conceptsLearned = conceptsLearned.trim(),
                                        practicalWork = practicalWork.trim(),
                                        blockers = blockers.trim(),
                                        confidence = confidence,
                                        learningAreaId = selectedAreaId,
                                        courseId = selectedCourseId
                                    )

                                    val resources = if (resourceUrl.isNotBlank()) {
                                        listOf(
                                            ResourceEntity(
                                                title = if (resourceTitle.isNotBlank()) resourceTitle.trim() else "Attached Reference",
                                                url = resourceUrl.trim(),
                                                resourceType = "documentation"
                                            )
                                        )
                                    } else emptyList()

                                    onSave(newEntry, resources)
                                    onDismiss()
                                }
                            },
                            enabled = title.isNotBlank(),
                            modifier = Modifier.testTag("save_learning_button")
                        ) {
                            Text("Save Entry")
                        }
                    }
                }
            }
        }
    }
}
