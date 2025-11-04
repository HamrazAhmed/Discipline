package com.example.ui.screens.today

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entities.LearningEntryEntity
import com.example.data.local.entities.PrayerRecordEntity
import com.example.data.local.entities.SocialAccountEntity
import com.example.data.local.entities.SocialActionRecordEntity
import com.example.data.local.entities.TaskEntity
import com.example.data.repository.DisciplineRepository
import com.example.ui.components.DateSelectorRow
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoseError
import com.example.ui.viewmodel.DisciplineViewModel
import com.example.ui.viewmodel.NavigationDestination

@Composable
fun TodayScreen(
    viewModel: DisciplineViewModel,
    onNavigate: (NavigationDestination) -> Unit,
    onOpenTaskDialog: (TaskEntity?) -> Unit,
    onOpenLearningDialog: (LearningEntryEntity?) -> Unit
) {
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val tasks by viewModel.todayTasks.collectAsStateWithLifecycle()
    val learningEntries by viewModel.todayLearningEntries.collectAsStateWithLifecycle()
    val socialAccounts by viewModel.socialAccounts.collectAsStateWithLifecycle()
    val socialActions by viewModel.todaySocialActions.collectAsStateWithLifecycle()
    val prayers by viewModel.todayPrayers.collectAsStateWithLifecycle()
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()

    val showTasksWidget = settings?.showTasksWidget ?: true
    val showLearningWidget = settings?.showLearningWidget ?: true
    val showSocialWidget = settings?.showSocialWidget ?: true
    val showPrayerWidget = settings?.showPrayerWidget ?: true

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("today_screen_lazy_column"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Date Selector Header
        item {
            DateSelectorRow(
                selectedDate = selectedDate,
                onPreviousDay = { viewModel.shiftSelectedDate(-1) },
                onNextDay = { viewModel.shiftSelectedDate(1) },
                onTodayClick = { viewModel.setSelectedDate(DisciplineRepository.getTodayDateString()) }
            )
        }

        // Daily Progress Summary Card
        item {
            TodayOverviewCard(
                tasks = tasks,
                learningEntries = learningEntries,
                prayers = prayers,
                socialActions = socialActions
            )
        }

        // Tasks Widget
        if (showTasksWidget) {
            item {
                SectionHeader(
                    title = "Today's Tasks",
                    count = "${tasks.count { it.status == "completed" }}/${tasks.size}",
                    onActionClick = { onOpenTaskDialog(null) },
                    actionLabel = "Add Task"
                )
            }

            if (tasks.isEmpty()) {
                item {
                    EmptyWidgetCard(
                        message = "No tasks scheduled for this day.",
                        actionText = "+ Create Task",
                        onAction = { onOpenTaskDialog(null) }
                    )
                }
            } else {
                items(tasks, key = { it.id }) { task ->
                    TaskTodayRow(
                        task = task,
                        onToggle = { viewModel.toggleTaskComplete(task.id, task.status) },
                        onClick = { onOpenTaskDialog(task) }
                    )
                }
            }
        }

        // 5 Daily Prayers Widget
        if (showPrayerWidget) {
            item {
                SectionHeader(
                    title = "Daily Prayers",
                    count = "${prayers.count { it.status == "prayed" }}/5",
                    onActionClick = { onNavigate(NavigationDestination.Prayer) },
                    actionLabel = "View All"
                )
            }

            item {
                PrayersWidgetRow(
                    selectedDate = selectedDate,
                    prayerRecords = prayers,
                    onStatusChange = { name, status ->
                        viewModel.setPrayerStatus(selectedDate, name, status)
                    }
                )
            }
        }

        // Learning Journal Widget
        if (showLearningWidget) {
            item {
                SectionHeader(
                    title = "Learning Journal",
                    count = "${learningEntries.size} logged",
                    onActionClick = { onOpenLearningDialog(null) },
                    actionLabel = "Log Session"
                )
            }

            if (learningEntries.isEmpty()) {
                item {
                    EmptyWidgetCard(
                        message = "No learning logged for this date.",
                        actionText = "+ Log Learning",
                        onAction = { onOpenLearningDialog(null) }
                    )
                }
            } else {
                items(learningEntries, key = { it.id }) { entry ->
                    LearningTodayCard(
                        entry = entry,
                        onClick = { onOpenLearningDialog(entry) }
                    )
                }
            }
        }

        // Social Media Operations Checklist Widget
        if (showSocialWidget) {
            item {
                SectionHeader(
                    title = "Social Channels Checklist",
                    count = "${socialActions.count { it.status == "done" }} done",
                    onActionClick = { onNavigate(NavigationDestination.Social) },
                    actionLabel = "Channels"
                )
            }

            if (socialAccounts.isEmpty()) {
                item {
                    EmptyWidgetCard(
                        message = "No social accounts registered.",
                        actionText = "Manage Channels",
                        onAction = { onNavigate(NavigationDestination.Social) }
                    )
                }
            } else {
                items(socialAccounts, key = { it.id }) { account ->
                    SocialTodayCard(
                        account = account,
                        selectedDate = selectedDate,
                        actions = socialActions.filter { it.socialAccountId == account.id },
                        onToggleAction = { actionName, currentStatus ->
                            viewModel.toggleSocialAction(account.id, selectedDate, actionName, currentStatus)
                        }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(64.dp))
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    count: String,
    onActionClick: () -> Unit,
    actionLabel: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = CircleShape
            ) {
                Text(
                    text = count,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        TextButton(
            onClick = onActionClick,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun TodayOverviewCard(
    tasks: List<TaskEntity>,
    learningEntries: List<LearningEntryEntity>,
    prayers: List<PrayerRecordEntity>,
    socialActions: List<SocialActionRecordEntity>
) {
    val completedTasks = tasks.count { it.status == "completed" }
    val prayedCount = prayers.count { it.status == "prayed" }
    val learningMinutes = learningEntries.sumOf { it.durationMinutes }
    val doneSocial = socialActions.count { it.status == "done" }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("today_overview_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Daily Execution Snapshot",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SnapshotStatItem(
                    label = "Tasks",
                    value = "$completedTasks/${tasks.size}",
                    color = MaterialTheme.colorScheme.primary
                )
                SnapshotStatItem(
                    label = "Prayers",
                    value = "$prayedCount/5",
                    color = EmeraldSuccess
                )
                SnapshotStatItem(
                    label = "Learning",
                    value = if (learningMinutes > 0) "${learningMinutes}m" else "${learningEntries.size} logs",
                    color = AmberAccent
                )
                SnapshotStatItem(
                    label = "Social Ops",
                    value = "$doneSocial done",
                    color = Color(0xFF8B5CF6)
                )
            }
        }
    }
}

@Composable
fun SnapshotStatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            ),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun TaskTodayRow(
    task: TaskEntity,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    val isCompleted = task.status == "completed"
    val priorityColor = when (task.priority) {
        "urgent" -> RoseError
        "high" -> AmberAccent
        "normal" -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_row_${task.id}")
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("task_check_${task.id}")
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = if (isCompleted) "Mark uncompleted" else "Mark completed",
                    tint = if (isCompleted) EmeraldSuccess else MaterialTheme.colorScheme.outline
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    if (task.dueTime.isNotEmpty()) {
                        Text(
                            text = task.dueTime,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(priorityColor.copy(alpha = 0.15f), shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = task.priority.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            ),
                            color = priorityColor
                        )
                    }

                    if (task.category.isNotEmpty()) {
                        Text(
                            text = task.category,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PrayersWidgetRow(
    selectedDate: String,
    prayerRecords: List<PrayerRecordEntity>,
    onStatusChange: (String, String) -> Unit
) {
    val prayerNames = listOf("fajr", "dhuhr", "asr", "maghrib", "isha")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayers_widget_row"),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        prayerNames.forEach { name ->
            val record = prayerRecords.find { it.prayerName.lowercase() == name }
            val currentStatus = record?.status ?: "not_recorded"

            PrayerMiniCard(
                prayerName = name.replaceFirstChar { it.uppercase() },
                status = currentStatus,
                onToggle = {
                    val next = when (currentStatus) {
                        "not_recorded" -> "prayed"
                        "prayed" -> "qaza"
                        "qaza" -> "missed"
                        "missed" -> "not_recorded"
                        else -> "prayed"
                    }
                    onStatusChange(name, next)
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun PrayerMiniCard(
    prayerName: String,
    status: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (statusColor, statusLabel) = when (status) {
        "prayed" -> Pair(EmeraldSuccess, "Prayed")
        "qaza" -> Pair(AmberAccent, "Qaza")
        "missed" -> Pair(RoseError, "Missed")
        else -> Pair(MaterialTheme.colorScheme.outline, "Pending")
    }

    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.testTag("prayer_card_${prayerName.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = prayerName,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(statusColor)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = statusColor
            )
        }
    }
}

@Composable
fun LearningTodayCard(
    entry: LearningEntryEntity,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("learning_entry_${entry.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (entry.sequenceLabel.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = entry.sequenceLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                if (entry.durationMinutes > 0) {
                    Text(
                        text = "${entry.durationMinutes} min",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            if (entry.summary.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = entry.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SocialTodayCard(
    account: SocialAccountEntity,
    selectedDate: String,
    actions: List<SocialActionRecordEntity>,
    onToggleAction: (String, String) -> Unit
) {
    val configuredActions = listOf("Post published", "Comments reviewed", "Research session", "Analytics reviewed")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("social_card_${account.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = account.displayName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${account.platformName} • ${account.handle}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (account.niche.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = account.niche,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                configuredActions.forEach { actionName ->
                    val record = actions.find { it.actionName == actionName }
                    val currentStatus = record?.status ?: "not_recorded"

                    val (chipColor, textColor, icon) = when (currentStatus) {
                        "done" -> Triple(EmeraldSuccess.copy(alpha = 0.15f), EmeraldSuccess, Icons.Default.Check)
                        "skipped" -> Triple(AmberAccent.copy(alpha = 0.15f), AmberAccent, Icons.Default.Close)
                        "not_applicable" -> Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, null)
                        else -> Triple(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), MaterialTheme.colorScheme.onSurfaceVariant, null)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onToggleAction(actionName, currentStatus) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = actionName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Box(
                            modifier = Modifier
                                .background(chipColor, RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (currentStatus == "not_recorded") "Tap to mark" else currentStatus.replace("_", " ").uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp
                                ),
                                color = textColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyWidgetCard(message: String, actionText: String, onAction: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            TextButton(onClick = onAction) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
