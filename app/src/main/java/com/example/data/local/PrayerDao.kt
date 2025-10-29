package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entities.PrayerRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PrayerDao {
    @Query("SELECT * FROM prayer_records WHERE prayerDate = :date")
    fun getPrayerRecordsForDate(date: String): Flow<List<PrayerRecordEntity>>

    @Query("SELECT * FROM prayer_records ORDER BY prayerDate DESC")
    fun getAllPrayerRecords(): Flow<List<PrayerRecordEntity>>

    @Query("SELECT * FROM prayer_records WHERE prayerDate BETWEEN :startDate AND :endDate")
    fun getPrayerRecordsBetween(startDate: String, endDate: String): Flow<List<PrayerRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdatePrayerRecord(record: PrayerRecordEntity)

    @Query("SELECT * FROM prayer_records")
    suspend fun getAllPrayerRecordsSnapshot(): List<PrayerRecordEntity>
}
