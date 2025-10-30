package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.entities.ContentIdeaEntity
import com.example.data.local.entities.CourseEntity
import com.example.data.local.entities.CreatorToolEntity
import com.example.data.local.entities.EmailIdentityEntity
import com.example.data.local.entities.LearningAreaEntity
import com.example.data.local.entities.LearningEntryEntity
import com.example.data.local.entities.LearningSeriesEntity
import com.example.data.local.entities.PrayerRecordEntity
import com.example.data.local.entities.PublicationEntity
import com.example.data.local.entities.ReligiousNoteEntity
import com.example.data.local.entities.ReligiousSourceEntity
import com.example.data.local.entities.ReligiousTopicEntity
import com.example.data.local.entities.ResourceEntity
import com.example.data.local.entities.SocialAccountEntity
import com.example.data.local.entities.SocialActionRecordEntity
import com.example.data.local.entities.TaskEntity
import com.example.data.local.entities.UserSettingsEntity

@Database(
    entities = [
        TaskEntity::class,
        LearningAreaEntity::class,
        CourseEntity::class,
        LearningSeriesEntity::class,
        LearningEntryEntity::class,
        ResourceEntity::class,
        SocialAccountEntity::class,
        SocialActionRecordEntity::class,
        EmailIdentityEntity::class,
        CreatorToolEntity::class,
        ContentIdeaEntity::class,
        PublicationEntity::class,
        PrayerRecordEntity::class,
        ReligiousTopicEntity::class,
        ReligiousSourceEntity::class,
        ReligiousNoteEntity::class,
        UserSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DisciplineDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun learningDao(): LearningDao
    abstract fun socialDao(): SocialDao
    abstract fun prayerDao(): PrayerDao
    abstract fun religiousDao(): ReligiousDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile
        private var INSTANCE: DisciplineDatabase? = null

        fun getDatabase(context: Context): DisciplineDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DisciplineDatabase::class.java,
                    "discipline_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
