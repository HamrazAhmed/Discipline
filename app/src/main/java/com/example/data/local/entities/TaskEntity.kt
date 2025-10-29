package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val dueDate: String = "", // YYYY-MM-DD
    val dueTime: String = "", // HH:MM
    val priority: String = "normal", // low, normal, high, urgent
    val category: String = "General", // Work, Cybersecurity, Learning, Personal, etc.
    val status: String = "open", // open, in_progress, completed, archived
    val estimatedMinutes: Int = 0,
    val actualMinutes: Int = 0,
    val recurrenceRule: String = "", // none, daily, weekly
    val completedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = true
)
