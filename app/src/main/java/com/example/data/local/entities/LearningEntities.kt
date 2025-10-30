package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "learning_areas")
data class LearningAreaEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val colorToken: String = "#6366F1",
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val learningAreaId: String = "",
    val name: String,
    val provider: String = "", // Coursera, edX, Udemy, YouTube, Self-Study
    val courseUrl: String = "",
    val status: String = "active", // planned, active, completed, paused
    val startedOn: String = "",
    val completedOn: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "learning_series")
data class LearningSeriesEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val learningAreaId: String = "",
    val courseId: String = "",
    val title: String,
    val description: String = "",
    val status: String = "active",
    val startedOn: String = "",
    val completedOn: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "learning_entries")
data class LearningEntryEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val learningAreaId: String = "",
    val courseId: String = "",
    val seriesId: String = "",
    val sequenceLabel: String = "", // e.g. "Day 01", "Day 14"
    val title: String,
    val entryDate: String, // YYYY-MM-DD
    val durationMinutes: Int = 0,
    val summary: String = "",
    val conceptsLearned: String = "",
    val practicalWork: String = "",
    val blockers: String = "",
    val confidence: Int = 4, // 1 to 5
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "resources")
data class ResourceEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val learningEntryId: String = "",
    val title: String,
    val url: String,
    val resourceType: String = "article", // article, video, documentation, course, repository, tool, other
    val domainLabel: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
