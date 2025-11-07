package com.example.ui.screens.insights

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.prayer.StatLabel
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoseError
import com.example.ui.viewmodel.DisciplineViewModel

@Composable
fun InsightsScreen(
    viewModel: DisciplineViewModel
) {
    val tasks by viewModel.activeTasks.collectAsStateWithLifecycle()
    val learningEntries by viewModel.allLearningEntries.collectAsStateWithLifecycle()
    val allPrayers by viewModel.allPrayerRecords.collectAsStateWithLifecycle()
    val accounts by viewModel.socialAccounts.collectAsStateWithLifecycle()

    val totalTasks = tasks.size
    val completedTasks = tasks.count { it.status == "completed" }
    val totalLearningHours = learningEntries.sumOf { it.durationMinutes } / 60
    val totalLearningSessions = learningEntries.size
    val prayedCount = allPrayers.count { it.status == "prayed" }
    val qazaCount = allPrayers.count { it.status == "qaza" }
    val missedCount = allPrayers.count { it.status == "missed" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("insights_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Performance & Review",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Independent module summaries without biased gamification or shaming scores.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Tasks Metric Card
        item {
            InsightModuleCard(
                title = "Execution: Tasks",
                subtitle = "$completedTasks of $totalTasks recorded tasks completed"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    StatLabel(label = "Completed", count = completedTasks, color = EmeraldSuccess)
                    StatLabel(label = "Active / Open", count = totalTasks - completedTasks, color = MaterialTheme.colorScheme.primary)
                    StatLabel(label = "Total Tracked", count = totalTasks, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        // Learning Metric Card
        item {
            InsightModuleCard(
                title = "Growth: Learning Journal",
                subtitle = "$totalLearningSessions deep-work sessions logged"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    StatLabel(label = "Total Hours", count = totalLearningHours, color = AmberAccent)
                    StatLabel(label = "Sessions", count = totalLearningSessions, color = MaterialTheme.colorScheme.secondary)
                    val highConfidence = learningEntries.count { it.confidence >= 4 }
                    StatLabel(label = "High Confidence", count = highConfidence, color = EmeraldSuccess)
                }
            }
        }

        // Social Channels Ops Card
        item {
            InsightModuleCard(
                title = "Output: Content Channels",
                subtitle = "${accounts.size} channels maintained"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    StatLabel(label = "Active Channels", count = accounts.count { it.status == "active" }, color = Color(0xFF8B5CF6))
                    val videoChannels = accounts.count { it.platformName == "YouTube" || it.platformName == "TikTok" }
                    StatLabel(label = "Video Channels", count = videoChannels, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Prayers Metric Card (Respectfully separated!)
        item {
            InsightModuleCard(
                title = "Spiritual Practice: Daily Prayers",
                subtitle = "Five prayers tracked across dates"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    StatLabel(label = "Prayed", count = prayedCount, color = EmeraldSuccess)
                    StatLabel(label = "Qaza", count = qazaCount, color = AmberAccent)
                    StatLabel(label = "Missed", count = missedCount, color = RoseError)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(60.dp)) }
    }
}

@Composable
fun InsightModuleCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}
