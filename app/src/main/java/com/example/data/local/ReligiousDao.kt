package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entities.ReligiousNoteEntity
import com.example.data.local.entities.ReligiousSourceEntity
import com.example.data.local.entities.ReligiousTopicEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReligiousDao {
    // Topics
    @Query("SELECT * FROM religious_topics ORDER BY name ASC")
    fun getAllTopics(): Flow<List<ReligiousTopicEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopic(topic: ReligiousTopicEntity)

    // Sources
    @Query("SELECT * FROM religious_sources ORDER BY createdAt DESC")
    fun getAllSources(): Flow<List<ReligiousSourceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSource(source: ReligiousSourceEntity)

    // Notes
    @Query("SELECT * FROM religious_notes ORDER BY isPinned DESC, createdAt DESC")
    fun getAllNotes(): Flow<List<ReligiousNoteEntity>>

    @Query("SELECT * FROM religious_notes WHERE topicId = :topicId ORDER BY isPinned DESC, createdAt DESC")
    fun getNotesByTopic(topicId: String): Flow<List<ReligiousNoteEntity>>

    @Query("SELECT * FROM religious_notes WHERE title LIKE '%' || :query || '%' OR body LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%'")
    fun searchNotes(query: String): Flow<List<ReligiousNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: ReligiousNoteEntity)

    @Update
    suspend fun updateNote(note: ReligiousNoteEntity)

    @Delete
    suspend fun deleteNote(note: ReligiousNoteEntity)

    // Snapshots
    @Query("SELECT * FROM religious_notes")
    suspend fun getAllNotesSnapshot(): List<ReligiousNoteEntity>

    @Query("SELECT * FROM religious_sources")
    suspend fun getAllSourcesSnapshot(): List<ReligiousSourceEntity>
}
