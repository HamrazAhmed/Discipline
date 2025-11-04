package com.example.ui.screens.tasks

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.example.data.local.entities.TaskEntity
import com.example.ui.screens.today.EmptyWidgetCard
import com.example.ui.screens.today.TaskTodayRow
import com.example.ui.viewmodel.DisciplineViewModel

@Composable
fun TasksScreen(
    viewModel: DisciplineViewModel,
    onOpenTaskDialog: (TaskEntity?) -> Unit
) {
    val tasks by viewModel.activeTasks.collectAsStateWithLifecycle()
    var filterStatus by remember { mutableStateOf("active") } // active, completed, all
    var filterCategory by remember { mutableStateOf("All") }

    val categories = listOf("All", "Cybersecurity", "Systems", "Learning", "Social Ops", "Personal")

    val filteredTasks = tasks.filter { task ->
        val matchesStatus = when (filterStatus) {
            "active" -> task.status != "completed"
            "completed" -> task.status == "completed"
            else -> true
        }
        val matchesCategory = if (filterCategory == "All") true else task.category == filterCategory
        matchesStatus && matchesCategory
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onOpenTaskDialog(null) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("fab_add_task")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add new task")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .testTag("tasks_screen")
        ) {
            // Status Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Pair("active", "Active (${tasks.count { it.status != "completed" }})"),
                    Pair("completed", "Completed (${tasks.count { it.status == "completed" }})"),
                    Pair("all", "All (${tasks.size})")
                ).forEach { (statusKey, label) ->
                    val isSelected = filterStatus == statusKey
                    Surface(
                        onClick = { filterStatus = statusKey },
                        shape = MaterialTheme.shapes.small,
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                            maxLines = 1
                        )
                    }
                }
            }

            // Category Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = filterCategory == cat
                    Surface(
                        onClick = { filterCategory = cat },
                        shape = MaterialTheme.shapes.extraSmall,
                        color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        )
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Task List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredTasks.isEmpty()) {
                    item {
                        EmptyWidgetCard(
                            message = "No tasks match the selected filter.",
                            actionText = "+ Add New Task",
                            onAction = { onOpenTaskDialog(null) }
                        )
                    }
                } else {
                    items(filteredTasks, key = { it.id }) { task ->
                        TaskTodayRow(
                            task = task,
                            onToggle = { viewModel.toggleTaskComplete(task.id, task.status) },
                            onClick = { onOpenTaskDialog(task) }
                        )
                    }
                }
            }
        }
    }
}
