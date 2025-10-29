package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "prayer_records",
    indices = [
        Index(value = ["prayerDate", "prayerName"], unique = true)
    ]
)
data class PrayerRecordEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val prayerDate: String, // YYYY-MM-DD
    val prayerName: String, // fajr, dhuhr, asr, maghrib, isha
    val status: String = "not_recorded", // prayed, qaza, missed, not_recorded
    val recordedAt: Long = System.currentTimeMillis(),
    val notes: String = ""
)
