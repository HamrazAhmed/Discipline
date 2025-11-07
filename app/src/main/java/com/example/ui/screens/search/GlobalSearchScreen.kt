package com.example.ui.screens.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.learning.LearningEntryDetailCard
import com.example.ui.screens.religious.ReligiousNoteItemCard
import com.example.ui.screens.today.TaskTodayRow
import com.example.ui.viewmodel.DisciplineViewModel

@Composable
fun GlobalSearchScreen(
    viewModel: DisciplineViewModel
) {
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val allTasks by viewModel.activeTasks.collectAsStateWithLifecycle()
    val allEntries by viewModel.allLearningEntries.collectAsStateWithLifecycle()
    val allNotes by viewModel.religiousNotes.collectAsStateWithLifecycle()

    val filteredTasks = if (query.isBlank()) emptyList() else allTasks.filter {
        it.title.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true)
    }

    val filteredEntries = if (query.isBlank()) emptyList() else allEntries.filter {
        it.title.contains(query, ignoreCase = true) || it.summary.contains(query, ignoreCase = true) || it.conceptsLearned.contains(query, ignoreCase = true)
    }

    val filteredNotes = if (query.isBlank()) emptyList() else allNotes.filter {
        it.title.contains(query, ignoreCase = true) || it.body.contains(query, ignoreCase = true) || it.tags.contains(query, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("global_search_screen")
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { viewModel.searchQuery.value = it },
            label = { Text("Search tasks, learning, reflections...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("search_input_field")
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (query.isBlank()) {
            Text(
                text = "Type any keyword above to search across tasks, learning logs, and study reflections.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 60.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredTasks.isNotEmpty()) {
                    item {
                        Text(
                            text = "Matching Tasks (${filteredTasks.size})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(filteredTasks, key = { "task_${it.id}" }) { task ->
                        TaskTodayRow(
                            task = task,
                            onToggle = { viewModel.toggleTaskComplete(task.id, task.status) },
                            onClick = {}
                        )
                    }
                }

                if (filteredEntries.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Matching Learning Logs (${filteredEntries.size})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    items(filteredEntries, key = { "entry_${it.id}" }) { entry ->
                        LearningEntryDetailCard(
                            entry = entry,
                            onClick = {}
                        )
                    }
                }

                if (filteredNotes.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Matching Reflections (${filteredNotes.size})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(filteredNotes, key = { "note_${it.id}" }) { note ->
                        ReligiousNoteItemCard(
                            note = note,
                            onClick = {}
                        )
                    }
                }

                if (filteredTasks.isEmpty() && filteredEntries.isEmpty() && filteredNotes.isEmpty()) {
                    item {
                        Text(
                            text = "No records found matching '$query'.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
