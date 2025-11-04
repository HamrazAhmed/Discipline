package com.example.ui.screens.prayer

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entities.PrayerRecordEntity
import com.example.data.repository.DisciplineRepository
import com.example.ui.components.DateSelectorRow
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoseError
import com.example.ui.viewmodel.DisciplineViewModel

@Composable
fun PrayerTrackerScreen(
    viewModel: DisciplineViewModel
) {
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val todayPrayers by viewModel.todayPrayers.collectAsStateWithLifecycle()
    val allPrayers by viewModel.allPrayerRecords.collectAsStateWithLifecycle()

    val prayersList = listOf("fajr", "dhuhr", "asr", "maghrib", "isha")

    val prayedCount = todayPrayers.count { it.status == "prayed" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("prayer_tracker_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            DateSelectorRow(
                selectedDate = selectedDate,
                onPreviousDay = { viewModel.shiftSelectedDate(-1) },
                onNextDay = { viewModel.shiftSelectedDate(1) },
                onTodayClick = { viewModel.setSelectedDate(DisciplineRepository.getTodayDateString()) }
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily Prayer Status",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Box(
                            modifier = Modifier
                                .background(EmeraldSuccess.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "$prayedCount of 5 Recorded",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldSuccess
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Track your five obligatory prayers independently with neutral, dignified records.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // The 5 prayers
        items(prayersList.size) { index ->
            val prayerKey = prayersList[index]
            val record = todayPrayers.find { it.prayerName.lowercase() == prayerKey }
            val currentStatus = record?.status ?: "not_recorded"
            val currentNotes = record?.notes ?: ""

            PrayerCardDetailed(
                prayerName = prayerKey.replaceFirstChar { it.uppercase() },
                currentStatus = currentStatus,
                currentNotes = currentNotes,
                onStatusSelected = { newStatus ->
                    viewModel.setPrayerStatus(selectedDate, prayerKey, newStatus, currentNotes)
                },
                onSaveNotes = { notes ->
                    viewModel.setPrayerStatus(selectedDate, prayerKey, currentStatus, notes)
                }
            )
        }

        // Summary Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Historical Totals",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        StatLabel(label = "Prayed", count = allPrayers.count { it.status == "prayed" }, color = EmeraldSuccess)
                        StatLabel(label = "Qaza (Made up)", count = allPrayers.count { it.status == "qaza" }, color = AmberAccent)
                        StatLabel(label = "Missed", count = allPrayers.count { it.status == "missed" }, color = RoseError)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(48.dp)) }
    }
}

@Composable
fun StatLabel(label: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "$count",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun PrayerCardDetailed(
    prayerName: String,
    currentStatus: String,
    currentNotes: String,
    onStatusSelected: (String) -> Unit,
    onSaveNotes: (String) -> Unit
) {
    var showNotesInput by remember { mutableStateOf(false) }
    var notesText by remember { mutableStateOf(currentNotes) }

    val statusOptions = listOf(
        Triple("prayed", "Prayed", EmeraldSuccess),
        Triple("qaza", "Qaza", AmberAccent),
        Triple("missed", "Missed", RoseError),
        Triple("not_recorded", "Not Recorded", MaterialTheme.colorScheme.onSurfaceVariant)
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_detailed_${prayerName.lowercase()}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = prayerName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                IconButton(
                    onClick = { showNotesInput = !showNotesInput },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit notes",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                statusOptions.forEach { (key, label, color) ->
                    val isSelected = currentStatus == key
                    Surface(
                        onClick = { onStatusSelected(key) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) color.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, color) else null,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 10.sp
                                ),
                                color = if (isSelected) color else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (currentNotes.isNotEmpty() && !showNotesInput) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Note: $currentNotes",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (showNotesInput) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text("Optional notes (e.g. In congregation)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = {
                        onSaveNotes(notesText.trim())
                        showNotesInput = false
                    }) {
                        Text("Save Note")
                    }
                }
            }
        }
    }
}
