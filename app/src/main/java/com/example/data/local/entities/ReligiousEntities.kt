package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "religious_topics")
data class ReligiousTopicEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "religious_sources")
data class ReligiousSourceEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val authorOrSpeaker: String = "",
    val publisherOrSite: String = "",
    val url: String = "",
    val publishedOn: String = "",
    val accessedOn: String = "",
    val userSummary: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "religious_notes")
data class ReligiousNoteEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val topicId: String = "",
    val topicName: String = "",
    val title: String,
    val body: String,
    val isPinned: Boolean = false,
    val tags: String = "", // comma-separated
    val sourceTitle: String = "",
    val sourceUrl: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
