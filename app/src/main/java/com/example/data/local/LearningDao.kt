package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entities.CourseEntity
import com.example.data.local.entities.LearningAreaEntity
import com.example.data.local.entities.LearningEntryEntity
import com.example.data.local.entities.LearningSeriesEntity
import com.example.data.local.entities.ResourceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningDao {
    // Learning Areas
    @Query("SELECT * FROM learning_areas ORDER BY sortOrder ASC, name ASC")
    fun getAllAreas(): Flow<List<LearningAreaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArea(area: LearningAreaEntity)

    // Courses
    @Query("SELECT * FROM courses ORDER BY status ASC, name ASC")
    fun getAllCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE learningAreaId = :areaId")
    fun getCoursesByArea(areaId: String): Flow<List<CourseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity)

    // Series
    @Query("SELECT * FROM learning_series ORDER BY createdAt DESC")
    fun getAllSeries(): Flow<List<LearningSeriesEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeries(series: LearningSeriesEntity)

    // Entries
    @Query("SELECT * FROM learning_entries ORDER BY entryDate DESC, createdAt DESC")
    fun getAllEntries(): Flow<List<LearningEntryEntity>>

    @Query("SELECT * FROM learning_entries WHERE entryDate = :date ORDER BY createdAt DESC")
    fun getEntriesForDate(date: String): Flow<List<LearningEntryEntity>>

    @Query("SELECT * FROM learning_entries WHERE seriesId = :seriesId ORDER BY createdAt ASC")
    fun getEntriesForSeries(seriesId: String): Flow<List<LearningEntryEntity>>

    @Query("SELECT * FROM learning_entries WHERE id = :id")
    suspend fun getEntryById(id: String): LearningEntryEntity?

    @Query("SELECT * FROM learning_entries WHERE title LIKE '%' || :query || '%' OR conceptsLearned LIKE '%' || :query || '%' OR summary LIKE '%' || :query || '%'")
    fun searchEntries(query: String): Flow<List<LearningEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: LearningEntryEntity)

    @Update
    suspend fun updateEntry(entry: LearningEntryEntity)

    @Delete
    suspend fun deleteEntry(entry: LearningEntryEntity)

    // Resources
    @Query("SELECT * FROM resources WHERE learningEntryId = :entryId")
    fun getResourcesForEntry(entryId: String): Flow<List<ResourceEntity>>

    @Query("SELECT * FROM resources ORDER BY createdAt DESC")
    fun getAllResources(): Flow<List<ResourceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResource(resource: ResourceEntity)

    @Query("DELETE FROM resources WHERE learningEntryId = :entryId")
    suspend fun deleteResourcesForEntry(entryId: String)

    // Snapshots for Export
    @Query("SELECT * FROM learning_entries")
    suspend fun getAllEntriesSnapshot(): List<LearningEntryEntity>

    @Query("SELECT * FROM courses")
    suspend fun getAllCoursesSnapshot(): List<CourseEntity>

    @Query("SELECT * FROM resources")
    suspend fun getAllResourcesSnapshot(): List<ResourceEntity>
}
