package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "social_accounts")
data class SocialAccountEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val platformName: String, // YouTube, Instagram, TikTok, Facebook, X, Custom
    val displayName: String,
    val handle: String,
    val profileUrl: String = "",
    val niche: String = "", // Cybersecurity, Cloud, Tech, Life
    val purpose: String = "", // Community, Education, Brand
    val emailIdentityLabel: String = "", // e.g. "Primary Tech Identity"
    val creatorTools: String = "", // e.g. "CapCut, Canva"
    val status: String = "active", // active, paused, archived
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "social_action_records")
data class SocialActionRecordEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val socialAccountId: String,
    val actionDate: String, // YYYY-MM-DD
    val actionName: String, // Post published, Comments reviewed, Research session, Analytics reviewed, Ideas captured
    val status: String = "done", // done, skipped, not_applicable
    val notes: String = "",
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "email_identities")
data class EmailIdentityEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val label: String, // e.g. "Work Outreach", "Content Channel Admin"
    val emailAddress: String = "", // optional/masked - NEVER passwords
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "creator_tools")
data class CreatorToolEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String, // e.g. "DaVinci Resolve", "OBS Studio", "Canva"
    val websiteUrl: String = "",
    val purpose: String = "", // Video Editing, Screen Recording, Graphic Design
    val planLabel: String = "", // Free, Pro, Enterprise
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "content_ideas")
data class ContentIdeaEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val niche: String = "",
    val format: String = "short", // reel, short, long_video, post, story, other
    val status: String = "idea", // idea, draft, ready, archived
    val plannedDate: String = "", // YYYY-MM-DD
    val tags: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "publications")
data class PublicationEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val contentIdeaId: String = "",
    val socialAccountId: String = "",
    val socialAccountHandle: String = "",
    val title: String,
    val status: String = "planned", // planned, published, cancelled
    val plannedAt: String = "",
    val publishedAt: String = "",
    val externalPostUrl: String = "",
    val viewsCount: Int = 0,
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
